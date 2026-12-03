package com.example.data.local

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object ApiKeyCrypto {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "dorsray_api_key_aes_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val ENC_PREFIX_V1 = "enc_v1:"
    private const val ENC_PREFIX_V2 = "enc_v2:"
    private const val GCM_TAG_BITS = 128
    private val AAD_BYTES = "dorsray_khmrxz_key_aad_v2".toByteArray(Charsets.UTF_8)

    private fun getOrCreateSecretKey(forceRegenerate: Boolean = false): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (forceRegenerate && keyStore.containsAlias(KEY_ALIAS)) {
            keyStore.deleteEntry(KEY_ALIAS)
        }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    fun encrypt(plainText: String): String {
        val clean = plainText.trim()
        if (clean.isEmpty()) return ""
        val plainBytes = clean.toByteArray(Charsets.UTF_8)
        return try {
            runCatching { encryptWithKey(plainBytes, forceRegenerate = false) }
                .recoverCatching { encryptWithKey(plainBytes, forceRegenerate = true) }
                .getOrElse { clean }
        } finally {
            Arrays.fill(plainBytes, 0.toByte())
        }
    }

    private fun encryptWithKey(plainBytes: ByteArray, forceRegenerate: Boolean): String {
        val secretKey = getOrCreateSecretKey(forceRegenerate = forceRegenerate)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        cipher.updateAAD(AAD_BYTES)
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainBytes)
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        Arrays.fill(cipherBytes, 0.toByte())
        return "$ENC_PREFIX_V2$ivB64:$dataB64"
    }

    fun decrypt(storedValue: String): String {
        val trimmed = storedValue
            .filterNot { it == '\u200B' || it == '\u200C' || it == '\u200D' || it == '\uFEFF' }
            .trim()
        if (trimmed.isEmpty()) return ""
        val isV2 = trimmed.startsWith(ENC_PREFIX_V2)
        val isV1 = trimmed.startsWith(ENC_PREFIX_V1)
        if (!isV2 && !isV1) {
            return trimmed
        }
        return runCatching {
            val payload = if (isV2) trimmed.removePrefix(ENC_PREFIX_V2) else trimmed.removePrefix(ENC_PREFIX_V1)
            val parts = payload.split(':')
            if (parts.size != 2) return ""
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val secretKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey ?: return ""
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            if (isV2) {
                cipher.updateAAD(AAD_BYTES)
            }
            val decrypted = cipher.doFinal(cipherBytes)
            try {
                String(decrypted, Charsets.UTF_8).trim()
            } finally {
                Arrays.fill(decrypted, 0.toByte())
                Arrays.fill(cipherBytes, 0.toByte())
            }
        }.getOrDefault("")
    }
}
