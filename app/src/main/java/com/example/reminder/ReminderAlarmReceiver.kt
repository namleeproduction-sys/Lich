package com.example.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.calendar.VietnameseLunarCalendar
import com.example.notes.parseDateKey

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.ensureNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val noteId = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE_ID).orEmpty()
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE)
            ?.takeIf { it.isNotBlank() }
            ?: "Nhắc nhở công việc"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_CONTENT).orEmpty()
        val dateKey = intent.getStringExtra(ReminderScheduler.EXTRA_DATE_KEY).orEmpty()
        val categoryLabel = intent.getStringExtra(ReminderScheduler.EXTRA_CATEGORY)
            ?.takeIf { it.isNotBlank() }
            ?: "Nhắc nhở"

        val dateInfoSuffix = parseDateKey(dateKey)?.let { solar ->
            val lunar = VietnameseLunarCalendar.solarToLunar(solar)
            "${solar.formatDdMmYyyy()} (Âm lịch ${lunar.formatNumeric()})"
        }

        val contentText = buildString {
            if (body.isNotBlank()) {
                append(body)
                if (dateInfoSuffix != null) {
                    append("\n")
                    append(dateInfoSuffix)
                }
            } else if (dateInfoSuffix != null) {
                append("Lịch ngày $dateInfoSuffix")
            } else {
                append("Bạn có một $categoryLabel trong Lịch")
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(ReminderScheduler.EXTRA_OPEN_NOTES, true)
            if (dateKey.isNotBlank()) {
                putExtra(ReminderScheduler.EXTRA_DATE_KEY, dateKey)
            }
        }

        val contentPendingIntent = PendingIntent.getActivity(
            context,
            ReminderScheduler.requestCodeFor(noteId.ifBlank { title }),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("$categoryLabel: $title")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val notificationId = ReminderScheduler.requestCodeFor(noteId.ifBlank { title })
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
