package com.disciplin.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.disciplin.app.service.TimerService

/**
 * Application class for Discipline app
 */
class DisciplineApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            // Timer channel
            val timerChannel = NotificationChannel(
                TimerService.NOTIFICATION_CHANNEL_ID,
                "Focus Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows timer status while focusing"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(timerChannel)

            // Alerts channel for session completion
            val alertsChannel = NotificationChannel(
                "discipline_alerts_channel",
                "Session Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when focus sessions complete"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(alertsChannel)
        }
    }
}

