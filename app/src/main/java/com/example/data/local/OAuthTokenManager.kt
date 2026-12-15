package com.example.data.local

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom

enum class ApiKeyProfileMode(val id: String) {
    NORMAL_GEMINI("normal_gemini"),
    CUSTOM_API_KEY("custom_api_key");

    companion object {
        fun fromId(id: String?): ApiKeyProfileMode =
            entries.firstOrNull { it.id == id } ?: NORMAL_GEMINI
    }
}

object OAuthTokenManager {

    private const val TOKEN_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"
    private val secureRandom = SecureRandom()

    fun generateAccessToken(): String {
        fun segment(len: Int): String = buildString(len) {
            repeat(len) {
                append(TOKEN_ALPHABET[secureRandom.nextInt(TOKEN_ALPHABET.length)])
            }
        }
        return "KGPT-${segment(6)}-${segment(8)}-${segment(8)}"
    }

    fun sanitizeToken(rawToken: String?): String {
        return rawToken?.trim().orEmpty()
            .filter { ch -> ch.code in 0x21..0x7E }
    }

    fun verifyTokenMatch(generatedToken: String?, candidateToken: String?): Boolean {
        val cleanExpected = sanitizeToken(generatedToken)
        val cleanCandidate = sanitizeToken(candidateToken)
        if (cleanExpected.isEmpty() || cleanCandidate.isEmpty()) return false
        return MessageDigest.isEqual(
            cleanExpected.toByteArray(StandardCharsets.UTF_8),
            cleanCandidate.toByteArray(StandardCharsets.UTF_8)
        )
    }

    fun maskTokenPreview(token: String?): String {
        val clean = sanitizeToken(token)
        if (clean.isEmpty()) return ""
        if (clean.length <= 10) return "••••••"
        return "${clean.take(9)}••••••••${clean.takeLast(4)}"
    }
}
