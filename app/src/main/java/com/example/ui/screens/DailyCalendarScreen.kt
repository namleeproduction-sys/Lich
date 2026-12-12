package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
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
import com.example.model.HolidayCategory
import com.example.model.HolidayItem
import com.example.model.SolarDate
import com.example.notes.CalendarNote
import com.example.notes.toDateKey
import com.example.ui.components.QuickDateJumpDialog
import com.example.ui.components.ZodiacAnimatedBackdrop
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.LocalCalendarColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private const val DAILY_ORIGIN_PAGE = Int.MAX_VALUE / 2

@Composable
fun DailyCalendarScreen(
    today: SolarDate,
    selectedDate: SolarDate,
    showAllHours: Boolean,
    notesByDateKey: Map<String, List<CalendarNote>> = emptyMap(),
    isSignedIn: Boolean = false,
    onSelectDate: (SolarDate) -> Unit,
    onGoToToday: () -> Unit,
    onToggleShowAllHours: () -> Unit,
    onOpenWidgetSettings: () -> Unit,
    onQuickAddNote: (SolarDate) -> Unit = {},
    onToggleNoteCompleted: (CalendarNote) -> Unit = {},
    onOpenNotesTab: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val metrics = LocalAdaptiveMetrics.current
    val originJd = remember { today.julianDay }
    val initialPage = remember { DAILY_ORIGIN_PAGE + (selectedDate.julianDay - originJd) }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { Int.MAX_VALUE },
    )
    val coroutineScope = rememberCoroutineScope()
    var showDateJumpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedDate) {
        val targetPage = DAILY_ORIGIN_PAGE + (selectedDate.julianDay - originJd)
        if (pagerState.currentPage != targetPage) {
            pagerState.scrollToPage(targetPage)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                val pageDate = VietnameseLunarCalendar.jdToDate(originJd + (page - DAILY_ORIGIN_PAGE))
                if (pageDate != selectedDate) {
                    onSelectDate(pageDate)
                }
            }
    }

    if (showDateJumpDialog) {
        QuickDateJumpDialog(
            initialDate = selectedDate,
            onDismiss = { showDateJumpDialog = false },
            onConfirm = { picked ->
                showDateJumpDialog = false
                onSelectDate(picked)
            },
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.contentMaxWidth),
        ) {
            DailyTopBar(
                selectedDate = selectedDate,
                isToday = selectedDate == today,
                onPickDateClick = { showDateJumpDialog = true },
                onGoToToday = onGoToToday,
                onOpenWidgetSettings = onOpenWidgetSettings,
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("daily_calendar_pager"),
                beyondViewportPageCount = 1,
            ) { page ->
                val pageDate = remember(page) {
                    VietnameseLunarCalendar.jdToDate(originJd + (page - DAILY_ORIGIN_PAGE))
                }
                val dayInfo = remember(pageDate) {
                    VietnameseLunarCalendar.getFullDayInfo(pageDate)
                }

                val pageDateKey = remember(pageDate) { pageDate.toDateKey() }
                val dayNotes = notesByDateKey[pageDateKey].orEmpty()

                DailyCalendarPageContent(
                    dayInfo = dayInfo,
                    isToday = pageDate == today,
                    showAllHours = showAllHours,
                    dayNotes = dayNotes,
                    isSignedIn = isSignedIn,
                    onPrevDay = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(page - 1)
                        }
                    },
                    onNextDay = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(page + 1)
                        }
                    },
                    onToggleShowAllHours = onToggleShowAllHours,
                    onQuickAddNote = { onQuickAddNote(pageDate) },
                    onToggleNoteCompleted = onToggleNoteCompleted,
                    onOpenNotesTab = onOpenNotesTab,
                )
            }
        }
    }
}

