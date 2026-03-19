package com.simats.speakwell.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.simats.speakwell.utils.NotificationHelper

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("DailyReminderReceiver", "Alarm triggered, showing daily reminder.")
        
        // Ensure channels are created before showing notification
        NotificationHelper.createNotificationChannels(context)
        NotificationHelper.showDailyReminder(context)
    }
}
