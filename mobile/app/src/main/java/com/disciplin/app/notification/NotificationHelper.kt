package com.disciplin.app.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.disciplin.app.MainActivity

/**
 * Manages app notifications for session reminders, achievements, and nudges
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_TIMER = "discipline_timer_channel"
        const val CHANNEL_ALERTS = "discipline_alerts_channel"
        const val CHANNEL_ACHIEVEMENTS = "discipline_achievements_channel"
        const val CHANNEL_REMINDERS = "discipline_reminders_channel"
        
        const val NOTIFICATION_TIMER = 1001
        const val NOTIFICATION_SESSION_COMPLETE = 1002
        const val NOTIFICATION_ACHIEVEMENT = 1003
        const val NOTIFICATION_STREAK_WARNING = 1004
        const val NOTIFICATION_APP_LIMIT = 1005
        const val NOTIFICATION_SCHEDULED_FOCUS = 1006
    }

    private val notificationManager = NotificationManagerCompat.from(context)

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)

            // Timer channel (low importance - silent)
            val timerChannel = NotificationChannel(
                CHANNEL_TIMER,
                "Focus Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows timer progress during focus sessions"
                setShowBadge(false)
            }
            manager.createNotificationChannel(timerChannel)

            // Alerts channel (high importance)
            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "Session Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when sessions complete"
                enableVibration(true)
            }
            manager.createNotificationChannel(alertsChannel)

            // Achievements channel
            val achievementsChannel = NotificationChannel(
                CHANNEL_ACHIEVEMENTS,
                "Achievements",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Achievement unlock notifications"
            }
            manager.createNotificationChannel(achievementsChannel)

            // Reminders channel
            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Focus reminders and streak warnings"
            }
            manager.createNotificationChannel(remindersChannel)
        }
    }

    /**
     * Show session complete notification
     */
    fun showSessionComplete(sessionType: String, durationMinutes: Int) {
        if (!hasNotificationPermission()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("$sessionType Complete! 🎉")
            .setContentText("Great job! You focused for $durationMinutes minutes.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_SESSION_COMPLETE, notification)
    }

    /**
     * Show achievement unlocked notification
     */
    fun showAchievementUnlocked(title: String, description: String, emoji: String) {
        if (!hasNotificationPermission()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ACHIEVEMENTS)
            .setSmallIcon(android.R.drawable.star_on)
            .setContentTitle("$emoji Achievement Unlocked!")
            .setContentText("$title: $description")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ACHIEVEMENT, notification)
    }

    /**
     * Show streak warning notification
     */
    fun showStreakWarning(currentStreak: Int) {
        if (!hasNotificationPermission()) return

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🔥 Don't lose your streak!")
            .setContentText("You're on a $currentStreak-day streak. Focus today to keep it going!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_STREAK_WARNING, notification)
    }

    /**
     * Show app limit warning notification
     */
    fun showAppLimitWarning(appName: String, remainingMinutes: Int) {
        if (!hasNotificationPermission()) return

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⏰ App Limit Warning")
            .setContentText("$appName: $remainingMinutes minutes remaining today")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_APP_LIMIT, notification)
    }

    /**
     * Show scheduled focus reminder
     */
    fun showScheduledFocusReminder(scheduleName: String) {
        if (!hasNotificationPermission()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🎯 Time to Focus")
            .setContentText("Your scheduled focus block \"$scheduleName\" is starting now")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_SCHEDULED_FOCUS, notification)
    }

    /**
     * Cancel a specific notification
     */
    fun cancel(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }

    /**
     * Cancel all notifications
     */
    fun cancelAll() {
        notificationManager.cancelAll()
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}

