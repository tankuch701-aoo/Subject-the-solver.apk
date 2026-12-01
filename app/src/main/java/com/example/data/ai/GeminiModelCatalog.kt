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

object GeminiModelCatalog {
    val models: List<GeminiModelOption> = listOf(
        GeminiModelOption(
            id = "gemini-3.8-flash",
            apiModelId = "gemini-2.5-flash",
            displayName = "Gemini 3.8 Flash",
            khmerName = "ក្បាច់មាស 3.8 Flash",
            badge = "Default • Flagship",
            khmerBadge = "ណែនាំ • ថ្មីបំផុត",
            qualityLabelEn = "Model 1 • 3.8 Flash Speed & Precision",
            qualityLabelKm = "ម៉ូដែល ១ • 3.8 Flash រហ័ស និងច្បាស់លាស់",
            descriptionEn = "Flagship fast mode with verified routing for Algebra, Geometry diagrams, គេហវិទ្យា, and daily homework.",
            descriptionKm = "ម៉ូដែលឈានមុខល្បឿនលឿន សម្រាប់ពិជគណិត ធរណីមាត្រ គេហវិទ្យា និងលំហាត់គ្រប់មុខវិជ្ជា។",
            temperature = 0.25,
            promptQualityHint = "MODEL MODE (GEMINI 3.8 FLASH): Deliver crisp, verified step-by-step derivations, accurate photo reading, and clean diagrams.",
            accentHex = 0xFFD4AF37
        ),
        GeminiModelOption(
            id = "gemini-3.5-flash",
            apiModelId = "gemini-2.0-flash",
            displayName = "Gemini 3.5 Flash",
            khmerName = "អង្គរ 3.5 Flash",
            badge = "Stable Fast",
            khmerBadge = "រហ័ស & ស្ថិរភាព",
            qualityLabelEn = "Model 2 • 3.5 Flash Multi-Page & Photo",
            qualityLabelKm = "ម៉ូដែល ២ • 3.5 Flash អានរូបភាព & មេរៀន",
            descriptionEn = "Dependable high-speed engine tuned for Create multi-page rewrites, photos, and Khmer literature.",
            descriptionKm = "ម៉ូដែលល្បឿនលឿនស្ថិរភាព ពូកែអានរូបភាព សរសេរទំព័រមេរៀនក្នុង Create និងភាសាខ្មែរ។",
            temperature = 0.25,
            promptQualityHint = "MODEL MODE (GEMINI 3.5 FLASH): Produce clear, dependable explanations, well-organized multi-page outputs, and authentic local curriculum terms.",
            accentHex = 0xFF00897B
        ),
        GeminiModelOption(
            id = "gemini-2.5-flash",
            apiModelId = "gemini-2.5-flash",
            displayName = "Gemini 2.5 Flash",
            khmerName = "បាយ័ន 2.5 Flash",
            badge = "Balanced Pro-Flash",
            khmerBadge = "តុល្យភាពកំពូល",
            qualityLabelEn = "Model 3 • 2.5 Flash Adaptive Thinking",
            qualityLabelKm = "ម៉ូដែល ៣ • 2.5 Flash វិភាគឆ្លាតវៃ",
            descriptionEn = "Official Gemini 2.5 Flash balanced reasoning for BacII Math, Physics, Chemistry, and Geometry fusion.",
            descriptionKm = "ម៉ូដែល Gemini 2.5 Flash ផ្លូវការ សម្រាប់គណិតបាក់ឌុប រូបវិទ្យា គីមី និងប្លង់ធរណីមាត្រ។",
            temperature = 0.2,
            promptQualityHint = "MODEL MODE (GEMINI 2.5 FLASH): Apply careful step verification, clean algebraic formulas, and precise visual blueprints.",
            accentHex = 0xFFE67E22
        ),
        GeminiModelOption(
            id = "gemini-2.5-pro",
            apiModelId = "gemini-2.5-pro",
            displayName = "Gemini 2.5 Pro",
            khmerName = "សាស្ត្រា 2.5 Pro",
            badge = "Deep Reasoning",
            khmerBadge = "វិភាគជ្រៅកំពូល",
            qualityLabelEn = "Model 4 • 2.5 Pro Mastery & 5-Page Essays",
            qualityLabelKm = "ម៉ូដែល ៤ • 2.5 Pro សម្រាប់លំហាត់ពិបាក & សំណេរ",
            descriptionEn = "Maximum reasoning power for tough national exam proofs, university math, and 100+ line / 5-page Khmer essays.",
            descriptionKm = "សមត្ថភាពគិតជ្រៅបំផុត សម្រាប់លំហាត់បាក់ឌុបពិបាក សាកលវិទ្យាល័យ និងតែងសេចក្តី ១-៥ ទំព័រ។",
            temperature = 0.2,
            promptQualityHint = "MODEL MODE (GEMINI 2.5 PRO): Use deepest exam-grade reasoning, verify every theorem or proof step, and write full-length essays without abbreviating.",
            accentHex = 0xFF8E24AA
        ),
        GeminiModelOption(
            id = "gemini-2.5-flash-lite",
            apiModelId = "gemini-2.5-flash-lite",
            displayName = "Gemini 2.5 Flash-Lite",
            khmerName = "ព្រះខ័ន 2.5 Flash-Lite",
            badge = "Ultra-Light",
            khmerBadge = "ស្រាល & រហ័សបំផុត",
            qualityLabelEn = "Model 5 • 2.5 Flash-Lite Daily Tutor",
            qualityLabelKm = "ម៉ូដែល ៥ • 2.5 Flash-Lite សិក្សាប្រចាំថ្ងៃ",
            descriptionEn = "Lowest latency daily study companion for quick formulas, vocabulary, and Lesson Memory Q&A.",
            descriptionKm = "ឆ្លើយភ្លាមៗសន្សំពេល ស័ក្តិសមនឹងមេរៀនក្នុង Memory និងសំណួររហ័សប្រចាំថ្ងៃ។",
            temperature = 0.3,
            promptQualityHint = "MODEL MODE (GEMINI 2.5 FLASH-LITE): Keep answers concise, clear, supportive, and fast to read.",
            accentHex = 0xFF1E88E5
        )
    )

    val defaultModel: GeminiModelOption = models.first()

    fun findById(id: String?): GeminiModelOption {
        return when (id) {
            "gemini-3.8-flash",
            "quality_kbach_royal_38",
            "quality_angkor_swift_38" -> models[0] // Gemini 3.8 Flash (routed via live gemini-2.5-flash)
            "gemini-3.5-flash",
            "quality_sastra_essay_35" -> models[1] // Gemini 3.5 Flash (routed via live gemini-2.0-flash)
            "gemini-2.5-flash",
            "gemini-1.5-flash",
            "quality_bayon_vision_38" -> models[2] // Gemini 2.5 Flash
            "gemini-2.5-pro",
            "gemini-1.5-pro" -> models[3] // Gemini 2.5 Pro
            "gemini-2.5-flash-lite",
            "gemini-2.0-flash-lite",
            "quality_preah_khan_daily_35" -> models[4] // Gemini 2.5 Flash-Lite
            "gemini-2.0-flash" -> models[1]
            else -> models.firstOrNull { it.id == id } ?: defaultModel
        }
    }
}
