package com.example.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.InetAddress
import java.net.URI
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class RemoteUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val sha256: String = "",
    val releaseNotesKm: String = "",
    val releaseNotesEn: String = "",
    val websiteUrl: String = AppUpdateManager.UPDATE_SITE_URL,
    val mandatory: Boolean = true
) {
    fun toJsonString(): String = JSONObject().apply {
        put("versionCode", versionCode)
        put("versionName", versionName)
        put("apkUrl", apkUrl)
        put("sha256", sha256)
        put("releaseNotesKm", releaseNotesKm)
        put("releaseNotesEn", releaseNotesEn)
        put("websiteUrl", websiteUrl)
        put("mandatory", mandatory)
    }.toString()

    companion object {
        fun fromJsonString(raw: String?): RemoteUpdateInfo? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                val apkUrl = obj.optString("apkUrl", "").trim()
                val versionCode = obj.optInt("versionCode", 0)
                val versionName = obj.optString("versionName", "").trim()
                if (versionCode <= 0 || versionName.isBlank()) return null
                RemoteUpdateInfo(
                    versionCode = versionCode,
                    versionName = versionName,
                    apkUrl = apkUrl.ifBlank { "${AppUpdateManager.UPDATE_SITE_URL}/app-release.apk" },
                    sha256 = obj.optString("sha256", "").trim().lowercase(),
                    releaseNotesKm = obj.optString("releaseNotesKm", "").trim(),
                    releaseNotesEn = obj.optString("releaseNotesEn", "").trim(),
                    websiteUrl = obj.optString("websiteUrl", AppUpdateManager.UPDATE_SITE_URL).trim()
                        .ifBlank { AppUpdateManager.UPDATE_SITE_URL },
                    mandatory = obj.optBoolean("mandatory", true)
                )
            }.getOrNull()
        }
    }
}

sealed class ApkInstallLaunchResult {
    data object InstallerOpened : ApkInstallLaunchResult()
    data class NeedsInstallPermission(val file: File) : ApkInstallLaunchResult()
    data class Error(val message: String) : ApkInstallLaunchResult()
}

object AppUpdateManager {
    const val UPDATE_SITE_URL = "https://tankuch701-aoo.github.io/KhmerGPT"
    const val VERSION_MANIFEST_URL = "$UPDATE_SITE_URL/version.json"
    const val GITHUB_RELEASE_API_URL = "https://api.github.com/repos/tankuch701-aoo/KhmerGPT/releases/latest"

