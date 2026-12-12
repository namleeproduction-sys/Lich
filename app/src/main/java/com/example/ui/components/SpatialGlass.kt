package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalCalendarColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed 3D Spatial atmospheric light backdrop rendered behind the app Scaffold.
 * Slowly drifts soft refracted light orbs tinted subtly by the active day's zodiac aura so
 * every translucent frosted glass pane above feels genuinely suspended in 3D space.
 */
@Composable
fun SpatialGlassBackdrop(
    accentChiIndex: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val ext = LocalCalendarColors.current
    val zodiacSpec = remember(accentChiIndex) { ZodiacThemeRegistry.get(accentChiIndex) }
    val zodiacGlow by animateColorAsState(
        targetValue = zodiacSpec.accentGlow,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "spatial_zodiac_glow",
    )

    val driftTransition = rememberInfiniteTransition(label = "spatial_orb_drift")
    val driftPhase by driftTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spatial_orb_phase",
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rad = driftPhase * (2f * PI.toFloat())
            val dx1 = cos(rad) * w * 0.06f
            val dy1 = sin(rad) * h * 0.035f
            val dx2 = sin(rad * 0.8f) * w * 0.055f
            val dy2 = cos(rad * 0.8f) * h * 0.04f

            // Base spatial depth gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to ext.spatialBgTop,
                        0.52f to ext.spatialBgMid,
                        1.0f to ext.spatialBgBottom,
                    ),
                ),
            )

            val orbAlphaPrimary = if (ext.isDark) 0.24f else 0.30f
            val orbAlphaSecondary = if (ext.isDark) 0.19f else 0.24f
            val orbAlphaTertiary = if (ext.isDark) 0.16f else 0.22f

            // Upper-left luminous sapphire/zodiac orb
            val c1 = Offset(w * 0.18f + dx1, h * 0.14f + dy1)
            val r1 = maxOf(w, h) * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ext.spatialOrbPrimary.copy(alpha = orbAlphaPrimary),
                        zodiacGlow.copy(alpha = orbAlphaPrimary * 0.42f),
                        Color.Transparent,
                    ),
                    center = c1,
                    radius = r1,
                ),
                radius = r1,
                center = c1,
            )

            // Mid-right warm crimson-rose refraction orb
            val c2 = Offset(w * 0.88f - dx2, h * 0.44f + dy2)
            val r2 = maxOf(w, h) * 0.50f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ext.spatialOrbSecondary.copy(alpha = orbAlphaSecondary),
                        Color.Transparent,
                    ),
                    center = c2,
                    radius = r2,
                ),
                radius = r2,
                center = c2,
            )

            // Lower-left crystal jade-aurora orb
            val c3 = Offset(w * 0.24f + dx2, h * 0.84f - dy1)
            val r3 = maxOf(w, h) * 0.52f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ext.spatialOrbTertiary.copy(alpha = orbAlphaTertiary),
                        Color.Transparent,
                    ),
                    center = c3,
                    radius = r3,
                ),
                radius = r3,
                center = c3,
            )
        }

        content()
    }
}

/**
 * Primary 3D Spatial Glass Card with real optical layering:
 * - Soft directional 3D shadow (spot + ambient) for spatial elevation
 * - Frosted multi-stop translucent glass body
 * - Specular top-edge internal light sheen for convex 3D glass thickness
 * - Diagonal specular rim border catching light from top-left to bottom-right
 */
@Composable
fun SpatialGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 10.dp,
    accentTint: Color? = null,
    borderTint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ext = LocalCalendarColors.current
    val shape = RoundedCornerShape(cornerRadius)

    val bgBrush = remember(ext, accentTint) {
        val top = if (accentTint != null) {
            blendOver(ext.glassSurfaceTop, accentTint, if (ext.isDark) 0.14f else 0.08f)
        } else {
            ext.glassSurfaceTop
        }
        val mid = if (accentTint != null) {
            blendOver(ext.glassSurfaceMid, accentTint, if (ext.isDark) 0.09f else 0.05f)
        } else {
            ext.glassSurfaceMid
        }
        val bottom = ext.glassSurfaceBottom
        Brush.linearGradient(
            colors = listOf(top, mid, bottom),
            start = Offset(0f, 0f),
            end = Offset(900f, 1200f),
        )
    }

    val rimBrush = remember(ext, borderTint) {
        val primaryRim = borderTint?.copy(alpha = if (ext.isDark) 0.62f else 0.48f) ?: ext.glassBorderTopLeft
        val midRim = borderTint?.copy(alpha = if (ext.isDark) 0.24f else 0.22f) ?: ext.glassBorderMid
        val bottomRim = borderTint?.copy(alpha = if (ext.isDark) 0.34f else 0.28f) ?: ext.glassBorderBottomRight
        Brush.linearGradient(
            colors = listOf(primaryRim, midRim, bottomRim),
            start = Offset(0f, 0f),
            end = Offset(900f, 1200f),
        )
    }

    val shadowMod = Modifier
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = ext.glassShadowAmbient,
            spotColor = ext.glassShadowSpot,
            clip = false,
        )
        .clip(shape)
        .background(brush = bgBrush, shape = shape)
        .drawWithContent {
            drawContent()
            // Convex top-edge optical specular sheen
            val sheenHeight = (size.height * 0.28f).coerceIn(18.dp.toPx(), 64.dp.toPx())
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ext.glassSpecularSheen,
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = sheenHeight,
                ),
                size = Size(size.width, sheenHeight),
            )
            // Subtle bottom inner bounce reflection
            val bounceH = (size.height * 0.12f).coerceIn(10.dp.toPx(), 26.dp.toPx())
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        ext.glassSpecularSheen.copy(alpha = ext.glassSpecularSheen.alpha * 0.35f),
                    ),
                    startY = size.height - bounceH,
                    endY = size.height,
                ),
                topLeft = Offset(0f, size.height - bounceH),
                size = Size(size.width, bounceH),
            )
        }
        .border(
            border = BorderStroke(1.2.dp, rimBrush),
            shape = shape,
        )
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = modifier.then(shadowMod),
            content = content,
        )
    }
}

