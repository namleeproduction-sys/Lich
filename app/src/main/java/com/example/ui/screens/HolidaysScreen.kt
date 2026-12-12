package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.HolidayCategory
import com.example.model.HolidayItem
import com.example.model.SolarDate
import com.example.ui.HolidayFilter
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.LocalCalendarColors

@Composable
fun HolidaysScreen(
    today: SolarDate,
    holidaysYear: Int,
    selectedFilter: HolidayFilter,
    searchQuery: String,
    upcomingHoliday: HolidayItem?,
    holidays: List<HolidayItem>,
    onChangeYear: (Int) -> Unit,
    onSelectFilter: (HolidayFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectHolidayDate: (SolarDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalCalendarColors.current
    val metrics = LocalAdaptiveMetrics.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.contentMaxWidth)
                .testTag("holidays_list"),
            contentPadding = PaddingValues(horizontal = metrics.horizontalPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Header & Year Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Ngày Lễ & Sự Kiện",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Việt Nam, Âm lịch & Quốc tế",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onChangeYear(holidaysYear - 1) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("holidays_prev_year"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.cd_previous_year),
                                )
                            }
                            Text(
                                text = "$holidaysYear",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            IconButton(
                                onClick = { onChangeYear(holidaysYear + 1) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("holidays_next_year"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_next_year),
                                )
                            }
                        }
                    }
                }
            }

            // Upcoming Holiday Hero Countdown Card
            if (upcomingHoliday != null) {
                item {
                    UpcomingHolidayBanner(
                        holiday = upcomingHoliday,
                        today = today,
                        onClick = { onSelectHolidayDate(upcomingHoliday.solarDate) },
                    )
                }
            }

            // Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Tìm Tết, Giỗ Tổ, 30/4, Giáng Sinh...") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("holidays_search_input"),
                )
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HolidayFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("holiday_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            // Empty State
            if (holidays.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventBusy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = "Không tìm thấy ngày lễ phù hợp",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Thử từ khóa khác hoặc chọn bộ lọc Tất cả để xem toàn bộ sự kiện năm $holidaysYear.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(holidays, key = { it.id }) { holiday ->
                    HolidayListCard(
                        holiday = holiday,
                        today = today,
                        onClick = { onSelectHolidayDate(holiday.solarDate) },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun UpcomingHolidayBanner(
    holiday: HolidayItem,
    today: SolarDate,
    onClick: () -> Unit,
) {
    val daysLeft = today.daysUntil(holiday.solarDate)
    val countdownText = when {
        daysLeft <= 0 -> "Hôm nay"
        daysLeft == 1 -> "Ngày mai"
        else -> "Còn $daysLeft ngày"
    }
    val ext = LocalCalendarColors.current

    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("upcoming_holiday_banner"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_vietnam_lotus_banner_1796808514327),
                contentDescription = stringResource(R.string.cd_lotus_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.42f),
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Celebration,
                            contentDescription = null,
                            tint = Color(0xFFFFDF8E),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "SỰ KIỆN SẮP TỚI",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFDF8E),
                        )
                    }
                    Text(
                        text = holiday.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${VietnameseLunarCalendar.WEEKDAY_NAMES[holiday.solarDate.dayOfWeekIndex]}, ${holiday.solarDate.formatDdMmYyyy()}  •  ${holiday.lunarDate.formatNumeric()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.gold,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (daysLeft > 1) {
                            Text(
                                text = daysLeft.toString(),
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF2B1700),
                            )
                            Text(
                                text = "ngày nữa",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2B1700),
                            )
                        } else {
                            Text(
                                text = countdownText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2B1700),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayListCard(
    holiday: HolidayItem,
    today: SolarDate,
    onClick: () -> Unit,
) {
    val ext = LocalCalendarColors.current
    val deltaDays = today.daysUntil(holiday.solarDate)
    val statusText = when {
        deltaDays == 0 -> "Hôm nay"
        deltaDays == 1 -> "Ngày mai"
        deltaDays > 1 -> "Còn $deltaDays ngày"
        else -> "Đã qua"
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (holiday.isPublicHoliday) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                ext.cardBorder
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("holiday_card_${holiday.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // Compact Solar Date Badge
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (holiday.isPublicHoliday) {
                    MaterialTheme.colorScheme.primary
                } else if (holiday.category == HolidayCategory.VIETNAM_LUNAR) {
                    ext.goldContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.width(64.dp),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Thg ${holiday.solarDate.month}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (holiday.isPublicHoliday) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        } else if (holiday.category == HolidayCategory.VIETNAM_LUNAR) {
                            ext.onGoldContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Text(
                        text = "%02d".format(holiday.solarDate.day),
                        fontFamily = DisplaySerifFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (holiday.isPublicHoliday) {
                            MaterialTheme.colorScheme.onPrimary
                        } else if (holiday.category == HolidayCategory.VIETNAM_LUNAR) {
                            ext.onGoldContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                    Text(
                        text = "${holiday.lunarDate.day}/${holiday.lunarDate.month} ÂL",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (holiday.isPublicHoliday) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (holiday.category) {
                                HolidayCategory.VIETNAM_SOLAR -> MaterialTheme.colorScheme.primaryContainer
                                HolidayCategory.VIETNAM_LUNAR -> ext.goldContainer
                                HolidayCategory.INTERNATIONAL -> ext.jadeContainer
                            },
                        ) {
                            Text(
                                text = holiday.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (holiday.category) {
                                    HolidayCategory.VIETNAM_SOLAR -> MaterialTheme.colorScheme.onPrimaryContainer
                                    HolidayCategory.VIETNAM_LUNAR -> ext.onGoldContainer
                                    HolidayCategory.INTERNATIONAL -> ext.onJadeContainer
                                },
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }

                        if (holiday.isPublicHoliday) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "Nghỉ lễ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (deltaDays >= 0) ext.jade else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Text(
                    text = holiday.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = holiday.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
