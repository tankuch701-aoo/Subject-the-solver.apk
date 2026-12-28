package com.example.data.ai

data class GeminiModelOption(
    val id: String,
    val apiModelId: String,
    val displayName: String,
    val khmerName: String,
    val badge: String,
    val khmerBadge: String,
    val qualityLabelEn: String,
    val qualityLabelKm: String,
    val descriptionEn: String,
    val descriptionKm: String,
    val temperature: Double,
    val promptQualityHint: String,
    val accentHex: Long
)

data class DiscoveredGeminiModel(
    val id: String,
    val displayName: String,
    val description: String,
    val inputTokenLimit: Int = 0,
    val outputTokenLimit: Int = 0,
    val isFreeTierFriendly: Boolean = false,
    val tierBadge: String = ""
)

object GeminiModelCatalog {
    val models: List<GeminiModelOption> = listOf(
        GeminiModelOption(
            id = "gemini-3.8-flash",
            apiModelId = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            khmerName = "ក្បាច់មាស 3.8 Flash",
            badge = "Default • Best Free",
            khmerBadge = "ណែនាំ • Free ថ្មី",
            qualityLabelEn = "Model 1 • gemini-3.8-flash (Latest Free & Reasoning)",
            qualityLabelKm = "ម៉ូដែល ១ • gemini-3.8-flash (Free ថ្មីបំផុត & ឆ្លាតវៃ)",
            descriptionEn = "Latest fast Gemini 3.8 Flash (Free Tier ready) with native thinking, photo reading, Algebra, Geometry, and Khmer essays.",
            descriptionKm = "ម៉ូដែល gemini-3.8-flash Free ថ្មីបំផុត មានការគិត AI ផ្ទាល់ អានរូបច្បាស់ គណិត ធរណីមាត្រ និងភាសាខ្មែរ។",
            temperature = 0.25,
            promptQualityHint = "MODEL MODE (GEMINI 3.8 FLASH): Deliver crisp, verified step-by-step derivations, accurate photo reading, and clean diagrams.",
            accentHex = 0xFF2563EB
        ),
        GeminiModelOption(
            id = "gemini-3.6-flash",
            apiModelId = "gemini-3.6-flash",
            displayName = "Gemini 3.6 Flash",
            khmerName = "អង្គរ 3.6 Flash",
            badge = "Balanced • Live 3.6",
            khmerBadge = "ស្ថិរភាព • 3.6",
            qualityLabelEn = "Model 2 • gemini-3.6-flash (Photo & Multi-Page)",
            qualityLabelKm = "ម៉ូដែល ២ • gemini-3.6-flash (រូបភាព & ច្រើនទំព័រ)",
            descriptionEn = "High-efficiency Gemini 3.6 Flash tuned for Create multi-page picture rewrites, Chemistry, and Khmer literature.",
            descriptionKm = "ម៉ូដែល gemini-3.6-flash ពូកែអានរូបភាពច្រើនសន្លឹក សរសេរឡើងវិញក្នុង Create គីមី និងភាសាខ្មែរ។",
            temperature = 0.25,
            promptQualityHint = "MODEL MODE (GEMINI 3.6 FLASH): Produce clear, dependable explanations, well-organized multi-page outputs, and authentic local curriculum terms.",
            accentHex = 0xFF00897B
        ),
        GeminiModelOption(
            id = "gemini-3.5-flash-lite",
            apiModelId = "gemini-3.5-flash-lite",
            displayName = "Gemini 3.5 Flash-Lite",
            khmerName = "ព្រះខ័ន 3.5 Flash-Lite",
            badge = "Ultra-Fast • Lite",
            khmerBadge = "លឿនបំផុត • 3.5 Lite",
            qualityLabelEn = "Model 3 • gemini-3.5-flash-lite (Instant Tutor)",
            qualityLabelKm = "ម៉ូដែល ៣ • gemini-3.5-flash-lite (ឆ្លើយភ្លាមៗ)",
            descriptionEn = "Ultra-fast low-latency Gemini 3.5 Flash-Lite for quick formulas, Lesson Memory Q&A, and daily study.",
            descriptionKm = "ម៉ូដែល gemini-3.5-flash-lite ល្បឿនលឿនបំផុត ស័ក្តិសមនឹងមេរៀនក្នុង Memory និងសំណួររហ័សប្រចាំថ្ងៃ។",
            temperature = 0.3,
            promptQualityHint = "MODEL MODE (GEMINI 3.5 FLASH-LITE): Keep answers concise, clear, accurate, and fast to read.",
            accentHex = 0xFF1E88E5
        ),
        GeminiModelOption(
            id = "gemini-4-hydrogen",
            apiModelId = "gemini-4-hydrogen",
            displayName = "Gemini 4 Hydrogen",
            khmerName = "បាយ័ន 4 Hydrogen",
            badge = "Gemini 4 • Fast",
            khmerBadge = "ជំនាន់ ៤ • ឆ្លាតវៃ",
            qualityLabelEn = "Model 4 • gemini-4-hydrogen (Next-Gen Solver)",
            qualityLabelKm = "ម៉ូដែល ៤ • gemini-4-hydrogen (ជំនាន់ ៤ ទំនើប)",
            descriptionEn = "Next-generation Gemini 4 Hydrogen built for high-precision multi-step math, physics proofs, and photo understanding.",
            descriptionKm = "ម៉ូដែលជំនាន់ថ្មី gemini-4-hydrogen សម្រាប់គណិតវិទ្យា រូបវិទ្យា វិភាគលម្អិត និងអានរូបភាពកម្រិតខ្ពស់។",
            temperature = 0.2,
            promptQualityHint = "MODEL MODE (GEMINI 4 HYDROGEN): Apply frontier step verification, clean algebraic formulas, and precise visual blueprints.",
            accentHex = 0xFFE67E22
        ),
        GeminiModelOption(
            id = "gemini-4-carbon",
            apiModelId = "gemini-4-carbon",
            displayName = "Gemini 4 Carbon",
            khmerName = "សាស្ត្រា 4 Carbon",
            badge = "Frontier • Deep",
            khmerBadge = "វិភាគជ្រៅកំពូល • 4 Carbon",
            qualityLabelEn = "Model 5 • gemini-4-carbon (Max Reasoning & Essays)",
            qualityLabelKm = "ម៉ូដែល ៥ • gemini-4-carbon (បាក់ឌុប & សំណេរ ៥ទំព័រ)",
            descriptionEn = "Maximum reasoning frontier model for hard BacII proofs, university math, and 100+ line / 5-page Khmer essays.",
            descriptionKm = "ម៉ូដែលកំពូល gemini-4-carbon សម្រាប់លំហាត់បាក់ឌុបពិបាក សាកលវិទ្យាល័យ និងតែងសេចក្តី ១-៥ ទំព័រ។",
            temperature = 0.2,
            promptQualityHint = "MODEL MODE (GEMINI 4 CARBON): Use deepest exam-grade reasoning, verify every theorem or proof step, and write full-length essays without abbreviating.",
            accentHex = 0xFF8E24AA
        )
    )

