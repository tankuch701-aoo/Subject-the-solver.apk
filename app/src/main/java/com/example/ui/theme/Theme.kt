package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppUiTheme(
    val id: String,
    val titleEn: String,
    val titleKm: String,
    val styleTagEn: String,
    val styleTagKm: String,
    val descriptionEn: String,
    val descriptionKm: String,
    val previewHeaderHex: Long,
    val previewAccentHex: Long,
    val previewSurfaceHex: Long
) {
    OCEAN_BLUE(
        id = "ocean_blue",
        titleEn = "1. Luminous White & Blue (Main)",
        titleKm = "១. សភ្លឺ & ខៀវរស្មី (UI គោល)",
        styleTagEn = "Glow UI • Smooth Blue",
        styleTagKm = "រស្មី • ស-ខៀវរលោង",
        descriptionEn = "Pure white luminous cards, electric sapphire blue glow, and silky smooth transitions.",
        descriptionKm = "ផ្ទៃពណ៌សភ្លឺច្បាស់ កាតមានពន្លឺរស្មីខៀវ និងចលនារលោងទំនើប។",
        previewHeaderHex = 0xFF0A245C,
        previewAccentHex = 0xFF38BDF8,
        previewSurfaceHex = 0xFFFFFFFF
    ),
    ANGKOR_HERITAGE(
        id = "angkor_heritage",
        titleEn = "2. Angkor Royal Maroon",
        titleKm = "២. អង្គរឈាមជ្រូក & មាស",
        styleTagEn = "Classic • Royal Gold",
        styleTagKm = "បុរាណ • មាសអង្គរ",
        descriptionEn = "Classic Cambodian maroon and antique gold with warm palm-leaf parchment.",
        descriptionKm = "រចនាបថខ្មែរបុរាណពណ៌ឈាមជ្រូក លាយមាសក្បាច់ និងផ្ទៃស្លឹកត្នោតកក់ក្តៅ។",
        previewHeaderHex = 0xFF340611,
        previewAccentHex = 0xFFE0B446,
        previewSurfaceHex = 0xFFFBF7EE
    ),
    EMERALD_JADE(
        id = "emerald_jade",
        titleEn = "3. Emerald Jade Forest",
        titleKm = "៣. មរកតបៃតងធម្មជាតិ",
        styleTagEn = "Fresh • Focus Mint",
        styleTagKm = "ស្រស់ថ្លា • ផ្តោតអារម្មណ៍",
        descriptionEn = "Deep botanical jade green with warm amber accents and soft mint surfaces.",
        descriptionKm = "ពណ៌បៃតងមរកតត្រជាក់ភ្នែក លាយមាសលឿងទុំ ស័ក្តិសមសម្រាប់អានមេរៀនយូរ។",
        previewHeaderHex = 0xFF05382B,
        previewAccentHex = 0xFF34D399,
        previewSurfaceHex = 0xFFF1FBF6
    ),
    AMETHYST_GALAXY(
        id = "amethyst_galaxy",
        titleEn = "4. Amethyst Aurora Violet",
        titleKm = "៤. ស្វាយអរុណរះទំនើប",
        styleTagEn = "Creative • Aurora UI",
        styleTagKm = "ច្នៃប្រឌិត • ស្វាយភ្លឺ",
        descriptionEn = "Royal amethyst indigo paired with aurora lilac highlights and airy studio cards.",
        descriptionKm = "ពណ៌ស្វាយអាំមេទីសទំនើប រំលេចដោយពន្លឺស្វាយខ្ចី សម្រាប់សិល្បៈ និងគំនិតថ្មី។",
        previewHeaderHex = 0xFF230C4D,
        previewAccentHex = 0xFFC084FC,
        previewSurfaceHex = 0xFFF7F4FF
    ),
    SUNSET_TERRACOTTA(
        id = "sunset_terracotta",
        titleEn = "5. Sunset Sunrise Coral",
        titleKm = "៥. ទឹកក្រូចថ្ងៃរះកក់ក្តៅ",
        styleTagEn = "Energetic • Warm Studio",
        styleTagKm = "ស្វាហាប់ • កក់ក្តៅ",
        descriptionEn = "Energetic terracotta sunset tones with golden highlights and clean cream surfaces.",
        descriptionKm = "ពណ៌ទឹកក្រូចថ្ងៃរះដ៏មានថាមពល ជាមួយពណ៌មាសថ្ងៃ និងផ្ទៃក្រែមស្អាត។",
        previewHeaderHex = 0xFF5C1D0C,
        previewAccentHex = 0xFFFDBA74,
        previewSurfaceHex = 0xFFFFF8F2
    );

    companion object {
        val default: AppUiTheme = OCEAN_BLUE

        fun fromId(id: String?): AppUiTheme =
            entries.firstOrNull { it.id == id } ?: default
    }
}

