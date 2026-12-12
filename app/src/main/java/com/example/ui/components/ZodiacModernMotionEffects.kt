package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal data class ModernParticleSeed(
    val xSeed: Float,
    val ySeed: Float,
    val sizeFactor: Float,
    val speed: Float,
    val phase: Float,
    val sway: Float,
)

internal fun buildModernParticleSeeds(): List<ModernParticleSeed> {
    val phi = 0.61803398875f
    return List(18) { i ->
        ModernParticleSeed(
            xSeed = (i * phi + 0.13f) % 1f,
            ySeed = (i * 0.381966f + 0.21f) % 1f,
            sizeFactor = 0.006f + (i % 5) * 0.0024f,
            speed = 0.72f + (i % 4) * 0.22f,
            phase = i * 1.17f,
            sway = 0.025f + (i % 3) * 0.015f,
        )
    }
}

internal fun DrawScope.drawModernZodiacOverlay(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    // 1. Focal luminous studio rim-light pulse aligned with each zodiac's signature interactive element
    drawFocalStudioAura(spec, cycle, breathe)

    // 2. Signature modern living motion per zodiac
    when (spec.effectStyle) {
        ModernZodiacEffect.PEACH_PLUCK_BOKEH -> drawPeachBlossomCascadeAndBokeh(spec, particles, cycle, breathe)
        ModernZodiacEffect.LIQUID_PEARL_WAVES,
        ModernZodiacEffect.SAPPHIRE_LOTUS_POND -> drawLiquidGlassRipplesAndBokeh(spec, particles, cycle, breathe)
        ModernZodiacEffect.GOLDEN_WHEAT_RAYS -> drawVolumetricSunbeamsAndPollen(spec, particles, cycle, breathe)
        ModernZodiacEffect.EMERALD_BAMBOO_MIST -> drawBambooLeavesAndMist(spec, particles, cycle)
        ModernZodiacEffect.FLOATING_SAKURA_JADE,
        ModernZodiacEffect.TERRACOTTA_BLOSSOMS -> drawFloatingBlossomsAndAurora(spec, particles, cycle, breathe)
        ModernZodiacEffect.DRAGON_FLAMING_PEARL -> drawFlamingPearlRibbonAndEmbers(spec, particles, cycle, breathe)
        ModernZodiacEffect.RUBY_LOTUS_SILK -> drawSilkAuraWavesAndLotusLight(spec, particles, cycle, breathe)
        ModernZodiacEffect.WIND_RIBBON_GALLOP -> drawDynamicWindRibbons(spec, particles, cycle, breathe)
        ModernZodiacEffect.DAWN_SUN_HALO -> drawSunriseHaloRingsAndRays(spec, particles, cycle, breathe)
        ModernZodiacEffect.AUTUMN_MAPLE_SWIRL -> drawSwirlingMapleLeavesAndBokeh(spec, particles, cycle, breathe)
    }
}

private fun DrawScope.drawFocalStudioAura(
    spec: ZodiacThemeSpec,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val ang = cycle * 2f * PI.toFloat()
    val fx = w * (spec.focalPoint.x + sin(ang) * 0.02f)
    val fy = h * (spec.focalPoint.y + cos(ang) * 0.015f)
    val radius = min(w, h) * (0.42f + 0.14f * breathe)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.accentGlow.copy(alpha = 0.24f + 0.12f * breathe),
                spec.secondaryGlow.copy(alpha = 0.08f),
                Color.Transparent,
            ),
            center = Offset(fx, fy),
            radius = radius,
        ),
        radius = radius,
        center = Offset(fx, fy),
    )
}

/**
 * Thân (Khỉ hái đào): Luminous glowing peach pulse + pink-gold blossom petals detaching
 * from the upper-right peach bough and spiralling gently down through warm cinema bokeh.
 */
