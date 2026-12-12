package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class HolidayParticleSeed(
    val xFrac: Float,
    val yFrac: Float,
    val radiusFrac: Float,
    val speed: Float,
    val phaseOffset: Float,
    val depth: Float, // 0.35 (far) .. 1.0 (near)
    val driftAmp: Float,
)

internal fun buildHolidayParticleSeeds(): List<HolidayParticleSeed> {
    // Deterministic pseudo-random distribution so particles never jump across recompositions
    return List(24) { i ->
        val h1 = ((i * 73 + 19) % 97) / 97f
        val h2 = ((i * 41 + 53) % 89) / 89f
        val h3 = ((i * 29 + 11) % 67) / 67f
        val h4 = ((i * 59 + 7) % 83) / 83f
        HolidayParticleSeed(
            xFrac = 0.04f + h1 * 0.92f,
            yFrac = h2,
            radiusFrac = 0.008f + h3 * 0.020f,
            speed = 0.45f + h4 * 0.95f,
            phaseOffset = (i * 0.137f) % 1f,
            depth = 0.38f + h3 * 0.62f,
            driftAmp = 0.015f + h4 * 0.032f,
        )
    }
}

internal fun DrawScope.drawHoliday3DScene(
    spec: HolidaySceneSpec,
    motion: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val angle = motion * (2f * PI.toFloat())
    val focalX = w * 0.63f
    val focalY = h * 0.50f
    val unit = minOf(w, h)

    // 1. Deep 3D atmospheric spatial gradient background
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(spec.bgStart, spec.bgMid, spec.bgEnd),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
        size = size,
    )

    // 2. Animated volumetric light nebula behind the 3D centerpiece
    val glowDriftX = focalX + sin(angle) * unit * 0.08f
    val glowDriftY = focalY + cos(angle * 0.5f) * unit * 0.06f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.glowColor.copy(alpha = 0.34f + pulse * 0.14f),
                spec.accentPrimary.copy(alpha = 0.14f + pulse * 0.06f),
                Color.Transparent,
            ),
            center = Offset(glowDriftX, glowDriftY),
            radius = unit * 0.98f,
        ),
        radius = unit * 0.98f,
        center = Offset(glowDriftX, glowDriftY),
    )

    // Secondary counter-light on top-left for Spatial Glass depth
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.accentSecondary.copy(alpha = 0.18f),
                Color.Transparent,
            ),
            center = Offset(w * 0.14f, h * 0.18f),
            radius = unit * 0.75f,
        ),
        radius = unit * 0.75f,
        center = Offset(w * 0.14f, h * 0.18f),
    )

    // Subtle frosted 3D architectural glass light planes
    drawSpatialGlassLightPlanes(spec, angle, w, h)

    // 3. Bespoke 3D animated scene per holiday theme
    when (spec.theme) {
        HolidayMotionTheme.ARMY_HEROIC_STAR ->
            drawArmyHeroicStarScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.CHRISTMAS_WONDER ->
            drawChristmasWonderScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.NEW_YEAR_FIREWORKS ->
            drawNewYearFireworksScene(spec, focalX, focalY, unit, motion, pulse, particle, seeds)

        HolidayMotionTheme.TET_LANTERN_BLOSSOM ->
            drawTetLanternBlossomScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.WEALTH_GOLD_INGOT ->
            drawWealthGoldIngotScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.KITCHEN_GODS_CARP ->
            drawKitchenGodsCarpScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.NATIONAL_PRIDE_WAVE ->
            drawNationalPrideWaveScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.HUNG_KINGS_DRUM ->
            drawHungKingsDrumScene(spec, focalX, focalY, unit, motion, pulse, particle, seeds)

        HolidayMotionTheme.MID_AUTUMN_MOON ->
            drawMidAutumnMoonScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.LOTUS_SACRED_BLOOM ->
            drawLotusSacredBloomScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.ROMANCE_CRYSTAL_HEART ->
            drawRomanceCrystalHeartScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.WOMEN_FLORAL_SILK ->
            drawWomenFloralSilkScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.HALLOWEEN_MYSTIC ->
            drawHalloweenMysticScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.EARTH_CRYSTAL_GLOBE ->
            drawEarthCrystalGlobeScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.HEALTH_VITALITY_SHIELD ->
            drawHealthVitalityShieldScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)

        HolidayMotionTheme.FESTIVE_JOY_BALLOONS ->
            drawFestiveJoyBalloonsScene(spec, focalX, focalY, unit, angle, pulse, particle, seeds)
    }

    // 4. Subtle top-edge Spatial Glass specular rim refraction
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.04f),
                Color.White.copy(alpha = 0.34f),
                spec.accentPrimary.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.06f),
            ),
        ),
        start = Offset(0f, 1.5f),
        end = Offset(w, 1.5f),
        strokeWidth = 2.2f,
    )
}

