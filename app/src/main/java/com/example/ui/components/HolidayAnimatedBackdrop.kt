package com.example.ui.components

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.HolidayCategory
import com.example.model.HolidayItem

enum class HolidayMotionTheme {
    ARMY_HEROIC_STAR,       // 22/12 QĐND VN, Điện Biên Phủ, Thương binh Liệt sĩ
    CHRISTMAS_WONDER,       // 24/12 & 25/12 Giáng Sinh (Noel)
    NEW_YEAR_FIREWORKS,     // 1/1 Tết Dương lịch, Đêm Giao Thừa
    TET_LANTERN_BLOSSOM,    // Mùng 1–3 Tết Nguyên Đán, Khai Hạ
    WEALTH_GOLD_INGOT,      // Vía Thần Tài, Doanh nhân VN
    KITCHEN_GODS_CARP,      // Ông Công Ông Táo 23 Chạp
    NATIONAL_PRIDE_WAVE,    // 2/9 Quốc khánh, 30/4 Giải phóng, CM Tháng 8, 10/10, 3/2, 19/5, 26/3
    HUNG_KINGS_DRUM,        // Giỗ Tổ Hùng Vương 10/3 ÂL
    MID_AUTUMN_MOON,        // Tết Trung Thu, Rằm tháng Giêng, Hạ Nguyên
    LOTUS_SACRED_BLOOM,     // Lễ Phật Đản, Lễ Vu Lan, Tết Hàn Thực
    ROMANCE_CRYSTAL_HEART,  // Valentine 14/2, Lễ Thất Tịch
    WOMEN_FLORAL_SILK,      // 8/3, 20/10, Ngày của Mẹ, Gia đình VN, 20/11 Nhà giáo
    HALLOWEEN_MYSTIC,       // 31/10 Halloween
    EARTH_CRYSTAL_GLOBE,    // Ngày Trái Đất, Môi trường, Đoan Ngọ, Cơm Mới, Trùng Cửu
    HEALTH_VITALITY_SHIELD, // Thầy thuốc VN, Sức khỏe TG, Người cao tuổi, Ngày của Cha, QT Nam giới
    FESTIVE_JOY_BALLOONS,   // 1/6 Thiếu nhi, Hạnh phúc, Cá tháng 4, Lao động 1/5, Lễ Tạ ơn, Báo chí
}

data class HolidaySceneSpec(
    val theme: HolidayMotionTheme,
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val glowColor: Color,
)

object HolidaySceneRegistry {

    fun resolve(holiday: HolidayItem): HolidaySceneSpec {
        val rawId = holiday.id.lowercase()
        val theme = when {
            rawId.startsWith("vn_peoples_army") ||
                rawId.startsWith("vn_dien_bien_phu") ||
                rawId.startsWith("vn_war_invalids") -> HolidayMotionTheme.ARMY_HEROIC_STAR

            rawId.startsWith("intl_christmas") -> HolidayMotionTheme.CHRISTMAS_WONDER

            rawId.startsWith("solar_new_year") ||
                rawId.startsWith("lunar_giao_thua") -> HolidayMotionTheme.NEW_YEAR_FIREWORKS

            rawId.startsWith("lunar_tet_") ||
                rawId.startsWith("lunar_khai_ha") -> HolidayMotionTheme.TET_LANTERN_BLOSSOM

            rawId.startsWith("lunar_via_than_tai") ||
                rawId.startsWith("vn_entrepreneurs_day") -> HolidayMotionTheme.WEALTH_GOLD_INGOT

            rawId.startsWith("lunar_ong_tao") -> HolidayMotionTheme.KITCHEN_GODS_CARP

            rawId.startsWith("vn_national_day") ||
                rawId.startsWith("vn_reunification") ||
                rawId.startsWith("vn_august_revolution") ||
                rawId.startsWith("vn_hanoi_liberation") ||
                rawId.startsWith("vn_party_day") ||
                rawId.startsWith("vn_uncle_ho_birthday") ||
                rawId.startsWith("vn_youth_union") -> HolidayMotionTheme.NATIONAL_PRIDE_WAVE

            rawId.startsWith("lunar_hung_kings") -> HolidayMotionTheme.HUNG_KINGS_DRUM

            rawId.startsWith("lunar_trung_thu") ||
                rawId.startsWith("lunar_ram_thang_gieng") ||
                rawId.startsWith("lunar_ha_nguyen") -> HolidayMotionTheme.MID_AUTUMN_MOON

            rawId.startsWith("lunar_phat_dan") ||
                rawId.startsWith("lunar_vu_lan") ||
                rawId.startsWith("lunar_han_thuc") -> HolidayMotionTheme.LOTUS_SACRED_BLOOM

            rawId.startsWith("intl_valentine") ||
                rawId.startsWith("lunar_that_tich") -> HolidayMotionTheme.ROMANCE_CRYSTAL_HEART

            rawId.startsWith("intl_womens_day") ||
                rawId.startsWith("vn_womens_day") ||
                rawId.startsWith("intl_mothers_day") ||
                rawId.startsWith("vn_family_day") ||
                rawId.startsWith("vn_teachers_day") -> HolidayMotionTheme.WOMEN_FLORAL_SILK

            rawId.startsWith("intl_halloween") -> HolidayMotionTheme.HALLOWEEN_MYSTIC

            rawId.startsWith("intl_earth_day") ||
                rawId.startsWith("intl_environment_day") ||
                rawId.startsWith("lunar_doan_ngo") ||
                rawId.startsWith("lunar_com_moi") ||
                rawId.startsWith("lunar_trung_cuu") -> HolidayMotionTheme.EARTH_CRYSTAL_GLOBE

            rawId.startsWith("vn_doctors_day") ||
                rawId.startsWith("intl_health_day") ||
                rawId.startsWith("intl_elderly_day") ||
                rawId.startsWith("intl_fathers_day") ||
                rawId.startsWith("intl_mens_day") -> HolidayMotionTheme.HEALTH_VITALITY_SHIELD

            rawId.startsWith("intl_childrens_day") ||
                rawId.startsWith("intl_happiness") ||
                rawId.startsWith("intl_april_fools") ||
                rawId.startsWith("intl_labor_day") ||
                rawId.startsWith("intl_thanksgiving") ||
                rawId.startsWith("vn_press_day") -> HolidayMotionTheme.FESTIVE_JOY_BALLOONS

            else -> when (holiday.category) {
                HolidayCategory.VIETNAM_LUNAR -> HolidayMotionTheme.MID_AUTUMN_MOON
                HolidayCategory.VIETNAM_SOLAR -> HolidayMotionTheme.NATIONAL_PRIDE_WAVE
                HolidayCategory.INTERNATIONAL -> HolidayMotionTheme.FESTIVE_JOY_BALLOONS
            }
        }

        return specFor(theme)
    }

