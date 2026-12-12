package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AdaptiveWidthClass {
    NARROW,    // < 360.dp (small phones / split-screen)
    COMPACT,   // 360.dp..599.dp (standard phones)
    MEDIUM,    // 600.dp..839.dp (foldables / landscape phones / small tablets)
    EXPANDED,  // >= 840.dp (tablets / ChromeOS)
}

@Immutable
data class AdaptiveLayoutMetrics(
    val maxWidth: Dp,
    val maxHeight: Dp,
    val widthClass: AdaptiveWidthClass,
    val isLandscape: Boolean,
    val useNavigationRail: Boolean,
    val useTwoPaneLayout: Boolean,
    val horizontalPadding: Dp,
    val verticalSpacing: Dp,
    val contentMaxWidth: Dp,
    val solarDayFontSize: TextUnit,
    val solarDayLineHeight: TextUnit,
    val bannerHeight: Dp,
    val lunarMedallionWidth: Dp,
    val monthCellAspectRatio: Float,
    val compactTodayButton: Boolean,
)

fun computeAdaptiveMetrics(maxWidth: Dp, maxHeight: Dp): AdaptiveLayoutMetrics {
    val isLandscape = maxWidth > maxHeight
    val widthClass = when {
        maxWidth < 360.dp -> AdaptiveWidthClass.NARROW
        maxWidth < 600.dp -> AdaptiveWidthClass.COMPACT
        maxWidth < 840.dp -> AdaptiveWidthClass.MEDIUM
        else -> AdaptiveWidthClass.EXPANDED
    }

    val useNavigationRail = maxWidth >= 600.dp || (isLandscape && maxWidth >= 560.dp)
    val useTwoPaneLayout = maxWidth >= 680.dp || (isLandscape && maxWidth >= 600.dp)

    val horizontalPadding = when (widthClass) {
        AdaptiveWidthClass.NARROW -> 12.dp
        AdaptiveWidthClass.COMPACT -> 16.dp
        AdaptiveWidthClass.MEDIUM -> 20.dp
        AdaptiveWidthClass.EXPANDED -> 28.dp
    }

    val verticalSpacing = when {
        isLandscape && maxHeight < 460.dp -> 10.dp
        widthClass == AdaptiveWidthClass.NARROW -> 10.dp
        else -> 14.dp
    }

    val contentMaxWidth = when {
        useTwoPaneLayout -> 1120.dp
        widthClass == AdaptiveWidthClass.MEDIUM -> 700.dp
        else -> 640.dp
    }

    val solarDayFontSize = when {
        isLandscape && maxHeight < 460.dp -> 62.sp
        widthClass == AdaptiveWidthClass.NARROW -> 66.sp
        widthClass == AdaptiveWidthClass.COMPACT -> 80.sp
        widthClass == AdaptiveWidthClass.MEDIUM -> 84.sp
        else -> 92.sp
    }

    val solarDayLineHeight = when {
        isLandscape && maxHeight < 460.dp -> 66.sp
        widthClass == AdaptiveWidthClass.NARROW -> 70.sp
        widthClass == AdaptiveWidthClass.COMPACT -> 84.sp
        widthClass == AdaptiveWidthClass.MEDIUM -> 88.sp
        else -> 96.sp
    }

    val bannerHeight = when {
        isLandscape && maxHeight < 460.dp -> 86.dp
        widthClass == AdaptiveWidthClass.NARROW -> 94.dp
        widthClass == AdaptiveWidthClass.EXPANDED -> 118.dp
        else -> 104.dp
    }

    val lunarMedallionWidth = when (widthClass) {
        AdaptiveWidthClass.NARROW -> 96.dp
        AdaptiveWidthClass.COMPACT -> 106.dp
        else -> 116.dp
    }

    val monthCellAspectRatio = when {
        useTwoPaneLayout -> 1.12f
        isLandscape -> 1.25f
        widthClass == AdaptiveWidthClass.NARROW -> 0.82f
        else -> 0.90f
    }

    return AdaptiveLayoutMetrics(
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        widthClass = widthClass,
        isLandscape = isLandscape,
        useNavigationRail = useNavigationRail,
        useTwoPaneLayout = useTwoPaneLayout,
        horizontalPadding = horizontalPadding,
        verticalSpacing = verticalSpacing,
        contentMaxWidth = contentMaxWidth,
        solarDayFontSize = solarDayFontSize,
        solarDayLineHeight = solarDayLineHeight,
        bannerHeight = bannerHeight,
        lunarMedallionWidth = lunarMedallionWidth,
        monthCellAspectRatio = monthCellAspectRatio,
        compactTodayButton = maxWidth < 400.dp,
    )
}

val LocalAdaptiveMetrics = staticCompositionLocalOf {
    computeAdaptiveMetrics(maxWidth = 411.dp, maxHeight = 891.dp)
}
