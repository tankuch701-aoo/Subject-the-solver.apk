package com.example.data.curriculum

enum class SubjectCategory(val id: String) {
    ALL("all"),
    MATHEMATICS_ALGEBRA("math_algebra"),
    MATHEMATICS_GEOMETRY("math_geometry"),
    PHYSICS("physics"),
    CHEMISTRY("chemistry"),
    BIOLOGY("biology"),
    LITERATURE("literature"),
    ENGLISH("english"),
    ART("art"),
    HISTORY_CIVICS("history_civics"),
    COMPUTER_SCIENCE("computer_science"),
    ECONOMICS("economics"),
    HOME_ECONOMICS("home_economics"),
    FOREIGN_LANGUAGES("foreign_languages");

    companion object {
        fun fromId(id: String?): SubjectCategory {
            if (id == "math") return MATHEMATICS_ALGEBRA
            return entries.firstOrNull { it.id == id } ?: ALL
        }
    }
}

enum class GradeLevel(val id: String) {
    PRIMARY("primary"),
    LOWER_SECONDARY("lower_secondary"),
    UPPER_SECONDARY("upper_secondary"),
    UNIVERSITY("university")
}

enum class KhmerEssayLength(
    val id: String,
    val labelEn: String,
    val labelKm: String,
    val promptGuidance: String
) {
    STANDARD(
        id = "standard",
        labelEn = "Standard",
        labelKm = "ស្តង់ដារ",
        promptGuidance = "Write a well-structured essay matching standard school exam depth (or follow exact line/page count requested by the user)."
    ),
    LINES_100(
        id = "lines_100",
        labelEn = "100+ Lines (1–2 Pages)",
        labelKm = "១០០+ បន្ទាត់ (១-២ ទំព័រ)",
        promptGuidance = "Write a comprehensive long-form essay of at least 100 to 130 full sentences/lines (around 1 to 2 full printed pages) with deep Introduction, expanded Body arguments with literary/real examples, Synthesis, and Conclusion."
    ),
    PAGES_3(
        id = "pages_3",
        labelEn = "3 Full Pages (~200 Lines)",
        labelKm = "៣ ទំព័រពេញ (~២០០ បន្ទាត់)",
        promptGuidance = "Write a richly detailed 3-page essay (approximately 180 to 220 lines) with thorough thesis exploration, antithesis/discussion, multiple textual citations, and complete MoEYS structure."
    ),
    PAGES_5(
        id = "pages_5",
        labelEn = "5 Full Pages (300+ Lines)",
        labelKm = "៥ ទំព័រពេញ (៣០០+ បន្ទាត់)",
        promptGuidance = "Write an exhaustive, top-scoring 5-page essay (300+ lines) covering deep contextual opening, full explanation, deep comparative discussion, rich literary/historical evidence, personal synthesis, and eloquent conclusion without abbreviating."
    );

    companion object {
        fun fromId(id: String?): KhmerEssayLength =
            entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

data class SubjectPriority(
    val subject: SubjectCategory,
    val localSubjectTitle: String,
    val priorityRank: Int,
    val weightSummary: String,
    val coreTopics: List<String>
)

data class CountryCurriculum(
    val countryCode: String,
    val flagEmoji: String,
    val nameEn: String,
    val nameNative: String,
    val authorityName: String,
    val examSystem: String,
    val defaultLanguageCode: String,
    val pedagogicalStyle: String,
    val prioritizedSubjects: List<SubjectPriority>
)

data class GlobalLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String
)
