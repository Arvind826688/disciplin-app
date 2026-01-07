package com.disciplin.app.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.focusNudgeDataStore by preferencesDataStore(name = "focus_nudges")

/**
 * Focus Nudge Manager
 * Sends subtle, non-intrusive reminder notifications
 * Encourages focus without being annoying
 */
class FocusNudgeManager(private val context: Context) {
    
    companion object {
        private val KEY_NUDGES_ENABLED = booleanPreferencesKey("nudges_enabled")
        private val KEY_STREAK_REMINDERS = booleanPreferencesKey("streak_reminders")
        private val KEY_LIMIT_WARNINGS = booleanPreferencesKey("limit_warnings")
        private val KEY_SCHEDULED_REMINDERS = booleanPreferencesKey("scheduled_reminders")
        private val KEY_QUIET_HOURS_START = intPreferencesKey("quiet_hours_start")
        private val KEY_QUIET_HOURS_END = intPreferencesKey("quiet_hours_end")
        private val KEY_MAX_NUDGES_PER_DAY = intPreferencesKey("max_nudges_day")
        private val KEY_NUDGES_SENT_TODAY = intPreferencesKey("nudges_sent_today")
        private val KEY_LAST_NUDGE_DATE = longPreferencesKey("last_nudge_date")
        
        const val CHANNEL_ID = "focus_nudges"
        const val NOTIFICATION_ID_STREAK = 2001
        const val NOTIFICATION_ID_LIMIT = 2002
        const val NOTIFICATION_ID_SCHEDULE = 2003
        const val NOTIFICATION_ID_MOTIVATION = 2004
    }
    
    enum class NudgeType(val title: String, val priority: Int) {
        STREAK_AT_RISK("Streak at risk!", NotificationCompat.PRIORITY_HIGH),
        LIMIT_WARNING("Approaching limit", NotificationCompat.PRIORITY_DEFAULT),
        SCHEDULED_START("Time to focus", NotificationCompat.PRIORITY_HIGH),
        MOTIVATION("Quick reminder", NotificationCompat.PRIORITY_LOW),
        GOAL_PROGRESS("Goal update", NotificationCompat.PRIORITY_LOW)
    }
    
    data class NudgeSettings(
        val enabled: Boolean = true,
        val streakReminders: Boolean = true,
        val limitWarnings: Boolean = true,
        val scheduledReminders: Boolean = true,
        val quietHoursStart: Int = 22, // 10 PM
        val quietHoursEnd: Int = 8, // 8 AM
        val maxNudgesPerDay: Int = 5,
        val nudgesSentToday: Int = 0
    )
    
    val settings: Flow<NudgeSettings> = context.focusNudgeDataStore.data.map { prefs ->
        NudgeSettings(
            enabled = prefs[KEY_NUDGES_ENABLED] ?: true,
            streakReminders = prefs[KEY_STREAK_REMINDERS] ?: true,
            limitWarnings = prefs[KEY_LIMIT_WARNINGS] ?: true,
            scheduledReminders = prefs[KEY_SCHEDULED_REMINDERS] ?: true,
            quietHoursStart = prefs[KEY_QUIET_HOURS_START] ?: 22,
            quietHoursEnd = prefs[KEY_QUIET_HOURS_END] ?: 8,
            maxNudgesPerDay = prefs[KEY_MAX_NUDGES_PER_DAY] ?: 5,
            nudgesSentToday = prefs[KEY_NUDGES_SENT_TODAY] ?: 0
        )
    }
    
    /**
     * Send a focus nudge notification
     */
    suspend fun sendNudge(type: NudgeType, message: String): Boolean {
        // Check if nudges are allowed
        var canSend = false
        context.focusNudgeDataStore.data.collect { prefs ->
            val enabled = prefs[KEY_NUDGES_ENABLED] ?: true
            val sentToday = prefs[KEY_NUDGES_SENT_TODAY] ?: 0
            val maxPerDay = prefs[KEY_MAX_NUDGES_PER_DAY] ?: 5
            
            canSend = enabled && sentToday < maxPerDay && !isQuietHours(prefs)
        }
        
        if (!canSend) return false
        
        // Create notification
        createNotificationChannel()
        showNotification(type, message)
        
        // Increment counter
        context.focusNudgeDataStore.edit { prefs ->
            val current = prefs[KEY_NUDGES_SENT_TODAY] ?: 0
            prefs[KEY_NUDGES_SENT_TODAY] = current + 1
        }
        
        return true
    }
    
