package com.disciplin.app.receiver

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

/**
 * Schedule Alarm Receiver
 * Handles scheduled session auto-start, notifications for upcoming blocks
 */
class ScheduleAlarmReceiver : BroadcastReceiver() {
    
    companion object {
        const val ACTION_START_SCHEDULED_SESSION = "com.disciplin.app.START_SCHEDULED_SESSION"
        const val ACTION_UPCOMING_SCHEDULE_REMINDER = "com.disciplin.app.UPCOMING_SCHEDULE"
        const val ACTION_SCHEDULE_ENDED = "com.disciplin.app.SCHEDULE_ENDED"
        
        const val EXTRA_SCHEDULE_ID = "schedule_id"
        const val EXTRA_DURATION_MINUTES = "duration_minutes"
        const val EXTRA_PROFILE_ID = "profile_id"
        const val EXTRA_AUTO_START = "auto_start"
        
        const val CHANNEL_ID = "discipline_schedules"
        const val NOTIFICATION_ID_UPCOMING = 1001
        const val NOTIFICATION_ID_STARTED = 1002
        
        /**
         * Schedule a session to start at a specific time
         */
        fun scheduleSession(
            context: Context,
            scheduleId: String,
            triggerTimeMillis: Long,
            durationMinutes: Int,
            profileId: String?,
            autoStart: Boolean
        ) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            val intent = Intent(context, ScheduleAlarmReceiver::class.java).apply {
                action = if (autoStart) ACTION_START_SCHEDULED_SESSION else ACTION_UPCOMING_SCHEDULE_REMINDER
                putExtra(EXTRA_SCHEDULE_ID, scheduleId)
                putExtra(EXTRA_DURATION_MINUTES, durationMinutes)
                putExtra(EXTRA_PROFILE_ID, profileId)
                putExtra(EXTRA_AUTO_START, autoStart)
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                scheduleId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Use setExactAndAllowWhileIdle for reliable scheduling
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMillis,
                    pendingIntent
                )
            }
        }
        
        /**
         * Cancel a scheduled session
         */
        fun cancelSchedule(context: Context, scheduleId: String) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            val intent = Intent(context, ScheduleAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                scheduleId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            alarmManager.cancel(pendingIntent)
        }
        
        /**
         * Create notification channel (call in Application.onCreate)
         */
        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Scheduled Sessions",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications for scheduled focus sessions"
                    enableVibration(true)
                }
                
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
            }
        }
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_START_SCHEDULED_SESSION -> {
                handleAutoStartSession(context, intent)
            }
            ACTION_UPCOMING_SCHEDULE_REMINDER -> {
                handleUpcomingReminder(context, intent)
            }
            ACTION_SCHEDULE_ENDED -> {
                handleScheduleEnded(context, intent)
            }
        }
    }
    
    private fun handleAutoStartSession(context: Context, intent: Intent) {
        val scheduleId = intent.getStringExtra(EXTRA_SCHEDULE_ID) ?: return
        val durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, 25)
        val profileId = intent.getStringExtra(EXTRA_PROFILE_ID)
        
        // Show notification that session is starting
        showStartingNotification(context, durationMinutes)
        
        // Launch app with auto-start intent
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        launchIntent?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("action", "auto_start_session")
            putExtra("duration", durationMinutes)
            putExtra("profile_id", profileId)
            putExtra("schedule_id", scheduleId)
        }
        context.startActivity(launchIntent)
    }
    
    private fun handleUpcomingReminder(context: Context, intent: Intent) {
        val durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, 25)
        
        showUpcomingNotification(context, durationMinutes)
    }
    
    private fun handleScheduleEnded(context: Context, intent: Intent) {
        // Send broadcast to app to end current blocking
        val endIntent = Intent("com.disciplin.app.SCHEDULE_ENDED")
        endIntent.setPackage(context.packageName)
        context.sendBroadcast(endIntent)
    }
    
    private fun showStartingNotification(context: Context, durationMinutes: Int) {
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("🎯 Focus Session Starting")
            .setContentText("Your scheduled ${durationMinutes}min session is beginning now")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID_STARTED, notification)
    }
    
    private fun showUpcomingNotification(context: Context, durationMinutes: Int) {
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        
        // Create intent to open app
        val openIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("⏰ Focus Session in 5 minutes")
            .setContentText("Your ${durationMinutes}min session is about to start")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_media_play,
                "Start Now",
                pendingIntent
            )
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID_UPCOMING, notification)
    }
}

