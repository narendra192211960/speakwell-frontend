package com.simats.speakwell.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.simats.speakwell.LoginActivity
import com.simats.speakwell.R

object NotificationHelper {
    private const val STREAK_CHANNEL_ID = "streak_milestone_channel"
    private const val DAILY_REMINDER_CHANNEL_ID = "daily_reminder_channel"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val streakChannel = NotificationChannel(
                STREAK_CHANNEL_ID,
                "Streak Milestones",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for streak achievements"
            }

            val reminderChannel = NotificationChannel(
                DAILY_REMINDER_CHANNEL_ID,
                "Daily Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily practice reminders"
            }

            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(streakChannel)
            notificationManager.createNotificationChannel(reminderChannel)
        }
    }

    fun showStreakMilestone(context: Context, streakCount: Int) {
        val intent = Intent(context, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, STREAK_CHANNEL_ID)
            .setSmallIcon(R.drawable.logo) // Ensure this icon exists
            .setContentTitle("Streak Update!")
            .setContentText("🎉 You achieved $streakCount-day streak! Keep practicing daily to increase your streak!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Use a unique ID based on streak to avoid overriding, or hardcode to replace
        notificationManager.notify(1001, builder.build())
    }

    fun showDailyReminder(context: Context) {
        val intent = Intent(context, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, DAILY_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.logo)
            .setContentTitle("Daily Practice Reminder")
            .setContentText("This is your reminder. Practice today and maintain your streak!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(1002, builder.build())
    }
}
