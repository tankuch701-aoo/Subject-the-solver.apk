package com.example.data.curriculum

import com.example.data.ai.ArtDifficulty

data class SlashCommandItem(
    val id: String,
    val insertText: String,
    val label: String,
    val description: String,
    val badge: String,
    val isCustomTemplate: Boolean = false,
    val isWebSearchPlugin: Boolean = false
)

data class ParsedSlashCommands(
    val cleanPrompt: String,
    val levelLabel: String?,
    val inferredGradeLevel: GradeLevel?,
    val customSubject: String?,
    val isWebSearchCommand: Boolean = false,
    val webSearchQuery: String = "",
    val webSearchDifficulty: ArtDifficulty = ArtDifficulty.AUTO
)

object SlashCommandHelper {

    private val khmerToArabicDigits = mapOf(
        '០' to '0',
        '១' to '1',
        '២' to '2',
        '៣' to '3',
        '៤' to '4',
        '៥' to '5',
        '៦' to '6',
        '៧' to '7',
        '៨' to '8',
        '៩' to '9'
    )

    private val arabicToKhmerDigits = khmerToArabicDigits.entries.associate { (k, v) -> v to k }

    fun toKhmerDigits(number: Int): String =
        number.toString().map { arabicToKhmerDigits[it] ?: it }.joinToString("")

    fun normalizeDigits(text: String): String =
        text.map { khmerToArabicDigits[it] ?: it }.joinToString("")

    fun buildCommandsForContext(
        country: CountryCurriculum,
        languageCode: String,
        selectedSubject: SubjectCategory = SubjectCategory.ALL
    ): List<SlashCommandItem> {
        val isKhmer = country.countryCode.equals("KH", ignoreCase = true) ||
            languageCode.equals("km", ignoreCase = true)

        val items = mutableListOf<SlashCommandItem>()

        // /websearch plugin is available strictly on Art subject (other subjects coming in next update)
        if (selectedSubject == SubjectCategory.ART) {
            if (isKhmer) {
                items += SlashCommandItem(
                    id = "art_websearch_easy",
                    insertText = "/websearch យកស្រួលគូរ ",
                    label = "/websearch យកស្រួលគូរ",
                    description = "ស្វែងរករូបភាពពី Google (ប្រភេទស្រួលគូរ) ដើម្បីមើលគំរូគូរដោយខ្លួនឯង",
                    badge = "ស្រួលគូរ",
                    isWebSearchPlugin = true
                )
                items += SlashCommandItem(
                    id = "art_websearch_hard",
                    insertText = "/websearch យកពិបាកគូរ ",
                    label = "/websearch យកពិបាកគូរ",
                    description = "ស្វែងរករូបភាពពី Google (ប្រភេទពិបាកគូរ ឬត្រូវការពេលយូរ)",
                    badge = "ពិបាកគូរ",
                    isWebSearchPlugin = true
                )
                items += SlashCommandItem(
                    id = "art_websearch_any",
                    insertText = "/websearch ",
                    label = "/websearch (រូបភាពគំនូរ)",
                    description = "ស្វែងរករូបភាពគំរូសិល្បៈណាមួយនៅលើ www.google.com",
                    badge = "Google",
                    isWebSearchPlugin = true
                )
            } else {
                items += SlashCommandItem(
                    id = "art_websearch_easy",
                    insertText = "/websearch easy draw ",
                    label = "/websearch easy draw",
                    description = "Search www.google.com for an easy drawing reference picture",
                    badge = "Easy",
                    isWebSearchPlugin = true
                )
                items += SlashCommandItem(
                    id = "art_websearch_hard",
                    insertText = "/websearch hard draw ",
                    label = "/websearch hard draw",
                    description = "Search www.google.com for a detailed, long-time art picture to draw",
                    badge = "Hard",
                    isWebSearchPlugin = true
                )
                items += SlashCommandItem(
                    id = "art_websearch_any",
                    insertText = "/websearch ",
                    label = "/websearch (any art picture)",
                    description = "Search any reference picture on www.google.com for Art",
                    badge = "Google",
                    isWebSearchPlugin = true
                )
            }
        }

        if (isKhmer) {
            // Prioritize key Cambodian national exam grades first for fast 1-tap access
            items += SlashCommandItem(
                id = "kh_g12",
                insertText = "/ថ្នាក់ទី១២ ",
                label = "/ថ្នាក់ទី១២",
                description = "វិទ្យាល័យ • ត្រៀមប្រឡងបាក់ឌុប (MoEYS)",
                badge = "បាក់ឌុប"
            )
            items += SlashCommandItem(
                id = "kh_g9",
                insertText = "/ថ្នាក់ទី៩ ",
                label = "/ថ្នាក់ទី៩",
                description = "អនុវិទ្យាល័យ • ត្រៀមប្រឡងឌីប្លូម",
                badge = "ឌីប្លូម"
            )
            items += SlashCommandItem(
                id = "kh_custom",
                insertText = "/custom:(",
                label = "/custom:(មុខវិជ្ជា)",
                description = "បញ្ចូលមុខវិជ្ជាក្នុង () រួចវាយលំហាត់ ឧ. /custom:(រូបវិទ្យា) ...",
                badge = "Custom",
                isCustomTemplate = true
            )
            for (g in listOf(11, 10, 8, 7, 6, 5, 4, 3, 2, 1)) {
                val khNum = toKhmerDigits(g)
                val tier = when {
                    g >= 10 -> "វិទ្យាល័យ"
                    g >= 7 -> "អនុវិទ្យាល័យ"
                    else -> "បឋមសិក្សា"
                }
                items += SlashCommandItem(
                    id = "kh_g$g",
                    insertText = "/ថ្នាក់ទី$khNum ",
                    label = "/ថ្នាក់ទី$khNum",
                    description = "$tier • ថ្នាក់ទី$khNum ($g)",
                    badge = "ទី$khNum"
                )
            }
            items += SlashCommandItem(
                id = "kh_uni",
                insertText = "/សាកលវិទ្យាល័យ ",
                label = "/សាកលវិទ្យាល័យ",
                description = "កម្រិតឧត្តមសិក្សា និងសាកលវិទ្យាល័យ",
                badge = "ឧត្តម"
            )
            return items
        }

        items += SlashCommandItem(
            id = "global_custom",
            insertText = "/custom:(",
            label = "/custom:(subject)",
            description = "Type your subject inside () then type the problem, e.g. /custom:(Physics) ...",
            badge = "Custom",
            isCustomTemplate = true
        )
        for (g in 12 downTo 1) {
            val tier = when {
                g >= 10 -> "High School"
                g >= 7 -> "Middle School"
                else -> "Primary"
            }
            items += SlashCommandItem(
                id = "global_l$g",
                insertText = "/level $g ",
                label = "/level $g",
                description = "$tier • ${country.nameEn} (${country.examSystem})",
                badge = "L$g"
            )
        }
        items += SlashCommandItem(
            id = "global_uni",
            insertText = "/university ",
            label = "/university",
            description = "University / College level (${country.nameEn})",
            badge = "Uni"
        )
        return items
    }

