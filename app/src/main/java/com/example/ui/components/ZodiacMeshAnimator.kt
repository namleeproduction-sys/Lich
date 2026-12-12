package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

internal const val ZODIAC_MESH_COLS = 28
internal const val ZODIAC_MESH_ROWS = 18
internal const val ZODIAC_MESH_VERTEX_COUNT = (ZODIAC_MESH_COLS + 1) * (ZODIAC_MESH_ROWS + 1)

/**
 * Represents a true anatomical joint transform in normalized bitmap coordinates (0..1).
 * Uses rigid-body 2D rotation around a real anatomical pivot ([pivotU], [pivotV]) combined with
 * subtle organic breathing translation so limbs, heads, tails, and fruits preserve their exact
 * solid 3D volume and proportions instead of rubbery stretching.
 */
private data class JointRig(
    val cx: Float,
    val cy: Float,
    val sx: Float,
    val sy: Float,
    val pivotU: Float,
    val pivotV: Float,
    val angleRad: Float,
    val tx: Float = 0f,
    val ty: Float = 0f,
)

/**
 * Renders silky 60 FPS natural 2.5D skeletal motion directly onto the sculpted 3D zodiac artwork
 * using GPU-accelerated [android.graphics.Canvas.drawBitmapMesh].
 *
 * Key motion-design principles applied:
 * 1. Rigid joint-pivot rotations preserve solid 3D sculpture proportions (no jelly warping).
 * 2. Overlapping action & follow-through phase delays make secondary elements (e.g. peach branch,
 *    tails, plumes) react naturally after primary body motion.
 * 3. Asymmetric organic breath curves avoid robotic sine-wave cadence.
 * 4. Perimeter vertices are smoothly pinned to zero displacement: ZERO zoom and ZERO border pull.
 */
internal fun DrawScope.drawAnimatedZodiacMesh(
    bitmap: Bitmap,
    chiIndex: Int,
    destRect: Rect,
    actionPhase: Float,
    vertsBuffer: FloatArray,
    paint: Paint,
) {
    val safeChi = ((chiIndex % 12) + 12) % 12
    val w = destRect.width
    val h = destRect.height
    val left = destRect.left
    val top = destRect.top
    val aspect = if (h > 0f) w / h else (16f / 9f)

    val ang = actionPhase * 2f * PI.toFloat()
    val rigs = buildAnatomicalRigs(safeChi, actionPhase, ang)

    var idx = 0
    for (row in 0..ZODIAC_MESH_ROWS) {
        val v = row / ZODIAC_MESH_ROWS.toFloat()
        val isBorderY = row == 0 || row == ZODIAC_MESH_ROWS
        val edgeY = sin(v * PI.toFloat()).let { it * it }

        for (col in 0..ZODIAC_MESH_COLS) {
            val u = col / ZODIAC_MESH_COLS.toFloat()
            val isBorderX = col == 0 || col == ZODIAC_MESH_COLS
            val edgeX = sin(u * PI.toFloat()).let { it * it }

            var du = 0f
            var dv = 0f

            if (!isBorderX && !isBorderY) {
                val borderPin = (edgeX * edgeY * 4.5f).coerceIn(0f, 1f)

                for (rig in rigs) {
                    val rx = (u - rig.cx) / rig.sx
                    val ry = (v - rig.cy) / rig.sy
                    val d2 = rx * rx + ry * ry
                    if (d2 < 8.5f) {
                        val weight = exp(-0.5f * d2)
                        var localDu = rig.tx
                        var localDv = rig.ty

                        if (rig.angleRad != 0f) {
                            // Aspect-corrected true rigid 2D rotation around anatomical joint pivot
                            val relX = (u - rig.pivotU) * aspect
                            val relY = v - rig.pivotV
                            val cosA = cos(rig.angleRad)
                            val sinA = sin(rig.angleRad)
                            val rotX = relX * cosA - relY * sinA
                            val rotY = relX * sinA + relY * cosA
                            localDu += (rotX - relX) / aspect
                            localDv += (rotY - relY)
                        }

                        du += localDu * weight
                        dv += localDv * weight
                    }
                }

                // Subtle, physically grounded continuous environmental waves
                when (safeChi) {
                    0 -> { // Tý: liquid-glass moonlight water shimmer across lower surface
                        if (v > 0.62f) {
                            val fade = ((v - 0.62f) / 0.32f).coerceIn(0f, 1f)
                            du += sin(u * 11f - ang) * 0.009f * fade
                            dv += cos(u * 9f - ang) * 0.006f * fade
                        }
                    }
                    1 -> { // Sửu: gentle breeze wave rippling through golden wheat field
                        if (v > 0.56f) {
                            val fade = ((v - 0.56f) / 0.38f).coerceIn(0f, 1f)
                            du += sin(u * 10f + ang) * 0.013f * fade
                        }
                    }
                    4 -> { // Thìn: graceful subtle traveling wave along the sculpted dragon coils
                        val mx = (u - 0.50f) / 0.34f
                        val my = (v - 0.48f) / 0.32f
                        val mask = exp(-0.5f * (mx * mx + my * my))
                        dv += sin(u * 6.5f - ang) * 0.018f * mask
                        du += cos(v * 5.5f - ang) * 0.008f * mask
                    }
                    5 -> { // Tỵ: poised, smooth serpent S-curve gliding wave
                        val mx = (u - 0.50f) / 0.28f
                        val my = (v - 0.52f) / 0.36f
                        val mask = exp(-0.5f * (mx * mx + my * my))
                        du += sin(v * 7.5f - ang) * 0.020f * mask
                    }
                    11 -> { // Hợi: gentle crystal-sapphire pond shimmer
                        if (v > 0.65f) {
                            val fade = ((v - 0.65f) / 0.30f).coerceIn(0f, 1f)
                            du += sin(u * 10f - ang) * 0.008f * fade
                            dv += cos(u * 8f - ang) * 0.006f * fade
                        }
                    }
                }

                du *= borderPin
                dv *= borderPin
            }

            vertsBuffer[idx++] = left + (u + du) * w
            vertsBuffer[idx++] = top + (v + dv) * h
        }
    }

    drawContext.canvas.nativeCanvas.drawBitmapMesh(
        bitmap,
        ZODIAC_MESH_COLS,
        ZODIAC_MESH_ROWS,
        vertsBuffer,
        0,
        null,
        0,
        paint,
    )
}