    private fun specFor(theme: HolidayMotionTheme): HolidaySceneSpec = when (theme) {
        HolidayMotionTheme.ARMY_HEROIC_STAR -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF0A241A),
            bgMid = Color(0xFF143824),
            bgEnd = Color(0xFF3E1216),
            accentPrimary = Color(0xFFFFD86B),
            accentSecondary = Color(0xFFE63946),
            glowColor = Color(0xFFFFC145),
        )
        HolidayMotionTheme.CHRISTMAS_WONDER -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF071A2F),
            bgMid = Color(0xFF0E3245),
            bgEnd = Color(0xFF1A4038),
            accentPrimary = Color(0xFF7CF7E4),
            accentSecondary = Color(0xFFFFD97D),
            glowColor = Color(0xFFA8F5FF),
        )
        HolidayMotionTheme.NEW_YEAR_FIREWORKS -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF0A0D28),
            bgMid = Color(0xFF1B194D),
            bgEnd = Color(0xFF381642),
            accentPrimary = Color(0xFFFFDF7A),
            accentSecondary = Color(0xFFFF6B9D),
            glowColor = Color(0xFF7CC6FF),
        )
        HolidayMotionTheme.TET_LANTERN_BLOSSOM -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF470812),
            bgMid = Color(0xFF7C101E),
            bgEnd = Color(0xFF3D0C18),
            accentPrimary = Color(0xFFFFD666),
            accentSecondary = Color(0xFFFFA8C5),
            glowColor = Color(0xFFFFB74D),
        )
        HolidayMotionTheme.WEALTH_GOLD_INGOT -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF3A1208),
            bgMid = Color(0xFF6B240C),
            bgEnd = Color(0xFF2E1607),
            accentPrimary = Color(0xFFFFE066),
            accentSecondary = Color(0xFFFFA938),
            glowColor = Color(0xFFFFE58F),
        )
        HolidayMotionTheme.KITCHEN_GODS_CARP -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF0D233D),
            bgMid = Color(0xFF174561),
            bgEnd = Color(0xFF422217),
            accentPrimary = Color(0xFFFF9A4A),
            accentSecondary = Color(0xFFFFE082),
            glowColor = Color(0xFF72E4FF),
        )
        HolidayMotionTheme.NATIONAL_PRIDE_WAVE -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF540A14),
            bgMid = Color(0xFF941320),
            bgEnd = Color(0xFF400914),
            accentPrimary = Color(0xFFFFDF59),
            accentSecondary = Color(0xFFFF756B),
            glowColor = Color(0xFFFFC947),
        )
        HolidayMotionTheme.HUNG_KINGS_DRUM -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF2B170A),
            bgMid = Color(0xFF563014),
            bgEnd = Color(0xFF2A140B),
            accentPrimary = Color(0xFFF6CB69),
            accentSecondary = Color(0xFFD98B3A),
            glowColor = Color(0xFFFFDE8A),
        )
        HolidayMotionTheme.MID_AUTUMN_MOON -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF0C1538),
            bgMid = Color(0xFF1A2A5E),
            bgEnd = Color(0xFF33204C),
            accentPrimary = Color(0xFFFFE48F),
            accentSecondary = Color(0xFFFF8F6B),
            glowColor = Color(0xFFFFD875),
        )
        HolidayMotionTheme.LOTUS_SACRED_BLOOM -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF1C1030),
            bgMid = Color(0xFF3B1B4A),
            bgEnd = Color(0xFF192440),
            accentPrimary = Color(0xFFFFA6D6),
            accentSecondary = Color(0xFFFFE599),
            glowColor = Color(0xFFFFC2E8),
        )
        HolidayMotionTheme.ROMANCE_CRYSTAL_HEART -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF310B28),
            bgMid = Color(0xFF661647),
            bgEnd = Color(0xFF28123D),
            accentPrimary = Color(0xFFFF6EA8),
            accentSecondary = Color(0xFFFFCFE2),
            glowColor = Color(0xFFFF8BC2),
        )
        HolidayMotionTheme.WOMEN_FLORAL_SILK -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF2D1236),
            bgMid = Color(0xFF5E204E),
            bgEnd = Color(0xFF2A1D47),
            accentPrimary = Color(0xFFFFB2D1),
            accentSecondary = Color(0xFFFFDF9B),
            glowColor = Color(0xFFFF9BC4),
        )
        HolidayMotionTheme.HALLOWEEN_MYSTIC -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF130926),
            bgMid = Color(0xFF2B1247),
            bgEnd = Color(0xFF3D1B0B),
            accentPrimary = Color(0xFFFF9636),
            accentSecondary = Color(0xFFC58BFF),
            glowColor = Color(0xFFFFB04F),
        )
        HolidayMotionTheme.EARTH_CRYSTAL_GLOBE -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF07212E),
            bgMid = Color(0xFF0D444A),
            bgEnd = Color(0xFF0C2A3B),
            accentPrimary = Color(0xFF5EF2C3),
            accentSecondary = Color(0xFF70CFFF),
            glowColor = Color(0xFF8CFFDF),
        )
        HolidayMotionTheme.HEALTH_VITALITY_SHIELD -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF082236),
            bgMid = Color(0xFF0E455C),
            bgEnd = Color(0xFF0A323F),
            accentPrimary = Color(0xFF69F0DF),
            accentSecondary = Color(0xFF9EE4FF),
            glowColor = Color(0xFF7DFFF0),
        )
        HolidayMotionTheme.FESTIVE_JOY_BALLOONS -> HolidaySceneSpec(
            theme = theme,
            bgStart = Color(0xFF121C47),
            bgMid = Color(0xFF282E6B),
            bgEnd = Color(0xFF3F1F5C),
            accentPrimary = Color(0xFFFFD86E),
            accentSecondary = Color(0xFF70E4FF),
            glowColor = Color(0xFFFF88B8),
        )
    }
}

