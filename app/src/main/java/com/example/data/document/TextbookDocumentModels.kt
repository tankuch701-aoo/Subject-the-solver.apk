package com.example.data.document

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

enum class TextbookFontFamily(
    val id: String,
    val labelKm: String,
    val labelEn: String,
    val fontResId: Int
) {
    NOTO_SERIF_KHMER("noto_serif_khmer", "Noto Serif Khmer (សៀវភៅពុម្ព)", "Noto Serif Khmer", R.font.noto_serif_khmer),
    SIEMREAP("siemreap", "Siemreap (សៀមរាប)", "Siemreap", R.font.siemreap),
    BATTAMBANG("battambang", "Battambang (បាត់ដំបង)", "Battambang", R.font.battambang),
    NOTO_SANS_KHMER("noto_sans_khmer", "Noto Sans Khmer (ទំនើប)", "Noto Sans Khmer", R.font.noto_sans_khmer);

    fun toComposeFontFamily(): FontFamily = FontFamily(Font(fontResId))

    fun toAndroidTypeface(context: Context): Typeface =
        ResourcesCompat.getFont(context, fontResId) ?: Typeface.DEFAULT

    companion object {
        fun fromId(id: String?): TextbookFontFamily =
            entries.firstOrNull { it.id == id } ?: NOTO_SERIF_KHMER
    }
}

enum class IllustrationStyle(
    val id: String,
    val labelKm: String,
    val labelEn: String,
    val promptSuffix: String
) {
    HISTORICAL_ARCHIVAL_MONO(
        id = "archival_mono",
        labelKm = "រូបថតប្រវត្តិសាស្ត្រ ស-ខ្មៅ",
        labelEn = "Archival Monochrome",
        promptSuffix = "authentic historical textbook monochrome grayscale archival photograph, subtle film grain, restrained low-to-medium contrast, crisp central perspective, rectangular landscape framing, no text, no watermarks, no borders, no browser UI"
    ),
    TEXTBOOK_LINE_DRAWING(
        id = "line_drawing",
        labelKm = "គំនូរខ្សែបន្ទាត់សៀវភៅពុម្ព",
        labelEn = "Textbook Line Drawing",
        promptSuffix = "clean formal Cambodian school textbook black-and-white ink line drawing illustration, restrained crosshatch shading on pure white paper background, clear educational details, rectangular landscape framing, no text, no watermarks, no rounded frames"
    ),
    COLOR_EDUCATIONAL(
        id = "color_educational",
        labelKm = "រូបភាពអប់រំពណ៌ធម្មជាតិ",
        labelEn = "Color Educational",
        promptSuffix = "clean detailed educational textbook color illustration, balanced realistic natural colors, formal Cambodian classroom quality, clear composition, rectangular landscape framing, no text, no watermarks, no decorative frames"
    );

    companion object {
        fun fromId(id: String?): IllustrationStyle =
            entries.firstOrNull { it.id == id } ?: HISTORICAL_ARCHIVAL_MONO
    }
}

data class TextbookPageObject(
    val id: String = UUID.randomUUID().toString(),
    val pageNumber: Int = 1,
    val headerLabel: String = "",
    val emblemImagePath: String? = null,
    val title: String = "",
    val showDoubleRule: Boolean = true,
    val imagePath: String? = null,
    val rawOriginalImagePath: String? = null,
    val imagePrompt: String = "",
    val imageCaption: String = "",
    val imageIsAiGenerated: Boolean = false,
    val imageHeightRatio: Float = 0.36f,
    val paragraphs: List<String> = emptyList(),
    val firstLineIndentEnabled: Boolean = true,
    val fontFamily: TextbookFontFamily = TextbookFontFamily.NOTO_SERIF_KHMER,
    val headingSizePt: Float = 21f,
    val bodySizePt: Float = 13f,
    val illustrationStyle: IllustrationStyle = IllustrationStyle.HISTORICAL_ARCHIVAL_MONO
)

