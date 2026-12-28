package com.example.ui.components

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.curriculum.VisualBlueprintData
import com.example.ui.theme.AppTheme
import com.example.ui.theme.luminousGlow

@Composable
fun VisualBlueprintCard(
    blueprint: VisualBlueprintData,
    strings: LocalizedUiStrings,
    modifier: Modifier = Modifier
) {
    // Crisp high-contrast White & Black Ink textbook drawing by default
    var inkMonoMode by remember { mutableStateOf(true) }

    val paperBg = Color.White
    val inkBlack = Color(0xFF0A0F1A)
    val inkGray = Color(0xFF334155)
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val draftingGridColor = if (inkMonoMode) Color(0xFFE2E8F0) else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)

    fun resolveStrokeColor(name: String): Color {
        if (inkMonoMode) {
            return when (name.lowercase()) {
                "gold", "amber", "yellow", "teal", "cyan" -> inkGray
                else -> inkBlack
            }
        }
        return when (name.lowercase()) {
            "gold", "amber", "yellow" -> secondary
            "teal", "cyan" -> tertiary
            "emerald", "green" -> Color(0xFF059669)
            "indigo", "blue", "navy" -> Color(0xFF2563EB)
            "purple", "violet" -> Color(0xFF7C3AED)
            "coral", "red", "orange" -> Color(0xFFDC2626)
            "maroon" -> Color(0xFF7F1D1D)
            else -> primary
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(
            1.2.dp,
            if (inkMonoMode) Color(0xFFCBD5E1) else AppTheme.colors.glowPrimary.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .luminousGlow(
                glowColor = AppTheme.colors.glowPrimary,
                elevation = 8.dp,
                shape = RoundedCornerShape(18.dp),
                alpha = 0.2f
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (inkMonoMode) inkBlack else primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Architecture,
                        contentDescription = strings.visualBlueprintTitle,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.visualBlueprintTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (inkMonoMode) inkGray else primary
                    )
                    Text(
                        text = blueprint.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = inkBlack
                    )
                }
                Surface(
                    onClick = { inkMonoMode = !inkMonoMode },
                    shape = RoundedCornerShape(10.dp),
                    color = if (inkMonoMode) inkBlack else primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, if (inkMonoMode) inkBlack else primary.copy(alpha = 0.4f)),
                    modifier = Modifier.testTag("blueprint_bw_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contrast,
                            contentDescription = "Toggle black and white drawing",
                            tint = if (inkMonoMode) Color.White else primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (inkMonoMode) "B&W" else "Color",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (inkMonoMode) Color.White else primary
                        )
                    }
                }
            }

            if (blueprint.lines.isNotEmpty() || blueprint.rects.isNotEmpty() ||
                blueprint.circles.isNotEmpty() || blueprint.points.isNotEmpty()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = paperBg,
                    border = BorderStroke(1.5.dp, if (inkMonoMode) inkBlack else primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.28f)
                            .background(paperBg)
                            .padding(14.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        fun px(xPct: Float): Float = (xPct / 100f) * w
                        fun py(yPct: Float): Float = (yPct / 100f) * h

                        // Crisp textbook drafting border ticks & subtle grid
                        for (step in 20..80 step 20) {
                            val gx = px(step.toFloat())
                            val gy = py(step.toFloat())
                            drawLine(
                                color = draftingGridColor,
                                start = Offset(gx, 0f),
                                end = Offset(gx, h),
                                strokeWidth = 0.85.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f))
                            )
                            drawLine(
                                color = draftingGridColor,
                                start = Offset(0f, gy),
                                end = Offset(w, gy),
                                strokeWidth = 0.85.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f))
                            )
                        }

                        val textPaint = Paint().apply {
                            isAntiAlias = true
                            textSize = 11.5.dp.toPx()
                            color = inkBlack.toArgb()
                            isFakeBoldText = true
                        }
                        val haloPaint = Paint().apply {
                            isAntiAlias = true
                            textSize = 11.5.dp.toPx()
                            color = Color.White.toArgb()
                            style = Paint.Style.STROKE
                            strokeWidth = 4.dp.toPx()
                        }

                        fun drawCrispLabel(text: String, x: Float, y: Float) {
                            if (text.isBlank()) return
                            val safeX = x.coerceIn(4.dp.toPx(), (w - 64.dp.toPx()).coerceAtLeast(4.dp.toPx()))
                            val safeY = y.coerceIn(14.dp.toPx(), (h - 6.dp.toPx()).coerceAtLeast(14.dp.toPx()))
                            drawContext.canvas.nativeCanvas.drawText(text, safeX, safeY, haloPaint)
                            drawContext.canvas.nativeCanvas.drawText(text, safeX, safeY, textPaint)
                        }

                        blueprint.rects.forEach { rect ->
                            val c = resolveStrokeColor(rect.colorName)
                            val rx = px(rect.x)
                            val ry = py(rect.y)
                            val rw = px(rect.w)
                            val rh = py(rect.h)
                            if (inkMonoMode) {
                                // Subtle architectural hatching tint
                                drawRect(
                                    color = Color(0xFFF1F5F9),
                                    topLeft = Offset(rx, ry),
                                    size = Size(rw, rh)
                                )
                            } else {
                                drawRect(
                                    color = c.copy(alpha = 0.12f),
                                    topLeft = Offset(rx, ry),
                                    size = Size(rw, rh)
                                )
                            }
                            drawRect(
                                color = c,
                                topLeft = Offset(rx, ry),
                                size = Size(rw, rh),
                                style = Stroke(width = if (inkMonoMode) 2.2.dp.toPx() else 2.2.dp.toPx())
                            )
                            drawCrispLabel(rect.label, rx + 5.dp.toPx(), ry + 15.dp.toPx())
                        }

                        blueprint.circles.forEach { circle ->
                            val c = resolveStrokeColor(circle.colorName)
                            val cx = px(circle.cx)
                            val cy = py(circle.cy)
                            val rad = (circle.r / 100f) * minOf(w, h)
                            drawCircle(
                                color = if (inkMonoMode) Color(0xFFF8FAFC) else c.copy(alpha = 0.10f),
                                radius = rad,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = c,
                                radius = rad,
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.3.dp.toPx())
                            )
                            drawCrispLabel(circle.label, cx - 12.dp.toPx(), cy - rad - 5.dp.toPx())
                        }

                        blueprint.lines.forEach { line ->
                            val c = resolveStrokeColor(line.colorName)
                            val s = Offset(px(line.x1), py(line.y1))
                            val e = Offset(px(line.x2), py(line.y2))
                            // Crisp white outline casing beneath black ink stroke for ultra-clean intersections
                            drawLine(
                                color = Color.White,
                                start = s,
                                end = e,
                                strokeWidth = 4.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = c,
                                start = s,
                                end = e,
                                strokeWidth = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            if (line.label.isNotBlank()) {
                                val mx = (s.x + e.x) / 2f + 5.dp.toPx()
                                val my = (s.y + e.y) / 2f - 5.dp.toPx()
                                drawCrispLabel(line.label, mx, my)
                            }
                        }

                        blueprint.points.forEach { pt ->
                            val c = resolveStrokeColor(pt.colorName)
                            val center = Offset(px(pt.x), py(pt.y))
                            drawCircle(color = inkBlack, radius = 5.5.dp.toPx(), center = center)
                            drawCircle(color = Color.White, radius = 3.8.dp.toPx(), center = center)
                            drawCircle(color = c, radius = 2.2.dp.toPx(), center = center)
                            drawCrispLabel(pt.label, center.x + 7.dp.toPx(), center.y - 6.dp.toPx())
                        }
                    }
                }
            }

            if (blueprint.fusionSteps.isNotEmpty()) {
                Surface(
                    color = if (inkMonoMode) Color(0xFFF1F5F9) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (inkMonoMode) Color(0xFFCBD5E1) else primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = inkBlack,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.partFusionTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = inkBlack
                            )
                        }
                        blueprint.fusionSteps.forEachIndexed { index, step ->
                            Text(
                                text = "${index + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = inkGray
                            )
                        }
                    }
                }
            }
        }
    }
}
