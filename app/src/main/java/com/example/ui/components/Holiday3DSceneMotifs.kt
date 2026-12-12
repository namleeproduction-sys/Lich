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

// =================================================================================================
// SCENE 9: MID-AUTUMN MOON (Tết Trung Thu, Rằm Tháng Giêng, Hạ Nguyên)
// =================================================================================================
internal fun DrawScope.drawMidAutumnMoonScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val moonCenter = Offset(cx + unit * 0.14f, cy - unit * 0.08f)
    val moonR = unit * 0.30f

    // Atmospheric lunar corona
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFEA9E).copy(alpha = 0.42f + pulse * 0.12f),
                Color(0xFFFFC14D).copy(alpha = 0.14f),
                Color.Transparent,
            ),
            center = moonCenter,
            radius = moonR * 2.1f,
        ),
        radius = moonR * 2.1f,
        center = moonCenter,
    )

    // 3D shaded full moon sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFCE6),
                Color(0xFFFFE082),
                Color(0xFFD99A36),
            ),
            center = Offset(moonCenter.x - moonR * 0.25f, moonCenter.y - moonR * 0.25f),
            radius = moonR * 1.2f,
        ),
        radius = moonR,
        center = moonCenter,
    )

    // Soft lunar craters
    drawCircle(
        color = Color(0xFFB87B24).copy(alpha = 0.18f),
        radius = moonR * 0.22f,
        center = Offset(moonCenter.x + moonR * 0.24f, moonCenter.y - moonR * 0.16f),
    )
    drawCircle(
        color = Color(0xFFB87B24).copy(alpha = 0.14f),
        radius = moonR * 0.14f,
        center = Offset(moonCenter.x - moonR * 0.18f, moonCenter.y + moonR * 0.26f),
    )

    // Swaying glowing 3D Đèn Ông Sao (star lantern)
    val lanternPivot = Offset(cx - unit * 0.16f, -unit * 0.04f)
    rotate(degrees = sin(angle) * 6.5f, pivot = lanternPivot) {
        val starCenter = Offset(lanternPivot.x, cy + unit * 0.04f)
        drawLine(
            color = Color(0xFFFFDF8E),
            start = lanternPivot,
            end = Offset(starCenter.x, starCenter.y - unit * 0.19f),
            strokeWidth = unit * 0.014f,
        )
        drawCircle(
            color = Color(0xFFFFC94D).copy(alpha = 0.85f),
            radius = unit * 0.21f,
            center = starCenter,
            style = Stroke(width = unit * 0.018f),
        )
        drawFaceted3DStar(
            center = starCenter,
            outerRadius = unit * 0.195f,
            innerRadius = unit * 0.082f,
            litColor = Color(0xFFFFB28A),
            midColor = Color(0xFFE63946),
            shadowColor = Color(0xFF911320),
            rimColor = Color(0xFFFFE082),
        )
    }

    // Floating distant sky lanterns ascending slowly
    val w = size.width
    val h = size.height
    for (i in 0 until 6) {
        val s = seeds[i]
        val prog = (s.yFrac - particle * s.speed * 0.5f + 2f) % 1f
        val lx = (0.18f + s.xFrac * 0.78f + sin((prog * 2f + i) * PI.toFloat()) * 0.025f) * w
        val ly = prog * h
        val lw = unit * (0.045f + s.depth * 0.035f)
        val lh = lw * 1.25f
        val fade = sin(prog * PI.toFloat()).coerceIn(0f, 1f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFF8A5B).copy(alpha = 0.72f * fade), Color(0xFFFFE58F).copy(alpha = 0.90f * fade)),
            ),
            topLeft = Offset(lx - lw / 2f, ly - lh / 2f),
            size = Size(lw, lh),
            cornerRadius = CornerRadius(lw * 0.42f),
        )
    }
}

