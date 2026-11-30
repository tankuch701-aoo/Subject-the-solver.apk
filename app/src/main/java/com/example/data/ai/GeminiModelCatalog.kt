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
            id = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            khmerName = "Gemini 3.8 Flash (ថ្មីបំផុត)",
            badge = "Latest • Default",
            khmerBadge = "ថ្មីបំផុត • លំនាំដើម",
            descriptionEn = "Latest Gemini 3.8 Flash engine for rapid, high-precision solving, diagrams & long Khmer essays",
            descriptionKm = "ម៉ូដែល Gemini 3.8 Flash ជំនាន់ចុងក្រោយ ឆ្លើយរហ័ស ត្រឹមត្រូវខ្ពស់ សម្រាប់គ្រប់មុខវិជ្ជា និងតែងសេចក្តីវែង"
        ),
        GeminiModelOption(
            id = "gemini-3.5-flash",
            displayName = "Kbach Flash 3.5",
            khmerName = "ក្បាច់ Flash 3.5",
            badge = "High Speed",
            khmerBadge = "ល្បឿនលឿន",
            descriptionEn = "High-speed all-subject solver with crisp math & Khmer curriculum precision",
            descriptionKm = "ម៉ូដែលល្បឿនលឿន សម្រាប់គ្រប់មុខវិជ្ជា និងភាសាខ្មែរ"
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
            id = "gemini-2.5-flash",
            displayName = "Angkor Flash 2.5",
            khmerName = "អង្គរ Flash 2.5",
            badge = "Balanced",
            khmerBadge = "លំនឹងល្អ",
            descriptionEn = "Reliable everyday STEM solver for step-by-step equations and diagrams",
            descriptionKm = "ដោះស្រាយលំហាត់វិទ្យាសាស្ត្រ គណិត និងគូររូបបានច្បាស់លាស់"
        ),
        GeminiModelOption(
            id = "gemini-2.5-flash-lite",
            displayName = "Preah Khan Lite",
            khmerName = "ព្រះខ័ន Lite",
            badge = "Fastest",
            khmerBadge = "រហ័សបំផុត",
            descriptionEn = "Instant quick-check answers and lightweight lesson memory lookups",
            descriptionKm = "ឆ្លើយភ្លាមៗរហ័សបំផុត និងប្រើទិន្នន័យតិច"
        )
    )

    val defaultModel: GeminiModelOption = models.first()

    fun findById(id: String?): GeminiModelOption =
        models.firstOrNull { it.id == id } ?: defaultModel
}
