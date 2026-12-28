package com.example.data.document

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

data class PdfExportResult(
    val file: File,
    val pageCount: Int
)

object TextbookPdfExporter {
    // Standard A4 Portrait in PDF points (72 dpi)
    private const val PAGE_WIDTH_PT = 595
    private const val PAGE_HEIGHT_PT = 842

    // Traditional Cambodian textbook margins (~16mm L/R, ~15mm T, ~17mm B)
    private const val MARGIN_LEFT = 45f
    private const val MARGIN_RIGHT = 45f
    private const val MARGIN_TOP = 42f
    private const val MARGIN_BOTTOM = 48f
    private const val CONTENT_WIDTH = PAGE_WIDTH_PT - MARGIN_LEFT - MARGIN_RIGHT

    suspend fun exportDocumentToPdf(
        context: Context,
        document: TextbookDocument,
        isKhmerNumerals: Boolean = true
    ): Result<PdfExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val exportsDir = File(context.filesDir, "exports")
            if (!exportsDir.exists()) exportsDir.mkdirs()

            val safeStem = document.topic
                .trim()
                .replace(Regex("""[^\p{L}\p{N}_-]+"""), "_")
                .trim('_')
                .take(40)
                .ifBlank { "KhmerGPT_Textbook" }
            val outFile = File(exportsDir, "${safeStem}_${System.currentTimeMillis()}.pdf")

            val pdf = PdfDocument()
            var physicalPageNumber = 0

