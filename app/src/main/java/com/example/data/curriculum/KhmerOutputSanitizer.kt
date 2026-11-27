package com.example.data.curriculum

/**
 * Ensures Khmer / Cambodia curriculum recipes and solutions never contain
 * disallowed characters: '*', '#', '{', '}'.
 */
object KhmerOutputSanitizer {

    private val disallowedSet = setOf('*', '#', '{', '}')

    fun containsDisallowedSigns(text: String): Boolean = text.any { it in disallowedSet }

    fun sanitize(text: String): String {
        if (!containsDisallowedSigns(text)) return text

        var cleaned = text
        // Convert LaTeX \frac{a}{b} -> (a)/(b)
        cleaned = cleaned.replace(Regex("""\\frac\{([^{}]*)\}\{([^{}]*)\}"""), "($1)/($2)")
        // Replace multiplication asterisk between numbers/variables e.g. 2 * 3 -> 2 × 3
        cleaned = cleaned.replace(Regex("""(?<=[0-9A-Za-z)\]])\s*\*\s*(?=[0-9A-Za-z(\[])"""), " × ")
        // Replace bullet lines starting with * -> •
        cleaned = cleaned.replace(Regex("""(?m)^\s*\*\s+"""), "• ")
        // Remove Markdown heading hashes at line starts
        cleaned = cleaned.replace(Regex("""(?m)^\s*#+\s*"""), "")
        // Replace remaining curly braces with parentheses or remove empty ones
        cleaned = cleaned.replace("{}", "")
        cleaned = cleaned.replace('{', '(').replace('}', ')')
        // Strip any remaining '*' and '#'
        cleaned = cleaned.replace("*", "").replace("#", "")
        return cleaned
    }

    fun sanitizeIfKhmer(
        text: String,
        countryCode: String,
        languageCode: String
    ): String {
        return if (countryCode.equals("KH", ignoreCase = true) ||
            languageCode.equals("km", ignoreCase = true)
        ) {
            sanitize(text)
        } else {
            text
        }
    }
}
