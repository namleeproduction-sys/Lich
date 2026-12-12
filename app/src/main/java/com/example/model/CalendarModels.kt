package com.example.model

import com.example.calendar.VietnameseLunarCalendar

/**
 * Pure Gregorian/Julian solar date backed by Julian Day Numbers for infinite range support
 * across all Android API levels (minSdk 24+) without timezone drift.
 */
data class SolarDate(
    val day: Int,
    val month: Int,
    val year: Int,
) : Comparable<SolarDate> {

    val julianDay: Int
        get() = VietnameseLunarCalendar.jdFromDate(day, month, year)

    /** 0 = Chủ Nhật, 1 = Thứ Hai, ..., 6 = Thứ Bảy */
    val dayOfWeekIndex: Int
        get() = (julianDay + 1) % 7

    /** Monday = 0, ..., Sunday = 6 (for Vietnamese Monday-first calendar grid) */
    val mondayFirstColumn: Int
        get() = (dayOfWeekIndex + 6) % 7

    val isSunday: Boolean
        get() = dayOfWeekIndex == 0

    val isSaturday: Boolean
        get() = dayOfWeekIndex == 6

    val isWeekend: Boolean
        get() = isSunday || isSaturday

    fun plusDays(days: Int): SolarDate =
        VietnameseLunarCalendar.jdToDate(julianDay + days)

    fun daysUntil(other: SolarDate): Int = other.julianDay - this.julianDay

    fun formatDdMmYyyy(): String =
        "%02d/%02d/%04d".format(day, month, year)

    fun formatShortDdMm(): String =
        "%02d/%02d".format(day, month)

    override fun compareTo(other: SolarDate): Int =
        this.julianDay.compareTo(other.julianDay)
}

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
    val julianDay: Int,
) {
    val isMung1: Boolean
        get() = day == 1

    val isRam: Boolean
        get() = day == 15

    fun formatShort(): String = buildString {
        if (day == 1) {
            append("1/")
            append(month)
            if (isLeap) append("N")
        } else {
            append(day)
        }
    }

    fun formatFull(): String = buildString {
        val dayPrefix = if (day <= 10) "Mùng $day" else "Ngày $day"
        append(dayPrefix)
        append(" tháng ")
        append(VietnameseLunarCalendar.getLunarMonthName(month))
        if (isLeap) append(" (Nhuận)")
    }

    fun formatNumeric(): String = buildString {
        append("%02d/%02d".format(day, month))
        if (isLeap) append(" nhuận")
        append("/$year ÂL")
    }
}

enum class HolidayCategory(val label: String) {
    VIETNAM_SOLAR("Lễ Việt Nam"),
    VIETNAM_LUNAR("Âm lịch cổ truyền"),
    INTERNATIONAL("Ngày quốc tế"),
}

data class HolidayItem(
    val id: String,
    val name: String,
    val shortName: String,
    val description: String,
    val category: HolidayCategory,
    val solarDate: SolarDate,
    val lunarDate: LunarDate,
    val isPublicHoliday: Boolean = false,
    val isLunarAnchored: Boolean = false,
)

data class AuspiciousHour(
    val chiName: String,
    val canChiName: String,
    val timeRange: String,
    val isAuspicious: Boolean,
)

enum class DayAuspiciousType(val label: String) {
    HOANG_DAO("Ngày Hoàng Đạo"),
    HAC_DAO("Ngày Hắc Đạo"),
}

data class DayGuidance(
    val starName: String,
    val auspiciousType: DayAuspiciousType,
    val trucName: String,
    val trucMeaning: String,
    val shouldDo: String,
    val shouldAvoid: String,
)

data class FolkQuote(
    val text: String,
    val source: String,
)

data class CalendarDayInfo(
    val solarDate: SolarDate,
    val lunarDate: LunarDate,
    val weekdayName: String,
    val yearCanChi: String,
    val monthCanChi: String,
    val dayCanChi: String,
    val firstHourCanChi: String,
    val zodiacAnimal: String,
    val yearChiIndex: Int,
    val monthChiIndex: Int,
    val dayChiIndex: Int,
    val monthZodiacAnimal: String,
    val dayZodiacAnimal: String,
    val solarTerm: String,
    val dayGuidance: DayGuidance,
    val auspiciousHours: List<AuspiciousHour>,
    val holidays: List<HolidayItem>,
    val folkQuote: FolkQuote,
    val lunarMonthLength: Int,
    val weekOfYear: Int,
) {
    val hasPublicHoliday: Boolean
        get() = holidays.any { it.isPublicHoliday }

    val primaryHoliday: HolidayItem?
        get() = holidays.firstOrNull { it.isPublicHoliday } ?: holidays.firstOrNull()
}

data class MonthGridCell(
    val solarDate: SolarDate,
    val lunarDate: LunarDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isHoangDao: Boolean,
    val hasHoliday: Boolean,
    val hasPublicHoliday: Boolean,
    val primaryHolidayShortName: String?,
)
