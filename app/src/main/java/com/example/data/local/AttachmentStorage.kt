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

    fun createTempCameraUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        return uri to file
    }

    suspend fun saveFromUri(context: Context, uri: Uri): Result<PreparedAttachment> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val displayName = queryDisplayName(context, uri) ?: "problem_${System.currentTimeMillis()}"
                val detectedMime = resolver.getType(uri)
                    ?: guessMimeFromName(displayName)
                    ?: "application/octet-stream"

                val attachmentsDir = File(context.filesDir, "attachments").apply { mkdirs() }

                if (detectedMime.startsWith("image/")) {
                    val compressed = decodeAndCompressImage(context, uri)
                        ?: error("Could not decode the selected image.")
                    val targetFile = File(attachmentsDir, "${UUID.randomUUID()}.jpg")
                    FileOutputStream(targetFile).use { it.write(compressed) }
                    PreparedAttachment(
                        localPath = targetFile.absolutePath,
                        mimeType = "image/jpeg",
                        displayName = displayName,
                        isImage = true,
                        sizeBytes = compressed.size.toLong()
                    )
                } else {
                    val ext = displayName.substringAfterLast('.', "").takeIf { it.isNotBlank() }
                        ?: MimeTypeMap.getSingleton().getExtensionFromMimeType(detectedMime)
                        ?: "bin"
                    val targetFile = File(attachmentsDir, "${UUID.randomUUID()}.$ext")
                    var totalBytes = 0L
                    resolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(targetFile).use { output ->
                            val buffer = ByteArray(8192)
                            var read: Int
                            while (input.read(buffer).also { read = it } != -1) {
                                totalBytes += read
                                if (totalBytes > MAX_FILE_BYTES) {
                                    targetFile.delete()
                                    error("File exceeds 15 MB size limit.")
                                }
                                output.write(buffer, 0, read)
                            }
                        }
                    } ?: error("Unable to open selected file.")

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
                val targetFile = File(attachmentsDir, "${UUID.randomUUID()}.jpg")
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

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOptions)
        } ?: return null

        val scaledBitmap = scaleDownIfNeeded(rawBitmap, MAX_IMAGE_DIM)
        val out = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
        if (scaledBitmap !== rawBitmap) rawBitmap.recycle()
        scaledBitmap.recycle()
        return out.toByteArray()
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
}
