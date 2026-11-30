package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = AngkorMaroon,
    onPrimary = Color.White,
    primaryContainer = MaroonContainer,
    onPrimaryContainer = OnMaroonContainer,
    secondary = KbachGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = TempleTeal,
    onTertiary = Color.White,
    tertiaryContainer = TempleTealContainer,
    onTertiaryContainer = OnTempleTealContainer,
    background = PalmParchment,
    onBackground = InkPrimary,
    surface = CardIvory,
    onSurface = InkPrimary,
    surfaceVariant = SoftSandSurface,
    onSurfaceVariant = InkSecondary,
    outline = OutlineSubtle,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFF4B8C4),
    onPrimary = Color(0xFF470818),
    primaryContainer = Color(0xFF5C1125),
    onPrimaryContainer = Color(0xFFFADDE4),
    secondary = KbachGoldBright,
    onSecondary = Color(0xFF332000),
    secondaryContainer = Color(0xFF523905),
    onSecondaryContainer = Color(0xFFFBE9C3),
    tertiary = Color(0xFF6FE3DC),
    onTertiary = Color(0xFF022A28),
    tertiaryContainer = Color(0xFF0A4D49),
    onTertiaryContainer = Color(0xFFC8F1ED),
    background = DarkTempleNight,
    onBackground = DarkInkPrimary,
    surface = DarkTempleCard,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    error = Color(0xFFFCA5A5),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFEE2E2)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun HomeworkSolverTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
