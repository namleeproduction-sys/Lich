package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.CalendarDayInfo
import com.example.model.DayAuspiciousType
import com.example.model.MonthGridCell
import com.example.model.SolarDate
import com.example.notes.CalendarNote
import com.example.notes.toDateKey
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import com.example.ui.components.MonthYearJumpDialog
import com.example.ui.components.SpatialBannerGlassPill
import com.example.ui.components.SpatialGlassCard
import com.example.ui.components.SpatialGlassIconContainer
import com.example.ui.components.SpatialGlassInsetBox
import com.example.ui.components.SpatialGlassPill
import com.example.ui.components.ZodiacAnimatedBackdrop
import com.example.ui.components.ZodiacThemeRegistry
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.LocalCalendarColors
import kotlinx.coroutines.launch

private const val MONTH_ORIGIN_PAGE = Int.MAX_VALUE / 2

private fun monthOffsetToYearMonth(originYear: Int, originMonth: Int, offset: Int): Pair<Int, Int> {
    val totalMonths = (originYear * 12 + (originMonth - 1)) + offset
    val year = Math.floorDiv(totalMonths, 12).coerceIn(1, 9999)
    val month = Math.floorMod(totalMonths, 12) + 1
    return year to month
}

private fun yearMonthToOffset(originYear: Int, originMonth: Int, targetYear: Int, targetMonth: Int): Int {
    return (targetYear * 12 + (targetMonth - 1)) - (originYear * 12 + (originMonth - 1))
}

