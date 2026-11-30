package com.example.data.curriculum

data class BlueprintPoint(
    val x: Float,
    val y: Float,
    val label: String,
    val colorName: String = "maroon"
)

data class BlueprintLine(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val label: String,
    val colorName: String = "maroon"
)

data class BlueprintRect(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val label: String,
    val colorName: String = "teal"
)

data class BlueprintCircle(
    val cx: Float,
    val cy: Float,
    val r: Float,
    val label: String,
    val colorName: String = "gold"
)

data class VisualBlueprintData(
    val title: String,
    val mode: String,
    val lines: List<BlueprintLine>,
    val rects: List<BlueprintRect>,
    val circles: List<BlueprintCircle>,
    val points: List<BlueprintPoint>,
    val fusionSteps: List<String>
)

data class ParsedSolutionContent(
    val textWithoutBlueprint: String,
    val blueprint: VisualBlueprintData?
)

object VisualBlueprintParser {

    private val blockRegex = Regex(
        """\[VISUAL_BLUEPRINT]\s*(.*?)\s*\[/VISUAL_BLUEPRINT]""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val coordRegex = Regex("""\((-?\d+(?:\.\d+)?)\s*,\s*(-?\d+(?:\.\d+)?)\)""")

    fun parse(rawText: String): ParsedSolutionContent {
        val match = blockRegex.find(rawText) ?: run {
            // If currently streaming an incomplete block, hide raw tags cleanly until closed
            val openIdx = rawText.indexOf("[VISUAL_BLUEPRINT]", ignoreCase = true)
            val cleaned = if (openIdx >= 0) rawText.substring(0, openIdx).trimEnd() else rawText
            return ParsedSolutionContent(textWithoutBlueprint = cleaned, blueprint = null)
        }

        val blockBody = match.groupValues[1]
        val remainingText = rawText.removeRange(match.range).trim()
        val blueprint = parseBlockBody(blockBody)
        return ParsedSolutionContent(
            textWithoutBlueprint = remainingText,
            blueprint = blueprint
        )
    }

    private fun parseBlockBody(body: String): VisualBlueprintData? {
        var title = "Visual Blueprint"
        var mode = "geometry"
        val lines = mutableListOf<BlueprintLine>()
        val rects = mutableListOf<BlueprintRect>()
        val circles = mutableListOf<BlueprintCircle>()
        val points = mutableListOf<BlueprintPoint>()
        val fusionSteps = mutableListOf<String>()

        body.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach
            val colonIdx = line.indexOf(':')
            if (colonIdx <= 0) return@forEach
            val key = line.substring(0, colonIdx).trim().uppercase()
            val value = line.substring(colonIdx + 1).trim()

            when (key) {
                "TITLE" -> if (value.isNotBlank()) title = value
                "MODE" -> if (value.isNotBlank()) mode = value.lowercase()
                "FUSION" -> if (value.isNotBlank()) fusionSteps.add(value)
                "LINE" -> parseLine(value)?.let { lines.add(it) }
                "RECT" -> parseRect(value)?.let { rects.add(it) }
                "CIRCLE" -> parseCircle(value)?.let { circles.add(it) }
                "POINT" -> parsePoint(value)?.let { points.add(it) }
            }
        }

        if (lines.isEmpty() && rects.isEmpty() && circles.isEmpty() && points.isEmpty() && fusionSteps.isEmpty()) {
            return null
        }

        return VisualBlueprintData(
            title = title,
            mode = mode,
            lines = lines,
            rects = rects,
            circles = circles,
            points = points,
            fusionSteps = fusionSteps
        )
    }

    private fun parseLine(spec: String): BlueprintLine? {
        val parts = spec.split('|').map { it.trim() }
        val coords = coordRegex.findAll(parts.firstOrNull().orEmpty()).toList()
        if (coords.size < 2) return null
        val x1 = coords[0].groupValues[1].toFloatOrNull() ?: return null
        val y1 = coords[0].groupValues[2].toFloatOrNull() ?: return null
        val x2 = coords[1].groupValues[1].toFloatOrNull() ?: return null
        val y2 = coords[1].groupValues[2].toFloatOrNull() ?: return null
        return BlueprintLine(
            x1 = x1.coerceIn(0f, 100f),
            y1 = y1.coerceIn(0f, 100f),
            x2 = x2.coerceIn(0f, 100f),
            y2 = y2.coerceIn(0f, 100f),
            label = parts.getOrNull(1).orEmpty(),
            colorName = parts.getOrNull(2)?.lowercase().orEmpty().ifBlank { "maroon" }
        )
    }

    private fun parseRect(spec: String): BlueprintRect? {
        val parts = spec.split('|').map { it.trim() }
        val head = parts.firstOrNull().orEmpty()
        val coord = coordRegex.find(head) ?: return null
        val x = coord.groupValues[1].toFloatOrNull() ?: return null
        val y = coord.groupValues[2].toFloatOrNull() ?: return null
        val w = Regex("""w\s*=\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE).find(head)?.groupValues?.get(1)?.toFloatOrNull() ?: return null
        val h = Regex("""h\s*=\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE).find(head)?.groupValues?.get(1)?.toFloatOrNull() ?: return null
        return BlueprintRect(
            x = x.coerceIn(0f, 100f),
            y = y.coerceIn(0f, 100f),
            w = w.coerceIn(1f, 100f),
            h = h.coerceIn(1f, 100f),
            label = parts.getOrNull(1).orEmpty(),
            colorName = parts.getOrNull(2)?.lowercase().orEmpty().ifBlank { "teal" }
        )
    }

    private fun parseCircle(spec: String): BlueprintCircle? {
        val parts = spec.split('|').map { it.trim() }
        val head = parts.firstOrNull().orEmpty()
        val coord = coordRegex.find(head) ?: return null
        val cx = coord.groupValues[1].toFloatOrNull() ?: return null
        val cy = coord.groupValues[2].toFloatOrNull() ?: return null
        val r = Regex("""r\s*=\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE).find(head)?.groupValues?.get(1)?.toFloatOrNull() ?: return null
        return BlueprintCircle(
            cx = cx.coerceIn(0f, 100f),
            cy = cy.coerceIn(0f, 100f),
            r = r.coerceIn(1f, 50f),
            label = parts.getOrNull(1).orEmpty(),
            colorName = parts.getOrNull(2)?.lowercase().orEmpty().ifBlank { "gold" }
        )
    }

    private fun parsePoint(spec: String): BlueprintPoint? {
        val parts = spec.split('|').map { it.trim() }
        val head = parts.firstOrNull().orEmpty()
        val coord = coordRegex.find(head) ?: return null
        val x = coord.groupValues[1].toFloatOrNull() ?: return null
        val y = coord.groupValues[2].toFloatOrNull() ?: return null
        val fallbackLabel = head.substringBefore('(').trim()
        return BlueprintPoint(
            x = x.coerceIn(0f, 100f),
            y = y.coerceIn(0f, 100f),
            label = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: fallbackLabel,
            colorName = parts.getOrNull(2)?.lowercase().orEmpty().ifBlank { "maroon" }
        )
    }
}
