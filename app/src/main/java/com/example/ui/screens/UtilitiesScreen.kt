package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.CalendarDayInfo
import com.example.model.DayAuspiciousType
import com.example.model.SolarDate
import com.example.ui.components.AppUpdateCard
import com.example.ui.components.ZodiacAnimatedBackdrop
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.LocalAdaptiveMetrics
import com.example.ui.theme.LocalCalendarColors
import com.example.widget.CalendarWidgetProvider
import com.example.widget.CompactCalendarWidgetProvider

@Composable
fun UtilitiesScreen(
    today: SolarDate,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val todayInfo = remember(today) { VietnameseLunarCalendar.getFullDayInfo(today) }
    val metrics = LocalAdaptiveMetrics.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.contentMaxWidth)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.horizontalPadding, vertical = 12.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(
                    text = "Tiện Ích & Widget",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Widget động con giáp & cập nhật ứng dụng không cần máy tính",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (metrics.useTwoPaneLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        HomeWidgetStudioCard(
                            todayInfo = todayInfo,
                            onPinFullWidget = {
                                pinWidget(
                                    context = context,
                                    providerClass = CalendarWidgetProvider::class.java,
                                    widgetTitle = "Lịch (Đầy đủ)",
                                    onResult = onShowMessage,
                                )
                            },
                            onPinCompactWidget = {
                                pinWidget(
                                    context = context,
                                    providerClass = CompactCalendarWidgetProvider::class.java,
                                    widgetTitle = "Lịch Âm Dương (Nhỏ gọn)",
                                    onResult = onShowMessage,
                                )
                            },
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AppUpdateCard(onShowMessage = onShowMessage)
                    }
                }
            } else {
                HomeWidgetStudioCard(
                    todayInfo = todayInfo,
                    onPinFullWidget = {
                        pinWidget(
                            context = context,
                            providerClass = CalendarWidgetProvider::class.java,
                            widgetTitle = "Lịch (Đầy đủ)",
                            onResult = onShowMessage,
                        )
                    },
                    onPinCompactWidget = {
                        pinWidget(
                            context = context,
                            providerClass = CompactCalendarWidgetProvider::class.java,
                            widgetTitle = "Lịch Âm Dương (Nhỏ gọn)",
                            onResult = onShowMessage,
                        )
                    },
                )

                AppUpdateCard(onShowMessage = onShowMessage)
            }
        }
    }
}

private fun pinWidget(
    context: android.content.Context,
    providerClass: Class<*>,
    widgetTitle: String,
    onResult: (String) -> Unit,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            val provider = ComponentName(context, providerClass)
            val requested = appWidgetManager.requestPinAppWidget(provider, null, null)
            if (requested) {
                onResult("Đã gửi yêu cầu ghim widget \"$widgetTitle\" ra màn hình chính.")
                return
            }
        }
    }
    onResult("Nhấn giữ màn hình chính → chọn Tiện ích (Widgets) → chọn Lịch để thêm.")
}

@Composable
private fun HomeWidgetStudioCard(
    todayInfo: CalendarDayInfo,
    onPinFullWidget: () -> Unit,
    onPinCompactWidget: () -> Unit,
) {
    val ext = LocalCalendarColors.current
    val isHoangDao = todayInfo.dayGuidance.auspiciousType == DayAuspiciousType.HOANG_DAO

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_studio_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Widget Màn Hình Chính",
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            Text(
                text = "Nền widget tự động đổi hoạt ảnh con giáp sống động theo từng ngày (hôm nay: Ngày ${todayInfo.dayCanChi} – ${todayInfo.dayZodiacAnimal}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Live Visual Preview of the 4x2 Animated Zodiac Calendar Widget
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ZodiacAnimatedBackdrop(
                        chiIndex = todayInfo.dayChiIndex,
                        scrimAlphaTop = 0.28f,
                        scrimAlphaBottom = 0.62f,
                        contentDescription = "Xem trước nền widget động con giáp ${todayInfo.dayZodiacAnimal}",
                        modifier = Modifier.matchParentSize(),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFFFCF7),
                            modifier = Modifier.width(84.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "THÁNG ${todayInfo.solarDate.month}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA91D1D),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Text(
                                    text = "%02d".format(todayInfo.solarDate.day),
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 36.sp,
                                    lineHeight = 40.sp,
                                    color = Color(0xFF231917),
                                )
                                Text(
                                    text = todayInfo.weekdayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF665852),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Âm lịch: ${todayInfo.lunarDate.formatFull()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFE5A3),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Ngày ${todayInfo.dayCanChi} (${todayInfo.dayZodiacAnimal}) • ${todayInfo.yearCanChi}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.96f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${if (isHoangDao) "Ngày Hoàng Đạo" else "Ngày Hắc Đạo"} • Tiết ${todayInfo.solarTerm}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            todayInfo.primaryHoliday?.let { holiday ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFC8962E),
                                ) {
                                    Text(
                                        text = holiday.shortName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2B1700),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Action Buttons to pin both widget sizes
            Button(
                onClick = onPinFullWidget,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_full_widget_button"),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                Icon(
                    Icons.Rounded.PushPin,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ghim Widget Đầy Đủ (4×2)")
            }

            OutlinedButton(
                onClick = onPinCompactWidget,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_compact_widget_button"),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                Icon(
                    Icons.Rounded.PushPin,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ghim Widget Nhỏ Gọn (2×2)")
            }
        }
    }
}
