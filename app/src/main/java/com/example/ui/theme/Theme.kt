package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Immutable
data class ExtendedCalendarColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val jade: Color,
    val jadeContainer: Color,
    val onJadeContainer: Color,
    val weekendRed: Color,
    val lacquerBannerTop: Color,
    val lacquerBannerBottom: Color,
    val cardBorder: Color,
)

private val LightExtendedColors = ExtendedCalendarColors(
    gold = GoldAccent,
    goldContainer = GoldContainer,
    onGoldContainer = Color(0xFF5A3E06),
    jade = JadeSecondary,
    jadeContainer = JadeContainer,
    onJadeContainer = Color(0xFF0E3D2E),
    weekendRed = VermilionPrimary,
    lacquerBannerTop = Color(0xFF8E1414),
    lacquerBannerBottom = Color(0xFF5C0B0B),
    cardBorder = Color(0xFFE4D8C6),
)

private val DarkExtendedColors = ExtendedCalendarColors(
    gold = GoldDark,
    goldContainer = GoldDarkContainer,
    onGoldContainer = Color(0xFFFBE2A6),
    jade = JadeDark,
    jadeContainer = JadeDarkContainer,
    onJadeContainer = Color(0xFFC5F3E2),
    weekendRed = VermilionOnDark,
    lacquerBannerTop = Color(0xFF6B1010),
    lacquerBannerBottom = Color(0xFF3E0909),
    cardBorder = Color(0xFF3D312B),
)

val LocalCalendarColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = VermilionPrimary,
    onPrimary = Color.White,
    primaryContainer = VermilionLight,
    onPrimaryContainer = VermilionDeep,
    secondary = JadeSecondary,
    onSecondary = Color.White,
    secondaryContainer = JadeContainer,
    onSecondaryContainer = Color(0xFF0B3829),
    tertiary = GoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = Color(0xFF4A3203),
    background = ParchmentBackground,
    onBackground = InkOnLight,
    surface = ParchmentSurface,
    onSurface = InkOnLight,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMutedOnLight,
    outline = ParchmentOutline,
    outlineVariant = Color(0xFFE6DAC9),
)

private val DarkColorScheme = darkColorScheme(
    primary = VermilionOnDark,
    onPrimary = Color(0xFF4E0808),
    primaryContainer = VermilionDarkContainer,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = JadeDark,
    onSecondary = Color(0xFF053325),
    secondaryContainer = JadeDarkContainer,
    onSecondaryContainer = Color(0xFFBDEEDB),
    tertiary = GoldDark,
    onTertiary = Color(0xFF3B2902),
    tertiaryContainer = GoldDarkContainer,
    onTertiaryContainer = Color(0xFFFAE2A5),
    background = LacquerDarkBg,
    onBackground = IvoryOnDark,
    surface = LacquerDarkSurface,
    onSurface = IvoryOnDark,
    surfaceVariant = LacquerDarkSurfaceVariant,
    onSurfaceVariant = IvoryMutedOnDark,
    outline = LacquerDarkOutline,
    outlineVariant = Color(0xFF3A2E29),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun LichVanNienTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalCalendarColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