// =================================================================================================
// SCENE 10: LOTUS SACRED BLOOM (Lễ Phật Đản, Lễ Vu Lan, Tết Hàn Thực)
// =================================================================================================
internal fun DrawScope.drawLotusSacredBloomScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val bloomCenter = Offset(cx, cy + unit * 0.08f)
    val openFactor = 0.92f + pulse * 0.14f

    // Expanding sacred water-light ripples underneath the lotus
    for (ring in 0 until 3) {
        val rProg = (particle * 1.4f + ring * 0.33f) % 1f
        val rx = unit * (0.24f + rProg * 0.48f)
        val ry = rx * 0.28f
        val alpha = (1f - rProg) * 0.42f
        drawOval(
            color = spec.accentPrimary.copy(alpha = alpha),
            topLeft = Offset(bloomCenter.x - rx, bloomCenter.y + unit * 0.14f - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = unit * 0.014f),
        )
    }

    // Back layer petals (wider angle, deeper orchid tint)
    val backAngles = listOf(-64f, -34f, 34f, 64f)
    for (deg in backAngles) {
        draw3DLotusPetal(
            base = bloomCenter,
            length = unit * 0.36f * openFactor,
            width = unit * 0.15f,
            angleDeg = deg * openFactor + sin(angle) * 2.5f,
            tipColor = Color(0xFFFFBCE3),
            baseColor = Color(0xFF9C2D75),
        )
    }

    // Front layer petals (luminous pearl-pink 3D frosted petals)
    val frontAngles = listOf(-42f, -18f, 0f, 18f, 42f)
    for (deg in frontAngles) {
        draw3DLotusPetal(
            base = bloomCenter,
            length = unit * (if (deg == 0f) 0.40f else 0.35f) * openFactor,
            width = unit * 0.16f,
            angleDeg = deg * openFactor + sin(angle) * 1.8f,
            tipColor = Color(0xFFFFF2FA),
            baseColor = Color(0xFFE0579E),
        )
    }

    // Golden sacred aura & stamen core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF4B8).copy(alpha = 0.92f),
                Color(0xFFFFC94D).copy(alpha = 0.48f),
                Color.Transparent,
            ),
            center = Offset(bloomCenter.x, bloomCenter.y - unit * 0.06f),
            radius = unit * 0.18f,
        ),
        radius = unit * 0.18f,
        center = Offset(bloomCenter.x, bloomCenter.y - unit * 0.06f),
    )

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.accentSecondary,
        count = 16,
    )
}

private fun DrawScope.draw3DLotusPetal(
    base: Offset,
    length: Float,
    width: Float,
    angleDeg: Float,
    tipColor: Color,
    baseColor: Color,
) {
    rotate(degrees = angleDeg, pivot = base) {
        val petal = Path().apply {
            moveTo(base.x, base.y)
            cubicTo(
                base.x - width, base.y - length * 0.38f,
                base.x - width * 0.62f, base.y - length * 0.85f,
                base.x, base.y - length,
            )
            cubicTo(
                base.x + width * 0.62f, base.y - length * 0.85f,
                base.x + width, base.y - length * 0.38f,
                base.x, base.y,
            )
            close()
        }
        drawPath(
            path = petal,
            brush = Brush.verticalGradient(
                colors = listOf(tipColor, baseColor),
                startY = base.y - length,
                endY = base.y,
            ),
        )
        drawPath(
            path = petal,
            color = Color.White.copy(alpha = 0.45f),
            style = Stroke(width = width * 0.07f),
        )
    }
}

// =================================================================================================
// SCENE 11: ROMANCE CRYSTAL HEART (Valentine 14/2, Thất Tịch)
// =================================================================================================
internal fun DrawScope.drawRomanceCrystalHeartScene(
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
    val beatScale = 1f + pulse * 0.08f

    // Shimmering rose-gold starlight ribbon behind hearts
    val w = size.width
    val h = size.height
    val ribbon = Path().apply {
        moveTo(w * 0.20f, h * 0.72f)
        cubicTo(
            w * 0.46f, h * 0.22f + sin(angle) * unit * 0.14f,
            w * 0.72f, h * 0.84f - cos(angle) * unit * 0.14f,
            w * 0.98f, h * 0.26f,
        )
    }
    drawPath(
        path = ribbon,
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, Color(0xFFFFB2D8).copy(alpha = 0.45f), Color.White.copy(alpha = 0.55f)),
        ),
        style = Stroke(width = unit * 0.04f, cap = StrokeCap.Round),
    )

    // Two smaller floating companion crystal hearts
    draw3DCrystalHeart(
        center = Offset(cx + unit * 0.32f, cy - unit * 0.16f + cos(angle) * unit * 0.05f),
        size = unit * 0.16f,
        tiltDeg = 14f,
        primary = Color(0xFFFF9CC9),
        deep = Color(0xFFC4206A),
    )
    draw3DCrystalHeart(
        center = Offset(cx - unit * 0.28f, cy + unit * 0.14f - sin(angle) * unit * 0.04f),
        size = unit * 0.14f,
        tiltDeg = -16f,
        primary = Color(0xFFFFB8D9),
        deep = Color(0xFFAB1B5E),
    )

    // Hero 3D glossy translucent ruby-rose crystal heart
    draw3DCrystalHeart(
        center = Offset(cx, hoverY),
        size = unit * 0.34f * beatScale,
        tiltDeg = sin(angle) * 5f,
        primary = Color(0xFFFF6EA8),
        deep = Color(0xFFA80E4B),
    )

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.accentSecondary,
        count = 16,
    )
}