private fun DrawScope.drawPeachBlossomCascadeAndBokeh(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)

    // Soft cinema depth-of-field amber bokeh orbs drifting lazily in foreground
    for (i in 0 until 6) {
        val p = particles[i]
        val t = (cycle * 0.6f + p.phase * 0.17f) % 1f
        val bx = w * ((p.xSeed + sin((t * 2f * PI + p.phase).toFloat()) * 0.04f).coerceIn(0.05f, 0.95f))
        val by = h * ((p.ySeed - t * 0.25f + 1f) % 1f)
        val r = minD * (0.045f + (i % 3) * 0.025f)
        val a = 0.07f + 0.09f * (0.5f + 0.5f * sin((cycle * 4f * PI + i).toFloat()))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(spec.secondaryGlow.copy(alpha = a), Color.Transparent),
                center = Offset(bx, by),
                radius = r,
            ),
            radius = r,
            center = Offset(bx, by),
        )
    }

    // Translucent modern pink peach petals detaching from upper-right peach bough & spiralling down
    for (i in 6 until particles.size) {
        val p = particles[i]
        val t = (cycle * p.speed + p.phase * 0.13f) % 1f
        val startX = 0.48f + (i % 5) * 0.11f
        val px = w * ((startX - t * 0.28f + sin((t * 3f * PI + p.phase).toFloat()) * 0.055f).coerceIn(0.03f, 0.97f))
        val py = h * (0.06f + t * 0.92f)
        val len = minD * (0.024f + (i % 3) * 0.008f)
        val rotDeg = (t * 420f + i * 53f) % 360f
        val alpha = (sin((t * PI).toFloat()) * 0.82f).coerceIn(0f, 0.85f)

        rotate(degrees = rotDeg, pivot = Offset(px, py)) {
            val petal = Path().apply {
                moveTo(px, py - len)
                quadraticTo(px + len * 0.68f, py - len * 0.1f, px, py + len)
                quadraticTo(px - len * 0.68f, py - len * 0.1f, px, py - len)
                close()
            }
            drawPath(
                path = petal,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFD8D0).copy(alpha = alpha), spec.accentGlow.copy(alpha = alpha * 0.85f)),
                    start = Offset(px, py - len),
                    end = Offset(px, py + len),
                ),
            )
        }
    }

    // Subtle shimmer halo expanding softly around the glowing glass peach
    val ringT = (cycle * 2f) % 1f
    val ringR = minD * (0.06f + ringT * 0.22f)
    drawCircle(
        color = spec.accentGlow.copy(alpha = (1f - ringT) * (0.28f + 0.12f * breathe)),
        radius = ringR,
        center = Offset(w * spec.focalPoint.x, h * spec.focalPoint.y),
        style = Stroke(width = 1.6f),
    )
}

private fun DrawScope.drawLiquidGlassRipplesAndBokeh(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)
    val rippleCenter = Offset(w * 0.56f, h * 0.80f)

    for (ring in 0 until 4) {
        val t = (cycle * 1.5f + ring * 0.25f) % 1f
        val rx = w * (0.07f + 0.42f * t)
        val ry = rx * 0.26f
        val alpha = (1f - t) * 0.32f
        drawOval(
            color = spec.accentGlow.copy(alpha = alpha),
            topLeft = Offset(rippleCenter.x - rx, rippleCenter.y - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = 1.6f),
        )
    }

    drawShimmerBokehMotes(spec, particles, cycle, breathe, minD)
}

private fun DrawScope.drawVolumetricSunbeamsAndPollen(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)

    for (i in 0 until 3) {
        val drift = sin((cycle * 2f * PI + i * 2.0f).toFloat()) * w * 0.06f
        val startX = w * (0.06f + i * 0.18f) + drift
        val beam = Path().apply {
            moveTo(startX, 0f)
            lineTo(startX + w * 0.13f, 0f)
            lineTo(startX + w * 0.44f, h)
            lineTo(startX + w * 0.24f, h)
            close()
        }
        drawPath(
            path = beam,
            brush = Brush.verticalGradient(
                colors = listOf(
                    spec.accentGlow.copy(alpha = 0.18f + 0.07f * breathe),
                    Color.Transparent,
                )
            ),
        )
    }
    drawShimmerBokehMotes(spec, particles, cycle, breathe, minD)
}

