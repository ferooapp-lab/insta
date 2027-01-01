package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePalette

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = OnCoralDark,
    primaryContainer = CoralPrimaryContainerDark,
    onPrimaryContainer = Color(0xFFFFD9E0),
    secondary = AmberSecondary,
    onSecondary = Color(0xFF3A2200),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = Color(0xFFFFDFB2),
    tertiary = MintTertiary,
    onTertiary = Color(0xFF003919),
    tertiaryContainer = MintContainerDark,
    onTertiaryContainer = Color(0xFFB5F5CC),
    error = CrimsonError,
    onError = Color(0xFF470014),
    errorContainer = CrimsonErrorContainerDark,
    onErrorContainer = Color(0xFFFFD9DF),
    background = ObsidianBackground,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = Color(0xFF090B0F),
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceVariant,
    surfaceContainerHigh = SlateSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2D374D),
    outline = SlateOutline,
    outlineVariant = SlateOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFD62952),
    onPrimary = OnCoralLight,
    primaryContainer = CoralPrimaryContainerLight,
    onPrimaryContainer = Color(0xFF400014),
    secondary = Color(0xFFC4730A),
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = Color(0xFF3B2000),
    tertiary = Color(0xFF15803D),
    onTertiary = Color.White,
    tertiaryContainer = MintContainerLight,
    onTertiaryContainer = Color(0xFF05391B),
    error = CrimsonErrorLight,
    onError = Color.White,
    errorContainer = CrimsonErrorContainerLight,
    onErrorContainer = Color(0xFF4A0419),
    background = IvoryBackground,
    onBackground = TextPrimaryLight,
    surface = CrispWhiteSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftMistSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFDFCFA),
    surfaceContainer = SoftMistSurfaceVariant,
    surfaceContainerHigh = SoftMistSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDBD6CB),
    outline = MistOutline,
    outlineVariant = MistOutlineVariant
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TakipAnalizTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    palette: ThemePalette = ThemePalette.CORAL,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val baseScheme = if (isDark) DarkColorScheme else LightColorScheme
    val colorScheme = when (palette) {
        ThemePalette.CORAL -> baseScheme
        ThemePalette.SAPPHIRE -> if (isDark) {
            baseScheme.copy(
                primary = Color(0xFF4F8CFF),
                onPrimary = Color(0xFF001945),
                primaryContainer = Color(0xFF163366),
                onPrimaryContainer = Color(0xFFD6E3FF),
                secondary = Color(0xFF22D3EE),
                onSecondary = Color(0xFF003640),
                secondaryContainer = Color(0xFF0B4552),
                onSecondaryContainer = Color(0xFFB5F4FF),
                tertiary = Color(0xFF34D399)
            )
        } else {
            baseScheme.copy(
                primary = Color(0xFF1D4ED8),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF0B2559),
                secondary = Color(0xFF0891B2),
                secondaryContainer = Color(0xFFCFFAFE),
                onSecondaryContainer = Color(0xFF083344)
            )
        }
        ThemePalette.EMERALD -> if (isDark) {
            baseScheme.copy(
                primary = Color(0xFF10B981),
                onPrimary = Color(0xFF003824),
                primaryContainer = Color(0xFF0B4532),
                onPrimaryContainer = Color(0xFFB2F5DC),
                secondary = Color(0xFFFBBF24),
                onSecondary = Color(0xFF3B2A00),
                secondaryContainer = Color(0xFF4A3600),
                onSecondaryContainer = Color(0xFFFFEAB3),
                tertiary = Color(0xFF38BDF8)
            )
        } else {
            baseScheme.copy(
                primary = Color(0xFF047857),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD1FAE5),
                onPrimaryContainer = Color(0xFF064E3B),
                secondary = Color(0xFFB45309),
                secondaryContainer = Color(0xFFFEF3C7),
                onSecondaryContainer = Color(0xFF451A03)
            )
        }
        ThemePalette.AMETHYST -> if (isDark) {
            baseScheme.copy(
                primary = Color(0xFFA855F7),
                onPrimary = Color(0xFF2E0052),
                primaryContainer = Color(0xFF451B6B),
                onPrimaryContainer = Color(0xFFEEDBFF),
                secondary = Color(0xFFEC4899),
                onSecondary = Color(0xFF4A0026),
                secondaryContainer = Color(0xFF5C153B),
                onSecondaryContainer = Color(0xFFFFD6E9),
                tertiary = Color(0xFF2DD4BF)
            )
        } else {
            baseScheme.copy(
                primary = Color(0xFF7E22CE),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFF3E8FF),
                onPrimaryContainer = Color(0xFF3B0764),
                secondary = Color(0xFFBE185D),
                secondaryContainer = Color(0xFFFCE7F3),
                onSecondaryContainer = Color(0xFF500724)
            )
        }
        ThemePalette.GOLD -> if (isDark) {
            baseScheme.copy(
                primary = Color(0xFFE5B869),
                onPrimary = Color(0xFF241700),
                primaryContainer = Color(0xFF3B2C12),
                onPrimaryContainer = Color(0xFFFFE7B8),
                secondary = Color(0xFFC98A5B),
                onSecondary = Color(0xFF2C1400),
                secondaryContainer = Color(0xFF3E2212),
                onSecondaryContainer = Color(0xFFFFDEC6),
                tertiary = Color(0xFF3DD598),
                background = Color(0xFF07080B),
                surface = Color(0xFF10131A),
                surfaceContainerLowest = Color(0xFF050608),
                surfaceContainerLow = Color(0xFF12151D),
                surfaceContainer = Color(0xFF181C26),
                surfaceContainerHigh = Color(0xFF1F2431),
                outlineVariant = Color(0xFF2E281C)
            )
        } else {
            baseScheme.copy(
                primary = Color(0xFF9A6B1C),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFF7EED6),
                onPrimaryContainer = Color(0xFF352200),
                secondary = Color(0xFF8E4D2D),
                secondaryContainer = Color(0xFFF6E3D7),
                onSecondaryContainer = Color(0xFF341607),
                background = Color(0xFFFAF8F4),
                surface = Color.White
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
