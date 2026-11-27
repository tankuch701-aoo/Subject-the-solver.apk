package com.example.data.curriculum

import java.util.Locale

/**
 * Enforces the app's regional availability policy:
 * Global languages and country curricula are supported, with Thailand strictly excluded.
 */
object RegionPolicy {
    private val blockedCodes = setOf("th", "tha", "th-th", "th_th")

    private val blockedKeywords = listOf(
        "thailand",
        "thai",
        "siam",
        "ราชอาณาจักรไทย",
        "ประเทศไทย",
        "ภาษาไทย",
        "ไทย",
        "ប្រទេសថៃ",
        "ភាសាថៃ",
        "ថៃ",
        "សៀម",
        "thailande",
        "thaïlande",
        "tailandia",
        "タイ",
        "タイ語",
        "태국",
        "태국어",
        "thái lan",
        "tiếng thái",
        "泰国",
        "泰语"
    )

    fun isDisallowedQueryOrCode(input: String): Boolean {
        val normalized = input.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) return false
        if (normalized in blockedCodes) return true
        return blockedKeywords.any { keyword ->
            normalized == keyword ||
                normalized.contains(" $keyword") ||
                normalized.contains("$keyword ") ||
                (keyword.length >= 4 && normalized.contains(keyword))
        }
    }

    fun isDeviceLocaleRestricted(locale: Locale = Locale.getDefault()): Boolean {
        val country = locale.country.lowercase(Locale.ROOT)
        val lang = locale.language.lowercase(Locale.ROOT)
        return country == "th" || lang == "th"
    }

    fun resolveSafeDefaultCountryCode(locale: Locale = Locale.getDefault()): String {
        if (isDeviceLocaleRestricted(locale)) return "KH"
        val country = locale.country.uppercase(Locale.ROOT)
        return if (CurriculumCatalog.findCountryByCode(country) != null) {
            country
        } else {
            "KH"
        }
    }

    fun resolveSafeDefaultLanguageCode(locale: Locale = Locale.getDefault()): String {
        if (isDeviceLocaleRestricted(locale)) return "km"
        val lang = locale.language.lowercase(Locale.ROOT)
        return if (CurriculumCatalog.findLanguageByCode(lang) != null) {
            lang
        } else {
            "km"
        }
    }
}