private fun DrawScope.drawSpatialGlassLightPlanes(
    spec: HolidaySceneSpec,
    angle: Float,
    w: Float,
    h: Float,
) {
    val shift = sin(angle) * w * 0.03f
    val plane1 = Path().apply {
        moveTo(w * 0.36f + shift, 0f)
        lineTo(w * 0.56f + shift, 0f)
        lineTo(w * 0.44f + shift, h)
        lineTo(w * 0.24f + shift, h)
        close()
    }
    drawPath(
        path = plane1,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.07f),
                spec.accentPrimary.copy(alpha = 0.03f),
                Color.Transparent,
            ),
        ),
    )

    val plane2 = Path().apply {
        moveTo(w * 0.74f - shift * 0.7f, 0f)
        lineTo(w * 0.92f - shift * 0.7f, 0f)
        lineTo(w * 0.80f - shift * 0.7f, h)
        lineTo(w * 0.62f - shift * 0.7f, h)
        close()
    }
    drawPath(
        path = plane2,
        brush = Brush.verticalGradient(
            colors = listOf(
                spec.glowColor.copy(alpha = 0.09f),
                Color.Transparent,
            ),
        ),
    )
}

/**
 * Reusable rising/floating 3D bokeh & golden sparks layer.
 */
internal fun DrawScope.drawRisingEmbers(
    seeds: List<HolidayParticleSeed>,
    particle: Float,
    primaryColor: Color,
    secondaryColor: Color,
    count: Int = 18,
) {
    val w = size.width
    val h = size.height
    val unit = minOf(w, h)
    for (i in 0 until minOf(count, seeds.size)) {
        val s = seeds[i]
        val progress = (s.yFrac - particle * s.speed + 2f) % 1f
        val px = (s.xFrac + sin((progress * 2f + s.phaseOffset) * PI.toFloat()) * s.driftAmp) * w
        val py = progress * h
        val fade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
        val r = s.radiusFrac * unit * (0.7f + s.depth * 0.7f)
        val col = if (i % 3 == 0) secondaryColor else primaryColor

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f * fade * s.depth),
                    col.copy(alpha = 0.52f * fade * s.depth),
                    Color.Transparent,
                ),
                center = Offset(px, py),
                radius = r * 2.4f,
            ),
            radius = r * 2.4f,
            center = Offset(px, py),
        )
    }
}

/**
 * Reusable 3D 10-facet beveled metallic 5-pointed star (each arm split into bright & shaded facets
 * for unmistakable volumetric 3D relief).
 */
internal fun DrawScope.drawFaceted3DStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float = outerRadius * 0.40f,
    rotationDeg: Float = 0f,
    litColor: Color = Color(0xFFFFF4B8),
    midColor: Color = Color(0xFFFFCA3A),
    shadowColor: Color = Color(0xFF9C6208),
    rimColor: Color = Color(0xFFFFE680),
) {
    // Soft cast shadow beneath star for 3D levitation depth
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.42f),
                Color.Transparent,
            ),
            center = Offset(center.x + outerRadius * 0.08f, center.y + outerRadius * 0.16f),
            radius = outerRadius * 1.15f,
        ),
        radius = outerRadius * 1.15f,
        center = Offset(center.x + outerRadius * 0.08f, center.y + outerRadius * 0.16f),
    )

    rotate(degrees = rotationDeg, pivot = center) {
        val points = Array(10) { i ->
            val deg = -90.0 + i * 36.0
            val rad = Math.toRadians(deg)
            val radius = if (i % 2 == 0) outerRadius else innerRadius
            Offset(
                x = center.x + (cos(rad) * radius).toFloat(),
                y = center.y + (sin(rad) * radius).toFloat(),
            )
        }

        // Draw 10 sculpted 3D bevel triangles meeting at the raised center apex
        for (i in 0 until 10) {
            val p1 = points[i]
            val p2 = points[(i + 1) % 10]
            val isLitFacet = i % 2 == 0
            val facetPath = Path().apply {
                moveTo(center.x, center.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                close()
            }
            drawPath(
                path = facetPath,
                brush = Brush.linearGradient(
                    colors = if (isLitFacet) {
                        listOf(litColor, midColor)
                    } else {
                        listOf(midColor, shadowColor)
                    },
                    start = center,
                    end = p2,
                ),
            )
        }

        // Crisp metallic rim outline
        val outline = Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until 10) lineTo(points[i].x, points[i].y)
            close()
        }
        drawPath(
            path = outline,
            color = rimColor.copy(alpha = 0.72f),
            style = Stroke(width = outerRadius * 0.045f, join = StrokeJoin.Round),
        )

        // Center apex specular gleam
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.90f), Color.Transparent),
                center = center,
                radius = outerRadius * 0.24f,
            ),
            radius = outerRadius * 0.24f,
            center = center,
        )
    }
}

/**
 * Reusable glossy 3D translucent glass orb with spherical gradient + curved white specular crescent.
 */