private fun DrawScope.drawBambooLeavesAndMist(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)

    // Translucent emerald mist band gliding across lower half
    val mistX = w * (0.25f + 0.45f * (0.5f + 0.5f * sin(cycle * 2f * PI.toFloat())))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(spec.accentGlow.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(mistX, h * 0.72f),
            radius = w * 0.48f,
        ),
        radius = w * 0.48f,
        center = Offset(mistX, h * 0.72f),
    )

    // Drifting slender jade bamboo leaves
    particles.forEachIndexed { i, p ->
        val t = (cycle * p.speed + p.phase * 0.15f) % 1f
        val px = w * ((p.xSeed + t * 0.45f) % 1f)
        val py = h * ((p.ySeed + t * 0.55f + sin((t * 3f * PI + p.phase).toFloat()) * 0.04f) % 1f)
        val len = minD * (0.028f + (i % 3) * 0.01f)
        val rot = 22f + sin((t * 4f * PI + i).toFloat()) * 28f
        val alpha = sin((t * PI).toFloat()) * 0.65f
        rotate(degrees = rot, pivot = Offset(px, py)) {
            val leaf = Path().apply {
                moveTo(px - len, py)
                quadraticTo(px, py - len * 0.28f, px + len, py)
                quadraticTo(px, py + len * 0.28f, px - len, py)
                close()
            }
            drawPath(leaf, spec.accentGlow.copy(alpha = alpha))
        }
    }
}

private fun DrawScope.drawFloatingBlossomsAndAurora(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)

    particles.forEachIndexed { idx, p ->
        val t = (cycle * p.speed + p.phase * 0.19f) % 1f
        val px = w * ((p.xSeed + t * 0.26f + sin((t * 2f * PI + p.phase).toFloat()) * p.sway) % 1f)
        val py = h * ((p.ySeed + t * 0.78f) % 1f)
        val r = minD * (0.018f + (idx % 3) * 0.007f)
        val rotDeg = (t * 360f + idx * 41f) % 360f
        val alpha = (sin((t * PI).toFloat()) * (0.65f + 0.15f * breathe)).coerceIn(0f, 0.85f)
        val col = if (idx % 3 == 0) spec.secondaryGlow else spec.accentGlow

        rotate(degrees = rotDeg, pivot = Offset(px, py)) {
            val petal = Path().apply {
                moveTo(px, py - r)
                quadraticTo(px + r * 0.65f, py, px, py + r)
                quadraticTo(px - r * 0.65f, py, px, py - r)
                close()
            }
            drawPath(petal, col.copy(alpha = alpha))
        }
    }
}

private fun DrawScope.drawFlamingPearlRibbonAndEmbers(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)
    val ang = cycle * 2f * PI.toFloat()

    // Orbiting luminous energy ring around the Dragon's Flaming Pearl
    val cx = w * spec.focalPoint.x
    val cy = h * spec.focalPoint.y
    val orbitR = minD * (0.14f + 0.03f * breathe)
    for (k in 0 until 10) {
        val a = ang * 2f - k * 0.22f
        val tx = cx + cos(a) * orbitR
        val ty = cy + sin(a) * orbitR * 0.72f
        val aFade = (1f - k / 10f) * 0.75f
        drawCircle(
            color = spec.accentGlow.copy(alpha = aFade),
            radius = minD * (0.012f * (1f - k / 12f)),
            center = Offset(tx, ty),
        )
    }

    drawRisingEmbers(spec, particles, cycle, minD)
}

private fun DrawScope.drawSilkAuraWavesAndLotusLight(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)
    val ang = cycle * 2f * PI.toFloat()

    for (i in 0 until 2) {
        val yBase = h * (0.42f + i * 0.24f)
        val wave = Path().apply {
            moveTo(-w * 0.05f, yBase)
            quadraticTo(w * 0.30f, yBase - h * 0.14f * sin(ang + i), w * 0.55f, yBase)
            quadraticTo(w * 0.80f, yBase + h * 0.14f * cos(ang + i), w * 1.05f, yBase)
        }
        drawPath(
            path = wave,
            color = spec.accentGlow.copy(alpha = 0.18f + 0.08f * breathe),
            style = Stroke(width = minD * 0.012f, cap = StrokeCap.Round),
        )
    }
    drawShimmerBokehMotes(spec, particles, cycle, breathe, minD)
}

private fun DrawScope.drawDynamicWindRibbons(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)

    for (i in 0 until 3) {
        val t = (cycle * 1.6f + i * 0.33f) % 1f
        val startX = w * (1.15f - t * 1.55f)
        val y = h * (0.28f + i * 0.22f)
        val alpha = sin((t * PI).toFloat()) * (0.34f + 0.10f * breathe)
        val ribbon = Path().apply {
            moveTo(startX, y)
            quadraticTo(startX + w * 0.18f, y - h * 0.08f, startX + w * 0.36f, y + h * 0.02f)
        }
        drawPath(
            path = ribbon,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, spec.accentGlow.copy(alpha = alpha), Color.Transparent),
                startX = startX,
                endX = startX + w * 0.36f,
            ),
            style = Stroke(width = minD * 0.016f, cap = StrokeCap.Round),
        )
    }
    drawRisingEmbers(spec, particles, cycle, minD)
}