    /**
     * Returns the active trailing '/' token when the user is typing a slash command,
     * e.g. "/", "/12", "/ថ្ន", "/lev", "/custom", "/websearch". Returns null once finished.
     */
    fun extractActiveSlashQuery(inputText: String): String? {
        if (inputText.isEmpty()) return null
        val lastWhitespaceIdx = inputText.indexOfLast { it.isWhitespace() }
        val trailingToken = if (lastWhitespaceIdx == -1) {
            inputText
        } else {
            inputText.substring(lastWhitespaceIdx + 1)
        }
        if (!trailingToken.startsWith("/")) return null
        if (trailingToken.contains(")")) return null
        if (trailingToken.startsWith("/custom:(", ignoreCase = true)) {
            return null
        }
        return trailingToken
    }

    fun filterCommands(
        commands: List<SlashCommandItem>,
        activeToken: String
    ): List<SlashCommandItem> {
        val rawQuery = activeToken.removePrefix("/").trim()
        if (rawQuery.isEmpty()) return commands
        val normQuery = normalizeDigits(rawQuery).lowercase()
        return commands.filter { item ->
            val haystack = normalizeDigits(
                "${item.label} ${item.insertText} ${item.description} ${item.badge}"
            ).lowercase()
            haystack.contains(normQuery)
        }
    }

    fun applySlashCommand(
        currentInput: String,
        activeToken: String?,
        item: SlashCommandItem
    ): String {
        if (!activeToken.isNullOrEmpty() && currentInput.endsWith(activeToken)) {
            val prefix = currentInput.dropLast(activeToken.length)
            return prefix + item.insertText
        }
        val trimmedEnd = currentInput.trimEnd()
        return if (trimmedEnd.isEmpty()) {
            item.insertText
        } else {
            "$trimmedEnd ${item.insertText}"
        }
    }

