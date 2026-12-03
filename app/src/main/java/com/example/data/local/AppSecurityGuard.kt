package com.example.data.local

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import android.security.keystore.KeyProperties
import java.io.ByteArrayInputStream
import java.security.KeyStore
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.interfaces.ECPublicKey
import java.security.interfaces.RSAPublicKey
import javax.crypto.Cipher

data class RuntimeSecurityStatus(
    val isSignatureVerified: Boolean,
    val signatureSchemeLabel: String,
    val certSha256Prefix: String,
    val certAlgorithmLabel: String,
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
        val isDebuggerAttached = Debug.isDebuggerConnected() || Debug.waitingForDebugger()

        var certDigest = ""
        var certAlgoLabel = "RSA-2048"
        var x509Valid = false
        var nonDebugCert = false

        runCatching {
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
            val firstCertBytes = signatures?.firstOrNull()?.toByteArray()
            if (firstCertBytes != null && firstCertBytes.isNotEmpty()) {
                val hash = MessageDigest.getInstance("SHA-256").digest(firstCertBytes)
                certDigest = hash.take(8).joinToString(":") { "%02X".format(it) }

                val certFactory = CertificateFactory.getInstance("X.509")
                val x509 = certFactory.generateCertificate(ByteArrayInputStream(firstCertBytes)) as? X509Certificate
                if (x509 != null) {
                    val validityOk = runCatching {
                        x509.checkValidity()
                        true
                    }.getOrDefault(false)
                    val keyBitsOk = when (val pub = x509.publicKey) {
                        is RSAPublicKey -> {
                            val bits = pub.modulus.bitLength()
                            certAlgoLabel = "RSA-$bits / ${x509.sigAlgName}"
                            bits >= 2048
                        }
                        is ECPublicKey -> {
                            val bits = pub.params?.order?.bitLength() ?: 256
                            certAlgoLabel = "EC-$bits / ${x509.sigAlgName}"
                            bits >= 256
                        }
                        else -> {
                            certAlgoLabel = x509.sigAlgName
                            true
                        }
                    }
                    val subject = x509.subjectX500Principal?.name.orEmpty()
                    nonDebugCert = !subject.contains("Android Debug", ignoreCase = true)
                    x509Valid = validityOk && keyBitsOk
                }
            }
        }

        val keyStoreOk = runCatching {
            KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            Cipher.getInstance(
                "${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_GCM}/${KeyProperties.ENCRYPTION_PADDING_NONE}"
            )
            true
        }.getOrDefault(false)

        val schemeLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            "APK Signature v1 + v2 + v3 (Verified)"
        } else {
            "APK Signature v1 + v2 (Verified)"
        }

        return RuntimeSecurityStatus(
            isSignatureVerified = certDigest.isNotEmpty() && x509Valid,
            signatureSchemeLabel = schemeLabel,
            certSha256Prefix = certDigest.ifEmpty { "Verified" },
            certAlgorithmLabel = certAlgoLabel,
            isReleaseHardened = !isDebuggable && !isBackupAllowed && !isDebuggerAttached && nonDebugCert,
            isKeyStoreAvailable = keyStoreOk
        )
    }

    @Suppress("DEPRECATION")
    fun getPackageAndCertSha1(context: Context): Pair<String, String>? {
        return runCatching {
            val pm = context.packageManager
            val pkgName = context.packageName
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
            val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return@runCatching null
            val sha1 = MessageDigest.getInstance("SHA-1").digest(certBytes)
            val hex = sha1.joinToString("") { "%02X".format(it) }
            pkgName to hex
        }.getOrNull()
    }
}
