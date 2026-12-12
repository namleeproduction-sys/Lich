package com.example.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.R
import com.example.notes.CalendarNote
import com.example.notes.parseDateKey
import java.util.Calendar

object ReminderScheduler {

    const val CHANNEL_ID = "lich_van_nien_reminders"
    const val EXTRA_NOTE_ID = "extra_note_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_CONTENT = "extra_content"
    const val EXTRA_DATE_KEY = "extra_date_key"
    const val EXTRA_CATEGORY = "extra_category"
    const val EXTRA_OPEN_NOTES = "extra_open_notes"

    private const val TAG = "ReminderScheduler"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.reminder_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.reminder_channel_description)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun syncReminders(context: Context, notes: List<CalendarNote>) {
        ensureNotificationChannel(context)
        notes.forEach { note ->
            if (note.id.isNotBlank()) {
                if (note.reminderEnabled && !note.completed) {
                    scheduleReminder(context, note)
                } else {
                    cancelReminder(context, note.id)
                }
            }
        }
    }

    fun scheduleReminder(context: Context, note: CalendarNote) {
        if (note.id.isBlank() || !note.reminderEnabled || note.completed) {
            if (note.id.isNotBlank()) cancelReminder(context, note.id)
            return
        }
        val solarDate = parseDateKey(note.dateKey) ?: return
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, solarDate.year)
            set(Calendar.MONTH, solarDate.month - 1)
            set(Calendar.DAY_OF_MONTH, solarDate.day)
            set(Calendar.HOUR_OF_DAY, note.reminderHour.coerceIn(0, 23))
            set(Calendar.MINUTE, note.reminderMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val triggerAtMillis = cal.timeInMillis
        if (triggerAtMillis <= System.currentTimeMillis()) {
            // Reminder time is in the past; skip scheduling an immediate stale alarm.
            return
        }

        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context, note)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Unable to schedule reminder alarm: ${e.message}")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to schedule reminder alarm: ${e.message}")
        }
    }

    fun cancelReminder(context: Context, noteId: String) {
        if (noteId.isBlank()) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(noteId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun buildAlarmPendingIntent(context: Context, note: CalendarNote): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_NOTE_ID, note.id)
            putExtra(EXTRA_TITLE, note.title)
            putExtra(EXTRA_CONTENT, note.content)
            putExtra(EXTRA_DATE_KEY, note.dateKey)
            putExtra(EXTRA_CATEGORY, note.categoryEnum().label)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeFor(note.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun requestCodeFor(noteId: String): Int = noteId.hashCode() and 0x7FFFFFFF
}