internal fun DrawScope.drawGlossy3DOrb(
    center: Offset,
    radius: Float,
    baseColor: Color,
    highlightColor: Color = Color.White,
    alpha: Float = 0.92f,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                highlightColor.copy(alpha = 0.85f * alpha),
                baseColor.copy(alpha = 0.92f * alpha),
                baseColor.copy(alpha = 0.45f * alpha),
            ),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.30f),
            radius = radius * 1.15f,
        ),
        radius = radius,
        center = center,
    )
    // Specular highlight dot
    drawOval(
        color = Color.White.copy(alpha = 0.72f * alpha),
        topLeft = Offset(center.x - radius * 0.48f, center.y - radius * 0.56f),
        size = Size(radius * 0.42f, radius * 0.24f),
    )
    // Glass rim light
    drawCircle(
        color = Color.White.copy(alpha = 0.35f * alpha),
        radius = radius,
        center = center,
        style = Stroke(width = (radius * 0.08f).coerceAtLeast(1f)),
    )
}

// =================================================================================================
// SCENE 1: ARMY HEROIC STAR (22/12 QĐND VN, Điện Biên Phủ, Thương binh Liệt sĩ)
// =================================================================================================
private fun DrawScope.drawArmyHeroicStarScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val hoverY = cy + sin(angle) * unit * 0.045f
    val starCenter = Offset(cx, hoverY)

    // 1. Volumetric dawn light beams rotating gently behind the star
    rotate(degrees = angle * 18f, pivot = starCenter) {
        val beamCount = 10
        for (i in 0 until beamCount) {
            val a1 = (i * 36f) * (PI.toFloat() / 180f)
            val a2 = (i * 36f + 14f) * (PI.toFloat() / 180f)
            val beamLen = unit * 1.15f
            val beamPath = Path().apply {
                moveTo(starCenter.x, starCenter.y)
                lineTo(starCenter.x + cos(a1) * beamLen, starCenter.y + sin(a1) * beamLen)
                lineTo(starCenter.x + cos(a2) * beamLen, starCenter.y + sin(a2) * beamLen)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        spec.accentPrimary.copy(alpha = 0.20f + pulse * 0.07f),
                        Color.Transparent,
                    ),
                    center = starCenter,
                    radius = beamLen,
                ),
            )
        }
    }

    // 2. Back half of tilted 3D crimson-gold orbital ring
    withTransform({
        rotate(degrees = -18f + sin(angle) * 4f, pivot = starCenter)
    }) {
        val rx = unit * 0.56f
        val ry = unit * 0.20f
        drawArc(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    spec.accentSecondary.copy(alpha = 0.25f),
                    spec.accentPrimary.copy(alpha = 0.72f),
                    spec.accentSecondary.copy(alpha = 0.30f),
                ),
            ),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(starCenter.x - rx, starCenter.y - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = unit * 0.028f, cap = StrokeCap.Round),
        )
    }

    // 3. Sculpted 3D metallic laurel medallion halo behind star
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.accentSecondary.copy(alpha = 0.58f),
                Color(0xFF7B1018).copy(alpha = 0.42f),
                Color.Transparent,
            ),
            center = starCenter,
            radius = unit * 0.40f,
        ),
        radius = unit * 0.40f,
        center = starCenter,
    )
    drawCircle(
        color = spec.accentPrimary.copy(alpha = 0.42f + pulse * 0.16f),
        radius = unit * 0.35f,
        center = starCenter,
        style = Stroke(width = unit * 0.018f),
    )

    // 4. Sculpted 3D 10-facet metallic gold 5-pointed star
    drawFaceted3DStar(
        center = starCenter,
        outerRadius = unit * (0.31f + pulse * 0.018f),
        innerRadius = unit * 0.128f,
        rotationDeg = sin(angle) * 5.5f,
    )

    // 5. Front half of tilted 3D orbital ring + orbiting golden satellite spark
    withTransform({
        rotate(degrees = -18f + sin(angle) * 4f, pivot = starCenter)
    }) {
        val rx = unit * 0.56f
        val ry = unit * 0.20f
        drawArc(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    spec.accentSecondary.copy(alpha = 0.75f),
                    Color(0xFFFFF1A8).copy(alpha = 0.92f),
                    spec.accentPrimary.copy(alpha = 0.80f),
                ),
            ),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(starCenter.x - rx, starCenter.y - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = unit * 0.032f, cap = StrokeCap.Round),
        )

        val orbX = starCenter.x + cos(angle) * rx
        val orbY = starCenter.y + sin(angle) * ry
        drawGlossy3DOrb(
            center = Offset(orbX, orbY),
            radius = unit * 0.038f,
            baseColor = spec.accentPrimary,
        )
    }

    // 6. Rising golden heroic embers across banner
    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.accentSecondary,
        count = 18,
    )
}