@Composable
fun MonthlyCalendarScreen(
    today: SolarDate,
    selectedDate: SolarDate,
    selectedDayInfo: CalendarDayInfo,
    notesByDateKey: Map<String, List<CalendarNote>> = emptyMap(),
    buildMonthGrid: (month: Int, year: Int, today: SolarDate, selectedDate: SolarDate) -> List<MonthGridCell>,
    onSelectDate: (SolarDate) -> Unit,
    onOpenDailyDetail: (SolarDate) -> Unit,
    onGoToToday: () -> Unit,
    onQuickAddNote: (SolarDate) -> Unit = {},
    onToggleNoteCompleted: (CalendarNote) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val metrics = LocalAdaptiveMetrics.current
    val originYear = remember { today.year }
    val originMonth = remember { today.month }
    val initialPage = remember {
        MONTH_ORIGIN_PAGE + yearMonthToOffset(originYear, originMonth, selectedDate.year, selectedDate.month)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { Int.MAX_VALUE },
    )
    val coroutineScope = rememberCoroutineScope()
    var showMonthYearDialog by remember { mutableStateOf(false) }

    val (visibleYear, visibleMonth) = monthOffsetToYearMonth(
        originYear = originYear,
        originMonth = originMonth,
        offset = pagerState.currentPage - MONTH_ORIGIN_PAGE,
    )

    LaunchedEffect(selectedDate.year, selectedDate.month) {
        val targetPage = MONTH_ORIGIN_PAGE + yearMonthToOffset(
            originYear, originMonth, selectedDate.year, selectedDate.month
        )
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    if (showMonthYearDialog) {
        MonthYearJumpDialog(
            initialMonth = visibleMonth,
            initialYear = visibleYear,
            onDismiss = { showMonthYearDialog = false },
            onConfirm = { pickedMonth, pickedYear ->
                showMonthYearDialog = false
                val targetPage = MONTH_ORIGIN_PAGE + yearMonthToOffset(
                    originYear, originMonth, pickedYear, pickedMonth
                )
                coroutineScope.launch {
                    pagerState.scrollToPage(targetPage)
                }
                val maxDay = VietnameseLunarCalendar.daysInSolarMonth(pickedMonth, pickedYear)
                onSelectDate(SolarDate(selectedDate.day.coerceIn(1, maxDay), pickedMonth, pickedYear))
            },
        )
    }

    val showTodayButton = visibleYear != today.year || visibleMonth != today.month || selectedDate != today

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.contentMaxWidth)
                .padding(horizontal = metrics.horizontalPadding),
        ) {
            // Balanced, single-line non-wrapping Month Navigation Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SpatialGlassIconContainer(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("monthly_prev_month"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_previous_month),
                        )
                    }

                    SpatialGlassPill(
                        cornerRadius = 22.dp,
                        elevation = 8.dp,
                        onClick = { showMonthYearDialog = true },
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("monthly_header_picker"),
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (metrics.compactTodayButton) 10.dp else 14.dp,
                                vertical = 10.dp,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Tháng $visibleMonth, $visibleYear",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    SpatialGlassIconContainer(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("monthly_next_month"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_next_month),
                        )
                    }
                }

                if (showTodayButton) {
                    FilledTonalButton(
                        onClick = {
                            onGoToToday()
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(MONTH_ORIGIN_PAGE)
                            }
                        },
                        contentPadding = PaddingValues(
                            horizontal = if (metrics.compactTodayButton) 10.dp else 14.dp,
                            vertical = 8.dp,
                        ),
                        modifier = Modifier.testTag("monthly_today_button"),
                    ) {
                        if (!metrics.compactTodayButton) {
                            Icon(
                                Icons.Rounded.Today,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = stringResource(R.string.action_today),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            val noteDatesWithEntries = remember(notesByDateKey) { notesByDateKey.keys }
            val selectedDayNotes = notesByDateKey[selectedDayInfo.solarDate.toDateKey()].orEmpty()
            val activeMonthBannerInfo = remember(visibleYear, visibleMonth, selectedDayInfo) {
                if (selectedDayInfo.solarDate.year == visibleYear && selectedDayInfo.solarDate.month == visibleMonth) {
                    selectedDayInfo
                } else {
                    val midDay = 15.coerceAtMost(VietnameseLunarCalendar.daysInSolarMonth(visibleMonth, visibleYear))
                    VietnameseLunarCalendar.getFullDayInfo(SolarDate(midDay, visibleMonth, visibleYear))
                }
            }

            if (metrics.useTwoPaneLayout) {
                // Adaptive Two-Pane Layout for Landscape / Tablets / Foldables
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        MonthlyGridCard(
                            pagerState = pagerState,
                            originYear = originYear,
                            originMonth = originMonth,
                            visibleMonth = visibleMonth,
                            visibleYear = visibleYear,
                            monthBannerInfo = activeMonthBannerInfo,
                            today = today,
                            selectedDate = selectedDate,
                            noteDatesWithEntries = noteDatesWithEntries,
                            buildMonthGrid = buildMonthGrid,
                            onSelectDate = onSelectDate,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SelectedDaySummaryCard(
                            dayInfo = selectedDayInfo,
                            dayNotes = selectedDayNotes,
                            onOpenDailyDetail = { onOpenDailyDetail(selectedDayInfo.solarDate) },
                            onQuickAddNote = { onQuickAddNote(selectedDayInfo.solarDate) },
                            onToggleNoteCompleted = onToggleNoteCompleted,
                        )
                    }
                }
            } else {
                // Portrait Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MonthlyGridCard(
                        pagerState = pagerState,
                        originYear = originYear,
                        originMonth = originMonth,
                        visibleMonth = visibleMonth,
                        visibleYear = visibleYear,
                        monthBannerInfo = activeMonthBannerInfo,
                        today = today,
                        selectedDate = selectedDate,
                        noteDatesWithEntries = noteDatesWithEntries,
                        buildMonthGrid = buildMonthGrid,
                        onSelectDate = onSelectDate,
                    )

                    SelectedDaySummaryCard(
                        dayInfo = selectedDayInfo,
                        dayNotes = selectedDayNotes,
                        onOpenDailyDetail = { onOpenDailyDetail(selectedDayInfo.solarDate) },
                        onQuickAddNote = { onQuickAddNote(selectedDayInfo.solarDate) },
                        onToggleNoteCompleted = onToggleNoteCompleted,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyGridCard(
    pagerState: androidx.compose.foundation.pager.PagerState,
    originYear: Int,
    originMonth: Int,
    visibleMonth: Int,
    visibleYear: Int,
    monthBannerInfo: CalendarDayInfo,
    today: SolarDate,
    selectedDate: SolarDate,
    noteDatesWithEntries: Set<String>,
    buildMonthGrid: (month: Int, year: Int, today: SolarDate, selectedDate: SolarDate) -> List<MonthGridCell>,
    onSelectDate: (SolarDate) -> Unit,
) {
    val ext = LocalCalendarColors.current
    val zodiacSpec = remember(monthBannerInfo.monthChiIndex) {
        ZodiacThemeRegistry.get(monthBannerInfo.monthChiIndex)
    }
    val lunarMonthLabel = remember(monthBannerInfo.lunarDate) {
        val base = VietnameseLunarCalendar.getLunarMonthName(monthBannerInfo.lunarDate.month)
        if (monthBannerInfo.lunarDate.isLeap) "Tháng $base (Nhuận) ÂL" else "Tháng $base ÂL"
    }

    SpatialGlassCard(
        cornerRadius = 26.dp,
        elevation = 12.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Animated Monthly Zodiac Banner driven by the active Lunar Month Can Chi
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .testTag("monthly_zodiac_banner"),
            ) {
                ZodiacAnimatedBackdrop(
                    chiIndex = monthBannerInfo.monthChiIndex,
                    scrimAlphaTop = 0.18f,
                    scrimAlphaBottom = 0.60f,
                    contentDescription = "Hình nền động tháng ${monthBannerInfo.monthCanChi} (${monthBannerInfo.monthZodiacAnimal})",
                    modifier = Modifier.fillMaxSize(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SpatialBannerGlassPill(
                            containerColor = Color.Black.copy(alpha = 0.34f),
                            borderColor = ext.gold.copy(alpha = 0.72f),
                        ) {
                            Text(
                                text = "THÁNG $visibleMonth • $visibleYear",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }

                        SpatialBannerGlassPill(
                            containerColor = Color.Black.copy(alpha = 0.34f),
                            borderColor = Color.White.copy(alpha = 0.38f),
                        ) {
                            Text(
                                text = "$lunarMonthLabel • Hành ${zodiacSpec.elementName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.96f),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Tháng ${monthBannerInfo.monthCanChi} (${monthBannerInfo.monthZodiacAnimal})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFE5A3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Năm ${monthBannerInfo.yearCanChi}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                VietnameseLunarCalendar.WEEKDAY_SHORT.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (idx == 6) {
                            LocalCalendarColors.current.weekendRed
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("monthly_calendar_pager"),
                beyondViewportPageCount = 1,
            ) { page ->
                val (pageYear, pageMonth) = monthOffsetToYearMonth(
                    originYear = originYear,
                    originMonth = originMonth,
                    offset = page - MONTH_ORIGIN_PAGE,
                )
                val cells = remember(pageYear, pageMonth, today, selectedDate) {
                    buildMonthGrid(pageMonth, pageYear, today, selectedDate)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    cells.chunked(7).forEach { weekCells ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            weekCells.forEach { cell ->
                                MonthDayCell(
                                    cell = cell,
                                    hasNotes = cell.solarDate.toDateKey() in noteDatesWithEntries,
                                    onClick = { onSelectDate(cell.solarDate) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendDot(color = LocalCalendarColors.current.jade, text = "Hoàng Đạo")
                LegendDot(color = MaterialTheme.colorScheme.primary, text = "Ngày lễ")
                LegendDot(color = LocalCalendarColors.current.gold, text = "M1 / Rằm")
                LegendDot(color = MaterialTheme.colorScheme.tertiary, text = "Ghi chú")
            }
            }
        }
    }
}

@Composable
private fun MonthDayCell(
    cell: MonthGridCell,
    hasNotes: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalCalendarColors.current
    val metrics = LocalAdaptiveMetrics.current
    val isSpecialLunar = cell.lunarDate.isMung1 || cell.lunarDate.isRam
    val isRedSolar = cell.solarDate.isSunday || cell.hasPublicHoliday

    val cellShape = RoundedCornerShape(13.dp)
    val cellBrush = when {
        cell.isToday -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.82f),
            ),
        )
        cell.isSelected -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ),
        )
        else -> Brush.verticalGradient(
            listOf(
                ext.glassInsetBg,
                ext.glassInsetBg.copy(alpha = ext.glassInsetBg.alpha * 0.55f),
            ),
        )
    }

    val solarTextColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary
        isRedSolar -> ext.weekendRed
        else -> MaterialTheme.colorScheme.onSurface
    }

    val lunarTextColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
        isSpecialLunar -> ext.weekendRed
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .aspectRatio(metrics.monthCellAspectRatio)
            .alpha(if (cell.isCurrentMonth) 1f else 0.34f)
            .then(
                if (cell.isToday) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = cellShape,
                        spotColor = MaterialTheme.colorScheme.primary,
                        ambientColor = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Modifier
                }
            )
            .clip(cellShape)
            .background(brush = cellBrush, shape = cellShape)
            .border(
                width = if (cell.isSelected || cell.isToday) 1.3.dp else 0.8.dp,
                color = when {
                    cell.isToday -> Color.White.copy(alpha = 0.55f)
                    cell.isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                    else -> ext.glassBorderTopLeft.copy(alpha = if (ext.isDark) 0.16f else 0.55f)
                },
                shape = cellShape,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp, horizontal = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = cell.solarDate.day.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (cell.isToday || cell.isSelected || isRedSolar) FontWeight.Bold else FontWeight.Medium,
                color = solarTextColor,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = cell.lunarDate.formatShort(),
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = if (isSpecialLunar) FontWeight.Bold else FontWeight.Normal,
                color = lunarTextColor,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(6.dp),
            ) {
                if (cell.isHoangDao) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(if (cell.isToday) ext.goldContainer else ext.jade)
                    )
                }
                if (cell.hasHoliday) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(if (cell.isToday) Color.White else MaterialTheme.colorScheme.primary)
                    )
                } else if (isSpecialLunar) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(if (cell.isToday) ext.goldContainer else ext.gold)
                    )
                }
                if (hasNotes) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(if (cell.isToday) Color.White else MaterialTheme.colorScheme.tertiary)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun SelectedDaySummaryCard(
    dayInfo: CalendarDayInfo,
    dayNotes: List<CalendarNote>,
    onOpenDailyDetail: () -> Unit,
    onQuickAddNote: () -> Unit,
    onToggleNoteCompleted: (CalendarNote) -> Unit,
) {
    val ext = LocalCalendarColors.current
    val isHoangDao = dayInfo.dayGuidance.auspiciousType == DayAuspiciousType.HOANG_DAO

    SpatialGlassCard(
        cornerRadius = 24.dp,
        elevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monthly_selected_day_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${dayInfo.weekdayName}, ${dayInfo.solarDate.formatDdMmYyyy()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Âm lịch: ${dayInfo.lunarDate.formatFull()} năm ${dayInfo.yearCanChi}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isHoangDao) ext.jadeContainer else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = if (isHoangDao) "Hoàng Đạo" else "Hắc Đạo",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isHoangDao) ext.onJadeContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "Ngày ${dayInfo.dayCanChi} • Tháng ${dayInfo.monthCanChi} • Tiết ${dayInfo.solarTerm}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (dayInfo.holidays.isNotEmpty()) {
                SpatialGlassInsetBox(
                    cornerRadius = 15.dp,
                    tint = MaterialTheme.colorScheme.primary,
                    borderTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        dayInfo.holidays.forEach { holiday ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = holiday.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            if (dayNotes.isNotEmpty()) {
                SpatialGlassInsetBox(
                    cornerRadius = 15.dp,
                    tint = ext.jade,
                    borderTint = ext.jade.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventNote,
                                contentDescription = null,
                                tint = ext.jade,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Ghi chú trong ngày (${dayNotes.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = ext.onJadeContainer,
                            )
                        }
                        dayNotes.take(3).forEach { note ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Checkbox(
                                    checked = note.completed,
                                    onCheckedChange = { onToggleNoteCompleted(note) },
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = if (note.completed) TextDecoration.LineThrough else TextDecoration.None,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (note.reminderEnabled) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = ext.jade,
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Text(
                                                text = note.formattedReminderTime(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.jade,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onQuickAddNote,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("monthly_add_note_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Ghi chú",
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Button(
                    onClick = onOpenDailyDetail,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("monthly_view_daily_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_view_detail),
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