private fun DrawScope.draw3DCrystalHeart(
    center: Offset,
    size: Float,
    tiltDeg: Float,
    primary: Color,
    deep: Color,
) {
    rotate(degrees = tiltDeg, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y + size * 0.82f)
            cubicTo(
                center.x - size * 1.15f, center.y + size * 0.20f,
                center.x - size * 1.05f, center.y - size * 0.78f,
                center.x, center.y - size * 0.24f,
            )
            cubicTo(
                center.x + size * 1.05f, center.y - size * 0.78f,
                center.x + size * 1.15f, center.y + size * 0.20f,
                center.x, center.y + size * 0.82f,
            )
            close()
        }
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE5F1), primary, deep),
                center = Offset(center.x - size * 0.25f, center.y - size * 0.22f),
                radius = size * 1.25f,
            ),
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = size * 0.055f, join = StrokeJoin.Round),
        )
        // Curved glass specular reflection
        drawOval(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(center.x - size * 0.56f, center.y - size * 0.42f),
            size = Size(size * 0.34f, size * 0.16f),
        )
    }
}

// =================================================================================================
// SCENE 12: WOMEN FLORAL SILK (8/3, 20/10, Ngày của Mẹ, Gia đình VN, 20/11 Nhà giáo)
// =================================================================================================
internal fun DrawScope.drawWomenFloralSilkScene(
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

    // Sweeping iridescent silk ribbons
    for (r in 0..1) {
        val silk = Path().apply {
            moveTo(w * 0.18f, h * (0.28f + r * 0.42f))
            cubicTo(
                w * 0.45f, h * (0.68f - r * 0.42f) + sin(angle + r) * unit * 0.12f,
                w * 0.72f, h * (0.18f + r * 0.50f) - cos(angle + r) * unit * 0.10f,
                w * 1.02f, h * (0.48f - r * 0.16f),
            )
        }
        drawPath(
            path = silk,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    spec.accentPrimary.copy(alpha = 0.38f),
                    spec.accentSecondary.copy(alpha = 0.48f),
                ),
            ),
            style = Stroke(width = unit * (0.09f - r * 0.03f), cap = StrokeCap.Round),
        )
    }

    // Sculpted 3D layered rose-blossom gently rotating & unfurling
    val roseCenter = Offset(cx, cy)
    val bloom = 0.94f + pulse * 0.10f

    // Outer 6 petals
    for (i in 0 until 6) {
        val deg = i * 60f + sin(angle) * 8f
        val rad = deg * (PI.toFloat() / 180f)
        val pOffset = Offset(
            roseCenter.x + cos(rad) * unit * 0.16f * bloom,
            roseCenter.y + sin(rad) * unit * 0.16f * bloom,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD8EC), Color(0xFFD64584), Color(0xFF7D1648)),
                center = Offset(pOffset.x - unit * 0.03f, pOffset.y - unit * 0.03f),
                radius = unit * 0.22f,
            ),
            radius = unit * 0.18f * bloom,
            center = pOffset,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = unit * 0.18f * bloom,
            center = pOffset,
            style = Stroke(width = unit * 0.012f),
        )
    }

    // Inner 5 pearl-rose petals
    for (i in 0 until 5) {
        val deg = i * 72f + 22f - sin(angle) * 10f
        val rad = deg * (PI.toFloat() / 180f)
        val pOffset = Offset(
            roseCenter.x + cos(rad) * unit * 0.085f * bloom,
            roseCenter.y + sin(rad) * unit * 0.085f * bloom,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF5FA), Color(0xFFFF88B8), Color(0xFFB32866)),
                center = pOffset,
                radius = unit * 0.14f,
            ),
            radius = unit * 0.12f * bloom,
            center = pOffset,
        )
    }

    // Warm golden pearl center
    drawGlossy3DOrb(
        center = roseCenter,
        radius = unit * 0.075f,
        baseColor = spec.accentSecondary,
    )

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.accentSecondary,
        count = 16,
    )
}

