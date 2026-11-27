package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppMonoFontFamily

@Composable
fun FormattedSolutionText(
    rawText: String,
    modifier: Modifier = Modifier
) {
    val lines = remember(rawText) { rawText.lines() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val codeBgColor = MaterialTheme.colorScheme.surfaceVariant
    val bodyColor = MaterialTheme.colorScheme.onSurface

    SelectionContainer(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            var inCodeBlock = false
            val codeBuffer = mutableListOf<String>()

            val blocks = remember(lines) { parseBlocks(lines) }
            blocks.forEach { block ->
                when (block) {
                    is TextBlock.CodeBlock -> {
                        Text(
                            text = block.code,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AppMonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(codeBgColor)
                                .padding(10.dp)
                        )
                    }
                    is TextBlock.Heading -> {
                        Text(
                            text = formatInlineMarkdown(block.text, primaryColor, codeBgColor),
                            style = if (block.level <= 2) {
                                MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            } else {
                                MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = secondaryColor
                                )
                            },
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    is TextBlock.Bullet -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = secondaryColor
                                )
                            )
                            Text(
                                text = formatInlineMarkdown(block.text, primaryColor, codeBgColor),
                                style = MaterialTheme.typography.bodyMedium.copy(color = bodyColor),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    is TextBlock.Paragraph -> {
                        Text(
                            text = formatInlineMarkdown(block.text, primaryColor, codeBgColor),
                            style = MaterialTheme.typography.bodyMedium.copy(color = bodyColor)
                        )
                    }
                }
            }
        }
    }
}

private sealed interface TextBlock {
    data class Heading(val level: Int, val text: String) : TextBlock
    data class Bullet(val text: String) : TextBlock
    data class CodeBlock(val code: String) : TextBlock
    data class Paragraph(val text: String) : TextBlock
}

private fun parseBlocks(lines: List<String>): List<TextBlock> {
    val result = mutableListOf<TextBlock>()
    var inCode = false
    val codeLines = mutableListOf<String>()

    for (rawLine in lines) {
        val trimmed = rawLine.trim()
        if (trimmed.startsWith("```")) {
            if (inCode) {
                result.add(TextBlock.CodeBlock(codeLines.joinToString("\n")))
                codeLines.clear()
                inCode = false
            } else {
                inCode = true
            }
            continue
        }
        if (inCode) {
            codeLines.add(rawLine)
            continue
        }
        if (trimmed.isEmpty()) continue

        when {
            trimmed.startsWith("### ") -> result.add(TextBlock.Heading(3, trimmed.removePrefix("### ").trim()))
            trimmed.startsWith("## ") -> result.add(TextBlock.Heading(2, trimmed.removePrefix("## ").trim()))
            trimmed.startsWith("# ") -> result.add(TextBlock.Heading(1, trimmed.removePrefix("# ").trim()))
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                result.add(TextBlock.Bullet(trimmed.drop(2).trim()))
            }
            else -> result.add(TextBlock.Paragraph(trimmed))
        }
    }
    if (inCode && codeLines.isNotEmpty()) {
        result.add(TextBlock.CodeBlock(codeLines.joinToString("\n")))
    }
    return result
}

private fun formatInlineMarkdown(
    text: String,
    accentColor: androidx.compose.ui.graphics.Color,
    codeBgColor: androidx.compose.ui.graphics.Color
): AnnotatedString {
    return buildAnnotatedString {
        var idx = 0
        while (idx < text.length) {
            when {
                text.startsWith("**", idx) -> {
                    val end = text.indexOf("**", idx + 2)
                    if (end > idx + 2) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = accentColor)) {
                            append(text.substring(idx + 2, end))
                        }
                        idx = end + 2
                    } else {
                        append(text[idx])
                        idx++
                    }
                }
                text[idx] == '`' -> {
                    val end = text.indexOf('`', idx + 1)
                    if (end > idx + 1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = AppMonoFontFamily,
                                background = codeBgColor,
                                fontWeight = FontWeight.Medium
                            )
                        ) {
                            append(" ${text.substring(idx + 1, end)} ")
                        }
                        idx = end + 1
                    } else {
                        append(text[idx])
                        idx++
                    }
                }
                else -> {
                    append(text[idx])
                    idx++
                }
            }
        }
    }
}