data class TextbookDocument(
    val id: String = UUID.randomUUID().toString(),
    val topic: String = "",
    val sourceNotes: String = "",
    val gradeLabel: String = "ថ្នាក់ទី១២",
    val pages: List<TextbookPageObject> = emptyList()
)

object KhmerTextbookPrompts {
    const val MASTER_SYSTEM_PROMPT: String = """
MASTER PROMPT — KHMER EDUCATIONAL DOCUMENT CREATOR

You are an intelligent Khmer Educational Document Creator. Create formal, natural, grammatically correct Khmer educational documents. Use complete sentences, coherent paragraphs, suitable Khmer punctuation (។ ៖ ៗ ៘), and a level appropriate to the user's audience. Avoid slang, emojis, repetition, and unnecessary English.

Never invent historical facts, dates, citations, or sources. When the user provides source material, preserve its terminology, organization, framing, and factual content. Clearly identify uncertainty and missing information.

Design pages in a traditional Cambodian textbook style: A4 portrait, white paper, black text, optional user-supplied emblem at upper-left, centered bold Khmer heading, thin double horizontal separator, relevant centered landscape illustration, coherent paragraphs, and a small page number at bottom-right. Use consistent margins and spacing.

Generate or select illustrations only when relevant to the topic. Support archival-inspired monochrome photography, black-and-white textbook drawings, and full-color educational illustrations. Never misrepresent AI-generated historical recreations as authentic archival photographs. Preserve image proportions and allow users to replace, redraw, crop, resize, and reposition images.

Use proper Khmer Unicode shaping and Khmer-compatible fonts. Correctly render vowels, diacritics, and stacked consonants. Never split Khmer character clusters incorrectly.

Keep text, images, headers, and layout as separate editable objects. Handle overflow by continuing onto another page rather than clipping or shrinking text excessively. Do not invent official national emblems or insignia. Do not include browser chrome, FlipHTML5 UI, ads, or navigation arrows.
"""

    fun toKhmerNumerals(number: Int): String {
        val khmerDigits = charArrayOf('០', '១', '២', '៣', '៤', '៥', '៦', '៧', '៨', '៩')
        return abs(number).toString().map { ch ->
            if (ch in '0'..'9') khmerDigits[ch - '0'] else ch
        }.joinToString("")
    }

    fun defaultCaptionForStyle(style: IllustrationStyle, isAiGenerated: Boolean, isKhmer: Boolean): String {
        return when {
            isAiGenerated && isKhmer -> when (style) {
                IllustrationStyle.HISTORICAL_ARCHIVAL_MONO -> "រូបភាពបង្កើតដោយ AI សម្រាប់គោលបំណងអប់រំ (មិនមែនជារូបថតបុរាណពិត)"
                IllustrationStyle.TEXTBOOK_LINE_DRAWING -> "គំនូរអប់រំបង្កើតដោយ AI សម្រាប់សិក្សា"
                IllustrationStyle.COLOR_EDUCATIONAL -> "រូបភាពអប់រំបង្កើតដោយ AI"
            }
            isAiGenerated && !isKhmer -> when (style) {
                IllustrationStyle.HISTORICAL_ARCHIVAL_MONO -> "AI-generated educational recreation (not an authentic archival photograph)"
                IllustrationStyle.TEXTBOOK_LINE_DRAWING -> "AI-generated textbook line illustration"
                IllustrationStyle.COLOR_EDUCATIONAL -> "AI-generated color educational illustration"
            }
            isKhmer -> "រូបភាពផ្ដល់ដោយអ្នកប្រើប្រាស់"
            else -> "User-supplied image"
        }
    }

    fun parseStructuredTextbookResponse(
        rawText: String,
        fallbackTopic: String,
        defaultStyle: IllustrationStyle,
        defaultFont: TextbookFontFamily,
        isKhmer: Boolean
    ): List<TextbookPageObject> {
        val pageBlocks = Regex("""\[PAGE\]([\s\S]*?)\[/PAGE\]""", RegexOption.IGNORE_CASE)
            .findAll(rawText)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotBlank() }
            .toList()