// =================================================================================================
// SCENE 13: HALLOWEEN MYSTIC (31/10 Halloween)
// =================================================================================================
internal fun DrawScope.drawHalloweenMysticScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    // Misty amethyst moon behind
    val moonC = Offset(cx + unit * 0.22f, cy - unit * 0.16f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE7CCFF).copy(alpha = 0.70f), Color(0xFF7B42BC).copy(alpha = 0.22f), Color.Transparent),
            center = moonC,
            radius = unit * 0.42f,
        ),
        radius = unit * 0.42f,
        center = moonC,
    )

    // Glowing 3D ribbed pumpkin lantern hovering gently
    val pCenter = Offset(cx - unit * 0.02f, cy + unit * 0.05f + sin(angle) * unit * 0.04f)
    val prX = unit * 0.29f
    val prY = unit * 0.24f

    // Green curved stem
    drawLine(
        color = Color(0xFF478A3E),
        start = Offset(pCenter.x, pCenter.y - prY * 0.90f),
        end = Offset(pCenter.x + unit * 0.05f, pCenter.y - prY * 1.32f),
        strokeWidth = unit * 0.045f,
        cap = StrokeCap.Round,
    )

    // 3D pumpkin ribs (side lobes + center lobe)
    for (xShift in listOf(-0.34f, 0.34f, 0f)) {
        val lobeW = if (xShift == 0f) prX * 1.15f else prX * 1.05f
        val lobeH = if (xShift == 0f) prY * 2.02f else prY * 1.88f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFB84D), Color(0xFFE86A17), Color(0xFF8A2B04)),
                center = Offset(pCenter.x + xShift * prX - lobeW * 0.12f, pCenter.y - lobeH * 0.14f),
                radius = prX * 1.1f,
            ),
            topLeft = Offset(pCenter.x + xShift * prX - lobeW / 2f, pCenter.y - lobeH / 2f),
            size = Size(lobeW, lobeH),
        )
    }

    // Glowing carved triangular eyes & grin (flickering candlelight)
    val glowCol = Color(0xFFFFF0A6).copy(alpha = 0.80f + pulse * 0.20f)
    for (side in listOf(-1f, 1f)) {
        val eye = Path().apply {
            val ex = pCenter.x + side * prX * 0.34f
            val ey = pCenter.y - prY * 0.12f
            moveTo(ex, ey - prY * 0.24f)
            lineTo(ex - prX * 0.14f, ey + prY * 0.10f)
            lineTo(ex + prX * 0.14f, ey + prY * 0.10f)
            close()
        }
        drawPath(eye, color = glowCol)
    }

    // Carved smile arc
    drawArc(
        color = glowCol,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(pCenter.x - prX * 0.44f, pCenter.y - prY * 0.08f),
        size = Size(prX * 0.88f, prY * 0.54f),
        style = Stroke(width = unit * 0.036f, cap = StrokeCap.Round),
    )

    // Gliding stylized bat silhouettes
    for (b in 0 until 2) {
        val bx = cx + (if (b == 0) 0.26f else -0.32f) * unit + sin(angle + b * 2f) * unit * 0.10f
        val by = cy - (if (b == 0) 0.24f else 0.16f) * unit + cos(angle * 2f + b) * unit * 0.04f
        val wingFlap = sin(angle * 4f + b) * unit * 0.045f
        val batPath = Path().apply {
            moveTo(bx - unit * 0.10f, by + wingFlap)
            quadraticTo(bx - unit * 0.04f, by - unit * 0.05f, bx, by)
            quadraticTo(bx + unit * 0.04f, by - unit * 0.05f, bx + unit * 0.10f, by + wingFlap)
            quadraticTo(bx + unit * 0.04f, by + unit * 0.03f, bx, by + unit * 0.025f)
            quadraticTo(bx - unit * 0.04f, by + unit * 0.03f, bx - unit * 0.10f, by + wingFlap)
            close()
        }
        drawPath(batPath, color = Color(0xFF1A0B2E).copy(alpha = 0.85f))
    }

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.accentSecondary,
        count = 16,
    )
}