/**
 * Builds anatomically faithful joint-pivot motion rigs for each of the 12 zodiacs.
 * Every rotation uses a real anatomical pivot (shoulder, neck, tail base, stem anchor) and
 * natural phase-delayed follow-through so subjects feel alive, calm, and cohesive.
 */
private fun buildAnatomicalRigs(chi: Int, p: Float, ang: Float): List<JointRig> {
    // Organic asymmetric breathing curve: smooth inhale, relaxed exhale
    val breath = organicBreath(p)
    // Secondary harmonic sway (non-robotic organic rhythm)
    val softWave = sin(ang) * 0.72f + sin(ang * 2f + 0.9f) * 0.28f
    val delayedWave = sin(ang - 0.65f) * 0.75f + sin(ang * 2f + 0.25f) * 0.25f

    return when (chi) {
        // 0: Tý (Chuột nâng ngọc trên sóng pha lê)
        0 -> listOf(
            // Forearms & luminous pearl pivoting gently from chest joint
            JointRig(
                cx = 0.61f, cy = 0.33f, sx = 0.10f, sy = 0.14f,
                pivotU = 0.52f, pivotV = 0.44f,
                angleRad = deg(-4.8f * breath),
                ty = -0.008f * breath,
            ),
            // Head & golden ear tilting warmly admiring the pearl (slight follow-through)
            JointRig(
                cx = 0.49f, cy = 0.31f, sx = 0.11f, sy = 0.13f,
                pivotU = 0.49f, pivotV = 0.44f,
                angleRad = deg(3.4f * delayedWave),
            ),
            // Curved sculpted tail flexing smoothly from base
            JointRig(
                cx = 0.29f, cy = 0.46f, sx = 0.08f, sy = 0.20f,
                pivotU = 0.35f, pivotV = 0.76f,
                angleRad = deg(6.2f * softWave),
            ),
        )

        // 1: Sửu (Trâu cúi đầu thanh thản trên đồng lúa vàng)
        1 -> listOf(
            // Head & curved horns pivoting smoothly from neck joint in calm grazing nod
            JointRig(
                cx = 0.59f, cy = 0.45f, sx = 0.15f, sy = 0.17f,
                pivotU = 0.47f, pivotV = 0.45f,
                angleRad = deg(5.6f * breath),
            ),
            // Subtle torso inhale/exhale
            JointRig(
                cx = 0.38f, cy = 0.48f, sx = 0.15f, sy = 0.16f,
                pivotU = 0.38f, pivotV = 0.68f,
                angleRad = 0f,
                ty = -0.009f * breath,
            ),
        )

        // 2: Dần (Hổ oai phong bước đi uyển chuyển trong rừng trúc)
        2 -> listOf(
            // Head & proud chest breathing with poised feline stillness & stride
            JointRig(
                cx = 0.57f, cy = 0.41f, sx = 0.14f, sy = 0.16f,
                pivotU = 0.46f, pivotV = 0.52f,
                angleRad = deg(-3.2f * breath),
                tx = 0.008f * breath,
                ty = -0.008f * breath,
            ),
            // Front paw stepping subtly forward/back around shoulder pivot
            JointRig(
                cx = 0.63f, cy = 0.72f, sx = 0.11f, sy = 0.14f,
                pivotU = 0.58f, pivotV = 0.54f,
                angleRad = deg(5.2f * sin(ang)),
            ),
            // Tail curving fluidly from rump pivot
            JointRig(
                cx = 0.21f, cy = 0.50f, sx = 0.09f, sy = 0.17f,
                pivotU = 0.30f, pivotV = 0.60f,
                angleRad = deg(7.2f * delayedWave),
            ),
        )

        // 3: Mão (Mèo ngồi mây ngọc khẽ vươn tay vờn hoa đào)
        3 -> listOf(
            // Playful front paw pivoting cleanly from shoulder joint to tap floating petals
            JointRig(
                cx = 0.42f, cy = 0.34f, sx = 0.10f, sy = 0.14f,
                pivotU = 0.50f, pivotV = 0.46f,
                angleRad = deg(7.5f * breath),
            ),
            // Head & ears tilting curiously following the paw & blossoms
            JointRig(
                cx = 0.54f, cy = 0.29f, sx = 0.11f, sy = 0.13f,
                pivotU = 0.54f, pivotV = 0.41f,
                angleRad = deg(-4.0f * delayedWave),
            ),
            // Sculpted tail swishing gracefully from base
            JointRig(
                cx = 0.74f, cy = 0.62f, sx = 0.10f, sy = 0.16f,
                pivotU = 0.64f, pivotV = 0.74f,
                angleRad = deg(6.5f * softWave),
            ),
        )

        // 4: Thìn (Rồng uy nghi uốn lượn vờn châu ngọc)
        4 -> listOf(
            // Dragon head & whiskers weaving smoothly around neck pivot
            JointRig(
                cx = 0.62f, cy = 0.36f, sx = 0.12f, sy = 0.14f,
                pivotU = 0.54f, pivotV = 0.44f,
                angleRad = deg(3.8f * softWave),
                ty = -0.008f * breath,
            ),
            // Glowing Flaming Pearl levitating gently in circular equilibrium
            JointRig(
                cx = 0.78f, cy = 0.55f, sx = 0.09f, sy = 0.12f,
                pivotU = 0.78f, pivotV = 0.55f,
                angleRad = 0f,
                tx = cos(ang) * 0.007f,
                ty = sin(ang) * 0.014f,
            ),
        )

        // 5: Tỵ (Rắn vàng thanh thoát uốn lượn bên hoa sen)
        5 -> listOf(
            // Poised serpent head swaying smoothly on neck pivot
            JointRig(
                cx = 0.48f, cy = 0.24f, sx = 0.11f, sy = 0.13f,
                pivotU = 0.49f, pivotV = 0.36f,
                angleRad = deg(5.0f * softWave),
            ),
        )

        // 6: Ngọ (Ngựa phi thanh thoát qua dải mây hoàng hôn)
        6 -> listOf(
            // Chest & proud head surging smoothly around mid-torso center of mass
            JointRig(
                cx = 0.56f, cy = 0.35f, sx = 0.15f, sy = 0.17f,
                pivotU = 0.46f, pivotV = 0.50f,
                angleRad = deg(-4.6f * sin(ang)),
                ty = -0.012f * sin(ang),
            ),
            // Forelegs striding rhythmically around shoulder pivot
            JointRig(
                cx = 0.68f, cy = 0.64f, sx = 0.12f, sy = 0.15f,
                pivotU = 0.58f, pivotV = 0.50f,
                angleRad = deg(-7.2f * cos(ang)),
            ),
            // Hindquarters & flowing tail rocking cleanly in counter-phase
            JointRig(
                cx = 0.28f, cy = 0.56f, sx = 0.14f, sy = 0.18f,
                pivotU = 0.42f, pivotV = 0.52f,
                angleRad = deg(4.8f * sin(ang - 0.5f)),
            ),
        )

        // 7: Mùi (Dê dịu dàng cúi đầu gặm hoa vàng)
        7 -> listOf(
            // Head & neck pivoting naturally from shoulder to nibble glowing blossoms
            JointRig(
                cx = 0.36f, cy = 0.38f, sx = 0.13f, sy = 0.16f,
                pivotU = 0.46f, pivotV = 0.45f,
                angleRad = deg(-5.8f * breath),
            ),
            // Subtle calm body breath
            JointRig(
                cx = 0.56f, cy = 0.50f, sx = 0.15f, sy = 0.15f,
                pivotU = 0.56f, pivotV = 0.68f,
                angleRad = 0f,
                ty = -0.007f * breath,
            ),
        )

        // 8: Thân (Khỉ hái đào — TRUE ANATOMICAL 5-JOINT NATURAL MOTION!)
        // Every single limb rotates rigidly around its real joint pivot with natural
        // follow-through timing so the monkey, peach, and bough feel genuinely alive!
        8 -> {
            // Smooth natural reach-touch-settle cycle (0..1):
            // 0.00..0.42 -> Monkey leans gently & pivots arm UP to tenderly cradle the glowing peach
            // 0.42..0.68 -> Softly tugs peach downward on its stem (peach swings like a real pendulum!)
            // 0.68..1.00 -> Relaxes arm gracefully while peach & blossom bough gently rebound
            val armAngleDeg: Float
            val peachSwingDeg: Float
            val peachDipY: Float
            val headTiltDeg: Float
            val torsoLiftY: Float

            when {
                p < 0.42f -> {
                    val e = easeInOut(p / 0.42f)
                    armAngleDeg = -5.4f * e
                    peachSwingDeg = -1.2f * e
                    peachDipY = -0.004f * e
                    headTiltDeg = -3.8f * e
                    torsoLiftY = -0.008f * e
                }
                p < 0.68f -> {
                    val e = easeInOut((p - 0.42f) / 0.26f)
                    armAngleDeg = -5.4f + 9.2f * e
                    peachSwingDeg = -1.2f + 6.4f * e
                    peachDipY = -0.004f + 0.022f * e
                    headTiltDeg = -3.8f + 5.4f * e
                    torsoLiftY = -0.008f + 0.012f * e
                }
                else -> {
                    val t = (p - 0.68f) / 0.32f
                    val e = easeInOut(t)
                    // Elastic natural stem rebound after monkey lets go!
                    val rebound = sin(t * 2f * PI.toFloat()) * (1f - t)
                    armAngleDeg = 3.8f * (1f - e)
                    peachSwingDeg = 5.2f * (1f - e) - 2.6f * rebound
                    peachDipY = 0.018f * (1f - e) - 0.007f * rebound
                    headTiltDeg = 1.6f * (1f - e)
                    torsoLiftY = 0.004f * (1f - e)
                }
            }

            listOf(
                // 1. Reaching arm rotating rigidly around shoulder pivot (0.45, 0.50) — preserves arm shape!
                JointRig(
                    cx = 0.55f, cy = 0.41f, sx = 0.11f, sy = 0.14f,
                    pivotU = 0.45f, pivotV = 0.50f,
                    angleRad = deg(armAngleDeg),
                ),
                // 2. Glowing glass peach swinging naturally as a pendulum from its stem (0.68, 0.16) — stays perfectly round!
                JointRig(
                    cx = 0.68f, cy = 0.27f, sx = 0.09f, sy = 0.12f,
                    pivotU = 0.68f, pivotV = 0.16f,
                    angleRad = deg(peachSwingDeg),
                    ty = peachDipY,
                ),
                // 3. Upper blossom bough bending gently from its right-edge branch anchor (0.95, 0.08)
                JointRig(
                    cx = 0.79f, cy = 0.14f, sx = 0.15f, sy = 0.10f,
                    pivotU = 0.96f, pivotV = 0.08f,
                    angleRad = deg(-peachSwingDeg * 0.42f + sin(ang) * 1.4f),
                ),
                // 4. Monkey head & upper torso breathing & gazing warmly toward the peach around neck/hip pivot
                JointRig(
                    cx = 0.41f, cy = 0.43f, sx = 0.11f, sy = 0.16f,
                    pivotU = 0.42f, pivotV = 0.54f,
                    angleRad = deg(headTiltDeg),
                    ty = torsoLiftY,
                ),
                // 5. Curly golden tail swaying organically from tail base (0.33, 0.80) on independent harmonic rhythm!
                JointRig(
                    cx = 0.21f, cy = 0.54f, sx = 0.09f, sy = 0.21f,
                    pivotU = 0.33f, pivotV = 0.80f,
                    angleRad = deg(7.8f * softWave),
                ),
            )
        }

        // 9: Dậu (Gà vươn cổ kiêu hãnh gáy đón bình minh)
        9 -> listOf(
            // Neck, head & crimson comb lifting proudly around chest pivot
            JointRig(
                cx = 0.44f, cy = 0.28f, sx = 0.11f, sy = 0.15f,
                pivotU = 0.49f, pivotV = 0.45f,
                angleRad = deg(-5.8f * breath),
                ty = -0.008f * breath,
            ),
            // Sculpted layered glass tail plumes fanning gracefully from tail root
            JointRig(
                cx = 0.69f, cy = 0.48f, sx = 0.14f, sy = 0.20f,
                pivotU = 0.57f, pivotV = 0.56f,
                angleRad = deg(5.6f * delayedWave),
            ),
        )

        // 10: Tuất (Chó vui tươi nhảy vờn lá thu)
        10 -> listOf(
            // Buoyant mid-air playful spring
            JointRig(
                cx = 0.49f, cy = 0.48f, sx = 0.18f, sy = 0.19f,
                pivotU = 0.48f, pivotV = 0.54f,
                angleRad = deg(-3.2f * breath),
                ty = -0.016f * breath,
            ),
            // Eager head & front paws reaching toward swirling autumn leaves
            JointRig(
                cx = 0.64f, cy = 0.44f, sx = 0.11f, sy = 0.14f,
                pivotU = 0.56f, pivotV = 0.48f,
                angleRad = deg(-4.8f * breath),
            ),
            // Happy rapid tail wag from base (2x cheerful rhythm!)
            JointRig(
                cx = 0.23f, cy = 0.44f, sx = 0.09f, sy = 0.15f,
                pivotU = 0.32f, pivotV = 0.54f,
                angleRad = deg(8.6f * sin(ang * 2f)),
            ),
        )

        // 11: Hợi (Lợn an nhiên nô đùa bên hồ sen ánh trăng)
        else -> listOf(
            // Gentle buoyant rocking & warm nod toward the glowing glass lotus
            JointRig(
                cx = 0.58f, cy = 0.46f, sx = 0.16f, sy = 0.18f,
                pivotU = 0.58f, pivotV = 0.62f,
                angleRad = deg(-3.6f * softWave),
                ty = 0.012f * sin(ang),
            ),
            // Translucent glass lotus gently bobbing on the moonlight ripples
            JointRig(
                cx = 0.35f, cy = 0.72f, sx = 0.10f, sy = 0.10f,
                pivotU = 0.35f, pivotV = 0.78f,
                angleRad = deg(2.6f * delayedWave),
                ty = -0.010f * sin(ang - 0.7f),
            ),
        )
    }
}

private fun deg(degrees: Float): Float = degrees * (PI.toFloat() / 180f)

private fun easeInOut(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return 0.5f - 0.5f * cos(c * PI.toFloat())
}

/**
 * Natural asymmetric living breath curve (0..1 -> -1..+1):
 * rises smoothly on a slightly brisker inhale, then eases calmly on a longer relaxed exhale.
 */
private fun organicBreath(p: Float): Float {
    val t = ((p % 1f) + 1f) % 1f
    val shaped = if (t < 0.42f) {
        easeInOut(t / 0.42f)
    } else {
        1f - easeInOut((t - 0.42f) / 0.58f)
    }
    return shaped * 2f - 1f
}