private fun DrawScope.drawSunriseHaloRingsAndRays(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)
    val sunCenter = Offset(w * spec.focalPoint.x, h * spec.focalPoint.y)

    for (i in 0 until 3) {
        val t = (cycle * 1.5f + i * 0.333f) % 1f
        val r = minD * (0.14f + t * 0.36f)
        val alpha = (1f - t) * 0.34f
        drawCircle(
            color = spec.accentGlow.copy(alpha = alpha),
            radius = r,
            center = sunCenter,
            style = Stroke(width = 1.8f),
        )
    }
    drawShimmerBokehMotes(spec, particles, cycle, breathe, minD)
}

private fun DrawScope.drawSwirlingMapleLeavesAndBokeh(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
) {
    val w = size.width
    val h = size.height
    val minD = min(w, h)

    particles.forEachIndexed { i, p ->
        val t = (cycle * p.speed + p.phase * 0.14f) % 1f
        val px = w * ((p.xSeed - t * 0.34f + 1f + sin((t * 3f * PI + p.phase).toFloat()) * 0.05f) % 1f)
        val py = h * ((p.ySeed + t * 0.85f) % 1f)
        val s = minD * (0.018f + (i % 3) * 0.007f)
        val rot = (t * 480f + i * 67f) % 360f
        val alpha = sin((t * PI).toFloat()) * (0.70f + 0.15f * breathe)

        rotate(degrees = rot, pivot = Offset(px, py)) {
            val leaf = Path().apply {
                moveTo(px, py - s)
                lineTo(px + s * 0.65f, py - s * 0.15f)
                lineTo(px + s * 0.32f, py + s * 0.75f)
                lineTo(px, py + s * 0.45f)
                lineTo(px - s * 0.32f, py + s * 0.75f)
                lineTo(px - s * 0.65f, py - s * 0.15f)
                close()
            }
            drawPath(leaf, spec.accentGlow.copy(alpha = alpha))
        }
    }
}

private fun DrawScope.drawShimmerBokehMotes(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    breathe: Float,
    minD: Float,
) {
    val w = size.width
    val h = size.height
    particles.forEachIndexed { idx, p ->
        val t = (cycle * p.speed + p.phase * 0.16f) % 1f
        val px = w * ((p.xSeed + sin((t * 2f * PI + p.phase).toFloat()) * p.sway).coerceIn(0.03f, 0.97f))
        val py = h * ((1f - t + p.ySeed) % 1f)
        val twinkle = 0.25f + 0.60f * (0.5f + 0.5f * sin((cycle * 6f * PI + p.phase).toFloat()))
        val r = minD * p.sizeFactor * (1.0f + 0.25f * breathe)
        val col = if (idx % 2 == 0) spec.accentGlow else spec.secondaryGlow

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(col.copy(alpha = twinkle * 0.55f), Color.Transparent),
                center = Offset(px, py),
                radius = r * 3.8f,
            ),
            radius = r * 3.8f,
            center = Offset(px, py),
        )
        drawCircle(
            color = Color.White.copy(alpha = twinkle * 0.78f),
            radius = r * 0.65f,
            center = Offset(px, py),
        )
    }
}

private fun DrawScope.drawRisingEmbers(
    spec: ZodiacThemeSpec,
    particles: List<ModernParticleSeed>,
    cycle: Float,
    minD: Float,
) {
    val w = size.width
    val h = size.height
    particles.forEach { p ->
        val t = (cycle * p.speed * 1.15f + p.phase * 0.15f) % 1f
        val py = h * (1f - t)
        val px = w * ((p.xSeed + sin((t * 3f * PI + p.phase).toFloat()) * p.sway).coerceIn(0.03f, 0.97f))
        val fade = sin((t * PI).toFloat()).coerceIn(0f, 1f)
        val r = minD * p.sizeFactor * 1.1f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(spec.accentGlow.copy(alpha = fade * 0.75f), Color.Transparent),
                center = Offset(px, py),
                radius = r * 3.5f,
            ),
            radius = r * 3.5f,
            center = Offset(px, py),
        )
        drawCircle(
            color = Color.White.copy(alpha = fade * 0.80f),
            radius = r * 0.62f,
            center = Offset(px, py),
        )
    }
}