// =================================================================================================
// SCENE 2: CHRISTMAS WONDER (24/12 & 25/12 Giáng Sinh)
// =================================================================================================
private fun DrawScope.drawChristmasWonderScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val sway = sin(angle) * unit * 0.018f
    val treeBaseY = cy + unit * 0.36f
    val treeTopY = cy - unit * 0.34f

    // Soft glowing snow ground beneath tree
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFB5F8FF).copy(alpha = 0.38f),
                Color.Transparent,
            ),
            center = Offset(cx, treeBaseY + unit * 0.04f),
            radius = unit * 0.45f,
        ),
        topLeft = Offset(cx - unit * 0.42f, treeBaseY - unit * 0.06f),
        size = Size(unit * 0.84f, unit * 0.18f),
    )

    // 3D layered frosted crystal pine tree (3 stacked conical tiers)
    val tiers = listOf(
        Triple(treeBaseY - unit * 0.24f, treeBaseY, unit * 0.31f),
        Triple(treeBaseY - unit * 0.45f, treeBaseY - unit * 0.17f, unit * 0.25f),
        Triple(treeTopY + unit * 0.04f, treeBaseY - unit * 0.34f, unit * 0.18f),
    )

    tiers.forEachIndexed { idx, (topY, botY, halfW) ->
        val tierSway = sway * (idx + 1) * 0.45f
        val cone = Path().apply {
            moveTo(cx + tierSway, topY)
            lineTo(cx + halfW + tierSway * 0.5f, botY)
            quadraticTo(cx + tierSway * 0.4f, botY + unit * 0.065f, cx - halfW + tierSway * 0.5f, botY)
            close()
        }
        drawPath(
            path = cone,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4CF3CE).copy(alpha = 0.88f),
                    Color(0xFF107A65).copy(alpha = 0.94f),
                    Color(0xFF073B3A).copy(alpha = 0.96f),
                ),
                start = Offset(cx - halfW, topY),
                end = Offset(cx + halfW, botY),
            ),
        )
        // Frosted snow rim highlight along left edge of each tier
        drawLine(
            color = Color.White.copy(alpha = 0.48f),
            start = Offset(cx + tierSway, topY + 2f),
            end = Offset(cx - halfW * 0.82f + tierSway * 0.5f, botY - 2f),
            strokeWidth = unit * 0.018f,
            cap = StrokeCap.Round,
        )
    }

    // 3D glossy glass ornaments pulsing gently on the tree
    val ornaments = listOf(
        Triple(Offset(cx - unit * 0.12f, treeBaseY - unit * 0.11f), Color(0xFFFF5E7E), 0.042f),
        Triple(Offset(cx + unit * 0.14f, treeBaseY - unit * 0.09f), Color(0xFFFFD86B), 0.040f),
        Triple(Offset(cx + unit * 0.02f, treeBaseY - unit * 0.25f), Color(0xFF7CF7FF), 0.044f),
        Triple(Offset(cx - unit * 0.09f, treeBaseY - unit * 0.36f), Color(0xFFFFD86B), 0.036f),
        Triple(Offset(cx + unit * 0.08f, treeBaseY - unit * 0.44f), Color(0xFFFF6B8B), 0.035f),
    )
    ornaments.forEachIndexed { idx, (pos, color, rFrac) ->
        val twinkle = 0.82f + 0.18f * sin(angle * 2f + idx * 1.3f)
        drawGlossy3DOrb(
            center = Offset(pos.x + sway * 0.6f, pos.y),
            radius = unit * rFrac * twinkle,
            baseColor = color,
        )
    }

    // Glowing 3D Bethlehem Star topper
    val topperCenter = Offset(cx + sway * 1.2f, treeTopY)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF0A8).copy(alpha = 0.62f + pulse * 0.25f),
                Color.Transparent,
            ),
            center = topperCenter,
            radius = unit * 0.22f,
        ),
        radius = unit * 0.22f,
        center = topperCenter,
    )
    drawFaceted3DStar(
        center = topperCenter,
        outerRadius = unit * (0.105f + pulse * 0.012f),
        rotationDeg = sin(angle) * 14f,
    )

    // Multi-depth falling snowflakes across the entire banner
    val w = size.width
    val h = size.height
    for (i in seeds.indices) {
        val s = seeds[i]
        val yProg = (s.yFrac + particle * s.speed * 0.85f) % 1f
        val xPos = (s.xFrac + sin((yProg * 2f + s.phaseOffset) * PI.toFloat()) * s.driftAmp) * w
        val yPos = yProg * h
        val r = unit * s.radiusFrac * (0.8f + s.depth * 0.6f)
        val alpha = (0.35f + s.depth * 0.55f) * sin(yProg * PI.toFloat()).coerceIn(0.2f, 1f)

        if (i % 3 == 0) {
            // 6-ray crystalline snowflake
            for (ray in 0 until 3) {
                val a = (ray * 60f + angle * 25f) * (PI.toFloat() / 180f)
                val dx = cos(a) * r * 1.6f
                val dy = sin(a) * r * 1.6f
                drawLine(
                    color = Color.White.copy(alpha = alpha),
                    start = Offset(xPos - dx, yPos - dy),
                    end = Offset(xPos + dx, yPos + dy),
                    strokeWidth = (r * 0.38f).coerceAtLeast(1.2f),
                    cap = StrokeCap.Round,
                )
            }
        } else {
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.85f),
                radius = r,
                center = Offset(xPos, yPos),
            )
        }
    }
}

