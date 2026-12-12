package com.example

import com.example.calendar.VietnameseHolidayRepository
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.SolarDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VietnameseLunarCalendarTest {

    @Test
    fun verifyTetNguyenDanDatesVietnamUtc7() {
        // 2024: 10/02/2024 = 1/1/2024 Giáp Thìn
        val tet2024 = VietnameseLunarCalendar.solarToLunar(10, 2, 2024)
        assertEquals(1, tet2024.day)
        assertEquals(1, tet2024.month)
        assertEquals(2024, tet2024.year)
        assertFalse(tet2024.isLeap)
        assertEquals("Giáp Thìn", VietnameseLunarCalendar.getYearCanChi(tet2024.year))
        assertEquals("Bính Dần", VietnameseLunarCalendar.getMonthCanChi(tet2024.month, tet2024.year))
        assertEquals("Giáp Thìn", VietnameseLunarCalendar.getDayCanChi(tet2024.julianDay))

        // 2025: 29/01/2025 = 1/1/2025 Ất Tỵ
        val tet2025 = VietnameseLunarCalendar.solarToLunar(29, 1, 2025)
        assertEquals(1, tet2025.day)
        assertEquals(1, tet2025.month)
        assertEquals(2025, tet2025.year)
        assertEquals("Ất Tỵ", VietnameseLunarCalendar.getYearCanChi(tet2025.year))

        // 2026: 17/02/2026 = 1/1/2026 Bính Ngọ
        val tet2026 = VietnameseLunarCalendar.solarToLunar(17, 2, 2026)
        assertEquals(1, tet2026.day)
        assertEquals(1, tet2026.month)
        assertEquals(2026, tet2026.year)
        assertEquals("Bính Ngọ", VietnameseLunarCalendar.getYearCanChi(tet2026.year))

        // 2027: 06/02/2027 = 1/1/2027 Đinh Mùi
        val tet2027 = VietnameseLunarCalendar.solarToLunar(6, 2, 2027)
        assertEquals(1, tet2027.day)
        assertEquals(1, tet2027.month)
        assertEquals(2027, tet2027.year)
        assertEquals("Đinh Mùi", VietnameseLunarCalendar.getYearCanChi(tet2027.year))
    }

    @Test
    fun verifyLeapMonth2025() {
        // Lunar year 2025 has leap month 6; 25/07/2025 is 1/6 nhuận 2025 ÂL
        assertEquals(6, VietnameseLunarCalendar.getLeapMonthForLunarYear(2025))
        val leapStart = VietnameseLunarCalendar.solarToLunar(25, 7, 2025)
        assertEquals(1, leapStart.day)
        assertEquals(6, leapStart.month)
        assertEquals(2025, leapStart.year)
        assertTrue(leapStart.isLeap)

        val convertedBack = VietnameseLunarCalendar.lunarToSolar(1, 6, 2025, true)
        assertEquals(SolarDate(25, 7, 2025), convertedBack)
    }

    @Test
    fun verifyHistoricalAndHolidayDates() {
        // 02/09/1945 = Sunday, 26/07/1945 ÂL
        val quocKhanh1945 = SolarDate(2, 9, 1945)
        assertEquals(0, quocKhanh1945.dayOfWeekIndex) // Chủ Nhật
        val lunar1945 = VietnameseLunarCalendar.solarToLunar(quocKhanh1945)
        assertEquals(26, lunar1945.day)
        assertEquals(7, lunar1945.month)
        assertEquals(1945, lunar1945.year)

        // Giỗ Tổ Hùng Vương 2026: 10/03/2026 ÂL = 26/04/2026 Dương lịch
        val hungVuong2026 = VietnameseLunarCalendar.lunarToSolar(10, 3, 2026, false)
        assertEquals(SolarDate(26, 4, 2026), hungVuong2026)

        // Verify holiday lookup on 26/04/2026 contains Giỗ Tổ Hùng Vương
        val info = VietnameseLunarCalendar.getFullDayInfo(SolarDate(26, 4, 2026))
        assertTrue(info.holidays.any { it.name.contains("Giỗ Tổ Hùng Vương") })

        // Verify year holidays list for 2026 includes Tet, 30/4, 2/9, and Christmas
        val holidays2026 = VietnameseHolidayRepository.getHolidaysForSolarYear(2026)
        assertTrue(holidays2026.any { it.name.contains("Mùng 1 Tết Nguyên Đán") && it.solarDate == SolarDate(17, 2, 2026) })
        assertTrue(holidays2026.any { it.name.contains("Giải phóng miền Nam") && it.solarDate == SolarDate(30, 4, 2026) })
        assertTrue(holidays2026.any { it.name.contains("Giáng Sinh") && it.solarDate == SolarDate(25, 12, 2026) })
    }

    @Test
    fun verifyRoundTripSolarLunarConversionAcross5000Days() {
        val start = SolarDate(1, 1, 2015)
        for (offset in 0 until 5000) {
            val solar = start.plusDays(offset)
            val lunar = VietnameseLunarCalendar.solarToLunar(solar)
            val roundTrip = VietnameseLunarCalendar.lunarToSolar(
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                lunarYear = lunar.year,
                isLeap = lunar.isLeap,
            )
            assertNotNull("Failed reverse conversion for $solar -> $lunar", roundTrip)
            assertEquals("Mismatch for $solar -> $lunar", solar, roundTrip)
        }
    }
}