/**
 * Floating 3D frosted glass pill / capsule for top-bar pickers, year switchers, and prominent badges.
 */
@Composable
fun SpatialGlassPill(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 6.dp,
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val ext = LocalCalendarColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = remember(ext, tint) {
        val top = if (tint != null) blendOver(ext.glassSurfaceTop, tint, 0.14f) else ext.glassSurfaceTop
        val bot = if (tint != null) blendOver(ext.glassSurfaceBottom, tint, 0.08f) else ext.glassSurfaceBottom
        Brush.verticalGradient(listOf(top, bot))
    }
    val rimBrush = remember(ext, tint) {
        Brush.linearGradient(
            colors = listOf(
                tint?.copy(alpha = 0.55f) ?: ext.glassBorderTopLeft,
                ext.glassBorderMid,
                ext.glassBorderBottomRight,
            ),
        )
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Box(
            modifier = modifier
                .shadow(
                    elevation = elevation,
                    shape = shape,
                    ambientColor = ext.glassShadowAmbient,
                    spotColor = ext.glassShadowSpot,
                    clip = false,
                )
                .clip(shape)
                .background(brush = bgBrush, shape = shape)
                .border(BorderStroke(1.1.dp, rimBrush), shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/**
 * Circular 3D frosted glass icon button container (preserves 48dp touch target).
 */
@Composable
fun SpatialGlassIconContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val ext = LocalCalendarColors.current
    Box(
        modifier = modifier
            .shadow(
                elevation = 5.dp,
                shape = CircleShape,
                ambientColor = ext.glassShadowAmbient,
                spotColor = ext.glassShadowSpot,
                clip = false,
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(listOf(ext.glassSurfaceTop, ext.glassSurfaceBottom)),
                CircleShape,
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(ext.glassBorderTopLeft, ext.glassBorderBottomRight)),
                ),
                CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/**
 * Nested translucent 3D glass tile used INSIDE SpatialGlassCard for layered Z-depth
 * (e.g., Tiết khí boxes, Giờ Hoàng Đạo tiles, Folk Proverb panel, Summary stat pills).
 */
@Composable
fun SpatialGlassInsetBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    tint: Color? = null,
    borderTint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val ext = LocalCalendarColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val fillTop = if (tint != null) {
        blendOver(ext.glassInsetBg, tint, if (ext.isDark) 0.28f else 0.22f)
    } else {
        ext.glassInsetBg
    }
    val fillBottom = if (tint != null) {
        blendOver(ext.glassInsetBg, tint, if (ext.isDark) 0.16f else 0.12f)
    } else {
        ext.glassInsetBg.copy(alpha = ext.glassInsetBg.alpha * 0.72f)
    }
    val borderColor = borderTint ?: ext.glassBorderTopLeft.copy(alpha = if (ext.isDark) 0.24f else 0.65f)

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(fillTop, fillBottom)), shape)
                .border(BorderStroke(1.dp, borderColor), shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            content = content,
        )
    }
}

/**
 * Translucent dark frosted glass pill designed to float over rich 3D Zodiac banners.
 */
@Composable
fun SpatialBannerGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    containerColor: Color = Color.Black.copy(alpha = 0.34f),
    borderColor: Color = Color.White.copy(alpha = 0.38f),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        containerColor.copy(alpha = (containerColor.alpha + 0.08f).coerceAtMost(0.95f)),
                        containerColor,
                    ),
                ),
                shape = shape,
            )
            .drawWithContent {
                drawContent()
                val cr = if (shape == CircleShape) size.height / 2f else size.height * 0.45f
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor,
                            borderColor.copy(alpha = borderColor.alpha * 0.35f),
                        ),
                    ),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 1.dp.toPx()),
                )
            },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/**
 * Cohesive Spatial Glass styling for Material3 OutlinedTextField across Search & Update inputs.
 */
@Composable
fun spatialGlassTextFieldColors(): TextFieldColors {
    val ext = LocalCalendarColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = ext.glassSurfaceTop,
        unfocusedContainerColor = ext.glassSurfaceMid,
        disabledContainerColor = ext.glassInsetBg,
        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
        unfocusedBorderColor = ext.glassBorderBottomRight,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun blendOver(base: Color, tint: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = base.red * (1f - t) + tint.red * t,
        green = base.green * (1f - t) + tint.green * t,
        blue = base.blue * (1f - t) + tint.blue * t,
        alpha = base.alpha,
    )
}