@Composable
private fun DailyTopBar(
    selectedDate: SolarDate,
    isToday: Boolean,
    onPickDateClick: () -> Unit,
    onGoToToday: () -> Unit,
    onOpenWidgetSettings: () -> Unit,
) {
    val metrics = LocalAdaptiveMetrics.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = metrics.horizontalPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, LocalCalendarColors.current.cardBorder),
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onPickDateClick)
                .testTag("daily_month_year_picker"),
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = if (metrics.compactTodayButton) 12.dp else 14.dp,
                    vertical = 10.dp,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = stringResource(R.string.action_pick_date),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Tháng ${selectedDate.month}, ${selectedDate.year}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AnimatedVisibility(visible = !isToday) {
                FilledTonalButton(
                    onClick = onGoToToday,
                    contentPadding = PaddingValues(
                        horizontal = if (metrics.compactTodayButton) 10.dp else 12.dp,
                        vertical = 8.dp,
                    ),
                    modifier = Modifier.testTag("daily_today_button"),
                ) {
                    if (!metrics.compactTodayButton) {
                        Icon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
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

            IconButton(
                onClick = onOpenWidgetSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("daily_widget_shortcut"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = stringResource(R.string.cd_widget_shortcut),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun DailyCalendarPageContent(
    dayInfo: CalendarDayInfo,
    isToday: Boolean,
    showAllHours: Boolean,
    dayNotes: List<CalendarNote>,
    isSignedIn: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onToggleShowAllHours: () -> Unit,
    onQuickAddNote: () -> Unit,
    onToggleNoteCompleted: (CalendarNote) -> Unit,
    onOpenNotesTab: () -> Unit,
) {
    val metrics = LocalAdaptiveMetrics.current

    if (metrics.useTwoPaneLayout) {
        // Adaptive Two-Pane Layout for Landscape, Foldables & Tablets
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = metrics.horizontalPadding)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(metrics.verticalSpacing),
            ) {
                TraditionalCalendarBlockCard(
                    dayInfo = dayInfo,
                    isToday = isToday,
                    onPrevDay = onPrevDay,
                    onNextDay = onNextDay,
                )
                FolkProverbCard(
                    text = dayInfo.folkQuote.text,
                    source = dayInfo.folkQuote.source,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(metrics.verticalSpacing),
            ) {
                DayNotesCard(
                    dayNotes = dayNotes,
                    isSignedIn = isSignedIn,
                    onQuickAddNote = onQuickAddNote,
                    onToggleNoteCompleted = onToggleNoteCompleted,
                    onOpenNotesTab = onOpenNotesTab,
                )
                if (dayInfo.holidays.isNotEmpty()) {
                    DayHolidaysCard(holidays = dayInfo.holidays)
                }
                DayGuidanceCard(dayInfo = dayInfo)
                AuspiciousHoursCard(
                    dayInfo = dayInfo,
                    showAllHours = showAllHours,
                    onToggleShowAllHours = onToggleShowAllHours,
                )
            }
        }
    } else {
        // Portrait Single-Column Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.horizontalPadding)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(metrics.verticalSpacing),
        ) {
            TraditionalCalendarBlockCard(
                dayInfo = dayInfo,
                isToday = isToday,
                onPrevDay = onPrevDay,
                onNextDay = onNextDay,
            )

            DayNotesCard(
                dayNotes = dayNotes,
                isSignedIn = isSignedIn,
                onQuickAddNote = onQuickAddNote,
                onToggleNoteCompleted = onToggleNoteCompleted,
                onOpenNotesTab = onOpenNotesTab,
            )

            if (dayInfo.holidays.isNotEmpty()) {
                DayHolidaysCard(holidays = dayInfo.holidays)
            }

            FolkProverbCard(
                text = dayInfo.folkQuote.text,
                source = dayInfo.folkQuote.source,
            )

            DayGuidanceCard(dayInfo = dayInfo)

            AuspiciousHoursCard(
                dayInfo = dayInfo,
                showAllHours = showAllHours,
                onToggleShowAllHours = onToggleShowAllHours,
            )
        }
    }
}

@Composable
private fun DayNotesCard(
    dayNotes: List<CalendarNote>,
    isSignedIn: Boolean,
    onQuickAddNote: () -> Unit,
    onToggleNoteCompleted: (CalendarNote) -> Unit,
    onOpenNotesTab: () -> Unit,
) {
    val ext = LocalCalendarColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_notes_card"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventNote,
                        contentDescription = null,
                        tint = ext.jade,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (dayNotes.isEmpty()) {
                            "Ghi chú & công việc"
                        } else {
                            "Ghi chú trong ngày (${dayNotes.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = onQuickAddNote,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("daily_add_note_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSignedIn) "Thêm" else "Đăng nhập",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (dayNotes.isEmpty()) {
                Text(
                    text = if (isSignedIn) {
                        "Chưa có ghi chú hay nhắc nhở công việc cho ngày này."
                    } else {
                        "Đăng nhập Google để lưu ghi chú và đặt chuông nhắc nhở công việc theo ngày."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                dayNotes.forEachIndexed { idx, note ->
                    if (idx > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Checkbox(
                            checked = note.completed,
                            onCheckedChange = { onToggleNoteCompleted(note) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (note.completed) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textDecoration = if (note.completed) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (note.reminderEnabled) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = ext.jade,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "Nhắc lúc ${note.formattedReminderTime()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.jade,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onOpenNotesTab) {
                        Text(
                            text = "Quản lý tất cả ghi chú",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TraditionalCalendarBlockCard(
    dayInfo: CalendarDayInfo,
    isToday: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
) {
    val ext = LocalCalendarColors.current
    val metrics = LocalAdaptiveMetrics.current
    val isRedDay = dayInfo.solarDate.isSunday || dayInfo.hasPublicHoliday

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calendar_block_card"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Animated Daily Zodiac Header Strip (generous hero height for full subject framing)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(metrics.bannerHeight + 54.dp)
                    .testTag("daily_zodiac_banner"),
            ) {
                ZodiacAnimatedBackdrop(
                    chiIndex = dayInfo.dayChiIndex,
                    scrimAlphaTop = 0.16f,
                    scrimAlphaBottom = 0.58f,
                    contentDescription = "Hình nền động ngày ${dayInfo.dayCanChi} (${dayInfo.dayZodiacAnimal})",
                    modifier = Modifier.fillMaxSize(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.36f),
                            border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.65f)),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Text(
                                text = "THÁNG ${dayInfo.solarDate.month} • NĂM ${dayInfo.solarDate.year}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isToday) ext.gold else Color.Black.copy(alpha = 0.36f),
                        ) {
                            Text(
                                text = if (isToday) "HÔM NAY" else "TUẦN ${dayInfo.weekOfYear}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isToday) Color(0xFF2B1700) else Color.White.copy(alpha = 0.94f),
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
                            text = "Ngày ${dayInfo.dayCanChi} (${dayInfo.dayZodiacAnimal})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFE5A3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Năm ${dayInfo.yearCanChi} • Tiết ${dayInfo.solarTerm}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Main Solar Day Numeral + Prev/Next Chevrons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onPrevDay,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("prev_day_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_previous_day),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = dayInfo.solarDate.day.toString(),
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = metrics.solarDayFontSize,
                            lineHeight = metrics.solarDayLineHeight,
                            color = if (isRedDay) ext.weekendRed else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("daily_solar_day_number"),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dayInfo.weekdayName.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = if (isRedDay) ext.weekendRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    IconButton(
                        onClick = onNextDay,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("next_day_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_next_day),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }

                dayInfo.primaryHoliday?.let { holiday ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (holiday.isPublicHoliday) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            ext.goldContainer
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = if (holiday.isPublicHoliday) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    ext.onGoldContainer
                                },
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = holiday.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (holiday.isPublicHoliday) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    ext.onGoldContainer
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                // Lunar Date Section & Four-Pillar Can Chi Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (dayInfo.lunarDate.isMung1 || dayInfo.lunarDate.isRam) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            ext.goldContainer
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (dayInfo.lunarDate.isMung1 || dayInfo.lunarDate.isRam) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            } else {
                                ext.gold.copy(alpha = 0.5f)
                            },
                        ),
                        modifier = Modifier
                            .width(metrics.lunarMedallionWidth)
                            .testTag("daily_lunar_medallion"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "ÂM LỊCH",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = if (dayInfo.lunarDate.isMung1 || dayInfo.lunarDate.isRam) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    ext.onGoldContainer
                                },
                                maxLines = 1,
                                softWrap = false,
                            )
                            Text(
                                text = dayInfo.lunarDate.day.toString(),
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                lineHeight = 38.sp,
                                color = if (dayInfo.lunarDate.isMung1 || dayInfo.lunarDate.isRam) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    ext.onGoldContainer
                                },
                            )
                            Text(
                                text = buildString {
                                    append("Tháng ")
                                    append(VietnameseLunarCalendar.getLunarMonthName(dayInfo.lunarDate.month))
                                    if (dayInfo.lunarDate.isLeap) append(" Nhuận")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (dayInfo.lunarMonthLength == 30) "(Đủ 30 ngày)" else "(Thiếu 29 ngày)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        CanChiRow(label = "Ngày", value = dayInfo.dayCanChi, highlight = true)
                        CanChiRow(label = "Tháng", value = dayInfo.monthCanChi)
                        CanChiRow(label = "Năm", value = dayInfo.yearCanChi)
                        CanChiRow(label = "Giờ đầu", value = "${dayInfo.firstHourCanChi} (23h–1h)")
                    }
                }
            }
        }
    }
}

@Composable
private fun CanChiRow(
    label: String,
    value: String,
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DayHolidaysCard(holidays: List<HolidayItem>) {
    val ext = LocalCalendarColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Celebration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Ghi chú ngày lễ & sự kiện",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            holidays.forEachIndexed { idx, holiday ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                holiday.isPublicHoliday -> MaterialTheme.colorScheme.primary
                                holiday.category == HolidayCategory.VIETNAM_LUNAR -> ext.goldContainer
                                holiday.category == HolidayCategory.VIETNAM_SOLAR -> MaterialTheme.colorScheme.primaryContainer
                                else -> ext.jadeContainer
                            },
                        ) {
                            Text(
                                text = if (holiday.isPublicHoliday) "Nghỉ lễ" else holiday.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    holiday.isPublicHoliday -> MaterialTheme.colorScheme.onPrimary
                                    holiday.category == HolidayCategory.VIETNAM_LUNAR -> ext.onGoldContainer
                                    holiday.category == HolidayCategory.VIETNAM_SOLAR -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> ext.onJadeContainer
                                },
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = holiday.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = holiday.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FolkProverbCard(
    text: String,
    source: String,
) {
    val ext = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Rounded.FormatQuote,
                contentDescription = null,
                tint = ext.gold,
                modifier = Modifier.size(26.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "“$text”",
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "— $source",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DayGuidanceCard(dayInfo: CalendarDayInfo) {
    val ext = LocalCalendarColors.current
    val guidance = dayInfo.dayGuidance
    val isHoangDao = guidance.auspiciousType == DayAuspiciousType.HOANG_DAO

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (isHoangDao) ext.jade else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Thông tin ngày",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isHoangDao) ext.jadeContainer else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = "${guidance.auspiciousType.label} • ${guidance.starName}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isHoangDao) ext.onJadeContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                InfoMiniBox(
                    icon = Icons.Rounded.WbSunny,
                    label = "Tiết khí",
                    value = dayInfo.solarTerm,
                    modifier = Modifier.weight(1f),
                )
                InfoMiniBox(
                    icon = Icons.Rounded.AutoAwesome,
                    label = guidance.trucName,
                    value = guidance.trucMeaning,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ext.jade,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                )
                Column {
                    Text(
                        text = "Việc nên làm",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.jade,
                    )
                    Text(
                        text = guidance.shouldDo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DoNotDisturbOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                )
                Column {
                    Text(
                        text = "Việc cần cân nhắc",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = guidance.shouldAvoid,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoMiniBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AuspiciousHoursCard(
    dayInfo: CalendarDayInfo,
    showAllHours: Boolean,
    onToggleShowAllHours: () -> Unit,
) {
    val ext = LocalCalendarColors.current
    val hoursToDisplay = remember(dayInfo.auspiciousHours, showAllHours) {
        if (showAllHours) dayInfo.auspiciousHours else dayInfo.auspiciousHours.filter { it.isAuspicious }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth(),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = ext.gold,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (showAllHours) "12 Giờ trong ngày" else "Giờ Hoàng Đạo",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                TextButton(
                    onClick = onToggleShowAllHours,
                    modifier = Modifier.testTag("toggle_all_hours_button"),
                ) {
                    Text(
                        text = if (showAllHours) "Chỉ Hoàng Đạo" else "Xem 12 giờ",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            hoursToDisplay.chunked(2).forEach { rowHours ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowHours.forEach { hour ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (hour.isAuspicious) {
                                ext.jadeContainer.copy(alpha = 0.72f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (hour.isAuspicious) {
                                    ext.jade.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = hour.canChiName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hour.isAuspicious) {
                                            ext.onJadeContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                    Text(
                                        text = hour.timeRange,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hour.isAuspicious) ext.jade else MaterialTheme.colorScheme.outline
                                        )
                                )
                            }
                        }
                    }
                    if (rowHours.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
