package com.example.data.curriculum

enum class SubjectCategory(val id: String) {
    ALL("all"),
    MATHEMATICS("math"),
    PHYSICS("physics"),
    CHEMISTRY("chemistry"),
    BIOLOGY("biology"),
    LITERATURE("literature"),
    HISTORY_CIVICS("history_civics"),
    COMPUTER_SCIENCE("computer_science"),
    ECONOMICS("economics"),
    FOREIGN_LANGUAGES("foreign_languages")
}

enum class GradeLevel(val id: String) {
    PRIMARY("primary"),
    LOWER_SECONDARY("lower_secondary"),
    UPPER_SECONDARY("upper_secondary"),
    UNIVERSITY("university")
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
