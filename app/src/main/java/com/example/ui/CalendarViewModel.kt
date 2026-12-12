package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.calendar.VietnameseHolidayRepository
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.CalendarDayInfo
import com.example.model.HolidayCategory
import com.example.model.HolidayItem
import com.example.model.MonthGridCell
import com.example.model.SolarDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class CalendarTab {
    DAILY,
    MONTHLY,
    NOTES,
    HOLIDAYS,
    UTILITIES,
}

enum class HolidayFilter(val label: String) {
    ALL("Tất cả"),
    VIETNAM_SOLAR("Lễ Việt Nam"),
    VIETNAM_LUNAR("Âm lịch"),
    INTERNATIONAL("Quốc tế"),
    PUBLIC_ONLY("Ngày nghỉ lễ"),
}

data class CalendarUiState(
    val today: SolarDate,
    val selectedDate: SolarDate,
    val selectedDayInfo: CalendarDayInfo,
    val activeTab: CalendarTab = CalendarTab.DAILY,
    val holidaysYear: Int,
    val holidayFilter: HolidayFilter = HolidayFilter.ALL,
    val holidaySearchQuery: String = "",
    val yearHolidays: List<HolidayItem> = emptyList(),
    val upcomingHoliday: HolidayItem? = null,
    val showAllHours: Boolean = false,
) {
    val filteredHolidays: List<HolidayItem>
        get() {
            val query = holidaySearchQuery.trim().lowercase()
            return yearHolidays.filter { item ->
                val matchesFilter = when (holidayFilter) {
                    HolidayFilter.ALL -> true
                    HolidayFilter.VIETNAM_SOLAR -> item.category == HolidayCategory.VIETNAM_SOLAR
                    HolidayFilter.VIETNAM_LUNAR -> item.category == HolidayCategory.VIETNAM_LUNAR
                    HolidayFilter.INTERNATIONAL -> item.category == HolidayCategory.INTERNATIONAL
                    HolidayFilter.PUBLIC_ONLY -> item.isPublicHoliday
                }
                val matchesQuery = query.isEmpty() ||
                    item.name.lowercase().contains(query) ||
                    item.description.lowercase().contains(query) ||
                    item.solarDate.formatDdMmYyyy().contains(query) ||
                    item.lunarDate.formatNumeric().lowercase().contains(query)
                matchesFilter && matchesQuery
            }
        }
}

class CalendarViewModel : ViewModel() {

    private val initialToday: SolarDate = VietnameseLunarCalendar.todayVietnam()

    private val _uiState = MutableStateFlow(createInitialState(initialToday))
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private fun createInitialState(today: SolarDate): CalendarUiState {
        val dayInfo = VietnameseLunarCalendar.getFullDayInfo(today)
        val yearHolidays = VietnameseHolidayRepository.getHolidaysForSolarYear(today.year)
        val upcoming = VietnameseHolidayRepository.getNextUpcomingHoliday(today)
        return CalendarUiState(
            today = today,
            selectedDate = today,
            selectedDayInfo = dayInfo,
            holidaysYear = today.year,
            yearHolidays = yearHolidays,
            upcomingHoliday = upcoming,
        )
    }

    fun selectTab(tab: CalendarTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectDate(date: SolarDate, switchToDaily: Boolean = false) {
        val clampedYear = date.year.coerceIn(1, 9999)
        val clampedMonth = date.month.coerceIn(1, 12)
        val maxDay = VietnameseLunarCalendar.daysInSolarMonth(clampedMonth, clampedYear)
        val validDate = SolarDate(date.day.coerceIn(1, maxDay), clampedMonth, clampedYear)
        val dayInfo = VietnameseLunarCalendar.getFullDayInfo(validDate)
        _uiState.update { state ->
            state.copy(
                selectedDate = validDate,
                selectedDayInfo = dayInfo,
                activeTab = if (switchToDaily) CalendarTab.DAILY else state.activeTab,
            )
        }
    }

    fun goToToday() {
        val currentToday = VietnameseLunarCalendar.todayVietnam()
        val info = VietnameseLunarCalendar.getFullDayInfo(currentToday)
        _uiState.update { state ->
            state.copy(
                today = currentToday,
                selectedDate = currentToday,
                selectedDayInfo = info,
                upcomingHoliday = VietnameseHolidayRepository.getNextUpcomingHoliday(currentToday),
            )
        }
    }

    fun toggleShowAllHours() {
        _uiState.update { it.copy(showAllHours = !it.showAllHours) }
    }

    fun setHolidaysYear(year: Int) {
        val validYear = year.coerceIn(1800, 2300)
        val holidays = VietnameseHolidayRepository.getHolidaysForSolarYear(validYear)
        _uiState.update { it.copy(holidaysYear = validYear, yearHolidays = holidays) }
    }

    fun setHolidayFilter(filter: HolidayFilter) {
        _uiState.update { it.copy(holidayFilter = filter) }
    }

    fun setHolidaySearchQuery(query: String) {
        _uiState.update { it.copy(holidaySearchQuery = query) }
    }

    /**
     * Generates a 42-cell (6-week, Monday-first) month grid for infinite monthly calendar rendering.
     */
    fun buildMonthGrid(month: Int, year: Int, today: SolarDate, selectedDate: SolarDate): List<MonthGridCell> {
        val firstOfMonth = SolarDate(1, month, year)
        val leadingDays = firstOfMonth.mondayFirstColumn
        val startDate = firstOfMonth.plusDays(-leadingDays)

        return List(42) { index ->
            val currentSolar = startDate.plusDays(index)
            val lunar = VietnameseLunarCalendar.solarToLunar(currentSolar)
            val holidays = VietnameseHolidayRepository.getHolidaysForDate(currentSolar, lunar)
            val isHoangDao = VietnameseLunarCalendar.isHoangDaoDay(currentSolar.julianDay, lunar.month)
            MonthGridCell(
                solarDate = currentSolar,
                lunarDate = lunar,
                isCurrentMonth = currentSolar.month == month && currentSolar.year == year,
                isToday = currentSolar == today,
                isSelected = currentSolar == selectedDate,
                isHoangDao = isHoangDao,
                hasHoliday = holidays.isNotEmpty(),
                hasPublicHoliday = holidays.any { it.isPublicHoliday },
                primaryHolidayShortName = (holidays.firstOrNull { it.isPublicHoliday } ?: holidays.firstOrNull())?.shortName,
            )
        }
    }
}
