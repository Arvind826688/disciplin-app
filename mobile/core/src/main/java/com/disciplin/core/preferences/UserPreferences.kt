package com.disciplin.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Extension to create DataStore instance
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "disciplin_preferences")

/**
 * Theme options for the app
 */
enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

/**
 * Timer configuration data class
 */
data class TimerPreferences(
    val workDurationMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val longBreakInterval: Int = 4, // Every N work sessions
    val autoStartBreak: Boolean = false,
    val autoStartWork: Boolean = false,
    val enableVibration: Boolean = true,
    val enableSound: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val strictModeEnabled: Boolean = false,
    val dailyGoalMinutes: Int = 120, // 2 hours default
    val showNotificationProgress: Boolean = true,
    val keepScreenOn: Boolean = false
)

/**
 * User preferences manager using DataStore
 */
class UserPreferences(private val context: Context) {

    private object PreferencesKeys {
        val WORK_DURATION = intPreferencesKey("work_duration_minutes")
        val SHORT_BREAK = intPreferencesKey("short_break_minutes")
        val LONG_BREAK = intPreferencesKey("long_break_minutes")
        val LONG_BREAK_INTERVAL = intPreferencesKey("long_break_interval")
        val AUTO_START_BREAK = booleanPreferencesKey("auto_start_break")
        val AUTO_START_WORK = booleanPreferencesKey("auto_start_work")
        val ENABLE_VIBRATION = booleanPreferencesKey("enable_vibration")
        val ENABLE_SOUND = booleanPreferencesKey("enable_sound")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val STRICT_MODE = booleanPreferencesKey("strict_mode")
        val DAILY_GOAL = intPreferencesKey("daily_goal_minutes")
        val SHOW_NOTIFICATION_PROGRESS = booleanPreferencesKey("show_notification_progress")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LAST_SESSION_DAY = stringPreferencesKey("last_session_day")
    }

    /**
     * Flow of timer preferences - reactive updates
     */
    val timerPreferences: Flow<TimerPreferences> = context.dataStore.data.map { preferences ->
        TimerPreferences(
            workDurationMinutes = preferences[PreferencesKeys.WORK_DURATION] ?: 25,
            shortBreakMinutes = preferences[PreferencesKeys.SHORT_BREAK] ?: 5,
            longBreakMinutes = preferences[PreferencesKeys.LONG_BREAK] ?: 15,
            longBreakInterval = preferences[PreferencesKeys.LONG_BREAK_INTERVAL] ?: 4,
            autoStartBreak = preferences[PreferencesKeys.AUTO_START_BREAK] ?: false,
            autoStartWork = preferences[PreferencesKeys.AUTO_START_WORK] ?: false,
            enableVibration = preferences[PreferencesKeys.ENABLE_VIBRATION] ?: true,
            enableSound = preferences[PreferencesKeys.ENABLE_SOUND] ?: true,
            themeMode = ThemeMode.valueOf(preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name),
            strictModeEnabled = preferences[PreferencesKeys.STRICT_MODE] ?: false,
            dailyGoalMinutes = preferences[PreferencesKeys.DAILY_GOAL] ?: 120,
            showNotificationProgress = preferences[PreferencesKeys.SHOW_NOTIFICATION_PROGRESS] ?: true,
            keepScreenOn = preferences[PreferencesKeys.KEEP_SCREEN_ON] ?: false
        )
    }

    /**
     * Check if onboarding has been completed
     */
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
    }

    /**
     * Current streak flow
     */
    val currentStreak: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.CURRENT_STREAK] ?: 0
    }

    // ========== Update Methods ==========

    suspend fun setWorkDuration(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WORK_DURATION] = minutes.coerceIn(1, 180)
        }
    }

    suspend fun setShortBreakDuration(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHORT_BREAK] = minutes.coerceIn(1, 30)
        }
    }

    suspend fun setLongBreakDuration(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LONG_BREAK] = minutes.coerceIn(5, 60)
        }
    }

    suspend fun setLongBreakInterval(sessions: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LONG_BREAK_INTERVAL] = sessions.coerceIn(1, 10)
        }
    }

    suspend fun setAutoStartBreak(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_START_BREAK] = enabled
        }
    }

    suspend fun setAutoStartWork(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_START_WORK] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ENABLE_VIBRATION] = enabled
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ENABLE_SOUND] = enabled
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    suspend fun setStrictMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.STRICT_MODE] = enabled
        }
    }

    suspend fun setDailyGoal(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DAILY_GOAL] = minutes.coerceIn(15, 480)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun updateStreak(streak: Int, lastSessionDay: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CURRENT_STREAK] = streak
            preferences[PreferencesKeys.LAST_SESSION_DAY] = lastSessionDay
        }
    }

    /**
     * Update all timer preferences at once
     */
    suspend fun updateTimerPreferences(prefs: TimerPreferences) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WORK_DURATION] = prefs.workDurationMinutes
            preferences[PreferencesKeys.SHORT_BREAK] = prefs.shortBreakMinutes
            preferences[PreferencesKeys.LONG_BREAK] = prefs.longBreakMinutes
            preferences[PreferencesKeys.LONG_BREAK_INTERVAL] = prefs.longBreakInterval
            preferences[PreferencesKeys.AUTO_START_BREAK] = prefs.autoStartBreak
            preferences[PreferencesKeys.AUTO_START_WORK] = prefs.autoStartWork
            preferences[PreferencesKeys.ENABLE_VIBRATION] = prefs.enableVibration
            preferences[PreferencesKeys.ENABLE_SOUND] = prefs.enableSound
            preferences[PreferencesKeys.THEME_MODE] = prefs.themeMode.name
            preferences[PreferencesKeys.STRICT_MODE] = prefs.strictModeEnabled
            preferences[PreferencesKeys.DAILY_GOAL] = prefs.dailyGoalMinutes
            preferences[PreferencesKeys.SHOW_NOTIFICATION_PROGRESS] = prefs.showNotificationProgress
            preferences[PreferencesKeys.KEEP_SCREEN_ON] = prefs.keepScreenOn
        }
    }
}