// =================================================================================================
// SCENE 3: NEW YEAR FIREWORKS (1/1 Tết Dương lịch & Đêm Giao Thừa)
// =================================================================================================
private fun DrawScope.drawNewYearFireworksScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    motion: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val bursts = listOf(
        Triple(Offset(cx, cy - unit * 0.04f), Color(0xFFFFDF7A), 0.0f),
        Triple(Offset(cx + unit * 0.34f, cy - unit * 0.16f), Color(0xFFFF6EA8), 0.34f),
        Triple(Offset(cx - unit * 0.28f, cy + unit * 0.10f), Color(0xFF70D6FF), 0.67f),
    )

    bursts.forEachIndexed { bIdx, (center, color, offset) ->
        val t = (motion * 1.6f + offset) % 1f
        val easeOut = 1f - (1f - t) * (1f - t)
        val fade = when {
            t < 0.15f -> t / 0.15f
            t > 0.68f -> ((1f - t) / 0.32f).coerceIn(0f, 1f)
            else -> 1f
        }
        val maxR = unit * (if (bIdx == 0) 0.46f else 0.32f)
        val curR = maxR * easeOut
        val gravity = t * t * unit * 0.14f

        // Shockwave light ring
        drawCircle(
            color = color.copy(alpha = 0.28f * fade),
            radius = curR * 0.92f,
            center = center,
            style = Stroke(width = unit * 0.015f),
        )

        // Core flash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.75f * (1f - t)),
                    color.copy(alpha = 0.30f * fade),
                    Color.Transparent,
                ),
                center = center,
                radius = maxR * 0.45f,
            ),
            radius = maxR * 0.45f,
            center = center,
        )

        val rays = if (bIdx == 0) 16 else 12
        for (i in 0 until rays) {
            val a = (i.toFloat() / rays) * 2f * PI.toFloat() + bIdx * 0.4f
            val tip = Offset(
                x = center.x + cos(a) * curR,
                y = center.y + sin(a) * curR + gravity,
            )
            val tail = Offset(
                x = center.x + cos(a) * (curR * 0.52f),
                y = center.y + sin(a) * (curR * 0.52f) + gravity * 0.45f,
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, color.copy(alpha = 0.90f * fade)),
                    start = tail,
                    end = tip,
                ),
                start = tail,
                end = tip,
                strokeWidth = unit * 0.020f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.95f * fade),
                radius = unit * 0.022f,
                center = tip,
            )
        }
    }

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.glowColor,
        count = 18,
    )
}

// =================================================================================================
// SCENE 4: TET LANTERN BLOSSOM (Tết Nguyên Đán, Khai Hạ)
// =================================================================================================
private fun DrawScope.drawTetLanternBlossomScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    // Secondary background lantern
    draw3DSilkLantern(
        pivot = Offset(cx + unit * 0.34f, -unit * 0.05f),
        cordLen = unit * 0.24f,
        bodyRadiusX = unit * 0.14f,
        bodyRadiusY = unit * 0.16f,
        swayDeg = sin(angle + 1.1f) * 6.5f,
        glowAlpha = 0.55f + pulse * 0.18f,
    )

    // Primary foreground 3D silk crimson-gold lantern
    draw3DSilkLantern(
        pivot = Offset(cx - unit * 0.02f, -unit * 0.05f),
        cordLen = unit * 0.26f,
        bodyRadiusX = unit * 0.22f,
        bodyRadiusY = unit * 0.25f,
        swayDeg = sin(angle) * 5.2f,
        glowAlpha = 0.72f + pulse * 0.22f,
    )

    // Swirling 5-petal peach (hoa đào) & apricot (hoa mai) blossoms
    val w = size.width
    val h = size.height
    for (i in 0 until 14) {
        val s = seeds[i]
        val prog = (s.xFrac + particle * s.speed * 0.55f) % 1f
        val bx = prog * w
        val by = ((s.yFrac + sin((prog * 3f + s.phaseOffset) * PI.toFloat()) * 0.16f) + 1f) % 1f * h
        val petalR = unit * (0.024f + s.depth * 0.022f)
        val blossomColor = if (i % 2 == 0) Color(0xFFFFA8C8) else Color(0xFFFFDE59)
        val alpha = 0.50f + s.depth * 0.45f

        rotate(degrees = (particle * 360f * s.speed + i * 42f), pivot = Offset(bx, by)) {
            for (p in 0 until 5) {
                val pa = (p * 72f) * (PI.toFloat() / 180f)
                val px = bx + cos(pa) * petalR * 0.75f
                val py = by + sin(pa) * petalR * 0.75f
                drawCircle(
                    color = blossomColor.copy(alpha = alpha),
                    radius = petalR * 0.58f,
                    center = Offset(px, py),
                )
            }
            drawCircle(
                color = Color(0xFFFFF5CC).copy(alpha = alpha),
                radius = petalR * 0.28f,
                center = Offset(bx, by),
            )
        }
    }
}

