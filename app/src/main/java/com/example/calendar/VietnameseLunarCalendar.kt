package com.example.calendar

import com.example.model.AuspiciousHour
import com.example.model.CalendarDayInfo
import com.example.model.DayAuspiciousType
import com.example.model.DayGuidance
import com.example.model.FolkQuote
import com.example.model.LunarDate
import com.example.model.SolarDate
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Infinite Vietnamese Perpetual & Lunar Calendar Engine.
 *
 * Implements Hồ Ngọc Đức's astronomical Vietnamese lunar calendar algorithm based on
 * Jean Meeus's "Astronomical Algorithms", strictly anchored to Vietnam Standard Time (UTC+7).
 * Supports bidirectional Solar <-> Lunar conversion across centuries, Can Chi, 12 Vietnamese
 * Zodiac animals, 24 Tiết Khí (Solar Terms), Giờ Hoàng Đạo, 12 Thần Hoàng/Hắc Đạo, and 12 Trực.
 */
object VietnameseLunarCalendar {

    private const val VIETNAM_TIMEZONE = 7.0

    val THIEN_CAN = listOf(
        "Giáp", "Ất", "Bính", "Đinh", "Mậu",
        "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    )

    val DIA_CHI = listOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ",
        "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    )

    // Authentic Vietnamese zodiac animals (Mão = Mèo, Hợi = Lợn)
    val CON_GIAP = listOf(
        "Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn",
        "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn"
    )

    val WEEKDAY_NAMES = listOf(
        "Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư",
        "Thứ Năm", "Thứ Sáu", "Thứ Bảy"
    )

    val WEEKDAY_SHORT = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    val HOUR_RANGES = listOf(
        "23h–1h", "1h–3h", "3h–5h", "5h–7h",
        "7h–9h", "9h–11h", "11h–13h", "13h–15h",
        "15h–17h", "17h–19h", "19h–21h", "21h–23h"
    )

    // 24 Tiết Khí starting at 0° ecliptic longitude (Xuân Phân) in 15° steps
    private val TIET_KHI = listOf(
        "Xuân Phân", "Thanh Minh", "Cốc Vũ", "Lập Hạ",
        "Tiểu Mãn", "Mang Chủng", "Hạ Chí", "Tiểu Thử",
        "Đại Thử", "Lập Thu", "Xử Thử", "Bạch Lộ",
        "Thu Phân", "Hàn Lộ", "Sương Giáng", "Lập Đông",
        "Tiểu Tuyết", "Đại Tuyết", "Đông Chí", "Tiểu Hàn",
        "Đại Hàn", "Lập Xuân", "Vũ Thủy", "Kinh Trập"
    )

    // 12 Thần Hoàng Đạo / Hắc Đạo
    private val TWELVE_STARS = listOf(
        "Thanh Long" to DayAuspiciousType.HOANG_DAO,
        "Minh Đường" to DayAuspiciousType.HOANG_DAO,
        "Thiên Hình" to DayAuspiciousType.HAC_DAO,
        "Chu Tước" to DayAuspiciousType.HAC_DAO,
        "Kim Quỹ" to DayAuspiciousType.HOANG_DAO,
        "Kim Đường" to DayAuspiciousType.HOANG_DAO,
        "Bạch Hổ" to DayAuspiciousType.HAC_DAO,
        "Ngọc Đường" to DayAuspiciousType.HOANG_DAO,
        "Thiên Lao" to DayAuspiciousType.HAC_DAO,
        "Nguyên Vũ" to DayAuspiciousType.HAC_DAO,
        "Tư Mệnh" to DayAuspiciousType.HOANG_DAO,
        "Câu Trần" to DayAuspiciousType.HAC_DAO,
    )

    private data class TrucInfo(
        val name: String,
        val meaning: String,
        val shouldDo: String,
        val shouldAvoid: String,
    )

    private val TWELVE_TRUC = listOf(
        TrucInfo("Trực Kiến", "Khởi đầu vạn vật", "Xuất hành, khai trương, gặp gỡ đối tác, ký kết việc nhỏ", "Động thổ lớn, an táng, tranh cãi"),
        TrucInfo("Trực Trừ", "Loại bỏ điều cũ, đón mới", "Dọn dẹp, chữa bệnh, giải hạn, kết thúc việc tồn đọng", "Ký hợp đồng lớn, cho vay nợ"),
        TrucInfo("Trực Mãn", "Đầy đủ, viên mãn", "Cưới hỏi, khai trương, nhập trạch, cầu tài, giao dịch", "Kiện tụng, chôn cất, tranh chấp"),
        TrucInfo("Trực Bình", "Cân bằng, ổn định", "Sửa sang nhà cửa, hòa giải, giao lưu, làm việc thiện", "Đào móng lớn, khởi sự mạo hiểm"),
        TrucInfo("Trực Định", "Vững bền, an định", "Đính hôn, ký kết hợp đồng, nhập học, nhận chức, cầu phúc", "Kiện cáo, xuất hành xa đột xuất"),
        TrucInfo("Trực Chấp", "Giữ gìn, bền chặt", "Xây dựng, tuyển dụng, lập kế hoạch, ký biên bản", "Chuyển nhà, xuất kho lớn, di dời"),
        TrucInfo("Trực Phá", "Phá cũ lập mới", "Tháo dỡ công trình cũ, dọn kho, trị bệnh, cải tổ", "Cưới hỏi, khai trương, ký kết lớn"),
        TrucInfo("Trực Nguy", "Cần cẩn trọng, giữ mình", "Cầu an, cúng tế, nghỉ ngơi, kiểm tra tài chính", "Leo cao, đi xa đường thủy, đầu tư rủi ro"),
        TrucInfo("Trực Thành", "Thành công, hanh thông", "Khai trương, cưới hỏi, nhập trạch, ký kết, xuất hành", "Kiện tụng, cãi vã, phá dỡ"),
        TrucInfo("Trực Thu", "Thu hoạch, tích lũy", "Thu nợ, nhập kho, ký gửi tài sản, tổng kết dự án", "Khởi công mới, chữa bệnh nặng"),
        TrucInfo("Trực Khai", "Mở mang, thông suốt", "Khai trương, động thổ, xuất hành, cưới hỏi, nhận việc", "An táng, kiện tụng, việc tối kỵ"),
        TrucInfo("Trực Bế", "Đóng kín, nghỉ dưỡng", "Tu sửa đê điều, đắp nền, học tập, tĩnh tâm dưỡng sức", "Khai trương, xuất hành xa, cưới hỏi"),
    )

    private val FOLK_QUOTES = listOf(
        FolkQuote("Uống nước nhớ nguồn, ăn quả nhớ kẻ trồng cây.", "Tục ngữ Việt Nam"),
        FolkQuote("Có công mài sắt, có ngày nên kim.", "Tục ngữ Việt Nam"),
        FolkQuote("Một cây làm chẳng nên non, ba cây chụm lại nên hòn núi cao.", "Ca dao Việt Nam"),
        FolkQuote("Lá lành đùm lá rách, thương người như thể thương thân.", "Tục ngữ Việt Nam"),
        FolkQuote("Đi một ngày đàng, học một sàng khôn.", "Tục ngữ Việt Nam"),
        FolkQuote("Công cha như núi Thái Sơn, nghĩa mẹ như nước trong nguồn chảy ra.", "Ca dao Việt Nam"),
        FolkQuote("Bầu ơi thương lấy bí cùng, tuy rằng khác giống nhưng chung một giàn.", "Ca dao Việt Nam"),
        FolkQuote("Lời nói chẳng mất tiền mua, lựa lời mà nói cho vừa lòng nhau.", "Ca dao Việt Nam"),
        FolkQuote("Đói cho sạch, rách cho thơm.", "Tục ngữ Việt Nam"),
        FolkQuote("Gần mực thì đen, gần đèn thì rạng.", "Tục ngữ Việt Nam"),
        FolkQuote("Thất bại là mẹ thành công, kiên trì ắt gặt quả ngọt.", "Danh ngôn"),
        FolkQuote("Học ăn, học nói, học gói, học mở.", "Tục ngữ Việt Nam"),
        FolkQuote("Tiên học lễ, hậu học văn.", "Truyền thống Việt Nam"),
        FolkQuote("Chậm mà chắc, bền chí ắt tới đích.", "Tục ngữ Việt Nam"),
        FolkQuote("Tốt gỗ hơn tốt nước sơn, xấu người đẹp nết còn hơn đẹp người.", "Tục ngữ Việt Nam"),
        FolkQuote("Nhiễu điều phủ lấy giá gương, người trong một nước phải thương nhau cùng.", "Ca dao Việt Nam"),
        FolkQuote("Cây ngay không sợ chết đứng.", "Tục ngữ Việt Nam"),
        FolkQuote("Mỗi ngày một niềm vui nhỏ, góp gió thành bão hạnh phúc.", "Châm ngôn sống"),
        FolkQuote("Tâm an vạn sự an, lòng tĩnh trí sáng.", "Triết lý phương Đông"),
        FolkQuote("Thuận vợ thuận chồng, tát biển Đông cũng cạn.", "Tục ngữ Việt Nam"),
        FolkQuote("Ở hiền gặp lành, gieo nhân thiện gặt quả ngọt.", "Tục ngữ Việt Nam"),
        FolkQuote("Hòa khí sinh tài, gia hòa vạn sự hưng.", "Cổ ngữ"),
        FolkQuote("Sống chậm lại, nghĩ khác đi, yêu thương nhiều hơn.", "Châm ngôn sống"),
        FolkQuote("Không thầy đố mày làm nên.", "Tục ngữ Việt Nam"),
        FolkQuote("Cần cù bù thông minh, bền bỉ tạo kỳ tích.", "Tục ngữ Việt Nam"),
        FolkQuote("Anh em như thể tay chân, rách lành đùm bọc dở hay đỡ đần.", "Ca dao Việt Nam"),
        FolkQuote("Mùa xuân là Tết trồng cây, làm cho đất nước càng ngày càng xuân.", "Hồ Chí Minh"),
        FolkQuote("Dù ai đi ngược về xuôi, nhớ ngày Giỗ Tổ mùng mười tháng ba.", "Ca dao Việt Nam"),
        FolkQuote("Thời gian là vàng bạc, trân quý từng phút giây hiện tại.", "Danh ngôn"),
        FolkQuote("Năng nhặt chặt bị, kiến tha lâu cũng đầy tổ.", "Tục ngữ Việt Nam"),
        FolkQuote("Trăm hay không bằng tay quen.", "Tục ngữ Việt Nam"),
    )

    fun todayVietnam(): SolarDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        return SolarDate(
            day = cal.get(Calendar.DAY_OF_MONTH),
            month = cal.get(Calendar.MONTH) + 1,
            year = cal.get(Calendar.YEAR),
        )
    }

