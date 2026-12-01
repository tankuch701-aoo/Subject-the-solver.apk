package com.example.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Portable PBKDF2-HMAC-SHA256 password hashing implementation compatible with all API 24+ devices
 * and pure JVM unit tests. Uses a 16-byte SecureRandom salt and constant-time digest comparison.
 */
object PasswordHasher {
    private const val PREFIX = "pbkdf2_sha256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BYTES = 32
    private const val SALT_BYTES = 16

    fun hashPassword(password: String): String {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val derived = pbkdf2HmacSha256(
            password = password.toCharArray(),
            salt = salt,
            iterations = ITERATIONS,
            keyLengthBytes = KEY_LENGTH_BYTES
        )
        val saltHex = toHex(salt)
        val hashHex = toHex(derived)
        derived.fill(0)
        return "$PREFIX$$ITERATIONS$$saltHex$$hashHex"
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split('$')
        if (parts.size != 4 || parts[0] != PREFIX) return false
        val iterations = parts[1].toIntOrNull()?.takeIf { it in 10_000..1_000_000 } ?: return false
        val salt = fromHex(parts[2]) ?: return false
        val expected = fromHex(parts[3]) ?: return false
        if (salt.isEmpty() || expected.isEmpty()) return false

        val actual = pbkdf2HmacSha256(
            password = password.toCharArray(),
            salt = salt,
            iterations = iterations,
            keyLengthBytes = expected.size
        )
        val match = MessageDigest.isEqual(expected, actual)
        actual.fill(0)
        return match
    }

    private fun pbkdf2HmacSha256(
        password: CharArray,
        salt: ByteArray,
        iterations: Int,
        keyLengthBytes: Int
    ): ByteArray {
        val passwordBytes = String(password).toByteArray(Charsets.UTF_8)
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(passwordBytes, "HmacSHA256"))
        passwordBytes.fill(0)

        val hashLen = mac.macLength
        val blocks = (keyLengthBytes + hashLen - 1) / hashLen
        val output = ByteArray(blocks * hashLen)

        var offset = 0
        for (blockIndex in 1..blocks) {
            val blockInput = ByteArray(salt.size + 4)
            System.arraycopy(salt, 0, blockInput, 0, salt.size)
            blockInput[salt.size] = ((blockIndex ushr 24) and 0xFF).toByte()
            blockInput[salt.size + 1] = ((blockIndex ushr 16) and 0xFF).toByte()
            blockInput[salt.size + 2] = ((blockIndex ushr 8) and 0xFF).toByte()
            blockInput[salt.size + 3] = (blockIndex and 0xFF).toByte()

            var u = mac.doFinal(blockInput)
            val t = u.copyOf()
            for (iter in 2..iterations) {
                u = mac.doFinal(u)
                for (j in t.indices) {
                    t[j] = (t[j].toInt() xor u[j].toInt()).toByte()
                }
            }
            System.arraycopy(t, 0, output, offset, hashLen)
            offset += hashLen
        }
        return output.copyOf(keyLengthBytes)
    }

    private fun toHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            sb.append("0123456789abcdef"[v ushr 4])
            sb.append("0123456789abcdef"[v and 0x0F])
        }
        return sb.toString()
    }

    private fun fromHex(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        return runCatching {
            ByteArray(hex.length / 2) { idx ->
                val hi = Character.digit(hex[idx * 2], 16)
                val lo = Character.digit(hex[idx * 2 + 1], 16)
                require(hi >= 0 && lo >= 0)
                ((hi shl 4) or lo).toByte()
            }
        }.getOrNull()
    }
}