private fun DrawScope.draw3DSilkLantern(
    pivot: Offset,
    cordLen: Float,
    bodyRadiusX: Float,
    bodyRadiusY: Float,
    swayDeg: Float,
    glowAlpha: Float,
) {
    rotate(degrees = swayDeg, pivot = pivot) {
        val bodyCenter = Offset(pivot.x, pivot.y + cordLen + bodyRadiusY)

        // Hanging gold cord
        drawLine(
            color = Color(0xFFFFD86B),
            start = pivot,
            end = Offset(pivot.x, pivot.y + cordLen),
            strokeWidth = bodyRadiusX * 0.09f,
        )

        // Warm outer radial candlelight halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFB84D).copy(alpha = 0.42f * glowAlpha),
                    Color.Transparent,
                ),
                center = bodyCenter,
                radius = bodyRadiusX * 2.4f,
            ),
            radius = bodyRadiusX * 2.4f,
            center = bodyCenter,
        )

        // 3D spherical silk crimson body with warm glowing core
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFE082),
                    Color(0xFFE62234),
                    Color(0xFF7D0914),
                ),
                center = Offset(bodyCenter.x - bodyRadiusX * 0.18f, bodyCenter.y - bodyRadiusY * 0.12f),
                radius = bodyRadiusY * 1.25f,
            ),
            topLeft = Offset(bodyCenter.x - bodyRadiusX, bodyCenter.y - bodyRadiusY),
            size = Size(bodyRadiusX * 2f, bodyRadiusY * 2f),
        )

        // 3D curved golden silk ribs
        for (ribScale in listOf(0.38f, 0.72f)) {
            drawOval(
                color = Color(0xFFFFD566).copy(alpha = 0.45f),
                topLeft = Offset(bodyCenter.x - bodyRadiusX * ribScale, bodyCenter.y - bodyRadiusY),
                size = Size(bodyRadiusX * 2f * ribScale, bodyRadiusY * 2f),
                style = Stroke(width = bodyRadiusX * 0.055f),
            )
        }

        // Metallic gold top & bottom caps
        val capW = bodyRadiusX * 0.92f
        val capH = bodyRadiusY * 0.18f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFB37B14), Color(0xFFFFE98A), Color(0xFF9E6A0C)),
            ),
            topLeft = Offset(bodyCenter.x - capW / 2f, bodyCenter.y - bodyRadiusY - capH * 0.4f),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(capH * 0.4f),
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFB37B14), Color(0xFFFFE98A), Color(0xFF9E6A0C)),
            ),
            topLeft = Offset(bodyCenter.x - capW / 2f, bodyCenter.y + bodyRadiusY - capH * 0.6f),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(capH * 0.4f),
        )

        // Flowing golden silk tassel
        val tasselTop = bodyCenter.y + bodyRadiusY + capH * 0.3f
        val tasselLen = bodyRadiusY * 0.72f
        for (t in -1..1) {
            drawLine(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFDF7A), Color(0xFFD93829)),
                ),
                start = Offset(bodyCenter.x + t * bodyRadiusX * 0.10f, tasselTop),
                end = Offset(bodyCenter.x + t * bodyRadiusX * 0.22f, tasselTop + tasselLen),
                strokeWidth = bodyRadiusX * 0.085f,
                cap = StrokeCap.Round,
            )
        }
    }
}

// =================================================================================================
// SCENE 5: WEALTH GOLD INGOT (Vía Thần Tài, Doanh nhân VN)
// =================================================================================================
private fun DrawScope.drawWealthGoldIngotScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val hoverY = cy + sin(angle) * unit * 0.05f
    val center = Offset(cx, hoverY)

    // Radiant golden aura beams
    rotate(degrees = angle * 14f, pivot = center) {
        for (i in 0 until 8) {
            val a = (i * 45f) * (PI.toFloat() / 180f)
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFE88A).copy(alpha = 0.32f + pulse * 0.12f), Color.Transparent),
                    start = center,
                    end = Offset(center.x + cos(a) * unit * 0.75f, center.y + sin(a) * unit * 0.75f),
                ),
                start = center,
                end = Offset(center.x + cos(a) * unit * 0.75f, center.y + sin(a) * unit * 0.75f),
                strokeWidth = unit * 0.045f,
                cap = StrokeCap.Round,
            )
        }
    }

    // Orbiting 3D square-hole gold coins
    for (c in 0 until 3) {
        val ca = angle + c * (2f * PI.toFloat() / 3f)
        val coinX = cx + cos(ca) * unit * 0.46f
        val coinY = cy + sin(ca) * unit * 0.22f
        val depthScale = 0.78f + 0.22f * ((sin(ca) + 1f) * 0.5f)
        val coinR = unit * 0.085f * depthScale

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF3A8), Color(0xFFE5A419), Color(0xFF9E6204)),
                start = Offset(coinX - coinR, coinY - coinR),
                end = Offset(coinX + coinR, coinY + coinR),
            ),
            radius = coinR,
            center = Offset(coinX, coinY),
        )
        drawRect(
            color = spec.bgMid,
            topLeft = Offset(coinX - coinR * 0.26f, coinY - coinR * 0.26f),
            size = Size(coinR * 0.52f, coinR * 0.52f),
        )
    }

    // Sculpted 3D Kim Nguyên Bảo (gold ingot)
    val ingotW = unit * 0.58f
    val ingotH = unit * 0.28f

    // Center raised golden dome pearl
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFAE0), Color(0xFFFFD24C), Color(0xFFB57209)),
            center = Offset(cx - ingotW * 0.06f, hoverY - ingotH * 0.52f),
            radius = ingotW * 0.34f,
        ),
        topLeft = Offset(cx - ingotW * 0.26f, hoverY - ingotH * 0.78f),
        size = Size(ingotW * 0.52f, ingotH * 0.92f),
    )

    // Boat-shaped sculpted ingot body
    val boat = Path().apply {
        moveTo(cx - ingotW * 0.52f, hoverY - ingotH * 0.28f)
        quadraticTo(cx, hoverY + ingotH * 0.18f, cx + ingotW * 0.52f, hoverY - ingotH * 0.28f)
        quadraticTo(cx + ingotW * 0.44f, hoverY + ingotH * 0.58f, cx, hoverY + ingotH * 0.62f)
        quadraticTo(cx - ingotW * 0.44f, hoverY + ingotH * 0.58f, cx - ingotW * 0.52f, hoverY - ingotH * 0.28f)
        close()
    }
    drawPath(
        path = boat,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFF2A6), Color(0xFFFFC933), Color(0xFFC47A08), Color(0xFF7D4403)),
            start = Offset(cx - ingotW * 0.45f, hoverY - ingotH * 0.3f),
            end = Offset(cx + ingotW * 0.45f, hoverY + ingotH * 0.65f),
        ),
    )
    drawPath(
        path = boat,
        color = Color(0xFFFFF8CC).copy(alpha = 0.65f),
        style = Stroke(width = unit * 0.016f, join = StrokeJoin.Round),
    )

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = Color(0xFFFFE57F),
        secondaryColor = Color(0xFFFFB74D),
        count = 16,
    )
}

