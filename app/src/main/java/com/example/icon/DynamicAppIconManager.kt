package com.example.icon

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.example.calendar.VietnameseLunarCalendar
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object DynamicAppIconManager {

    private const val TAG = "DynamicAppIcon"
    private const val PREFS_NAME = "dynamic_icon_prefs"
    private const val KEY_ACTIVE_ALIAS = "active_alias_suffix"
    private const val ALIAS_CLASS_PREFIX = "com.example.CalendarLauncher"
    private const val MANIFEST_DEFAULT_WEEKDAY = 4 // Thứ năm
    private const val MANIFEST_DEFAULT_DAY = 10
    private const val MIDNIGHT_ALARM_REQUEST_CODE = 702410

    private val WEEKDAY_ICON_LABELS = arrayOf(
        "Chủ nhật",
        "Thứ hai",
        "Thứ ba",
        "Thứ tư",
        "Thứ năm",
        "Thứ sáu",
        "Thứ bảy",
    )

    fun weekdayIconLabel(dayOfWeekIndex: Int): String =
        WEEKDAY_ICON_LABELS[dayOfWeekIndex.coerceIn(0, 6)]

    /**
     * Switches the active launcher activity-alias so the home screen icon displays
     * both today's real-time Vietnamese weekday (Thứ hai..Chủ nhật) and day of month (1..31),
     * then schedules the next midnight refresh.
     */
    @Synchronized
    fun syncIconForToday(context: Context) {
        val appContext = context.applicationContext
        val today = VietnameseLunarCalendar.todayVietnam()
        val targetWeekday = today.dayOfWeekIndex.coerceIn(0, 6)
        val targetDay = today.day.coerceIn(1, 31)
        val targetSuffix = suffixFor(targetWeekday, targetDay)
        val defaultSuffix = suffixFor(MANIFEST_DEFAULT_WEEKDAY, MANIFEST_DEFAULT_DAY)

        val pm = appContext.packageManager
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedSuffix = prefs.getString(KEY_ACTIVE_ALIAS, null)

        try {
            val targetComponent = componentForSuffix(appContext, targetSuffix)
            val targetState = pm.getComponentEnabledSetting(targetComponent)
            val targetIsEffectivelyEnabled = when (targetState) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
                else -> targetSuffix == defaultSuffix
            }

            // Fast O(1) path when the saved active alias already matches today and is enabled.
            if (savedSuffix == targetSuffix && targetIsEffectivelyEnabled) {
                scheduleNextMidnightUpdate(appContext)
                return
            }

            // Step 1: Always enable today's target alias FIRST so the launcher never sees 0 icons.
            if (targetState != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    targetComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }

            // Step 2: Disable only previously active and manifest-default aliases (O(1) — never sweep 217 aliases).
            // All other aliases in AndroidManifest.xml default to android:enabled="false".
            if (savedSuffix != null && savedSuffix != targetSuffix) {
                disableIfActive(pm, appContext, savedSuffix, defaultSuffix)
            }
            if (defaultSuffix != targetSuffix) {
                disableIfActive(pm, appContext, defaultSuffix, defaultSuffix)
            }

            prefs.edit().putString(KEY_ACTIVE_ALIAS, targetSuffix).apply()
            Log.d(TAG, "Updated dynamic launcher icon to ${weekdayIconLabel(targetWeekday)} $targetDay")
        } catch (e: Exception) {
            Log.w(TAG, "Unable to update dynamic launcher icon: ${e.message}")
        }

        scheduleNextMidnightUpdate(appContext)
    }

    fun scheduleNextMidnightUpdate(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val nextMidnight = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 5)
            set(Calendar.MILLISECOND, 0)
        }

        val intent = Intent(appContext, DynamicIconUpdateReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            MIDNIGHT_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC,
                    nextMidnight.timeInMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC,
                    nextMidnight.timeInMillis,
                    pendingIntent,
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to schedule midnight icon refresh: ${e.message}")
        }
    }

    private fun disableIfActive(
        pm: PackageManager,
        context: Context,
        suffix: String,
        defaultSuffix: String,
    ) {
        val component = componentForSuffix(context, suffix)
        val state = pm.getComponentEnabledSetting(component)
        val needsDisable = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
            (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && suffix == defaultSuffix)
        if (needsDisable) {
            pm.setComponentEnabledSetting(
                component,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    private fun suffixFor(weekday: Int, day: Int): String =
        String.format(Locale.US, "W%dD%02d", weekday.coerceIn(0, 6), day.coerceIn(1, 31))

    private fun componentForSuffix(context: Context, suffix: String): ComponentName =
        ComponentName(context.packageName, "$ALIAS_CLASS_PREFIX$suffix")
}