@Immutable
data class AppExtendedColors(
    val theme: AppUiTheme,
    val headerContainer: Color,
    val headerGradientMid: Color,
    val headerGradientEnd: Color,
    val headerAccent: Color,
    val headerContent: Color,
    val cardBorderTint: Color,
    val heroOverlayBottom: Color,
    val isDark: Boolean,
    val glowPrimary: Color = OceanGlowBlue,
    val glowAccent: Color = OceanGlowCyan
)

val LocalAppExtendedColors = staticCompositionLocalOf {
    AppExtendedColors(
        theme = AppUiTheme.OCEAN_BLUE,
        headerContainer = OceanHeaderDeep,
        headerGradientMid = OceanHeaderMid,
        headerGradientEnd = OceanPrimary,
        headerAccent = OceanAccentBright,
        headerContent = Color.White,
        cardBorderTint = OceanSecondary,
        heroOverlayBottom = Color(0xD90A245C),
        isDark = false,
        glowPrimary = OceanGlowBlue,
        glowAccent = OceanGlowCyan
    )
}

object AppTheme {
    val colors: AppExtendedColors
        @Composable
        get() = LocalAppExtendedColors.current
}

private data class ThemeBundle(
    val colorScheme: ColorScheme,
    val extended: AppExtendedColors,
    val shapes: Shapes
)

