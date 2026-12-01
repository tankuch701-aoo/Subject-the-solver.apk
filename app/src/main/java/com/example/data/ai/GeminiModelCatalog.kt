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
            id = "gemini-2.5-flash",
            apiModelId = "gemini-2.5-flash",
            displayName = "Gemini 2.5 Flash",
            khmerName = "ក្បាច់មាស 2.5 Flash",
            badge = "Default • Balanced",
            khmerBadge = "ណែនាំ • តុល្យភាព",
            qualityLabelEn = "Model 1 • Fast & Accurate",
            qualityLabelKm = "ម៉ូដែល ១ • លឿន និងត្រឹមត្រូវ",
            descriptionEn = "Best all-round model for Mathematics (ពិជគណិត & ធរណីមាត្រ), photo reading, and Khmer homework.",
            descriptionKm = "ម៉ូដែលល្អបំផុតសម្រាប់គណិតវិទ្យា (ពិជគណិត និងធរណីមាត្រ) អានរូបថត និងលំហាត់ទូទៅ។",
            temperature = 0.25,
            promptQualityHint = "MODEL MODE (GEMINI 2.5 FLASH): Deliver accurate, crisp step-by-step solutions, double-check calculations, and support visual diagrams clearly.",
            accentHex = 0xFFD4AF37
        ),
        GeminiModelOption(
            id = "gemini-2.5-pro",
            apiModelId = "gemini-2.5-pro",
            displayName = "Gemini 2.5 Pro",
            khmerName = "អង្គរ 2.5 Pro",
            badge = "Deep Reasoning",
            khmerBadge = "វិភាគជ្រៅកំពូល",
            qualityLabelEn = "Model 2 • Exam Mastery",
            qualityLabelKm = "ម៉ូដែល ២ • ជំនាញបាក់ឌុប",
            descriptionEn = "Highest reasoning depth for complex proofs, Physics/Chemistry, and 1–5 page ភាសាខ្មែរ essays.",
            descriptionKm = "សមត្ថភាពគិតជ្រៅកំពូល សម្រាប់លំហាត់បាក់ឌុប រូបវិទ្យា គីមីវិទ្យា និងតែងសេចក្តី ១–៥ ទំព័រ។",
            temperature = 0.2,
            promptQualityHint = "MODEL MODE (GEMINI 2.5 PRO): Provide thorough, exam-grade reasoning, verify every theorem or proof step, and write complete essays without shortcuts.",
            accentHex = 0xFF8E24AA
        ),
        GeminiModelOption(
            id = "gemini-2.5-flash-lite",
            apiModelId = "gemini-2.5-flash-lite",
            displayName = "Gemini 2.5 Flash-Lite",
            khmerName = "បាយ័ន 2.5 Flash-Lite",
            badge = "Ultra-Fast",
            khmerBadge = "រហ័សបំផុត",
            qualityLabelEn = "Model 3 • Instant Reply",
            qualityLabelKm = "ម៉ូដែល ៣ • ឆ្លើយភ្លាមៗ",
            descriptionEn = "Lowest latency for rapid daily homework checks, vocabulary, and Lesson Memory Q&A.",
            descriptionKm = "ល្បឿនឆ្លើយរហ័សទាន់ចិត្ត សម្រាប់ពិនិត្យលំហាត់ប្រចាំថ្ងៃ និងសំណួរក្នុងមេរៀន Memory។",
            temperature = 0.2,
            promptQualityHint = "MODEL MODE (GEMINI 2.5 FLASH-LITE): Keep explanations direct, clean, well-formatted, and fast to scan.",
            accentHex = 0xFF00897B
        ),
        GeminiModelOption(
            id = "gemini-2.0-flash",
            apiModelId = "gemini-2.0-flash",
            displayName = "Gemini 2.0 Flash",
            khmerName = "សាស្ត្រា 2.0 Flash",
            badge = "Classic Stable",
            khmerBadge = "ម៉ូដែលស្ថិរភាព",
            qualityLabelEn = "Model 4 • Diagrams & Pages",
            qualityLabelKm = "ម៉ូដែល ៤ • គូរប្លង់ & មេរៀន",
            descriptionEn = "Proven stable Flash engine great for Geometry, គេហវិទ្យា part-fusion, and multi-page lesson creation.",
            descriptionKm = "ម៉ូដែលស្ថិរភាព ស័ក្តិសមសម្រាប់ធរណីមាត្រ គេហវិទ្យា និងការបង្កើតទំព័រមេរៀនស្អាតៗ។",
            temperature = 0.25,
            promptQualityHint = "MODEL MODE (GEMINI 2.0 FLASH): Produce clear multi-page study structure, accurate geometry/home-economics part fusion, and reliable steps.",
            accentHex = 0xFFE67E22
        ),
        GeminiModelOption(
            id = "gemini-2.0-flash-lite",
            apiModelId = "gemini-2.0-flash-lite",
            displayName = "Gemini 2.0 Flash-Lite",
            khmerName = "ព្រះខ័ន 2.0 Lite",
            badge = "Light Tutor",
            khmerBadge = "ស្រាល & សន្សំសំចៃ",
            qualityLabelEn = "Model 5 • Daily Study",
            qualityLabelKm = "ម៉ូដែល ៥ • សិក្សាប្រចាំថ្ងៃ",
            descriptionEn = "Compact, dependable daily tutor for primary/secondary classes, grammar, and quick summaries.",
            descriptionKm = "ម៉ូដែលស្រាលសន្សំសំចៃ សម្រាប់ថ្នាក់បឋម ថ្នាក់អនុវិទ្យាល័យ វេយ្យាករណ៍ និងសង្ខេបមេរៀន។",
            temperature = 0.3,
            promptQualityHint = "MODEL MODE (GEMINI 2.0 FLASH-LITE): Explain gently like a patient teacher with clear formulas and concise examples.",
            accentHex = 0xFF1E88E5
        )
    )

    val defaultModel: GeminiModelOption = models.first()

    fun findById(id: String?): GeminiModelOption {
        return when (id) {
            // Map legacy/temporary or broken IDs safely to working Gemini API models
            "gemini-3.8-flash",
            "quality_kbach_royal_38",
            "quality_angkor_swift_38",
            "gemini-1.5-flash" -> models[0] // gemini-2.5-flash
            "quality_bayon_vision_38",
            "gemini-3.5-flash",
            "quality_sastra_essay_35" -> models[3] // gemini-2.0-flash
            "quality_preah_khan_daily_35" -> models[4] // gemini-2.0-flash-lite
            "gemini-1.5-pro" -> models[1] // gemini-2.5-pro
            else -> models.firstOrNull { it.id == id } ?: defaultModel
        }
    }
}