    fun daysInSolarMonth(month: Int, year: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isSolarLeapYear(year)) 29 else 28
            else -> 30
        }
    }

    fun isSolarLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    /**
     * Compute Julian Day Number from Gregorian/Julian date (dd/mm/yyyy).
     */
    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /**
     * Convert Julian Day Number back to Gregorian/Julian SolarDate.
     */
    fun jdToDate(jd: Int): SolarDate {
        val b: Int
        val c: Int
        if (jd > 2299160) {
            val a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        return SolarDate(day = day, month = month, year = year)
    }

    /**
     * Compute the time of the k-th new moon after the new moon of 1/1/1900 13:52 UCT
     * (measured as a Julian day number).
     */
    private fun newMoon(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = when {
            t < -11 -> 0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
            else -> -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + c1 - deltaT
    }

    /**
     * Compute the longitude of the sun at any Julian day number (in radians, [0, 2*PI)).
     */
    private fun sunLongitudeRadians(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * floor(l / (PI * 2))
        return l
    }

    /**
     * Compute sun longitude sector (0..11) at midnight local time of dayNumber.
     */
    private fun getSunLongitudeSector(dayNumber: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        return floor(sunLongitudeRadians(dayNumber - 0.5 - timeZone / 24.0) / PI * 6.0).toInt()
    }

    /**
     * Compute the day of the k-th new moon in local timezone (UTC+7 for Vietnam).
     */
    private fun getNewMoonDay(k: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        return floor(newMoon(k) + 0.5 + timeZone / 24.0).toInt()
    }

    /**
     * Find the day that starts lunar month 11 of the given year (contains Winter Solstice).
     */
    private fun getLunarMonth11(yy: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitudeSector(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    /**
     * Find the index of the leap month after the month starting on the day a11.
     */
    private fun getLeapMonthOffset(a11: Int, timeZone: Double = VIETNAM_TIMEZONE): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    /**
     * Convert Gregorian/Julian solar date to exact Vietnamese Lunar date (UTC+7).
     */
    fun solarToLunar(
        dd: Int,
        mm: Int,
        yy: Int,
        timeZone: Double = VIETNAM_TIMEZONE,
    ): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, timeZone)
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, timeZone)
        }
        var a11 = getLunarMonth11(yy, timeZone)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, timeZone)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, timeZone)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            return LunarDate(
                day = lunarDay,
                month = lunarMonth,
                year = lunarYear - 1,
                isLeap = lunarLeap,
                julianDay = dayNumber,
            )
        }
        return LunarDate(
            day = lunarDay,
            month = lunarMonth,
            year = lunarYear,
            isLeap = lunarLeap,
            julianDay = dayNumber,
        )
    }

    fun solarToLunar(solarDate: SolarDate): LunarDate =
        solarToLunar(solarDate.day, solarDate.month, solarDate.year)

    /**
     * Convert a Vietnamese Lunar date back to Solar date (UTC+7).
     * Returns null only if an invalid leap month is requested for a year without that leap month.
     */
    fun lunarToSolar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        isLeap: Boolean,
        timeZone: Double = VIETNAM_TIMEZONE,
    ): SolarDate? {
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, timeZone)
            b11 = getLunarMonth11(lunarYear, timeZone)
        } else {
            a11 = getLunarMonth11(lunarYear, timeZone)
            b11 = getLunarMonth11(lunarYear + 1, timeZone)
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) {
                leapMonth += 12
            }
            if (isLeap && lunarMonth != leapMonth) {
                return null
            } else if (isLeap || off >= leapOff) {
                off += 1
            }
        } else if (isLeap) {
            return null
        }
        val monthStart = getNewMoonDay(k + off, timeZone)
        val nextMonthStart = getNewMoonDay(k + off + 1, timeZone)
        val maxDaysInLunarMonth = nextMonthStart - monthStart
        if (lunarDay < 1 || lunarDay > maxDaysInLunarMonth) {
            return null
        }
        return jdToDate(monthStart + lunarDay - 1)
    }

    /**
     * Returns the leap lunar month (1..12) for the given lunar year, or null if not a leap year.
     */
    fun getLeapMonthForLunarYear(lunarYear: Int): Int? {
        val a11Prev = getLunarMonth11(lunarYear - 1, VIETNAM_TIMEZONE)
        val b11Curr = getLunarMonth11(lunarYear, VIETNAM_TIMEZONE)
        if (b11Curr - a11Prev > 365) {
            val leapOff = getLeapMonthOffset(a11Prev, VIETNAM_TIMEZONE)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (leapMonth in 1..10) return leapMonth
        }
        val a11Curr = b11Curr
        val b11Next = getLunarMonth11(lunarYear + 1, VIETNAM_TIMEZONE)
        if (b11Next - a11Curr > 365) {
            val leapOff = getLeapMonthOffset(a11Curr, VIETNAM_TIMEZONE)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (leapMonth in 11..12) return leapMonth
        }
        return null
    }

    /**
     * Returns how many days (29 or 30) exist in the given lunar month of a lunar year.
     */
    fun getLunarMonthLength(lunarMonth: Int, lunarYear: Int, isLeap: Boolean): Int {
        val start = lunarToSolar(1, lunarMonth, lunarYear, isLeap) ?: return 29
        val day30 = lunarToSolar(30, lunarMonth, lunarYear, isLeap)
        return if (day30 != null && day30.julianDay - start.julianDay == 29) 30 else 29
    }

    fun getLunarMonthName(month: Int): String = when (month) {
        1 -> "Giêng"
        12 -> "Chạp"
        else -> month.toString()
    }

    fun getYearChiIndex(lunarYear: Int): Int =
        ((lunarYear + 8) % 12 + 12) % 12

    fun getYearCanChi(lunarYear: Int): String {
        val can = THIEN_CAN[((lunarYear + 6) % 10 + 10) % 10]
        val chi = DIA_CHI[getYearChiIndex(lunarYear)]
        return "$can $chi"
    }

    fun getZodiacAnimal(lunarYear: Int): String =
        CON_GIAP[getYearChiIndex(lunarYear)]

    fun getZodiacAnimalForChi(chiIndex: Int): String =
        CON_GIAP[((chiIndex % 12) + 12) % 12]

    fun getMonthChiIndex(lunarMonth: Int): Int =
        ((lunarMonth + 1) % 12 + 12) % 12

    fun getMonthCanChi(lunarMonth: Int, lunarYear: Int): String {
        val canIndex = ((lunarYear * 12 + lunarMonth + 3) % 10 + 10) % 10
        val chiIndex = getMonthChiIndex(lunarMonth)
        return "${THIEN_CAN[canIndex]} ${DIA_CHI[chiIndex]}"
    }

    fun getDayCanIndex(jd: Int): Int = ((jd + 9) % 10 + 10) % 10

    fun getDayChiIndex(jd: Int): Int = ((jd + 1) % 12 + 12) % 12

    fun getDayCanChi(jd: Int): String =
        "${THIEN_CAN[getDayCanIndex(jd)]} ${DIA_CHI[getDayChiIndex(jd)]}"

    fun getFirstHourCanChi(jd: Int): String {
        val dayCan = getDayCanIndex(jd)
        val firstHourCan = (dayCan % 5) * 2
        return "${THIEN_CAN[firstHourCan]} Tý"
    }

    fun getSolarTerm(jd: Int): String {
        // Compute solar longitude at noon Vietnam time on this day
        val lonRad = sunLongitudeRadians(jd - VIETNAM_TIMEZONE / 24.0)
        val index = floor(lonRad / PI * 12.0).toInt().coerceIn(0, 23)
        return TIET_KHI[index]
    }

    fun getDayGuidance(jd: Int, lunarMonth: Int): DayGuidance {
        val dayChi = getDayChiIndex(jd)
        val startChi = ((lunarMonth - 1) % 6) * 2
        val starIndex = (dayChi - startChi + 12) % 12
        val (starName, auspiciousType) = TWELVE_STARS[starIndex]

        val monthChi = (lunarMonth + 1) % 12
        val trucIndex = (dayChi - monthChi + 12) % 12
        val truc = TWELVE_TRUC[trucIndex]

        return DayGuidance(
            starName = starName,
            auspiciousType = auspiciousType,
            trucName = truc.name,
            trucMeaning = truc.meaning,
            shouldDo = truc.shouldDo,
            shouldAvoid = truc.shouldAvoid,
        )
    }

    fun isHoangDaoDay(jd: Int, lunarMonth: Int): Boolean {
        val dayChi = getDayChiIndex(jd)
        val startChi = ((lunarMonth - 1) % 6) * 2
        val starIndex = (dayChi - startChi + 12) % 12
        return TWELVE_STARS[starIndex].second == DayAuspiciousType.HOANG_DAO
    }

    fun getAuspiciousHours(jd: Int): List<AuspiciousHour> {
        val dayCan = getDayCanIndex(jd)
        val dayChi = getDayChiIndex(jd)
        val firstHourCan = (dayCan % 5) * 2

        val auspiciousChiSet = when (dayChi % 6) {
            0 -> setOf(0, 1, 3, 6, 8, 9)      // Tý, Ngọ
            1 -> setOf(2, 3, 5, 8, 10, 11)    // Sửu, Mùi
            2 -> setOf(0, 1, 4, 5, 7, 10)     // Dần, Thân
            3 -> setOf(0, 2, 3, 6, 7, 9)      // Mão, Dậu
            4 -> setOf(2, 4, 5, 8, 9, 11)     // Thìn, Tuất
            else -> setOf(1, 4, 6, 7, 10, 11) // Tỵ, Hợi
        }

        return (0 until 12).map { chiIdx ->
            val hourCan = (firstHourCan + chiIdx) % 10
            AuspiciousHour(
                chiName = DIA_CHI[chiIdx],
                canChiName = "${THIEN_CAN[hourCan]} ${DIA_CHI[chiIdx]}",
                timeRange = HOUR_RANGES[chiIdx],
                isAuspicious = chiIdx in auspiciousChiSet,
            )
        }
    }

    fun getWeekOfYear(solarDate: SolarDate): Int {
        val jan1Jd = jdFromDate(1, 1, solarDate.year)
        val dayOfYear = solarDate.julianDay - jan1Jd
        val jan1MondayCol = ((jan1Jd + 1) % 7 + 6) % 7
        return (dayOfYear + jan1MondayCol) / 7 + 1
    }

    fun getFolkQuote(jd: Int): FolkQuote {
        val idx = ((jd % FOLK_QUOTES.size) + FOLK_QUOTES.size) % FOLK_QUOTES.size
        return FOLK_QUOTES[idx]
    }

    fun getFullDayInfo(solarDate: SolarDate): CalendarDayInfo {
        val jd = solarDate.julianDay
        val lunar = solarToLunar(solarDate)
        val guidance = getDayGuidance(jd, lunar.month)
        val hours = getAuspiciousHours(jd)
        val holidays = VietnameseHolidayRepository.getHolidaysForDate(solarDate, lunar)
        val monthLength = getLunarMonthLength(lunar.month, lunar.year, lunar.isLeap)
        val yearChi = getYearChiIndex(lunar.year)
        val monthChi = getMonthChiIndex(lunar.month)
        val dayChi = getDayChiIndex(jd)
        return CalendarDayInfo(
            solarDate = solarDate,
            lunarDate = lunar,
            weekdayName = WEEKDAY_NAMES[solarDate.dayOfWeekIndex],
            yearCanChi = getYearCanChi(lunar.year),
            monthCanChi = getMonthCanChi(lunar.month, lunar.year),
            dayCanChi = getDayCanChi(jd),
            firstHourCanChi = getFirstHourCanChi(jd),
            zodiacAnimal = CON_GIAP[yearChi],
            yearChiIndex = yearChi,
            monthChiIndex = monthChi,
            dayChiIndex = dayChi,
            monthZodiacAnimal = CON_GIAP[monthChi],
            dayZodiacAnimal = CON_GIAP[dayChi],
            solarTerm = getSolarTerm(jd),
            dayGuidance = guidance,
            auspiciousHours = hours,
            holidays = holidays,
            folkQuote = getFolkQuote(jd),
            lunarMonthLength = monthLength,
            weekOfYear = getWeekOfYear(solarDate),
        )
    }
}