// =================================================================================================
// SCENE 6: KITCHEN GODS CARP (Ông Công Ông Táo 23 Chạp)
// =================================================================================================
private fun DrawScope.drawKitchenGodsCarpScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val w = size.width
    val h = size.height

    // Flowing 3D translucent aqua water wave stream curving upward
    for (waveIdx in 0..1) {
        val wavePath = Path().apply {
            val yOff = waveIdx * unit * 0.14f
            moveTo(w * 0.24f, h * 0.92f + yOff)
            cubicTo(
                w * 0.48f, h * 0.68f + sin(angle + waveIdx) * unit * 0.08f,
                w * 0.62f, h * 0.34f - cos(angle + waveIdx) * unit * 0.08f,
                w * 0.96f, h * 0.16f + yOff * 0.4f,
            )
        }
        drawPath(
            path = wavePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    spec.glowColor.copy(alpha = 0.42f - waveIdx * 0.14f),
                    Color.White.copy(alpha = 0.55f - waveIdx * 0.18f),
                ),
            ),
            style = Stroke(width = unit * (0.14f - waveIdx * 0.04f), cap = StrokeCap.Round),
        )
    }

    // Stylized 3D luminous golden-orange Koi Carp swimming along an ascending arc
    val fishX = cx + sin(angle * 0.5f) * unit * 0.08f
    val fishY = cy + cos(angle) * unit * 0.06f
    val tailSwish = sin(angle * 3f) * unit * 0.07f

    rotate(degrees = -24f + sin(angle) * 6f, pivot = Offset(fishX, fishY)) {
        // Flowing translucent tail fin
        val tail = Path().apply {
            moveTo(fishX - unit * 0.22f, fishY)
            quadraticTo(fishX - unit * 0.36f, fishY - unit * 0.16f + tailSwish, fishX - unit * 0.44f, fishY - unit * 0.10f + tailSwish)
            quadraticTo(fishX - unit * 0.34f, fishY + tailSwish * 0.5f, fishX - unit * 0.44f, fishY + unit * 0.12f + tailSwish)
            quadraticTo(fishX - unit * 0.34f, fishY + unit * 0.15f + tailSwish, fishX - unit * 0.22f, fishY)
            close()
        }
        drawPath(
            path = tail,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFC15E), Color(0xFFFF6B35).copy(alpha = 0.72f)),
                start = Offset(fishX - unit * 0.22f, fishY),
                end = Offset(fishX - unit * 0.44f, fishY),
            ),
        )

        // Sculpted 3D Koi body
        val body = Path().apply {
            moveTo(fishX + unit * 0.26f, fishY)
            cubicTo(fishX + unit * 0.14f, fishY - unit * 0.16f, fishX - unit * 0.10f, fishY - unit * 0.13f, fishX - unit * 0.24f, fishY)
            cubicTo(fishX - unit * 0.10f, fishY + unit * 0.13f, fishX + unit * 0.14f, fishY + unit * 0.16f, fishX + unit * 0.26f, fishY)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF0A8), Color(0xFFFF8C3B), Color(0xFFD9381E)),
                center = Offset(fishX + unit * 0.06f, fishY - unit * 0.04f),
                radius = unit * 0.30f,
            ),
        )

        // Pearlescent dorsal highlight
        drawOval(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(fishX - unit * 0.05f, fishY - unit * 0.08f),
            size = Size(unit * 0.18f, unit * 0.05f),
        )

        // Bright eye
        drawCircle(
            color = Color(0xFF1A1008),
            radius = unit * 0.022f,
            center = Offset(fishX + unit * 0.17f, fishY - unit * 0.025f),
        )
        drawCircle(
            color = Color.White,
            radius = unit * 0.009f,
            center = Offset(fishX + unit * 0.176f, fishY - unit * 0.031f),
        )
    }

    // Rising water droplets & golden sparks
    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentSecondary,
        secondaryColor = spec.glowColor,
        count = 16,
    )
}

