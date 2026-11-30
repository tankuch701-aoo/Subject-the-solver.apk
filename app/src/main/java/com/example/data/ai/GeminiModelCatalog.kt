package com.example.data.ai

enum class GeminiEngine(
    val apiModelId: String,
    val titleEn: String,
    val titleKm: String,
    val badgeEn: String,
    val badgeKm: String
) {
    GEMINI_3_8_FLASH(
        apiModelId = "gemini-3.8-flash",
        titleEn = "Gemini 3.8 Flash",
        titleKm = "Gemini 3.8 Flash",
        badgeEn = "Latest Engine",
        badgeKm = "ម៉ូដែលថ្មីបំផុត"
    ),
    GEMINI_3_5_FLASH(
        apiModelId = "gemini-3.5-flash",
        titleEn = "Gemini 3.5 Flash",
        titleKm = "Gemini 3.5 Flash",
        badgeEn = "Classic Flash",
        badgeKm = "ម៉ូដែលល្បឿនលឿន"
    );

    companion object {
        fun fromApiModelId(id: String?): GeminiEngine =
            entries.firstOrNull { it.apiModelId == id } ?: GEMINI_3_8_FLASH
    }
}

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
    val engines: List<GeminiEngine> = GeminiEngine.entries

    val models: List<GeminiModelOption> = listOf(
        GeminiModelOption(
            id = "quality_kbach_royal_38",
            apiModelId = GeminiEngine.GEMINI_3_8_FLASH.apiModelId,
            displayName = "Kbach Royal Precision",
            khmerName = "ក្បាច់មាស Precision",
            badge = "Gemini 3.8 Flash",
            khmerBadge = "Gemini 3.8 Flash",
            qualityLabelEn = "Quality 1 • Deep Mastery",
            qualityLabelKm = "គុណភាព ១ • លម្អិតជ្រៅ",
            descriptionEn = "Highest step-by-step accuracy for Algebra (ពិជគណិត), BacII proofs, Physics & Chemistry.",
            descriptionKm = "ភាពត្រឹមត្រូវកំពូល សម្រាប់ពិជគណិត បាក់ឌុប រូបវិទ្យា និងគីមីវិទ្យា។",
            temperature = 0.2,
            promptQualityHint = "QUALITY MODE 1 (KBACH ROYAL PRECISION): Provide deeply verified, exam-grade derivations, check every arithmetic step, and show clean structured steps.",
            accentHex = 0xFFD4AF37
        ),
        GeminiModelOption(
            id = "quality_angkor_swift_38",
            apiModelId = GeminiEngine.GEMINI_3_8_FLASH.apiModelId,
            displayName = "Angkor Swift Turbo",
            khmerName = "អង្គរល្បឿនរហ័ស",
            badge = "Gemini 3.8 Flash",
            khmerBadge = "Gemini 3.8 Flash",
            qualityLabelEn = "Quality 2 • Instant Solve",
            qualityLabelKm = "គុណភាព ២ • រហ័សទាន់ចិត្ត",
            descriptionEn = "Ultra-fast direct answers with crisp formulas and zero clutter for quick homework checks.",
            descriptionKm = "ដោះស្រាយភ្លាមៗរហ័សបំផុត មានរូបមន្តច្បាស់ ងាយមើល និងសន្សំពេល។",
            temperature = 0.2,
            promptQualityHint = "QUALITY MODE 2 (ANGKOR SWIFT TURBO): Keep steps super crisp, direct, and easy to scan while preserving complete accuracy.",
            accentHex = 0xFF00897B
        ),
        GeminiModelOption(
            id = "quality_bayon_vision_38",
            apiModelId = GeminiEngine.GEMINI_3_8_FLASH.apiModelId,
            displayName = "Bayon Visual & Geometry",
            khmerName = "បាយ័នរូបភាព និងធរណីមាត្រ",
            badge = "Gemini 3.8 Flash",
            khmerBadge = "Gemini 3.8 Flash",
            qualityLabelEn = "Quality 3 • Diagrams & Fusion",
            qualityLabelKm = "គុណភាព ៣ • គូរប្លង់ & ផ្គុំរូប",
            descriptionEn = "Tuned for Geometry (ធរណីមាត្រ), camera photo reading, and Home Economics (គេហវិទ្យា) part-fusion plans.",
            descriptionKm = "ពិសេសសម្រាប់ធរណីមាត្រ អានរូបថត និងគូរប្លង់ផ្គុំផ្នែកគេហវិទ្យា។",
            temperature = 0.25,
            promptQualityHint = "QUALITY MODE 3 (BAYON VISUAL & GEOMETRY): Pay extra attention to spatial geometry, photo labels, and clear part-fusion diagrams when Geometry or Home Economics is active.",
            accentHex = 0xFFE67E22
        ),
        GeminiModelOption(
            id = "quality_sastra_essay_35",
            apiModelId = GeminiEngine.GEMINI_3_5_FLASH.apiModelId,
            displayName = "Sastra Essay Master",
            khmerName = "សាស្ត្រាតែងសេចក្តីខ្មែរ",
            badge = "Gemini 3.5 Flash",
            khmerBadge = "Gemini 3.5 Flash",
            qualityLabelEn = "Quality 4 • 1–5 Page Literature",
            qualityLabelKm = "គុណភាព ៤ • សំណេរ ១-៥ ទំព័រ",
            descriptionEn = "Rich literary vocabulary & MoEYS structure for 100+ line and 1–5 page ភាសាខ្មែរ essays.",
            descriptionKm = "ពូកែសំណេរភាសាខ្មែរ តែងសេចក្តីវែង ១០០+ បន្ទាត់ ដល់ ៥ ទំព័រតាមក្បួនក្រសួង។",
            temperature = 0.4,
            promptQualityHint = "QUALITY MODE 4 (SASTRA ESSAY MASTER): Write with rich, eloquent academic prose, literary citations, and complete MoEYS essay sections without abbreviating.",
            accentHex = 0xFF8E24AA
        ),
        GeminiModelOption(
            id = "quality_preah_khan_daily_35",
            apiModelId = GeminiEngine.GEMINI_3_5_FLASH.apiModelId,
            displayName = "Preah Khan Daily Tutor",
            khmerName = "ព្រះខ័នជំនួយការសិក្សា",
            badge = "Gemini 3.5 Flash",
            khmerBadge = "Gemini 3.5 Flash",
            qualityLabelEn = "Quality 5 • Memory & Daily",
            qualityLabelKm = "គុណភាព ៥ • មេរៀន & ប្រចាំថ្ងៃ",
            descriptionEn = "Gentle teacher explanations tuned for imported Lesson Memory notes, history & daily study.",
            descriptionKm = "ពន្យល់សុភាពងាយយល់ ស័ក្តិសមនឹងមេរៀនក្នុង Memory និងការរំលឹកប្រចាំថ្ងៃ។",
            temperature = 0.3,
            promptQualityHint = "QUALITY MODE 5 (PREAH KHAN DAILY TUTOR): Explain gently like a supportive tutor, highlighting imported lesson notes and core takeaways.",
            accentHex = 0xFF1E88E5
        )
    )

    val defaultModel: GeminiModelOption = models.first()

    fun findById(id: String?): GeminiModelOption {
        return when (id) {
            "gemini-3.8-flash" -> models[0]
            "gemini-3.5-flash" -> models[3]
            else -> models.firstOrNull { it.id == id } ?: defaultModel
        }
    }

    fun defaultOptionForEngine(engine: GeminiEngine): GeminiModelOption =
        models.first { it.apiModelId == engine.apiModelId }
}
