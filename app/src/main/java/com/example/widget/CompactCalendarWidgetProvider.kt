package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.calendar.VietnameseLunarCalendar

/**
 * 2x2 Compact Vietnamese desk-block calendar widget for the Android Home Screen.
 */
class CompactCalendarWidgetProvider : AppWidgetProvider() {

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
            action == CalendarWidgetProvider.ACTION_REFRESH_WIDGET
        ) {
            CalendarWidgetProvider.refreshAllWidgets(context)
        }
    }

    companion object {
        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
        ) {
            val today = VietnameseLunarCalendar.todayVietnam()
            val dayInfo = VietnameseLunarCalendar.getFullDayInfo(today)
            val zodiacSpec = com.example.ui.components.ZodiacThemeRegistry.get(dayInfo.dayChiIndex)
            val views = RemoteViews(context.packageName, R.layout.widget_calendar_compact)

            // Bind today's flicker-free base & 8-frame living zodiac animation
            val frames = zodiacSpec.widgetFrames
            val frameViewIds = intArrayOf(
                R.id.widget_compact_bg_frame_0,
                R.id.widget_compact_bg_frame_1,
                R.id.widget_compact_bg_frame_2,
                R.id.widget_compact_bg_frame_3,
                R.id.widget_compact_bg_frame_4,
                R.id.widget_compact_bg_frame_5,
                R.id.widget_compact_bg_frame_6,
                R.id.widget_compact_bg_frame_7,
            )
            views.setImageViewResource(R.id.widget_compact_bg_base, frames[0])
            frameViewIds.forEachIndexed { idx, viewId ->
                views.setImageViewResource(viewId, frames[idx % frames.size])
            }

            val isRedDay = dayInfo.solarDate.isSunday || dayInfo.hasPublicHoliday
            views.setTextViewText(
                R.id.widget_compact_month_year,
                "THÁNG ${dayInfo.solarDate.month} • ${dayInfo.solarDate.year}",
            )
            views.setTextViewText(
                R.id.widget_compact_solar_day,
                "%02d".format(dayInfo.solarDate.day),
            )
            views.setTextColor(
                R.id.widget_compact_solar_day,
                if (isRedDay) Color.parseColor("#FFD2A0") else Color.parseColor("#FFFFFF"),
            )
            views.setTextViewText(R.id.widget_compact_weekday, dayInfo.weekdayName)

            val leapTag = if (dayInfo.lunarDate.isLeap) "N" else ""
            views.setTextViewText(
                R.id.widget_compact_lunar,
                "${dayInfo.lunarDate.day}/${dayInfo.lunarDate.month}$leapTag ÂL • ${dayInfo.dayCanChi} (${dayInfo.dayZodiacAnimal})",
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + 10000,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_compact_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