/**
 * Tailored 60 FPS modern 3D animated spatial-glass backdrop rendered specifically for each
 * Vietnamese & International holiday inside the Upcoming Holiday banner.
 */
@Composable
fun HolidayAnimatedBackdrop(
    holiday: HolidayItem,
    modifier: Modifier = Modifier,
) {
    val spec = remember(holiday.id) { HolidaySceneRegistry.resolve(holiday) }
    val infiniteTransition = rememberInfiniteTransition(label = "holiday_3d_scene")

    // Primary smooth continuous motion cycle (8s)
    val motionPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "holiday_motion_phase",
    )

    // Secondary breathing & 3D buoyancy pulse (3.6s reverse)
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "holiday_pulse_phase",
    )

    // Ambient particle / snowfall / sparkle drift cycle (12s)
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "holiday_particle_phase",
    )

    val seeds = remember { buildHolidayParticleSeeds() }

    Box(
        modifier = modifier
            .clipToBounds()
            .semantics {
                this.contentDescription = "Hình nền hiệu ứng 3D động cho sự kiện ${holiday.name}"
            },
    ) {
        Crossfade(
            targetState = spec,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "holiday_scene_crossfade",
            modifier = Modifier.fillMaxSize(),
        ) { activeSpec ->
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawHoliday3DScene(
                        spec = activeSpec,
                        motion = motionPhase,
                        pulse = pulsePhase,
                        particle = particlePhase,
                        seeds = seeds,
                    )
                }

                // Subtle asymmetric readability scrim: darker on left for crisp white title,
                // crystal-clear on mid-right so the 3D animated motif shines vividly.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.56f),
                                    0.46f to Color.Black.copy(alpha = 0.28f),
                                    0.78f to Color.Black.copy(alpha = 0.14f),
                                    1.0f to Color.Black.copy(alpha = 0.26f),
                                ),
                            ),
                        ),
                )
            }
        }
    }
}