// =================================================================================================
// SCENE 14: EARTH CRYSTAL GLOBE (Ngày Trái Đất, Môi trường, Đoan Ngọ, Cơm Mới)
// =================================================================================================
internal fun DrawScope.drawEarthCrystalGlobeScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val globeC = Offset(cx, cy + sin(angle) * unit * 0.035f)
    val r = unit * 0.32f

    // Back orbital ring
    withTransform({ rotate(degrees = -22f, pivot = globeC) }) {
        drawArc(
            color = spec.accentPrimary.copy(alpha = 0.35f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(globeC.x - r * 1.55f, globeC.y - r * 0.45f),
            size = Size(r * 3.1f, r * 0.90f),
            style = Stroke(width = unit * 0.022f),
        )
    }

    // 3D frosted sapphire-emerald glass globe
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF9EFAFF),
                Color(0xFF189AB4),
                Color(0xFF0A4B63),
                Color(0xFF052436),
            ),
            center = Offset(globeC.x - r * 0.30f, globeC.y - r * 0.30f),
            radius = r * 1.25f,
        ),
        radius = r,
        center = globeC,
    )

    // Drifting emerald continent bands inside globe
    val bandShift = sin(angle) * r * 0.35f
    drawOval(
        color = Color(0xFF4CE8A8).copy(alpha = 0.52f),
        topLeft = Offset(globeC.x - r * 0.52f + bandShift * 0.5f, globeC.y - r * 0.42f),
        size = Size(r * 0.72f, r * 0.42f),
    )
    drawOval(
        color = Color(0xFF34D399).copy(alpha = 0.46f),
        topLeft = Offset(globeC.x - r * 0.12f - bandShift * 0.4f, globeC.y + r * 0.06f),
        size = Size(r * 0.66f, r * 0.36f),
    )

    // Glossy glass Fresnel rim & specular highlight
    drawCircle(
        color = Color(0xFFB8FFF0).copy(alpha = 0.55f + pulse * 0.18f),
        radius = r,
        center = globeC,
        style = Stroke(width = unit * 0.018f),
    )
    drawOval(
        color = Color.White.copy(alpha = 0.52f),
        topLeft = Offset(globeC.x - r * 0.56f, globeC.y - r * 0.64f),
        size = Size(r * 0.50f, r * 0.24f),
    )

    // Front orbital ring + orbiting emerald leaf orb
    withTransform({ rotate(degrees = -22f, pivot = globeC) }) {
        val rx = r * 1.55f
        val ry = r * 0.45f
        drawArc(
            brush = Brush.horizontalGradient(listOf(spec.accentSecondary, spec.accentPrimary)),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(globeC.x - rx, globeC.y - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = unit * 0.026f, cap = StrokeCap.Round),
        )
        drawGlossy3DOrb(
            center = Offset(globeC.x + cos(angle) * rx, globeC.y + sin(angle) * ry),
            radius = unit * 0.042f,
            baseColor = spec.accentPrimary,
        )
    }

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.accentSecondary,
        count = 15,
    )
}

// =================================================================================================
// SCENE 15: HEALTH VITALITY SHIELD (Thầy thuốc VN, Sức khỏe TG, Ngày của Cha)
// =================================================================================================
internal fun DrawScope.drawHealthVitalityShieldScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    val sCenter = Offset(cx, cy + sin(angle) * unit * 0.04f)
    val shW = unit * 0.48f
    val shH = unit * 0.56f

    // Expanding concentric vitality pulse rings
    for (ring in 0 until 3) {
        val p = (particle * 1.35f + ring * 0.33f) % 1f
        val rad = unit * (0.28f + p * 0.44f)
        drawCircle(
            color = spec.accentPrimary.copy(alpha = (1f - p) * 0.38f),
            radius = rad,
            center = sCenter,
            style = Stroke(width = unit * 0.016f),
        )
    }

    // 3D frosted aqua-emerald crystal shield silhouette
    val shield = Path().apply {
        moveTo(sCenter.x, sCenter.y - shH * 0.52f)
        lineTo(sCenter.x + shW * 0.52f, sCenter.y - shH * 0.34f)
        cubicTo(
            sCenter.x + shW * 0.52f, sCenter.y + shH * 0.14f,
            sCenter.x + shW * 0.24f, sCenter.y + shH * 0.42f,
            sCenter.x, sCenter.y + shH * 0.54f,
        )
        cubicTo(
            sCenter.x - shW * 0.24f, sCenter.y + shH * 0.42f,
            sCenter.x - shW * 0.52f, sCenter.y + shH * 0.14f,
            sCenter.x - shW * 0.52f, sCenter.y - shH * 0.34f,
        )
        close()
    }

    drawPath(
        path = shield,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFB5FFF4).copy(alpha = 0.85f),
                Color(0xFF1BB8A6).copy(alpha = 0.88f),
                Color(0xFF0A5E6E).copy(alpha = 0.92f),
            ),
            start = Offset(sCenter.x - shW * 0.5f, sCenter.y - shH * 0.5f),
            end = Offset(sCenter.x + shW * 0.5f, sCenter.y + shH * 0.5f),
        ),
    )
    drawPath(
        path = shield,
        color = Color.White.copy(alpha = 0.65f),
        style = Stroke(width = unit * 0.020f, join = StrokeJoin.Round),
    )

    // Luminous 3D crystal cross inside shield
    val crossLen = shW * (0.44f + pulse * 0.04f)
    val crossThick = shW * 0.16f
    drawRoundRect(
        color = Color.White.copy(alpha = 0.94f),
        topLeft = Offset(sCenter.x - crossThick / 2f, sCenter.y - crossLen / 2f),
        size = Size(crossThick, crossLen),
        cornerRadius = CornerRadius(crossThick * 0.35f),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.94f),
        topLeft = Offset(sCenter.x - crossLen / 2f, sCenter.y - crossThick / 2f),
        size = Size(crossLen, crossThick),
        cornerRadius = CornerRadius(crossThick * 0.35f),
    )

    drawRisingEmbers(
        seeds = seeds,
        particle = particle,
        primaryColor = spec.accentPrimary,
        secondaryColor = spec.accentSecondary,
        count = 15,
    )
}