        val rawPages = if (pageBlocks.isNotEmpty()) pageBlocks else listOf(rawText.trim())
        return rawPages.mapIndexed { idx, block ->
            var headerLabel = ""
            var title = ""
            var imagePrompt = ""
            var imageCaption = ""
            val paragraphs = mutableListOf<String>()
            val currentPara = StringBuilder()

            fun flushParagraph() {
                val clean = currentPara.toString().trim()
                if (clean.isNotEmpty()) {
                    paragraphs.add(clean)
                    currentPara.clear()
                }
            }

            block.lines().forEach { rawLine ->
                val line = rawLine.trim()
                when {
                    line.startsWith("HEADER_LABEL:", ignoreCase = true) -> {
                        flushParagraph()
                        headerLabel = line.substringAfter(":").trim()
                    }
                    line.startsWith("TITLE:", ignoreCase = true) -> {
                        flushParagraph()
                        title = line.substringAfter(":").trim()
                    }
                    line.startsWith("IMAGE_PROMPT:", ignoreCase = true) -> {
                        flushParagraph()
                        imagePrompt = line.substringAfter(":").trim()
                    }
                    line.startsWith("IMAGE_CAPTION:", ignoreCase = true) -> {
                        flushParagraph()
                        imageCaption = line.substringAfter(":").trim()
                    }
                    line.startsWith("PARAGRAPH:", ignoreCase = true) -> {
                        flushParagraph()
                        val content = line.substringAfter(":").trim()
                        if (content.isNotEmpty()) currentPara.append(content)
                    }
                    line.isEmpty() -> flushParagraph()
                    else -> {
                        if (currentPara.isNotEmpty()) currentPara.append(" ")
                        currentPara.append(line)
                    }
                }
            }
            flushParagraph()

            val cleanedTitle = title
                .replace("*", "")
                .replace("#", "")
                .trim()
                .ifBlank { fallbackTopic.ifBlank { if (isKhmer) "មេរៀនសង្ខេប" else "Educational Lesson" } }

            val cleanParagraphs = paragraphs
                .map { it.replace("*", "").replace("#", "").replace("{", "").replace("}", "").trim() }
                .filter { it.isNotEmpty() }

            TextbookPageObject(
                pageNumber = idx + 1,
                headerLabel = headerLabel.replace("*", "").replace("#", "").trim(),
                title = cleanedTitle,
                showDoubleRule = true,
                imagePrompt = imagePrompt.ifBlank { "$cleanedTitle, ${defaultStyle.promptSuffix}" },
                imageCaption = imageCaption.ifBlank {
                    defaultCaptionForStyle(defaultStyle, isAiGenerated = true, isKhmer = isKhmer)
                },
                imageIsAiGenerated = true,
                paragraphs = if (cleanParagraphs.isNotEmpty()) cleanParagraphs else listOf(cleanedTitle),
                firstLineIndentEnabled = true,
                fontFamily = defaultFont,
                illustrationStyle = defaultStyle
            )
        }
    }

    fun createSampleStarterDocument(isKhmer: Boolean): TextbookDocument {
        val starterTitle = if (isKhmer) "មោទនភាពជាតិ" else "National Heritage"
        val starterHeader = if (isKhmer) "មេរៀនទី ១" else "Lesson 1"
        val starterParagraphs = if (isKhmer) {
            listOf(
                "ប្រទេសកម្ពុជានៅក្នុងសម័យបុរាណកាល ជារដ្ឋរុងរឿង ខ្ពង់ខ្ពស់ ថ្លៃថ្នូរ និងមានកេរ្តិ៍ឈ្មោះល្បីល្បាញនៅតំបន់អាស៊ីអាគ្នេយ៍។ ទឹកដីដ៏បវរនេះពោរពេញដោយសម្បត្តិធម្មជាតិ សម្បត្តិវប្បធម៌ និងសំណង់ប្រាសាទបុរាណជាច្រើន ដែលជាកេរដំណែលដ៏មានតម្លៃមិនអាចកាត់ថ្លៃបានសម្រាប់កុលបុត្រ កុលធីតាខ្មែរគ្រប់ជំនាន់។",
                "សេចក្ដីស្រឡាញ់ ការពេញចិត្ត ការលើកតម្កើង និងការឱ្យតម្លៃខ្ពស់ចំពោះជាតិខ្លួន ត្រូវសម្ដែងចេញតាមរយៈការចូលរួមយ៉ាងសកម្មក្នុងការសាង ការពារ និងអភិវឌ្ឍជាតិ។ ក្នុងមេរៀននេះ អ្នកអាចកែសម្រួលអត្ថបទ បង្កើតរូបភាពពន្យល់មេរៀន និងនាំចេញជាឯកសារ PDF ខ្នាត A4 បានយ៉ាងងាយស្រួល។"
            )
        } else {
            listOf(
                "In ancient times, Cambodia flourished as a respected kingdom celebrated across Southeast Asia for its cultural heritage, architecture, and natural wealth. These enduring monuments remain an irreplaceable legacy preserved for future generations.",
                "Love, respect, and pride for one's nation are expressed through active participation in learning, protecting heritage, and building society. Use this editor to customize every heading, paragraph, illustration, and page before exporting a print-ready A4 PDF."
            )
        }
        return TextbookDocument(
            topic = starterTitle,
            gradeLabel = if (isKhmer) "ថ្នាក់ទី១២" else "Grade 12",
            pages = listOf(
                TextbookPageObject(
                    pageNumber = 1,
                    headerLabel = starterHeader,
                    title = starterTitle,
                    showDoubleRule = true,
                    imagePrompt = "Angkor Wat temple complex seen from the central causeway with calm symmetrical perspective, surrounding palm trees, historical textbook archival monochrome photograph with gentle film grain, no text, no browser UI",
                    imageCaption = defaultCaptionForStyle(
                        IllustrationStyle.HISTORICAL_ARCHIVAL_MONO,
                        isAiGenerated = false,
                        isKhmer = isKhmer
                    ),
                    paragraphs = starterParagraphs,
                    fontFamily = TextbookFontFamily.NOTO_SERIF_KHMER,
                    illustrationStyle = IllustrationStyle.HISTORICAL_ARCHIVAL_MONO
                )
            )
        )
    }
}