    val defaultModel: GeminiModelOption = models.first()

    private val retiredOrRemovedModels = setOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-2.0-flash-lite",
        "gemini-2.0-pro",
        "gemini-1.5-flash",
        "gemini-1.5-pro",
        "gemini-1.0-pro"
    )

    fun sanitizeOrMigrateModelId(rawId: String?): String {
        val cleaned = rawId?.trim().orEmpty().removePrefix("models/")
        if (cleaned.isBlank()) return defaultModel.id
        return when (cleaned) {
            "quality_kbach_royal_38",
            "quality_angkor_swift_38",
            "gemini-1.5-flash",
            "gemini-2.0-flash",
            "gemini-2.5-flash" -> "gemini-3.8-flash"
            "gemini-3.5-flash",
            "quality_sastra_essay_35" -> "gemini-3.6-flash"
            "quality_preah_khan_daily_35",
            "gemini-2.0-flash-lite",
            "gemini-2.5-flash-lite" -> "gemini-3.5-flash-lite"
            "quality_bayon_vision_38" -> "gemini-4-hydrogen"
            "gemini-1.5-pro" -> "gemini-4-carbon"
            else -> if (cleaned in retiredOrRemovedModels) defaultModel.id else cleaned
        }
    }

    fun findById(id: String?): GeminiModelOption {
        val normalized = sanitizeOrMigrateModelId(id)
        models.firstOrNull { it.id == normalized }?.let { return it }

        // Allow any live discovered Gemini model ID (e.g. gemini-flash-latest, gemini-4-neon, gemini-2.5-pro)
        val pretty = normalized
            .split('-')
            .joinToString(" ") { part ->
                if (part.equals("gemini", ignoreCase = true)) "Gemini"
                else part.replaceFirstChar { ch -> ch.uppercase() }
            }
        return GeminiModelOption(
            id = normalized,
            apiModelId = normalized,
            displayName = pretty,
            khmerName = pretty,
            badge = "Live API",
            khmerBadge = "ម៉ូដែលផ្ទាល់",
            qualityLabelEn = "Active Model • $normalized",
            qualityLabelKm = "ម៉ូដែលកំពុងប្រើ • $normalized",
            descriptionEn = "Live Gemini API model selected directly from your account.",
            descriptionKm = "ម៉ូដែល Gemini ផ្ទាល់ពីគណនី API Key របស់អ្នក។",
            temperature = 0.25,
            promptQualityHint = "MODEL MODE ($normalized): Deliver accurate, well-structured step-by-step solutions.",
            accentHex = 0xFF00897B
        )
    }

    fun isFreeTierModel(id: String): Boolean {
        val clean = id.removePrefix("models/").lowercase()
        return clean.contains("flash") ||
            clean.contains("lite") ||
            clean.contains("hydrogen") ||
            clean.startsWith("gemma") ||
            clean.contains("8b")
    }

    fun resolveTierBadge(id: String): String {
        val clean = id.removePrefix("models/").lowercase()
        return when {
            clean.contains("lite") || clean.startsWith("gemma") -> "Free • Ultra-Fast"
            clean.contains("flash") || clean.contains("hydrogen") -> "Free Tier Ready"
            clean.contains("pro") || clean.contains("carbon") -> "Deep Pro"
            else -> "Live Model"
        }
    }

    fun isRetiredModelId(id: String): Boolean {
        val clean = id.removePrefix("models/").lowercase()
        return clean.startsWith("gemini-1.0") ||
            clean.startsWith("gemini-1.5") ||
            clean.startsWith("gemini-2.0") ||
            clean == "gemini-2.5-flash" ||
            clean.contains("embedding") ||
            clean.startsWith("aqa") ||
            clean.startsWith("imagen-") ||
            clean.startsWith("veo-") ||
            clean.contains("-tts") ||
            clean.contains("native-audio")
    }
}
