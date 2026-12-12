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
    // 3D Spatial Glass optical tokens
    val isDark: Boolean,
    val spatialBgTop: Color,
    val spatialBgMid: Color,
    val spatialBgBottom: Color,
    val spatialOrbPrimary: Color,
    val spatialOrbSecondary: Color,
    val spatialOrbTertiary: Color,
    val glassSurfaceTop: Color,
    val glassSurfaceMid: Color,
    val glassSurfaceBottom: Color,
    val glassInsetBg: Color,
    val glassBorderTopLeft: Color,
    val glassBorderMid: Color,
    val glassBorderBottomRight: Color,
    val glassSpecularSheen: Color,
    val glassShadowSpot: Color,
    val glassShadowAmbient: Color,
    val navGlassBg: Color,
    val navGlassBorder: Color,
    val navIndicatorBg: Color,
)

private val LightExtendedColors = ExtendedCalendarColors(
    gold = GoldAccent,
    goldContainer = GoldContainer,
    onGoldContainer = Color(0xFF5A3B04),
    jade = JadeSecondary,
    jadeContainer = JadeContainer,
    onJadeContainer = Color(0xFF093E33),
    weekendRed = VermilionPrimary,
    lacquerBannerTop = Color(0xFF9E1826),
    lacquerBannerBottom = Color(0xFF590D18),
    cardBorder = Color(0xB8FFFFFF),
    isDark = false,
    spatialBgTop = SpatialLightBg,
    spatialBgMid = SpatialLightBgMid,
    spatialBgBottom = SpatialLightBgEnd,
    spatialOrbPrimary = Color(0xFF7CB8FF),
    spatialOrbSecondary = Color(0xFFFFB2C2),
    spatialOrbTertiary = Color(0xFF7DE8D0),
    glassSurfaceTop = Color(0xD9FFFFFF),
    glassSurfaceMid = Color(0xB8F5F8FF),
    glassSurfaceBottom = Color(0xA6EAF1FD),
    glassInsetBg = Color(0x88FFFFFF),
    glassBorderTopLeft = Color(0xF5FFFFFF),
    glassBorderMid = Color(0x85DCE8FA),
    glassBorderBottomRight = Color(0xA6B8CAE8),
    glassSpecularSheen = Color(0x70FFFFFF),
    glassShadowSpot = Color(0xFF284273),
    glassShadowAmbient = Color(0xFF425C8E),
    navGlassBg = Color(0xD8F6F9FF),
    navGlassBorder = Color(0xE8FFFFFF),
    navIndicatorBg = Color(0x36D62839),
)

private val DarkExtendedColors = ExtendedCalendarColors(
    gold = GoldDark,
    goldContainer = GoldDarkContainer,
    onGoldContainer = Color(0xFFFFE5A3),
    jade = JadeDark,
    jadeContainer = JadeDarkContainer,
    onJadeContainer = Color(0xFFC2FAF0),
    weekendRed = VermilionOnDark,
    lacquerBannerTop = Color(0xFF7A1525),
    lacquerBannerBottom = Color(0xFF3E0A16),
    cardBorder = Color(0x38FFFFFF),
    isDark = true,
    spatialBgTop = SpatialDarkBg,
    spatialBgMid = SpatialDarkBgMid,
    spatialBgBottom = SpatialDarkBgEnd,
    spatialOrbPrimary = Color(0xFF2B6CFF),
    spatialOrbSecondary = Color(0xFFD63259),
    spatialOrbTertiary = Color(0xFF14B8A6),
    glassSurfaceTop = Color(0xA8202E4F),
    glassSurfaceMid = Color(0x8E16223C),
    glassSurfaceBottom = Color(0x9E10192E),
    glassInsetBg = Color(0x6627385E),
    glassBorderTopLeft = Color(0x66FFFFFF),
    glassBorderMid = Color(0x249BB8FF),
    glassBorderBottomRight = Color(0x337094E0),
    glassSpecularSheen = Color(0x28FFFFFF),
    glassShadowSpot = Color(0xFF02050D),
    glassShadowAmbient = Color(0xFF040916),
    navGlassBg = Color(0xCC121B31),
    navGlassBorder = Color(0x42FFFFFF),
    navIndicatorBg = Color(0x42FF7A88),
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
    onSecondaryContainer = Color(0xFF073B30),
    tertiary = GoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = Color(0xFF4D3202),
    background = SpatialLightBg,
    onBackground = InkOnLight,
    surface = SpatialLightSurface,
    onSurface = InkOnLight,
    surfaceVariant = SpatialLightSurfaceVariant,
    onSurfaceVariant = InkMutedOnLight,
    outline = SpatialLightOutline,
    outlineVariant = Color(0x80B8C7E0),
)

private val DarkColorScheme = darkColorScheme(
    primary = VermilionOnDark,
    onPrimary = Color(0xFF4A0712),
    primaryContainer = VermilionDarkContainer,
    onPrimaryContainer = Color(0xFFFFD9DE),
    secondary = JadeDark,
    onSecondary = Color(0xFF04322B),
    secondaryContainer = JadeDarkContainer,
    onSecondaryContainer = Color(0xFFC2FAF0),
    tertiary = GoldDark,
    onTertiary = Color(0xFF3A2702),
    tertiaryContainer = GoldDarkContainer,
    onTertiaryContainer = Color(0xFFFFE6A8),
    background = SpatialDarkBg,
    onBackground = IvoryOnDark,
    surface = SpatialDarkSurface,
    onSurface = IvoryOnDark,
    surfaceVariant = SpatialDarkSurfaceVariant,
    onSurfaceVariant = IvoryMutedOnDark,
    outline = SpatialDarkOutline,
    outlineVariant = Color(0x4D7A93C4),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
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
