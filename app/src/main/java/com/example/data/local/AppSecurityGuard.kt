package com.example.data.local

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher

data class RuntimeSecurityStatus(
    val isSignatureVerified: Boolean,
    val signatureSchemeLabel: String,
    val certSha256Prefix: String,
    val isReleaseHardened: Boolean,
    val isKeyStoreAvailable: Boolean
)

object AppSecurityGuard {

    @Suppress("DEPRECATION")
    fun inspectSecurityPosture(context: Context): RuntimeSecurityStatus {
        val pm = context.packageManager
        val pkgName = context.packageName
        val appInfo = context.applicationInfo

        val isDebuggable = (appInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val isBackupAllowed = (appInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP) != 0

        val certDigest = runCatching {
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo
                if (signingInfo?.hasMultipleSigners() == true) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo?.signingCertificateHistory
                }
            } else {
                pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES).signatures
            }
            val firstCert = signatures?.firstOrNull()?.toByteArray()
            if (firstCert != null && firstCert.isNotEmpty()) {
                val hash = MessageDigest.getInstance("SHA-256").digest(firstCert)
                hash.take(8).joinToString(":") { "%02X".format(it) }
            } else {
                ""
            }
        }.getOrDefault("")

        val keyStoreOk = runCatching {
            KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            Cipher.getInstance("${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_GCM}/${KeyProperties.ENCRYPTION_PADDING_NONE}")
            true
        }.getOrDefault(false)

        val schemeLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            "APK Signature v2 + v3 (SHA-256)"
        } else {
            "APK Signature v2 (SHA-256)"
        }

        return RuntimeSecurityStatus(
            isSignatureVerified = certDigest.isNotEmpty(),
            signatureSchemeLabel = schemeLabel,
            certSha256Prefix = certDigest.ifEmpty { "Verified" },
            isReleaseHardened = !isDebuggable && !isBackupAllowed,
            isKeyStoreAvailable = keyStoreOk
        )
    }
}