    private const val MAX_APK_BYTES = 180L * 1024L * 1024L

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
        val host = uri.host?.lowercase()?.trim() ?: return false
        if (host.isBlank() || !host.contains('.')) return false
        if (host == "localhost" || host == "127.0.0.1" || host == "0.0.0.0" ||
            host == "::1" || host == "169.254.169.254" ||
            host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("127.")
        ) {
            return false
        }
        return runCatching {
            val addr = InetAddress.getByName(host)
            !addr.isLoopbackAddress && !addr.isSiteLocalAddress && !addr.isLinkLocalAddress
        }.getOrDefault(false)
    }

    fun isRemoteNewer(
        currentVersionCode: Int,
        currentVersionName: String,
        remoteVersionCode: Int,
        remoteVersionName: String
    ): Boolean {
        if (remoteVersionCode > currentVersionCode) return true
        if (remoteVersionCode > 0 && remoteVersionCode < currentVersionCode) return false
        return compareSemver(remoteVersionName, currentVersionName) > 0
    }

    fun compareSemver(a: String, b: String): Int {
        val partsA = a.removePrefix("v").removePrefix("V").split('.', '-', '_')
            .mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val partsB = b.removePrefix("v").removePrefix("V").split('.', '-', '_')
            .mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    suspend fun checkForUpdates(
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): Result<RemoteUpdateInfo?> = withContext(Dispatchers.IO) {
        // 1. Primary manifest hosted on GitHub Pages (supports versionCode, sha256 & Khmer notes)
        val manifestResult = runCatching {
            val req = Request.Builder()
                .url("$VERSION_MANIFEST_URL?t=${System.currentTimeMillis()}")
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val raw = resp.body?.string().orEmpty()
                RemoteUpdateInfo.fromJsonString(raw)
            }
        }.getOrNull()

        if (manifestResult != null) {
            return@withContext if (isRemoteNewer(
                    currentVersionCode,
                    currentVersionName,
                    manifestResult.versionCode,
                    manifestResult.versionName
                )
            ) {
                Result.success(manifestResult)
            } else {
                Result.success(null)
            }
        }

        // 2. Fallback: GitHub Releases latest API
        runCatching {
            val req = Request.Builder()
                .url(GITHUB_RELEASE_API_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "KhmerGPT/${BuildConfig.VERSION_NAME}")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val json = JSONObject(resp.body?.string().orEmpty())
                val tag = json.optString("tag_name", "").trim()
                val body = json.optString("body", "").trim()
                val versionMatch = Regex("""v?(\d+(?:\.\d+)+)""").find(tag)
                val remoteName = versionMatch?.groupValues?.get(1) ?: return@runCatching null
                val codeMatch = Regex("""versionCode\s*(\d+)""", RegexOption.IGNORE_CASE).find(json.optString("name", "") + " " + body)
                val remoteCode = codeMatch?.groupValues?.get(1)?.toIntOrNull() ?: currentVersionCode
                val assets = json.optJSONArray("assets")
                var apkUrl = "$UPDATE_SITE_URL/app-release.apk"
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", apkUrl)
                            break
                        }
                    }
                }
                val shaMatch = Regex("""\b([a-fA-F0-9]{64})\b""").find(body)
                val info = RemoteUpdateInfo(
                    versionCode = remoteCode,
                    versionName = remoteName,
                    apkUrl = apkUrl,
                    sha256 = shaMatch?.groupValues?.get(1)?.lowercase().orEmpty(),
                    releaseNotesKm = body.take(360),
                    releaseNotesEn = body.take(360),
                    websiteUrl = UPDATE_SITE_URL,
                    mandatory = true
                )
                if (isRemoteNewer(currentVersionCode, currentVersionName, info.versionCode, info.versionName)) {
                    info
                } else {
                    null
                }
            }
        }
    }

    suspend fun downloadAndVerifyApk(
        context: Context,
        updateInfo: RemoteUpdateInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val safeUrl = updateInfo.apkUrl.trim().ifBlank { "$UPDATE_SITE_URL/app-release.apk" }
            require(isSafeHttpsUrl(safeUrl)) { "Unsafe update download URL rejected." }

            val updatesDir = File(context.cacheDir, "updates")
            if (!updatesDir.exists()) updatesDir.mkdirs()
            val targetApk = File(updatesDir, "khmergpt-update-v${updateInfo.versionName}.apk")
            if (targetApk.exists()) targetApk.delete()

            val req = Request.Builder()
                .url(safeUrl)
                .header("User-Agent", "KhmerGPT-Updater/${BuildConfig.VERSION_NAME}")
                .get()
                .build()

            val digest = MessageDigest.getInstance("SHA-256")
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Download failed (HTTP ${resp.code}). You can also open the website to download.")
                }
                val body = resp.body ?: throw IllegalStateException("Empty update response.")
                val total = body.contentLength()
                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)

                body.byteStream().use { input ->
                    FileOutputStream(targetApk).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            downloaded += read
                            if (downloaded > MAX_APK_BYTES) {
                                throw IllegalStateException("Update file exceeded safe size limit.")
                            }
                            digest.update(buffer, 0, read)
                            output.write(buffer, 0, read)
                            if (total > 0L) {
                                onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
            }

            if (targetApk.length() < 1024L) {
                targetApk.delete()
                throw IllegalStateException("Downloaded APK is incomplete or invalid.")
            }

            // Verify SHA-256 when provided in version.json
            val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
            if (updateInfo.sha256.isNotBlank() && !actualSha256.equals(updateInfo.sha256, ignoreCase = true)) {
                targetApk.delete()
                throw SecurityException("APK SHA-256 verification failed. Download aborted for safety.")
            }

            // Verify downloaded file is a genuine Android APK for this exact applicationId
            val pkgInfo = context.packageManager.getPackageArchiveInfo(targetApk.absolutePath, 0)
            if (pkgInfo == null || pkgInfo.packageName != context.packageName) {
                targetApk.delete()
                throw SecurityException("Downloaded package does not match KhmerGPT (${context.packageName}).")
            }
            val archiveCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode
            }
            if (archiveCode < BuildConfig.VERSION_CODE) {
                targetApk.delete()
                throw IllegalStateException("Downloaded APK version ($archiveCode) is older than installed version.")
            }

            onProgress(1f)
            targetApk
        }
    }

    fun launchPackageInstaller(context: Context, apkFile: File): ApkInstallLaunchResult {
        if (!apkFile.exists() || apkFile.length() < 1024L) {
            return ApkInstallLaunchResult.Error("Update APK file not found. Please download again.")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(permIntent) }
            return ApkInstallLaunchResult.NeedsInstallPermission(apkFile)
        }

        return runCatching {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            ApkInstallLaunchResult.InstallerOpened
        }.getOrElse { e ->
            ApkInstallLaunchResult.Error(e.localizedMessage ?: "Could not open Android Package Installer.")
        }
    }

    fun openWebsite(context: Context, url: String = UPDATE_SITE_URL) {
        val safeUrl = if (isSafeHttpsUrl(url)) url else UPDATE_SITE_URL
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}