// =================================================================================================
// SCENE 7: NATIONAL PRIDE WAVE (2/9 Quốc khánh, 30/4 Giải phóng, CM Tháng 8, etc.)
// =================================================================================================
private fun DrawScope.drawNationalPrideWaveScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val w = size.width
    val h = size.height

    // Layered 3D crimson satin silk waves rippling continuously
    for (layer in 0 until 3) {
        val baseY = h * (0.28f + layer * 0.24f)
        val wave = Path().apply {
            moveTo(0f, baseY)
            var x = 0f
            while (x <= w + 24f) {
                val frac = x / w
                val y = baseY + sin(frac * 4.5f - angle + layer * 1.1f) * unit * 0.085f
                lineTo(x, y)
                x += 24f
            }
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = wave,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFE02030).copy(alpha = 0.34f - layer * 0.06f),
                    Color(0xFF6B0914).copy(alpha = 0.20f),
                ),
                startY = baseY - unit * 0.1f,
                endY = h,
            ),
        )
    }

    // Floating sculpted 3D faceted golden star
    val starY = cy + sin(angle) * unit * 0.045f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.accentPrimary.copy(alpha = 0.42f + pulse * 0.16f),
                Color.Transparent,
            ),
            center = Offset(cx, starY),
            radius = unit * 0.56f,
        ),
        radius = unit * 0.56f,
        center = Offset(cx, starY),
    )

    drawFaceted3DStar(
        center = Offset(cx, starY),
        outerRadius = unit * (0.33f + pulse * 0.018f),
        innerRadius = unit * 0.135f,
        rotationDeg = sin(angle) * 4.5f,
    )

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = Color(0xFFFFF4C2),
        count = 16,
    )
}

// =================================================================================================
// SCENE 8: HUNG KINGS DRUM (Giỗ Tổ Hùng Vương 10/3 ÂL — Trống Đồng Đông Sơn 3D)
// =================================================================================================
private fun DrawScope.drawHungKingsDrumScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    motion: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val center = Offset(cx, cy)
    val drumR = unit * 0.44f

    // Metallic bronze-gold beveled drum disc
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFE899),
                Color(0xFFC8862B),
                Color(0xFF6E3B10),
                Color(0xFF3A1B08),
            ),
            center = Offset(cx - drumR * 0.18f, cy - drumR * 0.18f),
            radius = drumR * 1.2f,
        ),
        radius = drumR,
        center = center,
    )

    rotate(degrees = motion * 360f * 0.35f, pivot = center) {
        // Concentric carved bronze rings
        for (rf in listOf(0.95f, 0.78f, 0.58f)) {
            drawCircle(
                color = Color(0xFFFFE594).copy(alpha = 0.55f),
                radius = drumR * rf,
                center = center,
                style = Stroke(width = unit * 0.014f),
            )
        }

        // Geometric carved dots along outer band
        val dotCount = 24
        for (i in 0 until dotCount) {
            val a = (i.toFloat() / dotCount) * 2f * PI.toFloat()
            val pos = Offset(
                x = cx + cos(a) * drumR * 0.86f,
                y = cy + sin(a) * drumR * 0.86f,
            )
            drawCircle(
                color = Color(0xFFFFE28A).copy(alpha = 0.75f),
                radius = unit * 0.013f,
                center = pos,
            )
        }

        // 12 sculpted Dong Son Sunburst rays
        val rayCount = 12
        for (i in 0 until rayCount) {
            val aCenter = (i.toFloat() / rayCount) * 2f * PI.toFloat()
            val aLeft = aCenter - 0.13f
            val aRight = aCenter + 0.13f
            val tipR = drumR * 0.54f
            val baseR = drumR * 0.20f

            val rayPath = Path().apply {
                moveTo(cx + cos(aLeft) * baseR, cy + sin(aLeft) * baseR)
                lineTo(cx + cos(aCenter) * tipR, cy + sin(aCenter) * tipR)
                lineTo(cx + cos(aRight) * baseR, cy + sin(aRight) * baseR)
                close()
            }
            drawPath(
                path = rayPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF2B8), Color(0xFFD99530)),
                    start = center,
                    end = Offset(cx + cos(aCenter) * tipR, cy + sin(aCenter) * tipR),
                ),
            )
        }
    }

    // Center raised sun boss
    drawGlossy3DOrb(
        center = center,
        radius = drumR * (0.19f + pulse * 0.015f),
        baseColor = Color(0xFFFFD363),
    )

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.glowColor,
        count = 14,
    )
}