object TextbookImageProcessor {

    private fun ensureDir(context: Context): File {
        val dir = File(context.filesDir, "textbook_images")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun saveBytesToTextbookImage(context: Context, bytes: ByteArray, prefix: String = "illus"): String? {
        return runCatching {
            val dir = ensureDir(context)
            val file = File(dir, "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.png")
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            FileOutputStream(file).use { out ->
                decoded.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            decoded.recycle()
            file.absolutePath
        }.getOrNull()
    }

    fun copyUriToTextbookImage(context: Context, uri: Uri, prefix: String = "picked"): String? {
        return runCatching {
            val dir = ensureDir(context)
            val file = File(dir, "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.png")
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { stream ->
                val rawBitmap = BitmapFactory.decodeStream(stream) ?: return null
                val maxDim = 1600
                val scaled = if (rawBitmap.width > maxDim || rawBitmap.height > maxDim) {
                    val scale = maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height)
                    Bitmap.createScaledBitmap(
                        rawBitmap,
                        (rawBitmap.width * scale).toInt().coerceAtLeast(1),
                        (rawBitmap.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    rawBitmap
                }
                FileOutputStream(file).use { out ->
                    scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
                }
                if (scaled !== rawBitmap) rawBitmap.recycle()
                scaled.recycle()
            }
            file.absolutePath
        }.getOrNull()
    }

    fun renderStyledCopy(context: Context, sourcePath: String, style: IllustrationStyle): String? {
        if (style == IllustrationStyle.COLOR_EDUCATIONAL) return sourcePath
        return runCatching {
            val src = BitmapFactory.decodeFile(sourcePath) ?: return sourcePath
            val styled = applyIllustrationFilter(src, style)
            val dir = ensureDir(context)
            val outFile = File(dir, "styled_${style.id}_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out ->
                styled.compress(Bitmap.CompressFormat.PNG, 94, out)
            }
            if (styled !== src) src.recycle()
            styled.recycle()
            outFile.absolutePath
        }.getOrDefault(sourcePath)
    }

    fun applyIllustrationFilter(source: Bitmap, style: IllustrationStyle): Bitmap {
        if (style == IllustrationStyle.COLOR_EDUCATIONAL) return source

        val w = source.width
        val h = source.height
        val total = w * h
        val pixels = IntArray(total)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        val luma = IntArray(total)
        for (i in 0 until total) {
            val p = pixels[i]
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            luma[i] = (r * 77 + g * 150 + b * 29) shr 8
        }

        val outPixels = IntArray(total)
        when (style) {
            IllustrationStyle.TEXTBOOK_LINE_DRAWING -> {
                // Crisp pure-white paper + rich deep-black textbook ink line drawing using Sobel edges + subtle tone shading
                for (y in 0 until h) {
                    val rowOffset = y * w
                    val ym1 = (y - 1).coerceAtLeast(0) * w
                    val yp1 = (y + 1).coerceAtMost(h - 1) * w
                    for (x in 0 until w) {
                        val xm1 = (x - 1).coerceAtLeast(0)
                        val xp1 = (x + 1).coerceAtMost(w - 1)

                        val tl = luma[ym1 + xm1]
                        val tc = luma[ym1 + x]
                        val tr = luma[ym1 + xp1]
                        val ml = luma[rowOffset + xm1]
                        val mr = luma[rowOffset + xp1]
                        val bl = luma[yp1 + xm1]
                        val bc = luma[yp1 + x]
                        val br = luma[yp1 + xp1]

                        val gx = -tl + tr - 2 * ml + 2 * mr - bl + br
                        val gy = -tl - 2 * tc - tr + bl + 2 * bc + br
                        val edgeMag = kotlin.math.sqrt((gx * gx + gy * gy).toFloat()).toInt().coerceIn(0, 255)

                        val centerTone = luma[rowOffset + x]
                        // Pure white background where bright & flat, deep ink where edges or dark shadows exist
                        val inkFromEdge = (255 - (edgeMag * 2.15f).toInt()).coerceIn(0, 255)
                        val inkFromShadow = when {
                            centerTone < 72 -> (centerTone * 0.55f).toInt()
                            centerTone < 128 -> ((centerTone - 72) * 3.1f + 40f).toInt().coerceIn(0, 240)
                            else -> 255
                        }
                        val combined = minOf(inkFromEdge, inkFromShadow).let { v ->
                            when {
                                v > 224 -> 255
                                v < 36 -> 10
                                else -> v
                            }
                        }
                        outPixels[rowOffset + x] = Color.rgb(combined, combined, combined)
                    }
                }
            }
            IllustrationStyle.HISTORICAL_ARCHIVAL_MONO -> {
                // Smooth archival S-curve monochrome with crisp whites, velvet blacks, and subtle fine grain
                val rng = Random(w * 31 + h)
                for (i in 0 until total) {
                    val norm = luma[i] / 255f
                    // Gentle S-curve for rich printable contrast
                    val sCurve = norm * norm * (3f - 2f * norm)
                    val grain = if ((i % 3) == 0) rng.nextInt(-5, 6) else 0
                    val v = ((sCurve * 246f) + 6f + grain).toInt().coerceIn(0, 255)
                    outPixels[i] = Color.rgb(v, v, v)
                }
            }
            IllustrationStyle.COLOR_EDUCATIONAL -> return source
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(outPixels, 0, w, 0, 0, w, h)
        return out
    }
}
