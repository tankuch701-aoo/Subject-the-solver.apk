package com.example.data.ai

data class ParsedThoughtResponse(
    val thoughtText: String,
    val answerText: String
)

object AiThoughtParser {
    const val OPEN_TAG = "[AI_THOUGHT]"
    const val CLOSE_TAG = "[/AI_THOUGHT]"

    private val aiThoughtRegex = Regex(
        """\[AI_THOUGHT\]([\s\S]*?)\[/AI_THOUGHT\]""",
        RegexOption.IGNORE_CASE
    )
    private val rawThoughtRegex = Regex(
        """\[THOUGHT\]([\s\S]*?)\[/THOUGHT\]""",
        RegexOption.IGNORE_CASE
    )
    private val unclosedAiThoughtRegex = Regex(
        """\[AI_THOUGHT\]([\s\S]*)$""",
        RegexOption.IGNORE_CASE
    )

    fun formatBlock(thought: String, answer: String): String {
        val cleanThought = thought.trim()
        val cleanAnswer = answer.trimStart()
        return when {
            cleanThought.isEmpty() -> answer
            cleanAnswer.isEmpty() -> "$OPEN_TAG\n$cleanThought\n$CLOSE_TAG"
            else -> "$OPEN_TAG\n$cleanThought\n$CLOSE_TAG\n\n$cleanAnswer"
        }
    }

    fun parse(rawText: String): ParsedThoughtResponse {
        if (rawText.isBlank()) return ParsedThoughtResponse("", "")

        val thoughts = mutableListOf<String>()
        var remaining = rawText

        val aiMatch = aiThoughtRegex.findAll(remaining).toList()
        if (aiMatch.isNotEmpty()) {
            aiMatch.forEach { m ->
                val inner = m.groupValues[1].trim()
                if (inner.isNotEmpty()) thoughts.add(inner)
            }
            remaining = aiThoughtRegex.replace(remaining, "").trim()
        }

        val rawMatch = rawThoughtRegex.findAll(remaining).toList()
        if (rawMatch.isNotEmpty()) {
            rawMatch.forEach { m ->
                val inner = m.groupValues[1].trim()
                if (inner.isNotEmpty()) thoughts.add(inner)
            }
            remaining = rawThoughtRegex.replace(remaining, "").trim()
        }

        if (remaining.contains(OPEN_TAG, ignoreCase = true)) {
            val openMatch = unclosedAiThoughtRegex.find(remaining)
            if (openMatch != null) {
                val inner = openMatch.groupValues[1].trim()
                if (inner.isNotEmpty()) thoughts.add(inner)
                remaining = unclosedAiThoughtRegex.replace(remaining, "").trim()
            }
        }

        return ParsedThoughtResponse(
            thoughtText = thoughts.joinToString("\n\n").trim(),
            answerText = remaining.trim()
        )
    }

    fun stripThought(rawText: String): String = parse(rawText).answerText
}
