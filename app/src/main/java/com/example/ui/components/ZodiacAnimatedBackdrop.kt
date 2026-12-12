package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R

enum class ModernZodiacEffect {
    LIQUID_PEARL_WAVES,    // 0: Tý — liquid-glass moonlight ripples & glowing pearl pulse
    GOLDEN_WHEAT_RAYS,     // 1: Sửu — volumetric sunset shafts & golden harvest motes
    EMERALD_BAMBOO_MIST,   // 2: Dần — translucent emerald mist ribbons & swaying bamboo leaves
    FLOATING_SAKURA_JADE,  // 3: Mão — iridescent floating peach blossoms & jade aurora shimmer
    DRAGON_FLAMING_PEARL,  // 4: Thìn — radiant Flaming Pearl aura trail & crimson embers
    RUBY_LOTUS_SILK,       // 5: Tỵ — flowing silk light-waves & rising lotus fireflies
    WIND_RIBBON_GALLOP,    // 6: Ngọ — dynamic sweeping coral-gold silk wind streamlines
    TERRACOTTA_BLOSSOMS,   // 7: Mùi — dreamy rose-gold cloud glow & floating blossoms
    PEACH_PLUCK_BOKEH,     // 8: Thân — glowing peach pulse, detaching petals & warm cinema bokeh
    DAWN_SUN_HALO,         // 9: Dậu — expanding sunrise halo rings & golden crowing rays
    AUTUMN_MAPLE_SWIRL,    // 10: Tuất — tumbling glowing autumn maple leaves & warm bokeh
    SAPPHIRE_LOTUS_POND,   // 11: Hợi — shimmering crystal pond ripples & glowing glass lotus pulse
}

data class ZodiacThemeSpec(
    val chiIndex: Int,
    val chiName: String,
    val animalName: String,
    val elementName: String,
    @DrawableRes val artworkRes: Int,
    val widgetFrames: List<Int>,
    val edgeBgColor: Color,
    val accentGlow: Color,
    val secondaryGlow: Color,
    val scrimTint: Color,
    val focalPoint: Offset,
    val effectStyle: ModernZodiacEffect,
)

object ZodiacThemeRegistry {

