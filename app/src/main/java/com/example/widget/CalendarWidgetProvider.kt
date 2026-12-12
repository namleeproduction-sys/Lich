package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.calendar.VietnameseHolidayRepository
import com.example.calendar.VietnameseLunarCalendar
import com.example.model.DayAuspiciousType

/**
 * 4x2 Home Screen Widget displaying today's Solar date, Vietnamese Lunar date, Can Chi,
 * Hoàng Đạo / Hắc Đạo, Tiết Khí, and Holiday or upcoming countdown badge.
 */
class CalendarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == ACTION_REFRESH_WIDGET
        ) {
            refreshAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.aistudio.lichvannien.ACTION_REFRESH_WIDGET"

        fun refreshAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val fullIds = manager.getAppWidgetIds(
                ComponentName(appContext, CalendarWidgetProvider::class.java)
            )
            for (id in fullIds) {
                updateWidget(appContext, manager, id)
            }
            val compactIds = manager.getAppWidgetIds(
                ComponentName(appContext, CompactCalendarWidgetProvider::class.java)
            )
            for (id in compactIds) {
                CompactCalendarWidgetProvider.updateWidget(appContext, manager, id)
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
        ) {
            val today = VietnameseLunarCalendar.todayVietnam()
            val dayInfo = VietnameseLunarCalendar.getFullDayInfo(today)
            val zodiacSpec = com.example.ui.components.ZodiacThemeRegistry.get(dayInfo.dayChiIndex)
            val views = RemoteViews(context.packageName, R.layout.widget_calendar_full)

            // Bind today's flicker-free base & 8-frame living zodiac animation (e.g., Canh Thân -> Khỉ hái đào)
            val frames = zodiacSpec.widgetFrames
            val frameViewIds = intArrayOf(
                R.id.widget_bg_frame_0,
                R.id.widget_bg_frame_1,
                R.id.widget_bg_frame_2,
                R.id.widget_bg_frame_3,
                R.id.widget_bg_frame_4,
                R.id.widget_bg_frame_5,
                R.id.widget_bg_frame_6,
                R.id.widget_bg_frame_7,
            )
            views.setImageViewResource(R.id.widget_bg_base, frames[0])
            frameViewIds.forEachIndexed { idx, viewId ->
                views.setImageViewResource(viewId, frames[idx % frames.size])
            }

            val isRedDay = dayInfo.solarDate.isSunday || dayInfo.hasPublicHoliday
            views.setTextViewText(R.id.widget_solar_month, "THÁNG ${dayInfo.solarDate.month}")
            views.setTextViewText(R.id.widget_solar_day, "%02d".format(dayInfo.solarDate.day))
            views.setTextColor(
                R.id.widget_solar_day,
                if (isRedDay) Color.parseColor("#A91D1D") else Color.parseColor("#231917"),
            )
            views.setTextViewText(R.id.widget_weekday, dayInfo.weekdayName)

            views.setTextViewText(
                R.id.widget_lunar_date,
                "Âm lịch: ${dayInfo.lunarDate.formatFull()}",
            )
            views.setTextViewText(
                R.id.widget_can_chi,
                "Ngày ${dayInfo.dayCanChi} (${dayInfo.dayZodiacAnimal}) • ${dayInfo.yearCanChi}",
            )
            val statusLabel = if (dayInfo.dayGuidance.auspiciousType == DayAuspiciousType.HOANG_DAO) {
                "Hoàng Đạo (${dayInfo.dayGuidance.starName})"
            } else {
                "Hắc Đạo (${dayInfo.dayGuidance.starName})"
            }
            views.setTextViewText(
                R.id.widget_auspicious,
                "$statusLabel • Tiết ${dayInfo.solarTerm}",
            )

            val holidayText = dayInfo.primaryHoliday?.let { "Hôm nay: ${it.shortName}" }
                ?: VietnameseHolidayRepository.getNextUpcomingHoliday(today)?.let { next ->
                    val diff = today.daysUntil(next.solarDate)
                    when {
                        diff <= 0 -> "Hôm nay: ${next.shortName}"
                        diff == 1 -> "Ngày mai: ${next.shortName}"
                        else -> "Còn $diff ngày: ${next.shortName}"
                    }
                }
                ?: "Lịch Việt Nam"

            views.setTextViewText(R.id.widget_holiday_badge, holidayText)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