    /**
     * Send streak at risk reminder
     */
    suspend fun sendStreakReminder(currentStreak: Int) {
        val messages = listOf(
            "🔥 Your $currentStreak-day streak needs you! Start a quick 10-min session.",
            "⚠️ Don't let your $currentStreak-day streak end today!",
            "💪 $currentStreak days strong - keep it going with a focus session!"
        )
        sendNudge(NudgeType.STREAK_AT_RISK, messages.random())
    }
    
    /**
     * Send app limit warning
     */
    suspend fun sendLimitWarning(appName: String, minutesRemaining: Int) {
        val message = "⏰ $appName: Only $minutesRemaining minutes left of your daily limit"
        sendNudge(NudgeType.LIMIT_WARNING, message)
    }
    
    /**
     * Send scheduled session reminder
     */
    suspend fun sendScheduledReminder(sessionName: String, minutesUntil: Int) {
        val message = if (minutesUntil <= 0) {
            "🎯 Time to start: $sessionName"
        } else {
            "⏰ $sessionName starts in $minutesUntil minutes"
        }
        sendNudge(NudgeType.SCHEDULED_START, message)
    }
    
    /**
     * Send motivational nudge (random, subtle)
     */
    suspend fun sendMotivationalNudge() {
        val messages = listOf(
            "💡 Quick focus session? Just 10 minutes can make a difference.",
            "🧠 Your future self will thank you for staying focused today.",
            "⭐ Small steps, big results. Ready for a focus session?",
            "🎯 Channel your energy into something meaningful.",
            "🚀 Great achievements start with a single focused moment."
        )
        sendNudge(NudgeType.MOTIVATION, messages.random())
    }
    
    private fun isQuietHours(prefs: androidx.datastore.preferences.core.Preferences): Boolean {
        val start = prefs[KEY_QUIET_HOURS_START] ?: 22
        val end = prefs[KEY_QUIET_HOURS_END] ?: 8
        val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        
        return if (start > end) {
            // Crosses midnight (e.g., 22:00 - 08:00)
            currentHour >= start || currentHour < end
        } else {
            currentHour in start until end
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Focus Nudges",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Subtle reminders to stay focused"
                enableVibration(false) // Subtle - no vibration
            }
            
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
    
    private fun showNotification(type: NudgeType, message: String) {
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        
        val openIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(type.title)
            .setContentText(message)
            .setPriority(type.priority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        val notificationId = when (type) {
            NudgeType.STREAK_AT_RISK -> NOTIFICATION_ID_STREAK
            NudgeType.LIMIT_WARNING -> NOTIFICATION_ID_LIMIT
            NudgeType.SCHEDULED_START -> NOTIFICATION_ID_SCHEDULE
            else -> NOTIFICATION_ID_MOTIVATION
        }
        
        notificationManager.notify(notificationId, notification)
    }
    
    /**
     * Reset daily counter (call at midnight)
     */
    suspend fun resetDailyCounter() {
        context.focusNudgeDataStore.edit { prefs ->
            prefs[KEY_NUDGES_SENT_TODAY] = 0
        }
    }
    
    /**
     * Update settings
     */
    suspend fun updateSettings(settings: NudgeSettings) {
        context.focusNudgeDataStore.edit { prefs ->
            prefs[KEY_NUDGES_ENABLED] = settings.enabled
            prefs[KEY_STREAK_REMINDERS] = settings.streakReminders
            prefs[KEY_LIMIT_WARNINGS] = settings.limitWarnings
            prefs[KEY_SCHEDULED_REMINDERS] = settings.scheduledReminders
            prefs[KEY_QUIET_HOURS_START] = settings.quietHoursStart
            prefs[KEY_QUIET_HOURS_END] = settings.quietHoursEnd
            prefs[KEY_MAX_NUDGES_PER_DAY] = settings.maxNudgesPerDay
        }
    }
}