    private val specs: List<ZodiacThemeSpec> = listOf(
        // 0: Tý — Chuột (Thủy)
        ZodiacThemeSpec(
            chiIndex = 0,
            chiName = "Tý",
            animalName = "Chuột",
            elementName = "Thủy",
            artworkRes = R.drawable.img_zodiac_modern_00,
            widgetFrames = listOf(
                R.drawable.img_widget_z00_f0, R.drawable.img_widget_z00_f1,
                R.drawable.img_widget_z00_f2, R.drawable.img_widget_z00_f3,
                R.drawable.img_widget_z00_f4, R.drawable.img_widget_z00_f5,
                R.drawable.img_widget_z00_f6, R.drawable.img_widget_z00_f7,
            ),
            edgeBgColor = Color(0xFF0A1429),
            accentGlow = Color(0xFFFFF0C2),
            secondaryGlow = Color(0xFF7CAEFF),
            scrimTint = Color(0xFF071024),
            focalPoint = Offset(0.63f, 0.30f),
            effectStyle = ModernZodiacEffect.LIQUID_PEARL_WAVES,
        ),
        // 1: Sửu — Trâu (Thổ)
        ZodiacThemeSpec(
            chiIndex = 1,
            chiName = "Sửu",
            animalName = "Trâu",
            elementName = "Thổ",
            artworkRes = R.drawable.img_zodiac_modern_01,
            widgetFrames = listOf(
                R.drawable.img_widget_z01_f0, R.drawable.img_widget_z01_f1,
                R.drawable.img_widget_z01_f2, R.drawable.img_widget_z01_f3,
                R.drawable.img_widget_z01_f4, R.drawable.img_widget_z01_f5,
                R.drawable.img_widget_z01_f6, R.drawable.img_widget_z01_f7,
            ),
            edgeBgColor = Color(0xFF2B1809),
            accentGlow = Color(0xFFFFDE8A),
            secondaryGlow = Color(0xFFE8A452),
            scrimTint = Color(0xFF1F1106),
            focalPoint = Offset(0.32f, 0.25f),
            effectStyle = ModernZodiacEffect.GOLDEN_WHEAT_RAYS,
        ),
        // 2: Dần — Hổ (Mộc)
        ZodiacThemeSpec(
            chiIndex = 2,
            chiName = "Dần",
            animalName = "Hổ",
            elementName = "Mộc",
            artworkRes = R.drawable.img_zodiac_modern_02,
            widgetFrames = listOf(
                R.drawable.img_widget_z02_f0, R.drawable.img_widget_z02_f1,
                R.drawable.img_widget_z02_f2, R.drawable.img_widget_z02_f3,
                R.drawable.img_widget_z02_f4, R.drawable.img_widget_z02_f5,
                R.drawable.img_widget_z02_f6, R.drawable.img_widget_z02_f7,
            ),
            edgeBgColor = Color(0xFF06231D),
            accentGlow = Color(0xFFA2FFE0),
            secondaryGlow = Color(0xFFFFDF8E),
            scrimTint = Color(0xFF061E19),
            focalPoint = Offset(0.62f, 0.44f),
            effectStyle = ModernZodiacEffect.EMERALD_BAMBOO_MIST,
        ),
        // 3: Mão — Mèo (Mộc)
        ZodiacThemeSpec(
            chiIndex = 3,
            chiName = "Mão",
            animalName = "Mèo",
            elementName = "Mộc",
            artworkRes = R.drawable.img_zodiac_modern_03,
            widgetFrames = listOf(
                R.drawable.img_widget_z03_f0, R.drawable.img_widget_z03_f1,
                R.drawable.img_widget_z03_f2, R.drawable.img_widget_z03_f3,
                R.drawable.img_widget_z03_f4, R.drawable.img_widget_z03_f5,
                R.drawable.img_widget_z03_f6, R.drawable.img_widget_z03_f7,
            ),
            edgeBgColor = Color(0xFF0C2A25),
            accentGlow = Color(0xFFFFC1D3),
            secondaryGlow = Color(0xFF9DF2DC),
            scrimTint = Color(0xFF0A221E),
            focalPoint = Offset(0.41f, 0.24f),
            effectStyle = ModernZodiacEffect.FLOATING_SAKURA_JADE,
        ),
        // 4: Thìn — Rồng (Thổ)
        ZodiacThemeSpec(
            chiIndex = 4,
            chiName = "Thìn",
            animalName = "Rồng",
            elementName = "Thổ",
            artworkRes = R.drawable.img_zodiac_modern_04,
            widgetFrames = listOf(
                R.drawable.img_widget_z04_f0, R.drawable.img_widget_z04_f1,
                R.drawable.img_widget_z04_f2, R.drawable.img_widget_z04_f3,
                R.drawable.img_widget_z04_f4, R.drawable.img_widget_z04_f5,
                R.drawable.img_widget_z04_f6, R.drawable.img_widget_z04_f7,
            ),
            edgeBgColor = Color(0xFF2B090E),
            accentGlow = Color(0xFFFFE184),
            secondaryGlow = Color(0xFFFF7A59),
            scrimTint = Color(0xFF24070B),
            focalPoint = Offset(0.79f, 0.56f),
            effectStyle = ModernZodiacEffect.DRAGON_FLAMING_PEARL,
        ),
        // 5: Tỵ — Rắn (Hỏa)
        ZodiacThemeSpec(
            chiIndex = 5,
            chiName = "Tỵ",
            animalName = "Rắn",
            elementName = "Hỏa",
            artworkRes = R.drawable.img_zodiac_modern_05,
            widgetFrames = listOf(
                R.drawable.img_widget_z05_f0, R.drawable.img_widget_z05_f1,
                R.drawable.img_widget_z05_f2, R.drawable.img_widget_z05_f3,
                R.drawable.img_widget_z05_f4, R.drawable.img_widget_z05_f5,
                R.drawable.img_widget_z05_f6, R.drawable.img_widget_z05_f7,
            ),
            edgeBgColor = Color(0xFF21091B),
            accentGlow = Color(0xFFFFDA85),
            secondaryGlow = Color(0xFFE66B9C),
            scrimTint = Color(0xFF1A0716),
            focalPoint = Offset(0.83f, 0.78f),
            effectStyle = ModernZodiacEffect.RUBY_LOTUS_SILK,
        ),
        // 6: Ngọ — Ngựa (Hỏa)
        ZodiacThemeSpec(
            chiIndex = 6,
            chiName = "Ngọ",
            animalName = "Ngựa",
            elementName = "Hỏa",
            artworkRes = R.drawable.img_zodiac_modern_06,
            widgetFrames = listOf(
                R.drawable.img_widget_z06_f0, R.drawable.img_widget_z06_f1,
                R.drawable.img_widget_z06_f2, R.drawable.img_widget_z06_f3,
                R.drawable.img_widget_z06_f4, R.drawable.img_widget_z06_f5,
                R.drawable.img_widget_z06_f6, R.drawable.img_widget_z06_f7,
            ),
            edgeBgColor = Color(0xFF310B07),
            accentGlow = Color(0xFFFFD88A),
            secondaryGlow = Color(0xFFFF7A52),
            scrimTint = Color(0xFF280906),
            focalPoint = Offset(0.54f, 0.44f),
            effectStyle = ModernZodiacEffect.WIND_RIBBON_GALLOP,
        ),
        // 7: Mùi — Dê (Thổ)
        ZodiacThemeSpec(
            chiIndex = 7,
            chiName = "Mùi",
            animalName = "Dê",
            elementName = "Thổ",
            artworkRes = R.drawable.img_zodiac_modern_07,
            widgetFrames = listOf(
                R.drawable.img_widget_z07_f0, R.drawable.img_widget_z07_f1,
                R.drawable.img_widget_z07_f2, R.drawable.img_widget_z07_f3,
                R.drawable.img_widget_z07_f4, R.drawable.img_widget_z07_f5,
                R.drawable.img_widget_z07_f6, R.drawable.img_widget_z07_f7,
            ),
            edgeBgColor = Color(0xFF33170F),
            accentGlow = Color(0xFFFFE1A8),
            secondaryGlow = Color(0xFFF09D78),
            scrimTint = Color(0xFF28110B),
            focalPoint = Offset(0.32f, 0.58f),
            effectStyle = ModernZodiacEffect.TERRACOTTA_BLOSSOMS,
        ),
        // 8: Thân — Khỉ (Kim) — Khỉ hái đào 3D hiện đại
        ZodiacThemeSpec(
            chiIndex = 8,
            chiName = "Thân",
            animalName = "Khỉ",
            elementName = "Kim",
            artworkRes = R.drawable.img_zodiac_modern_08,
            widgetFrames = listOf(
                R.drawable.img_widget_z08_f0, R.drawable.img_widget_z08_f1,
                R.drawable.img_widget_z08_f2, R.drawable.img_widget_z08_f3,
                R.drawable.img_widget_z08_f4, R.drawable.img_widget_z08_f5,
                R.drawable.img_widget_z08_f6, R.drawable.img_widget_z08_f7,
            ),
            edgeBgColor = Color(0xFF200E07),
            accentGlow = Color(0xFFFFB4A2),
            secondaryGlow = Color(0xFFFFD88A),
            scrimTint = Color(0xFF1A0A06),
            focalPoint = Offset(0.67f, 0.28f),
            effectStyle = ModernZodiacEffect.PEACH_PLUCK_BOKEH,
        ),
        // 9: Dậu — Gà (Kim)
        ZodiacThemeSpec(
            chiIndex = 9,
            chiName = "Dậu",
            animalName = "Gà",
            elementName = "Kim",
            artworkRes = R.drawable.img_zodiac_modern_09,
            widgetFrames = listOf(
                R.drawable.img_widget_z09_f0, R.drawable.img_widget_z09_f1,
                R.drawable.img_widget_z09_f2, R.drawable.img_widget_z09_f3,
                R.drawable.img_widget_z09_f4, R.drawable.img_widget_z09_f5,
                R.drawable.img_widget_z09_f6, R.drawable.img_widget_z09_f7,
            ),
            edgeBgColor = Color(0xFF280A14),
            accentGlow = Color(0xFFFFE599),
            secondaryGlow = Color(0xFFEB7D94),
            scrimTint = Color(0xFF210710),
            focalPoint = Offset(0.61f, 0.28f),
            effectStyle = ModernZodiacEffect.DAWN_SUN_HALO,
        ),
        // 10: Tuất — Chó (Thổ)
        ZodiacThemeSpec(
            chiIndex = 10,
            chiName = "Tuất",
            animalName = "Chó",
            elementName = "Thổ",
            artworkRes = R.drawable.img_zodiac_modern_10,
            widgetFrames = listOf(
                R.drawable.img_widget_z10_f0, R.drawable.img_widget_z10_f1,
                R.drawable.img_widget_z10_f2, R.drawable.img_widget_z10_f3,
                R.drawable.img_widget_z10_f4, R.drawable.img_widget_z10_f5,
                R.drawable.img_widget_z10_f6, R.drawable.img_widget_z10_f7,
            ),
            edgeBgColor = Color(0xFF221206),
            accentGlow = Color(0xFFFFD87D),
            secondaryGlow = Color(0xFFE89A48),
            scrimTint = Color(0xFF1A0D04),
            focalPoint = Offset(0.78f, 0.34f),
            effectStyle = ModernZodiacEffect.AUTUMN_MAPLE_SWIRL,
        ),
        // 11: Hợi — Lợn (Thủy)
        ZodiacThemeSpec(
            chiIndex = 11,
            chiName = "Hợi",
            animalName = "Lợn",
            elementName = "Thủy",
            artworkRes = R.drawable.img_zodiac_modern_11,
            widgetFrames = listOf(
                R.drawable.img_widget_z11_f0, R.drawable.img_widget_z11_f1,
                R.drawable.img_widget_z11_f2, R.drawable.img_widget_z11_f3,
                R.drawable.img_widget_z11_f4, R.drawable.img_widget_z11_f5,
                R.drawable.img_widget_z11_f6, R.drawable.img_widget_z11_f7,
            ),
            edgeBgColor = Color(0xFF0A1B38),
            accentGlow = Color(0xFFB5E2FF),
            secondaryGlow = Color(0xFFFFF0BD),
            scrimTint = Color(0xFF07142B),
            focalPoint = Offset(0.36f, 0.72f),
            effectStyle = ModernZodiacEffect.SAPPHIRE_LOTUS_POND,
        ),
    )