    fun parseSlashCommands(rawInput: String): ParsedSlashCommands {
        var remaining = rawInput
        var customSubject: String? = null
        var levelLabel: String? = null
        var inferredGrade: GradeLevel? = null
        var isWebSearch = false
        var webSearchDifficulty = ArtDifficulty.AUTO

        // Parse /websearch plugin command
        val webSearchRegex = Regex("""(?:^|\s)/websearch\b""", RegexOption.IGNORE_CASE)
        val wsMatch = webSearchRegex.find(remaining)
        if (wsMatch != null) {
            isWebSearch = true
            remaining = remaining.removeRange(wsMatch.range).trim()
        }

        // Parse /custom:(Subject) or /custom:Subject
        val customParenRegex = Regex("""/custom:\s*\(([^)]+)\)""", RegexOption.IGNORE_CASE)
        val customParenMatch = customParenRegex.find(remaining)
        if (customParenMatch != null) {
            customSubject = customParenMatch.groupValues[1].trim().takeIf { it.isNotEmpty() }
            remaining = remaining.removeRange(customParenMatch.range).trim()
        } else {
            val customWordRegex = Regex("""/custom:\s*([^\s]+)""", RegexOption.IGNORE_CASE)
            val customWordMatch = customWordRegex.find(remaining)
            if (customWordMatch != null) {
                customSubject = customWordMatch.groupValues[1]
                    .trim()
                    .trimStart('(')
                    .trimEnd(')')
                    .trim()
                    .takeIf { it.isNotEmpty() }
                remaining = remaining.removeRange(customWordMatch.range).trim()
            }
        }

        // Parse Khmer grade level e.g. /ថ្នាក់ទី១២ or /ថ្នាក់ទី12
        val khGradeRegex = Regex("""/ថ្នាក់ទី\s*([០-៩0-9]{1,2})""")
        val khMatch = khGradeRegex.find(remaining)
        if (khMatch != null) {
            val num = normalizeDigits(khMatch.groupValues[1]).toIntOrNull()
            if (num != null && num in 1..12) {
                levelLabel = "ថ្នាក់ទី${toKhmerDigits(num)} (Grade $num)"
                inferredGrade = mapGradeNumber(num)
            }
            remaining = remaining.removeRange(khMatch.range).trim()
        }

        // Parse English / global level e.g. /level 12, /level12, /grade 9
        if (levelLabel == null) {
            val globalLevelRegex = Regex("""/(?:level|grade)\s*([0-9]{1,2})""", RegexOption.IGNORE_CASE)
            val globalMatch = globalLevelRegex.find(remaining)
            if (globalMatch != null) {
                val num = globalMatch.groupValues[1].toIntOrNull()
                if (num != null && num in 1..12) {
                    levelLabel = "Level $num (Grade $num)"
                    inferredGrade = mapGradeNumber(num)
                }
                remaining = remaining.removeRange(globalMatch.range).trim()
            }
        }

        // Parse University slash command
        if (levelLabel == null) {
            val uniRegex = Regex("""/(?:សាកលវិទ្យាល័យ|university)""", RegexOption.IGNORE_CASE)
            val uniMatch = uniRegex.find(remaining)
            if (uniMatch != null) {
                levelLabel = "University / សាកលវិទ្យាល័យ"
                inferredGrade = GradeLevel.UNIVERSITY
                remaining = remaining.removeRange(uniMatch.range).trim()
            }
        }

        var webQuery = remaining.replace(Regex("""\s{2,}"""), " ").trim()
        if (isWebSearch) {
            val lower = webQuery.lowercase()
            val hardTriggers = listOf(
                "យកពិបាកគូរ", "ពិបាកគូរ", "គូរយូរ", "ស្មុគស្មាញ",
                "hard draw", "hard to draw", "long time to draw", "detailed draw", "complex", "hard"
            )
            val easyTriggers = listOf(
                "យកស្រួលគូរ", "ស្រួលគូរ", "ងាយគូរ",
                "easy draw", "easy to draw", "simple draw", "beginner", "easy"
            )
            when {
                hardTriggers.any { lower.contains(it) } -> {
                    webSearchDifficulty = ArtDifficulty.HARD
                    hardTriggers.forEach { t ->
                        webQuery = webQuery.replace(Regex(Regex.escape(t), RegexOption.IGNORE_CASE), " ")
                    }
                }
                easyTriggers.any { lower.contains(it) } -> {
                    webSearchDifficulty = ArtDifficulty.EASY
                    easyTriggers.forEach { t ->
                        webQuery = webQuery.replace(Regex(Regex.escape(t), RegexOption.IGNORE_CASE), " ")
                    }
                }
            }
            webQuery = webQuery.replace(Regex("""\s{2,}"""), " ").trim()
        }

        val cleanPrompt = remaining.replace(Regex("""\s{2,}"""), " ").trim()
        return ParsedSlashCommands(
            cleanPrompt = cleanPrompt.ifEmpty { rawInput.trim() },
            levelLabel = levelLabel,
            inferredGradeLevel = inferredGrade,
            customSubject = customSubject,
            isWebSearchCommand = isWebSearch,
            webSearchQuery = webQuery,
            webSearchDifficulty = webSearchDifficulty
        )
    }

    private fun mapGradeNumber(num: Int): GradeLevel = when {
        num <= 6 -> GradeLevel.PRIMARY
        num <= 9 -> GradeLevel.LOWER_SECONDARY
        else -> GradeLevel.UPPER_SECONDARY
    }
}