private fun buildThemeBundle(theme: AppUiTheme, darkTheme: Boolean): ThemeBundle {
    return when (theme) {
        AppUiTheme.OCEAN_BLUE -> {
            val scheme = if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFF93C5FD),
                    onPrimary = Color(0xFF0A244D),
                    primaryContainer = Color(0xFF17366E),
                    onPrimaryContainer = Color(0xFFDBEAFE),
                    secondary = Color(0xFF38BDF8),
                    onSecondary = Color(0xFF052436),
                    secondaryContainer = Color(0xFF0F3D5C),
                    onSecondaryContainer = Color(0xFFE0F2FE),
                    tertiary = Color(0xFF2DD4BF),
                    onTertiary = Color(0xFF032B26),
                    tertiaryContainer = Color(0xFF0C4A43),
                    onTertiaryContainer = Color(0xFFCCFBF1),
                    background = Color(0xFF071224),
                    onBackground = Color(0xFFEAF2FF),
                    surface = Color(0xFF0E1D36),
                    onSurface = Color(0xFFEAF2FF),
                    surfaceVariant = Color(0xFF172C4D),
                    onSurfaceVariant = Color(0xFFB3C7E6),
                    outline = Color(0xFF335280),
                    error = Color(0xFFFCA5A5),
                    errorContainer = ErrorContainerDark,
                    onErrorContainer = Color(0xFFFEE2E2)
                )
            } else {
                lightColorScheme(
                    primary = OceanPrimary,
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFDBEAFE),
                    onPrimaryContainer = Color(0xFF0A244D),
                    secondary = OceanSecondary,
                    onSecondary = Color.White,
                    secondaryContainer = Color(0xFFE0F2FE),
                    onSecondaryContainer = Color(0xFF06304B),
                    tertiary = OceanTertiary,
                    onTertiary = Color.White,
                    tertiaryContainer = Color(0xFFCCFBF1),
                    onTertiaryContainer = Color(0xFF053833),
                    background = OceanBackgroundLight,
                    onBackground = OceanInkPrimary,
                    surface = Color.White,
                    onSurface = OceanInkPrimary,
                    surfaceVariant = OceanSurfaceVariantLight,
                    onSurfaceVariant = OceanInkSecondary,
                    outline = OceanOutline,
                    error = ErrorRed,
                    errorContainer = ErrorContainerLight,
                    onErrorContainer = Color(0xFF7F1D1D)
                )
            }
            ThemeBundle(
                colorScheme = scheme,
                extended = AppExtendedColors(
                    theme = theme,
                    headerContainer = OceanHeaderDeep,
                    headerGradientMid = OceanHeaderMid,
                    headerGradientEnd = OceanPrimary,
                    headerAccent = OceanAccentBright,
                    headerContent = Color.White,
                    cardBorderTint = OceanSecondary,
                    heroOverlayBottom = Color(0xD90A245C),
                    isDark = darkTheme,
                    glowPrimary = OceanGlowBlue,
                    glowAccent = OceanGlowCyan
                ),
                shapes = Shapes(
                    small = RoundedCornerShape(14.dp),
                    medium = RoundedCornerShape(20.dp),
                    large = RoundedCornerShape(28.dp)
                )
            )
        }

        AppUiTheme.ANGKOR_HERITAGE -> {
            val scheme = if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFFF4B8C4),
                    onPrimary = Color(0xFF470818),
                    primaryContainer = Color(0xFF5C1125),
                    onPrimaryContainer = MaroonContainer,
                    secondary = KbachGoldBright,
                    onSecondary = Color(0xFF332000),
                    secondaryContainer = Color(0xFF523905),
                    onSecondaryContainer = GoldContainer,
                    tertiary = Color(0xFF6FE3DC),
                    onTertiary = Color(0xFF022A28),
                    tertiaryContainer = Color(0xFF0A4D49),
                    onTertiaryContainer = TempleTealContainer,
                    background = Color(0xFF13080C),
                    onBackground = Color(0xFFF7EFE7),
                    surface = Color(0xFF1F0F15),
                    onSurface = Color(0xFFF7EFE7),
                    surfaceVariant = Color(0xFF2E1821),
                    onSurfaceVariant = Color(0xFFCBB9B2),
                    outline = Color(0xFF52353E),
                    error = Color(0xFFFCA5A5),
                    errorContainer = ErrorContainerDark,
                    onErrorContainer = Color(0xFFFEE2E2)
                )
            } else {
                lightColorScheme(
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
                    surface = Color.White,
                    onSurface = InkPrimary,
                    surfaceVariant = SoftSandSurface,
                    onSurfaceVariant = InkSecondary,
                    outline = OutlineSubtle,
                    error = ErrorRed,
                    errorContainer = ErrorContainerLight,
                    onErrorContainer = Color(0xFF7F1D1D)
                )
            }
            ThemeBundle(
                colorScheme = scheme,
                extended = AppExtendedColors(
                    theme = theme,
                    headerContainer = AngkorLogoDeep,
                    headerGradientMid = Color(0xFF561023),
                    headerGradientEnd = AngkorMaroon,
                    headerAccent = KbachGoldBright,
                    headerContent = Color.White,
                    cardBorderTint = KbachGoldBright,
                    heroOverlayBottom = Color(0xDD24050D),
                    isDark = darkTheme
                ),
                shapes = Shapes(
                    small = RoundedCornerShape(10.dp),
                    medium = RoundedCornerShape(16.dp),
                    large = RoundedCornerShape(24.dp)
                )
            )
        }

        AppUiTheme.EMERALD_JADE -> {
            val scheme = if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFF6EE7B7),
                    onPrimary = Color(0xFF042F24),
                    primaryContainer = Color(0xFF0B4F3D),
                    onPrimaryContainer = Color(0xFFD1FAE5),
                    secondary = Color(0xFFFBBF24),
                    onSecondary = Color(0xFF3B2500),
                    secondaryContainer = Color(0xFF5A3B04),
                    onSecondaryContainer = Color(0xFFFEF3C7),
                    tertiary = Color(0xFF5EEAD4),
                    onTertiary = Color(0xFF022B27),
                    tertiaryContainer = Color(0xFF0B4A44),
                    onTertiaryContainer = Color(0xFFCCFBF1),
                    background = Color(0xFF041712),
                    onBackground = Color(0xFFE7F9F1),
                    surface = Color(0xFF0B261F),
                    onSurface = Color(0xFFE7F9F1),
                    surfaceVariant = Color(0xFF13382E),
                    onSurfaceVariant = Color(0xFFAAD3C2),
                    outline = Color(0xFF2B5C4E),
                    error = Color(0xFFFCA5A5),
                    errorContainer = ErrorContainerDark,
                    onErrorContainer = Color(0xFFFEE2E2)
                )
            } else {
                lightColorScheme(
                    primary = EmeraldPrimary,
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFD1FAE5),
                    onPrimaryContainer = Color(0xFF05382B),
                    secondary = EmeraldSecondary,
                    onSecondary = Color.White,
                    secondaryContainer = Color(0xFFFEF3C7),
                    onSecondaryContainer = Color(0xFF452300),
                    tertiary = Color(0xFF0F766E),
                    onTertiary = Color.White,
                    tertiaryContainer = Color(0xFFCCFBF1),
                    onTertiaryContainer = Color(0xFF042F2E),
                    background = EmeraldBackgroundLight,
                    onBackground = Color(0xFF09241C),
                    surface = Color.White,
                    onSurface = Color(0xFF09241C),
                    surfaceVariant = EmeraldSurfaceVariantLight,
                    onSurfaceVariant = Color(0xFF3E6155),
                    outline = EmeraldOutline,
                    error = ErrorRed,
                    errorContainer = ErrorContainerLight,
                    onErrorContainer = Color(0xFF7F1D1D)
                )
            }
            ThemeBundle(
                colorScheme = scheme,
                extended = AppExtendedColors(
                    theme = theme,
                    headerContainer = EmeraldHeaderDeep,
                    headerGradientMid = EmeraldHeaderMid,
                    headerGradientEnd = EmeraldPrimary,
                    headerAccent = EmeraldAccentBright,
                    headerContent = Color.White,
                    cardBorderTint = EmeraldAccentBright,
                    heroOverlayBottom = Color(0xDD04281E),
                    isDark = darkTheme
                ),
                shapes = Shapes(
                    small = RoundedCornerShape(14.dp),
                    medium = RoundedCornerShape(20.dp),
                    large = RoundedCornerShape(28.dp)
                )
            )
        }

        AppUiTheme.AMETHYST_GALAXY -> {
            val scheme = if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFFC4B5FD),
                    onPrimary = Color(0xFF260E52),
                    primaryContainer = Color(0xFF3F1D7A),
                    onPrimaryContainer = Color(0xFFEDE9FE),
                    secondary = Color(0xFF38BDF8),
                    onSecondary = Color(0xFF032338),
                    secondaryContainer = Color(0xFF0C4061),
                    onSecondaryContainer = Color(0xFFE0F2FE),
                    tertiary = Color(0xFFF472B6),
                    onTertiary = Color(0xFF470928),
                    tertiaryContainer = Color(0xFF6B1440),
                    onTertiaryContainer = Color(0xFFFCE7F3),
                    background = Color(0xFF0E071D),
                    onBackground = Color(0xFFF3EEFF),
                    surface = Color(0xFF190F30),
                    onSurface = Color(0xFFF3EEFF),
                    surfaceVariant = Color(0xFF271947),
                    onSurfaceVariant = Color(0xFFC7B8E8),
                    outline = Color(0xFF4C377A),
                    error = Color(0xFFFCA5A5),
                    errorContainer = ErrorContainerDark,
                    onErrorContainer = Color(0xFFFEE2E2)
                )
            } else {
                lightColorScheme(
                    primary = AmethystPrimary,
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFEDE9FE),
                    onPrimaryContainer = Color(0xFF230C4D),
                    secondary = AmethystSecondary,
                    onSecondary = Color.White,
                    secondaryContainer = Color(0xFFE0F2FE),
                    onSecondaryContainer = Color(0xFF062C47),
                    tertiary = Color(0xFFDB2777),
                    onTertiary = Color.White,
                    tertiaryContainer = Color(0xFFFCE7F3),
                    onTertiaryContainer = Color(0xFF500724),
                    background = AmethystBackgroundLight,
                    onBackground = Color(0xFF1A0F33),
                    surface = Color.White,
                    onSurface = Color(0xFF1A0F33),
                    surfaceVariant = AmethystSurfaceVariantLight,
                    onSurfaceVariant = Color(0xFF534573),
                    outline = AmethystOutline,
                    error = ErrorRed,
                    errorContainer = ErrorContainerLight,
                    onErrorContainer = Color(0xFF7F1D1D)
                )
            }
            ThemeBundle(
                colorScheme = scheme,
                extended = AppExtendedColors(
                    theme = theme,
                    headerContainer = AmethystHeaderDeep,
                    headerGradientMid = AmethystHeaderMid,
                    headerGradientEnd = AmethystPrimary,
                    headerAccent = AmethystAccentBright,
                    headerContent = Color.White,
                    cardBorderTint = AmethystAccentBright,
                    heroOverlayBottom = Color(0xDD1A083B),
                    isDark = darkTheme
                ),
                shapes = Shapes(
                    small = RoundedCornerShape(10.dp),
                    medium = RoundedCornerShape(22.dp),
                    large = RoundedCornerShape(28.dp)
                )
            )
        }

        AppUiTheme.SUNSET_TERRACOTTA -> {
            val scheme = if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFFFDBA74),
                    onPrimary = Color(0xFF4A1806),
                    primaryContainer = Color(0xFF70260C),
                    onPrimaryContainer = Color(0xFFFFEDD5),
                    secondary = Color(0xFFFACC15),
                    onSecondary = Color(0xFF3B2B00),
                    secondaryContainer = Color(0xFF594104),
                    onSecondaryContainer = Color(0xFFFEF9C3),
                    tertiary = Color(0xFF38BDF8),
                    onTertiary = Color(0xFF042536),
                    tertiaryContainer = Color(0xFF0C405C),
                    onTertiaryContainer = Color(0xFFE0F2FE),
                    background = Color(0xFF1A0B06),
                    onBackground = Color(0xFFFFF1E8),
                    surface = Color(0xFF29130B),
                    onSurface = Color(0xFFFFF1E8),
                    surfaceVariant = Color(0xFF3C1E14),
                    onSurfaceVariant = Color(0xFFE0BEAE),
                    outline = Color(0xFF6B3E2E),
                    error = Color(0xFFFCA5A5),
                    errorContainer = ErrorContainerDark,
                    onErrorContainer = Color(0xFFFEE2E2)
                )
            } else {
                lightColorScheme(
                    primary = SunsetPrimary,
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFFFEDD5),
                    onPrimaryContainer = Color(0xFF5C1D0C),
                    secondary = SunsetSecondary,
                    onSecondary = Color.White,
                    secondaryContainer = Color(0xFFFEF3C7),
                    onSecondaryContainer = Color(0xFF422006),
                    tertiary = Color(0xFF0284C7),
                    onTertiary = Color.White,
                    tertiaryContainer = Color(0xFFE0F2FE),
                    onTertiaryContainer = Color(0xFF082F49),
                    background = SunsetBackgroundLight,
                    onBackground = Color(0xFF2B1209),
                    surface = Color.White,
                    onSurface = Color(0xFF2B1209),
                    surfaceVariant = SunsetSurfaceVariantLight,
                    onSurfaceVariant = Color(0xFF6E4738),
                    outline = SunsetOutline,
                    error = ErrorRed,
                    errorContainer = ErrorContainerLight,
                    onErrorContainer = Color(0xFF7F1D1D)
                )
            }
            ThemeBundle(
                colorScheme = scheme,
                extended = AppExtendedColors(
                    theme = theme,
                    headerContainer = SunsetHeaderDeep,
                    headerGradientMid = SunsetHeaderMid,
                    headerGradientEnd = SunsetPrimary,
                    headerAccent = SunsetAccentBright,
                    headerContent = Color.White,
                    cardBorderTint = SunsetAccentBright,
                    heroOverlayBottom = Color(0xDD421307),
                    isDark = darkTheme
                ),
                shapes = Shapes(
                    small = RoundedCornerShape(8.dp),
                    medium = RoundedCornerShape(14.dp),
                    large = RoundedCornerShape(20.dp)
                )
            )
        }
    }
}

@Composable
fun HomeworkSolverTheme(
    selectedTheme: AppUiTheme = AppUiTheme.OCEAN_BLUE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val bundle = buildThemeBundle(theme = selectedTheme, darkTheme = darkTheme)
    CompositionLocalProvider(LocalAppExtendedColors provides bundle.extended) {
        MaterialTheme(
            colorScheme = bundle.colorScheme,
            typography = AppTypography,
            shapes = bundle.shapes,
            content = content
        )
    }
}