    fun get(chiIndex: Int): ZodiacThemeSpec {
        val safeIdx = ((chiIndex % 12) + 12) % 12
        return specs[safeIdx]
    }
}

private object ZodiacBitmapCache {
    private val cache = LruCache<Int, Bitmap>(4)

    @Synchronized
    fun get(resId: Int): Bitmap? = cache.get(resId)

    @Synchronized
    fun put(resId: Int, bitmap: Bitmap) {
        if (cache.get(resId) == null) {
            cache.put(resId, bitmap)
        }
    }
}

/**
 * Zero-zoom, full-frame-fitted modern 3D animated zodiac backdrop running at silky 60 FPS.
 * Fits the complete sculpted 3D zodiac subject cleanly inside any banner aspect ratio (with soft
 * feathered studio blending on wide containers so the subject is never cropped), and animates
 * the subject itself naturally via GPU-accelerated 2.5D skeletal mesh deformation.
 */
@Composable
fun ZodiacAnimatedBackdrop(
    chiIndex: Int,
    modifier: Modifier = Modifier,
    scrimAlphaTop: Float = 0.24f,
    scrimAlphaBottom: Float = 0.62f,
    contentDescription: String? = null,
) {
    val safeChi = ((chiIndex % 12) + 12) % 12
    val context = LocalContext.current
    val infiniteTransition = rememberInfiniteTransition(label = "zodiac_subject_motion")

    // 5.2s calm, lifelike anatomical subject loop (natural breathing, reaching & follow-through)
    val actionPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zodiac_action_phase",
    )

    // 14s ambient particle cycle for falling petals, water ripples, and bokeh
    val cycleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zodiac_ambient_cycle",
    )

    // Smooth breathing glow pulse for focal light accents
    val breatheProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zodiac_glow_breathe",
    )

    val particles = remember { buildModernParticleSeeds() }
    val meshPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    }
    val vertsBuffer = remember { FloatArray(ZODIAC_MESH_VERTEX_COUNT * 2) }

    val accessibilityLabel = remember(safeChi, contentDescription) {
        contentDescription ?: "Hoạt ảnh con giáp ${ZodiacThemeRegistry.get(safeChi).animalName}"
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .semantics { this.contentDescription = accessibilityLabel },
    ) {
        Crossfade(
            targetState = safeChi,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            label = "zodiac_modern_crossfade",
            modifier = Modifier.fillMaxSize(),
        ) { targetChi ->
            val spec = remember(targetChi) { ZodiacThemeRegistry.get(targetChi) }
            val cachedBitmap = remember(spec.artworkRes) { ZodiacBitmapCache.get(spec.artworkRes) }
            val bitmap by produceState(initialValue = cachedBitmap, key1 = spec.artworkRes) {
                if (value == null) {
                    val decoded = withContext(Dispatchers.IO) {
                        BitmapFactory.decodeResource(context.resources, spec.artworkRes)
                    }
                    if (decoded != null) {
                        ZodiacBitmapCache.put(spec.artworkRes, decoded)
                        value = decoded
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // 1. Matching deep studio backdrop so wide banners have zero hard borders
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                spec.edgeBgColor.copy(alpha = 0.92f),
                                spec.scrimTint,
                            ),
                            center = Offset(w * 0.56f, h * 0.5f),
                            radius = maxOf(w, h) * 0.82f,
                        )
                    )

                    // 2. Fit the entire 16:9 sculpted 3D subject inside the frame (ZERO zoom, ZERO crop!)
                    val activeBitmap = bitmap
                    if (activeBitmap != null && activeBitmap.width > 0 && activeBitmap.height > 0) {
                        val bmpAspect = activeBitmap.width.toFloat() / activeBitmap.height.toFloat()
                        val boxAspect = if (h > 0f) w / h else bmpAspect

                        val destRect = if (boxAspect >= bmpAspect) {
                            // Wide banner (e.g. Daily/Monthly header): fit 100% of height so full subject shows!
                            val drawH = h
                            val drawW = drawH * bmpAspect
                            // Place gracefully centered-right so left text badges stay crisp & subject shines
                            val extraW = w - drawW
                            val left = extraW * 0.56f
                            Rect(left, 0f, left + drawW, drawH)
                        } else {
                            // Taller/square container (e.g. Compact widget): fit full width nicely centered
                            val drawW = w
                            val drawH = drawW / bmpAspect
                            val top = (h - drawH) * 0.5f
                            Rect(0f, top, drawW, top + drawH)
                        }

                        drawAnimatedZodiacMesh(
                            bitmap = activeBitmap,
                            chiIndex = targetChi,
                            destRect = destRect,
                            actionPhase = actionPhase,
                            vertsBuffer = vertsBuffer,
                            paint = meshPaint,
                        )

                        // Soft studio edge-feathering on left/right when banner is wider than 16:9
                        if (destRect.left > 1f) {
                            val feather = (destRect.width * 0.22f).coerceAtMost(destRect.left + destRect.width * 0.18f)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(spec.edgeBgColor, Color.Transparent),
                                    startX = destRect.left,
                                    endX = destRect.left + feather,
                                ),
                                topLeft = Offset(destRect.left - 1f, 0f),
                                size = Size(feather + 2f, h),
                            )
                        }
                        if (destRect.right < w - 1f) {
                            val feather = (destRect.width * 0.22f).coerceAtMost((w - destRect.right) + destRect.width * 0.18f)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, spec.edgeBgColor),
                                    startX = destRect.right - feather,
                                    endX = destRect.right,
                                ),
                                topLeft = Offset(destRect.right - feather, 0f),
                                size = Size(feather + 2f, h),
                            )
                        }
                    }

                    // 3. Tailored 60 FPS ambient lighting, detaching petals, ripples & bokeh
                    drawModernZodiacOverlay(
                        spec = spec,
                        particles = particles,
                        cycle = cycleProgress,
                        breathe = breatheProgress,
                    )
                }

                // 4. Clean subtle readability scrim for overlaid calendar typography
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to spec.scrimTint.copy(alpha = scrimAlphaTop),
                                    0.50f to spec.scrimTint.copy(alpha = (scrimAlphaTop + scrimAlphaBottom) * 0.26f),
                                    1.0f to spec.scrimTint.copy(alpha = scrimAlphaBottom),
                                )
                            )
                        )
                )
            }
        }
    }
}
