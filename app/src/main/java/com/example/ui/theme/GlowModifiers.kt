package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Smooth breathing glow factor in [0f..1f] used across buttons, thought badges,
 * and hero studio accents.
 */
@Composable
fun rememberGlowPulse(
    durationMillis: Int = 2200,
    minValue: Float = 0.35f,
    maxValue: Float = 0.95f
): Float {
    val transition = rememberInfiniteTransition(label = "khmergpt_glow_pulse")
    val value by transition.animateFloat(
        initialValue = minValue,
        targetValue = maxValue,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "khmergpt_glow_alpha"
    )
    return value
}

/**
 * Soft luminous colored elevation glow for white-and-blue glass cards and action controls.
 */
fun Modifier.luminousGlow(
    glowColor: Color,
    elevation: Dp = 10.dp,
    shape: Shape = RoundedCornerShape(20.dp),
    alpha: Float = 0.45f
): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = glowColor.copy(alpha = alpha * 0.72f),
    spotColor = glowColor.copy(alpha = alpha)
)
