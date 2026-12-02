package com.example.ui.components

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.curriculum.VisualBlueprintData

@Composable
fun VisualBlueprintCard(
    blueprint: VisualBlueprintData,
    strings: LocalizedUiStrings,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    val labelTextColor = MaterialTheme.colorScheme.onSurface
    val labelHaloColor = MaterialTheme.colorScheme.surface

    fun resolveNamedColor(name: String): Color = when (name.lowercase()) {
        "gold", "amber", "yellow" -> secondary
        "teal", "cyan" -> tertiary
        "emerald", "green" -> Color(0xFF059669)
        "indigo", "blue", "navy" -> Color(0xFF1D4ED8)
        "purple", "violet" -> Color(0xFF7C3AED)
        "coral", "red", "orange" -> Color(0xFFDC2626)
        "maroon" -> Color(0xFF7F1D1D)
        else -> primary
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Architecture,
                    contentDescription = strings.visualBlueprintTitle,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.visualBlueprintTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = blueprint.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (blueprint.lines.isNotEmpty() || blueprint.rects.isNotEmpty() ||
                blueprint.circles.isNotEmpty() || blueprint.points.isNotEmpty()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.25f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    fun px(xPct: Float): Float = (xPct / 100f) * w
                    fun py(yPct: Float): Float = (yPct / 100f) * h

                    // Draw clean construction grid (step 20%)
                    for (step in 20..80 step 20) {
                        val gx = px(step.toFloat())
                        val gy = py(step.toFloat())
                        drawLine(
                            color = gridColor,
                            start = Offset(gx, 0f),
                            end = Offset(gx, h),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        )
                    }

                    val textPaint = Paint().apply {
                        isAntiAlias = true
                        textSize = 11.dp.toPx()
                        color = labelTextColor.toArgb()
                        isFakeBoldText = true
                    }
                    val haloPaint = Paint().apply {
                        isAntiAlias = true
                        textSize = 11.dp.toPx()
                        color = labelHaloColor.toArgb()
                        style = Paint.Style.STROKE
                        strokeWidth = 3.5.dp.toPx()
                    }

                    fun drawCrispLabel(text: String, x: Float, y: Float) {
                        if (text.isBlank()) return
                        val safeX = x.coerceIn(4.dp.toPx(), (w - 60.dp.toPx()).coerceAtLeast(4.dp.toPx()))
                        val safeY = y.coerceIn(14.dp.toPx(), (h - 6.dp.toPx()).coerceAtLeast(14.dp.toPx()))
                        drawContext.canvas.nativeCanvas.drawText(text, safeX, safeY, haloPaint)
                        drawContext.canvas.nativeCanvas.drawText(text, safeX, safeY, textPaint)
                    }

                    blueprint.rects.forEach { rect ->
                        val c = resolveNamedColor(rect.colorName)
                        val rx = px(rect.x)
                        val ry = py(rect.y)
                        val rw = px(rect.w)
                        val rh = py(rect.h)
                        drawRect(
                            color = c.copy(alpha = 0.14f),
                            topLeft = Offset(rx, ry),
                            size = Size(rw, rh)
                        )
                        drawRect(
                            color = c,
                            topLeft = Offset(rx, ry),
                            size = Size(rw, rh),
                            style = Stroke(width = 2.2.dp.toPx())
                        )
                        drawCrispLabel(rect.label, rx + 4.dp.toPx(), ry + 15.dp.toPx())
                    }

                    blueprint.circles.forEach { circle ->
                        val c = resolveNamedColor(circle.colorName)
                        val cx = px(circle.cx)
                        val cy = py(circle.cy)
                        val rad = (circle.r / 100f) * minOf(w, h)
                        drawCircle(
                            color = c.copy(alpha = 0.10f),
                            radius = rad,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = c,
                            radius = rad,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.2.dp.toPx())
                        )
                        drawCrispLabel(circle.label, cx - 12.dp.toPx(), cy - rad - 4.dp.toPx())
                    }

                    blueprint.lines.forEach { line ->
                        val c = resolveNamedColor(line.colorName)
                        val s = Offset(px(line.x1), py(line.y1))
                        val e = Offset(px(line.x2), py(line.y2))
                        drawLine(
                            color = c,
                            start = s,
                            end = e,
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        if (line.label.isNotBlank()) {
                            val mx = (s.x + e.x) / 2f + 4.dp.toPx()
                            val my = (s.y + e.y) / 2f - 4.dp.toPx()
                            drawCrispLabel(line.label, mx, my)
                        }
                    }

                    blueprint.points.forEach { pt ->
                        val c = resolveNamedColor(pt.colorName)
                        val center = Offset(px(pt.x), py(pt.y))
                        drawCircle(color = labelHaloColor, radius = 5.dp.toPx(), center = center)
                        drawCircle(color = c, radius = 3.5.dp.toPx(), center = center)
                        drawCrispLabel(pt.label, center.x + 6.dp.toPx(), center.y - 6.dp.toPx())
                    }
                }
            }

            if (blueprint.fusionSteps.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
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
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.partFusionTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        blueprint.fusionSteps.forEachIndexed { index, step ->
                            Text(
                                text = "${index + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
