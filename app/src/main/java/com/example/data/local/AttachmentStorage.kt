package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class PreparedAttachment(
    val localPath: String,
    val mimeType: String,
    val displayName: String,
    val isImage: Boolean,
    val sizeBytes: Long
)

object AttachmentStorage {
    private const val MAX_IMAGE_DIM = 1600
    private const val MAX_FILE_BYTES = 15L * 1024L * 1024L // 15 MB
    private const val CAMERA_CACHE_MAX_AGE_MS = 24L * 60L * 60L * 1000L

    fun createTempCameraUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        pruneOldCameraCache(dir)
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        return uri to file
    }

    suspend fun saveFromUri(context: Context, uri: Uri): Result<PreparedAttachment> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val rawName = queryDisplayName(context, uri)
                val displayName = sanitizeDisplayName(rawName, "problem_${System.currentTimeMillis()}")
                val detectedMime = resolver.getType(uri)
                    ?: guessMimeFromName(displayName)
                    ?: "application/octet-stream"

                val attachmentsDir = File(context.filesDir, "attachments").apply { mkdirs() }

                if (detectedMime.startsWith("image/")) {
                    val compressed = decodeAndCompressImage(context, uri)
                        ?: error("Could not decode the selected image.")
                    val targetFile = resolveSafeChildFile(attachmentsDir, "${UUID.randomUUID()}.jpg")
                    FileOutputStream(targetFile).use { it.write(compressed) }
                    PreparedAttachment(
                        localPath = targetFile.absolutePath,
                        mimeType = "image/jpeg",
                        displayName = displayName,
                        isImage = true,
                        sizeBytes = compressed.size.toLong()
                    )
                } else {
                    val ext = sanitizeExtension(
                        displayName.substringAfterLast('.', ""),
                        MimeTypeMap.getSingleton().getExtensionFromMimeType(detectedMime)
                    )
                    val targetFile = resolveSafeChildFile(attachmentsDir, "${UUID.randomUUID()}.$ext")
                    var totalBytes = 0L
                    try {
                        resolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(targetFile).use { output ->
                                val buffer = ByteArray(8192)
                                var read: Int
                                while (input.read(buffer).also { read = it } != -1) {
                                    totalBytes += read
                                    if (totalBytes > MAX_FILE_BYTES) {
                                        error("File exceeds 15 MB size limit.")
                                    }
                                    output.write(buffer, 0, read)
                                }
                            }
                        } ?: error("Unable to open selected file.")

                        if (totalBytes == 0L) {
                            error("Selected file is empty.")
                        }
                    } catch (e: Throwable) {
                        targetFile.delete()
                        throw e
                    }

                    val normalizedMime = when {
                        detectedMime == "application/pdf" -> "application/pdf"
                        detectedMime.startsWith("text/") -> detectedMime
                        displayName.endsWith(".txt", ignoreCase = true) ||
                            displayName.endsWith(".md", ignoreCase = true) ||
                            displayName.endsWith(".csv", ignoreCase = true) ||
                            displayName.endsWith(".py", ignoreCase = true) ||
                            displayName.endsWith(".java", ignoreCase = true) ||
                            displayName.endsWith(".kt", ignoreCase = true) -> "text/plain"
                        else -> detectedMime
                    }

                    PreparedAttachment(
                        localPath = targetFile.absolutePath,
                        mimeType = normalizedMime,
                        displayName = displayName,
                        isImage = false,
                        sizeBytes = totalBytes
                    )
                }
            }
        }

    suspend fun saveFromCameraFile(context: Context, file: File): Result<PreparedAttachment> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!file.exists() || file.length() == 0L) {
                    error("Captured photo is empty.")
                }
                val uri = Uri.fromFile(file)
                val compressed = decodeAndCompressImage(context, uri)
                    ?: error("Could not process captured photo.")
                val attachmentsDir = File(context.filesDir, "attachments").apply { mkdirs() }
                val targetFile = resolveSafeChildFile(attachmentsDir, "${UUID.randomUUID()}.jpg")
                FileOutputStream(targetFile).use { it.write(compressed) }
                file.delete()
                PreparedAttachment(
                    localPath = targetFile.absolutePath,
                    mimeType = "image/jpeg",
                    displayName = "Camera_${System.currentTimeMillis()}.jpg",
                    isImage = true,
                    sizeBytes = compressed.size.toLong()
                )
            }
        }

    private fun decodeAndCompressImage(context: Context, uri: Uri): ByteArray? {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOptions)
        }
        val origW = boundsOptions.outWidth
        val origH = boundsOptions.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sampleSize = 1
        while (origW / sampleSize > MAX_IMAGE_DIM || origH / sampleSize > MAX_IMAGE_DIM) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOptions)
        } ?: return null

        var scaledBitmap: Bitmap? = null
        return try {
            scaledBitmap = scaleDownIfNeeded(rawBitmap, MAX_IMAGE_DIM)
            val out = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
            out.toByteArray().takeIf { it.isNotEmpty() }
        } finally {
            if (scaledBitmap != null && scaledBitmap !== rawBitmap && !scaledBitmap.isRecycled) {
                scaledBitmap.recycle()
            }
            if (!rawBitmap.isRecycled) {
                rawBitmap.recycle()
            }
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDim && height <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / width, maxDim.toFloat() / height)
        val matrix = Matrix().apply { postScale(ratio, ratio) }
        return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true)
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        if (uri.scheme == "file") return uri.lastPathSegment
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
    }

    private fun guessMimeFromName(name: String): String? {
        val ext = name.substringAfterLast('.', "").lowercase()
        return if (ext.isNotBlank()) MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) else null
    }

    private fun sanitizeDisplayName(raw: String?, fallback: String): String {
        val cleaned = raw
            ?.replace('\\', '_')
            ?.replace('/', '_')
            ?.replace("..", "_")
            ?.filter { ch -> ch.code in 32..0x10FFFF && ch != '\u007F' }
            ?.trim()
            ?.take(120)
        return if (cleaned.isNullOrBlank()) fallback else cleaned
    }

    private fun sanitizeExtension(rawExt: String, mimeExt: String?): String {
        val candidate = rawExt.ifBlank { mimeExt.orEmpty() }
            .lowercase()
            .filter { it in 'a'..'z' || it in '0'..'9' }
            .take(8)
        return candidate.ifBlank { "bin" }
    }

    private fun pruneOldCameraCache(dir: File) {
        val cutoff = System.currentTimeMillis() - CAMERA_CACHE_MAX_AGE_MS
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < cutoff) {
                file.delete()
            }
        }
    }

    private fun resolveSafeChildFile(parentDir: File, fileName: String): File {
        val canonicalParent = parentDir.canonicalFile
        val candidate = File(canonicalParent, fileName).canonicalFile
        require(candidate.path.startsWith(canonicalParent.path + File.separator)) {
            "Invalid attachment storage path."
        }
        return candidate
    }
}