// =================================================================================================
// SCENE 16: FESTIVE JOY BALLOONS (1/6 Thiếu nhi, Hạnh phúc, Lao động 1/5, Tạ ơn)
// =================================================================================================
internal fun DrawScope.drawFestiveJoyBalloonsScene(
    spec: HolidaySceneSpec,
    cx: Float,
    cy: Float,
    unit: Float,
    angle: Float,
    pulse: Float,
    particle: Float,
    seeds: List<HolidayParticleSeed>,
) {
    // 3 glossy 3D festive balloons bobbing gracefully
    val balloons = listOf(
        Triple(Offset(cx - unit * 0.22f, cy - unit * 0.02f + sin(angle + 1.2f) * unit * 0.06f), Color(0xFF5CE1FF), 0.16f),
        Triple(Offset(cx + unit * 0.24f, cy + unit * 0.02f + cos(angle + 0.6f) * unit * 0.06f), Color(0xFFFF7EB6), 0.17f),
        Triple(Offset(cx, cy - unit * 0.10f + sin(angle) * unit * 0.055f), Color(0xFFFFD86B), 0.21f),
    )

    balloons.forEachIndexed { idx, (pos, color, rFrac) ->
        val r = unit * rFrac
        // Waving balloon ribbon
        val stringPath = Path().apply {
            moveTo(pos.x, pos.y + r * 1.12f)
            quadraticTo(
                pos.x + sin(angle * 2f + idx) * unit * 0.05f,
                pos.y + r * 1.75f,
                pos.x - sin(angle * 1.5f + idx) * unit * 0.04f,
                pos.y + r * 2.40f,
            )
        }
        drawPath(
            path = stringPath,
            color = Color.White.copy(alpha = 0.52f),
            style = Stroke(width = unit * 0.012f, cap = StrokeCap.Round),
        )

        // Glossy 3D balloon sphere
        drawGlossy3DOrb(
            center = pos,
            radius = r,
            baseColor = color,
            alpha = 0.94f,
        )
    }

    // Tumbling colorful 3D confetti strips
    val w = size.width
    val h = size.height
    val confettiPalette = listOf(Color(0xFFFFDF6B), Color(0xFF70E4FF), Color(0xFFFF7EB6), Color(0xFF7CF7B5))
    for (i in 0 until 16) {
        val s = seeds[i]
        val prog = (s.yFrac + particle * s.speed * 0.75f) % 1f
        val x = (s.xFrac + sin((prog * 2.5f + s.phaseOffset) * PI.toFloat()) * s.driftAmp) * w
        val y = prog * h
        val fade = sin(prog * PI.toFloat()).coerceIn(0f, 1f)
        val cColor = confettiPalette[i % confettiPalette.size]
        val cw = unit * 0.042f * s.depth
        val ch = unit * 0.020f * s.depth

        rotate(degrees = (particle * 420f * s.speed + i * 37f), pivot = Offset(x, y)) {
            drawRoundRect(
                color = cColor.copy(alpha = 0.85f * fade),
                topLeft = Offset(x - cw / 2f, y - ch / 2f),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(ch * 0.4f),
            )
        }
    }
}