            fun drawFooterNumber(canvas: android.graphics.Canvas, pageNum: Int, typeface: android.graphics.Typeface) {
                val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(35, 35, 35)
                    textSize = 10f
                    this.typeface = typeface
                    textAlign = Paint.Align.RIGHT
                }
                val label = if (isKhmerNumerals) KhmerTextbookPrompts.toKhmerNumerals(pageNum) else pageNum.toString()
                canvas.drawText(label, PAGE_WIDTH_PT - MARGIN_RIGHT, PAGE_HEIGHT_PT - 22f, footerPaint)
            }

            fun startNewPage(pageNum: Int): PdfDocument.Page {
                val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, pageNum).create()
                val page = pdf.startPage(info)
                page.canvas.drawColor(Color.WHITE)
                return page
            }

            for (pageObj in document.pages) {
                val typeface = pageObj.fontFamily.toAndroidTypeface(context)
                val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(20, 20, 20)
                    textSize = pageObj.bodySizePt.coerceIn(10f, 18f)
                    this.typeface = typeface
                }
                val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = pageObj.headingSizePt.coerceIn(16f, 26f)
                    isFakeBoldText = true
                    this.typeface = typeface
                }
                val headerLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(40, 40, 40)
                    textSize = 10f
                    this.typeface = typeface
                }
                val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(85, 85, 85)
                    textSize = 9f
                    this.typeface = typeface
                }
                val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(35, 35, 35)
                    strokeWidth = 0.85f
                }

                physicalPageNumber++
                var pdfPage = startNewPage(physicalPageNumber)
                var canvas = pdfPage.canvas
                var cursorY = MARGIN_TOP

                // Optional user-supplied emblem + header label at upper-left
                val hasHeaderLabel = pageObj.headerLabel.isNotBlank()
                val emblemBitmap = pageObj.emblemImagePath
                    ?.takeIf { File(it).exists() }
                    ?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }

                var headerBottomY = cursorY
                if (hasHeaderLabel || emblemBitmap != null) {
                    var leftLabelY = cursorY
                    if (hasHeaderLabel) {
                        val labelLayout = StaticLayout.Builder.obtain(
                            pageObj.headerLabel,
                            0,
                            pageObj.headerLabel.length,
                            headerLabelPaint,
                            110
                        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
                        canvas.save()
                        canvas.translate(MARGIN_LEFT, leftLabelY)
                        labelLayout.draw(canvas)
                        canvas.restore()
                        leftLabelY += labelLayout.height + 2f
                    }
                    if (emblemBitmap != null) {
                        val size = 34f
                        val dst = RectF(MARGIN_LEFT + 38f, leftLabelY, MARGIN_LEFT + 38f + size, leftLabelY + size)
                        canvas.drawBitmap(emblemBitmap, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))
                        leftLabelY += size + 2f
                        emblemBitmap.recycle()
                    }
                    headerBottomY = leftLabelY
                }

                // Centered bold Khmer heading
                val titleText = pageObj.title.ifBlank { document.topic }
                val titleWidth = if (hasHeaderLabel || emblemBitmap != null) (CONTENT_WIDTH - 130f).toInt() else CONTENT_WIDTH.toInt()
                val titleOffsetX = if (hasHeaderLabel || emblemBitmap != null) MARGIN_LEFT + 80f else MARGIN_LEFT
                val titleLayout = StaticLayout.Builder.obtain(
                    titleText,
                    0,
                    titleText.length,
                    headingPaint,
                    titleWidth.coerceAtLeast(120)
                ).setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(2f, 1.15f).build()

                val titleTop = cursorY + (if (hasHeaderLabel || emblemBitmap != null) 10f else 0f)
                canvas.save()
                canvas.translate(titleOffsetX, titleTop)
                titleLayout.draw(canvas)
                canvas.restore()

                cursorY = maxOf(headerBottomY, titleTop + titleLayout.height) + 8f

                // Thin double horizontal separator below heading
                if (pageObj.showDoubleRule) {
                    canvas.drawLine(MARGIN_LEFT, cursorY, PAGE_WIDTH_PT - MARGIN_RIGHT, cursorY, rulePaint)
                    canvas.drawLine(MARGIN_LEFT, cursorY + 2.6f, PAGE_WIDTH_PT - MARGIN_RIGHT, cursorY + 2.6f, rulePaint)
                    cursorY += 16f
                } else {
                    cursorY += 10f
                }

                // Large centered rectangular landscape illustration (no rounded corners / no decorative frame)
                val mainBitmap = pageObj.imagePath
                    ?.takeIf { File(it).exists() }
                    ?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }
                if (mainBitmap != null) {
                    val maxBoxW = CONTENT_WIDTH * 0.94f
                    val maxBoxH = (PAGE_HEIGHT_PT * pageObj.imageHeightRatio.coerceIn(0.22f, 0.52f))
                    val scale = min(maxBoxW / mainBitmap.width.toFloat(), maxBoxH / mainBitmap.height.toFloat())
                    val drawW = mainBitmap.width * scale
                    val drawH = mainBitmap.height * scale
                    val left = MARGIN_LEFT + (CONTENT_WIDTH - drawW) / 2f
                    val dstRect = RectF(left, cursorY, left + drawW, cursorY + drawH)
                    canvas.drawBitmap(
                        mainBitmap,
                        Rect(0, 0, mainBitmap.width, mainBitmap.height),
                        dstRect,
                        Paint(Paint.FILTER_BITMAP_FLAG)
                    )
                    mainBitmap.recycle()
                    cursorY += drawH + 5f

                    if (pageObj.imageCaption.isNotBlank()) {
                        val capLayout = StaticLayout.Builder.obtain(
                            pageObj.imageCaption,
                            0,
                            pageObj.imageCaption.length,
                            captionPaint,
                            CONTENT_WIDTH.toInt()
                        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
                        canvas.save()
                        canvas.translate(MARGIN_LEFT, cursorY)
                        capLayout.draw(canvas)
                        canvas.restore()
                        cursorY += capLayout.height + 12f
                    } else {
                        cursorY += 10f
                    }
                }

                // Render paragraphs with automatic overflow pagination — NEVER clip or shrink Khmer text!
                val maxContentY = PAGE_HEIGHT_PT - MARGIN_BOTTOM
                for (rawPara in pageObj.paragraphs) {
                    val paraText = if (pageObj.firstLineIndentEnabled) "\u2003\u2003$rawPara" else rawPara
                    val layout = StaticLayout.Builder.obtain(
                        paraText,
                        0,
                        paraText.length,
                        bodyPaint,
                        CONTENT_WIDTH.toInt()
                    )
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setLineSpacing(4f, 1.28f)
                        .setIncludePad(true)
                        .build()

                    var lineStart = 0
                    while (lineStart < layout.lineCount) {
                        val available = maxContentY - cursorY
                        if (available < bodyPaint.textSize * 1.8f) {
                            drawFooterNumber(canvas, physicalPageNumber, typeface)
                            pdf.finishPage(pdfPage)
                            physicalPageNumber++
                            pdfPage = startNewPage(physicalPageNumber)
                            canvas = pdfPage.canvas
                            cursorY = MARGIN_TOP
                        }

                        var lineEnd = lineStart
                        val startTop = layout.getLineTop(lineStart)
                        while (lineEnd < layout.lineCount) {
                            val lineBottom = layout.getLineBottom(lineEnd) - startTop
                            if (lineBottom > (maxContentY - cursorY) && lineEnd > lineStart) break
                            lineEnd++
                        }

                        val chunkStartChar = layout.getLineStart(lineStart)
                        val chunkEndChar = layout.getLineEnd(lineEnd - 1)
                        val chunkText = paraText.substring(chunkStartChar, chunkEndChar)
                        val chunkLayout = StaticLayout.Builder.obtain(
                            chunkText,
                            0,
                            chunkText.length,
                            bodyPaint,
                            CONTENT_WIDTH.toInt()
                        )
                            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                            .setLineSpacing(4f, 1.28f)
                            .setIncludePad(true)
                            .build()

                        canvas.save()
                        canvas.translate(MARGIN_LEFT, cursorY)
                        chunkLayout.draw(canvas)
                        canvas.restore()

                        cursorY += chunkLayout.height + 2f
                        lineStart = lineEnd
                    }
                    cursorY += 10f
                }

                drawFooterNumber(canvas, physicalPageNumber, typeface)
                pdf.finishPage(pdfPage)
            }

            FileOutputStream(outFile).use { fos ->
                pdf.writeTo(fos)
            }
            pdf.close()
            PdfExportResult(file = outFile, pageCount = physicalPageNumber)
        }
    }
}
