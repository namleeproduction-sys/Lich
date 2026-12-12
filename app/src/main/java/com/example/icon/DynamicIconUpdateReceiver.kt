package com.example.icon

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.widget.CalendarWidgetProvider

class DynamicIconUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        DynamicAppIconManager.syncIconForToday(context)
        CalendarWidgetProvider.refreshAllWidgets(context)
    }
}
