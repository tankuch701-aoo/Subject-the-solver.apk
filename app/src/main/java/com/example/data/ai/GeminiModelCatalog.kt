package com.example.data.ai

data class GeminiModelOption(
    val id: String,
    val displayName: String,
    val khmerName: String,
    val badge: String,
    val khmerBadge: String,
    val descriptionEn: String,
    val descriptionKm: String
)

object GeminiModelCatalog {
    val models: List<GeminiModelOption> = listOf(
        GeminiModelOption(
            id = "gemini-3.5-flash",
            displayName = "Kbach Flash 3.5",
            khmerName = "ក្បាច់ Flash 3.5",
            badge = "Recommended",
            khmerBadge = "ណែនាំ",
            descriptionEn = "Latest high-speed all-subject solver with crisp math & Khmer precision",
            descriptionKm = "ម៉ូដែលល្បឿនលឿនជំនាន់ថ្មី សម្រាប់គ្រប់មុខវិជ្ជា និងភាសាខ្មែរ"
        ),
        GeminiModelOption(
            id = "gemini-2.5-flash",
            displayName = "Angkor Flash 2.5",
            khmerName = "អង្គរ Flash 2.5",
            badge = "Balanced",
            khmerBadge = "លំនឹងល្អ",
            descriptionEn = "Reliable everyday STEM solver for step-by-step equations and diagrams",
            descriptionKm = "ដោះស្រាយលំហាត់វិទ្យាសាស្ត្រ គណិត និងគូររូបបានច្បាស់លាស់"
        ),
        GeminiModelOption(
            id = "gemini-2.5-pro",
            displayName = "Bayon Pro 2.5",
            khmerName = "បាយ័ន Pro 2.5",
            badge = "Deep Reasoning",
            khmerBadge = "វិភាគជ្រៅ",
            descriptionEn = "Best for hard geometry proofs, BacII mastery & 100+ line / 5-page Khmer essays",
            descriptionKm = "ខ្លាំងបំផុតសម្រាប់ធរណីមាត្រពិបាកៗ និងតែងសេចក្តីវែង ១-៥ ទំព័រ"
        ),
        GeminiModelOption(
            id = "gemini-2.5-flash-lite",
            displayName = "Preah Khan Lite",
            khmerName = "ព្រះខ័ន Lite",
            badge = "Fastest",
            khmerBadge = "រហ័សបំផុត",
            descriptionEn = "Instant quick-check answers and lightweight lesson memory lookups",
            descriptionKm = "ឆ្លើយភ្លាមៗរហ័សបំផុត និងប្រើទិន្នន័យតិច"
        ),
        GeminiModelOption(
            id = "gemini-3.0-flash",
            displayName = "Sastra Flash 3.0",
            khmerName = "សាស្ត្រា Flash 3.0",
            badge = "Visual & Memory",
            khmerBadge = "រូបភាព & មេរៀន",
            descriptionEn = "Enhanced image reading for Home Economics fusion plans & imported lessons",
            descriptionKm = "ពូកែអានរូបភាព គូរប្លង់គេហវិទ្យា និងប្រើមេរៀនក្នុង Memory"
        )
    )

    val defaultModel: GeminiModelOption = models.first()

    fun findById(id: String?): GeminiModelOption =
        models.firstOrNull { it.id == id } ?: defaultModel
}
