package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pomodoroDataStore by preferencesDataStore(name = "pomodoro_settings")

/**
 * Pomodoro Timer Manager
 * Structured intervals: Work → Short Break → Work → Long Break
 * Scientifically proven productivity technique
 */
class PomodoroManager(private val context: Context) {
    
    companion object {
        private val KEY_WORK_DURATION = intPreferencesKey("work_duration")
        private val KEY_SHORT_BREAK = intPreferencesKey("short_break")
        private val KEY_LONG_BREAK = intPreferencesKey("long_break")
        private val KEY_SESSIONS_BEFORE_LONG = intPreferencesKey("sessions_before_long")
        private val KEY_AUTO_START_BREAKS = booleanPreferencesKey("auto_start_breaks")
        private val KEY_AUTO_START_WORK = booleanPreferencesKey("auto_start_work")
        private val KEY_CURRENT_SESSION = intPreferencesKey("current_session")
        private val KEY_TOTAL_POMODOROS = intPreferencesKey("total_pomodoros")
        private val KEY_POMODORO_ENABLED = booleanPreferencesKey("pomodoro_enabled")
        
        // Default values (classic Pomodoro technique)
        const val DEFAULT_WORK_DURATION = 25
        const val DEFAULT_SHORT_BREAK = 5
        const val DEFAULT_LONG_BREAK = 15
        const val DEFAULT_SESSIONS_BEFORE_LONG = 4
    }
    
    data class PomodoroSettings(
        val workDuration: Int = DEFAULT_WORK_DURATION,
        val shortBreak: Int = DEFAULT_SHORT_BREAK,
        val longBreak: Int = DEFAULT_LONG_BREAK,
        val sessionsBeforeLong: Int = DEFAULT_SESSIONS_BEFORE_LONG,
        val autoStartBreaks: Boolean = true,
        val autoStartWork: Boolean = false
    )
    
    data class PomodoroState(
        val currentSession: Int = 1,
        val isBreak: Boolean = false,
        val isLongBreak: Boolean = false,
        val totalCompletedToday: Int = 0
    )
    
    enum class PomodoroPhase(val displayName: String, val emoji: String) {
        WORK("Focus Time", "🎯"),
        SHORT_BREAK("Short Break", "☕"),
        LONG_BREAK("Long Break", "🧘")
    }
    
    val settings: Flow<PomodoroSettings> = context.pomodoroDataStore.data.map { prefs ->
        PomodoroSettings(
            workDuration = prefs[KEY_WORK_DURATION] ?: DEFAULT_WORK_DURATION,
            shortBreak = prefs[KEY_SHORT_BREAK] ?: DEFAULT_SHORT_BREAK,
            longBreak = prefs[KEY_LONG_BREAK] ?: DEFAULT_LONG_BREAK,
            sessionsBeforeLong = prefs[KEY_SESSIONS_BEFORE_LONG] ?: DEFAULT_SESSIONS_BEFORE_LONG,
            autoStartBreaks = prefs[KEY_AUTO_START_BREAKS] ?: true,
            autoStartWork = prefs[KEY_AUTO_START_WORK] ?: false
        )
    }
    
    val pomodoroEnabled: Flow<Boolean> = context.pomodoroDataStore.data.map { prefs ->
        prefs[KEY_POMODORO_ENABLED] ?: false
    }
    
    val currentSession: Flow<Int> = context.pomodoroDataStore.data.map { prefs ->
        prefs[KEY_CURRENT_SESSION] ?: 1
    }
    
    val totalPomodoros: Flow<Int> = context.pomodoroDataStore.data.map { prefs ->
        prefs[KEY_TOTAL_POMODOROS] ?: 0
    }
    
    /**
     * Update Pomodoro settings
     */
    suspend fun updateSettings(settings: PomodoroSettings) {
        context.pomodoroDataStore.edit { prefs ->
            prefs[KEY_WORK_DURATION] = settings.workDuration
            prefs[KEY_SHORT_BREAK] = settings.shortBreak
            prefs[KEY_LONG_BREAK] = settings.longBreak
            prefs[KEY_SESSIONS_BEFORE_LONG] = settings.sessionsBeforeLong
            prefs[KEY_AUTO_START_BREAKS] = settings.autoStartBreaks
            prefs[KEY_AUTO_START_WORK] = settings.autoStartWork
        }
    }
    
    suspend fun setEnabled(enabled: Boolean) {
        context.pomodoroDataStore.edit { prefs ->
            prefs[KEY_POMODORO_ENABLED] = enabled
        }
    }
    
    /**
     * Complete a work session
     */
    suspend fun completeWorkSession(): PomodoroPhase {
        var nextPhase = PomodoroPhase.SHORT_BREAK
        
        context.pomodoroDataStore.edit { prefs ->
            val currentSession = prefs[KEY_CURRENT_SESSION] ?: 1
            val sessionsBeforeLong = prefs[KEY_SESSIONS_BEFORE_LONG] ?: DEFAULT_SESSIONS_BEFORE_LONG
            val totalPomodoros = prefs[KEY_TOTAL_POMODOROS] ?: 0
            
            prefs[KEY_TOTAL_POMODOROS] = totalPomodoros + 1
            
            if (currentSession % sessionsBeforeLong == 0) {
                nextPhase = PomodoroPhase.LONG_BREAK
                prefs[KEY_CURRENT_SESSION] = 1
            } else {
                nextPhase = PomodoroPhase.SHORT_BREAK
                prefs[KEY_CURRENT_SESSION] = currentSession + 1
            }
        }
        
        return nextPhase
    }
    
    /**
     * Complete a break session
     */
    suspend fun completeBreakSession(): PomodoroPhase {
        return PomodoroPhase.WORK
    }
    
    /**
     * Get duration for current phase
     */
    fun getDuration(phase: PomodoroPhase, settings: PomodoroSettings): Int {
        return when (phase) {
            PomodoroPhase.WORK -> settings.workDuration
            PomodoroPhase.SHORT_BREAK -> settings.shortBreak
            PomodoroPhase.LONG_BREAK -> settings.longBreak
        }
    }
    
    /**
     * Reset daily session counter
     */
    suspend fun resetDailyCounter() {
        context.pomodoroDataStore.edit { prefs ->
            prefs[KEY_CURRENT_SESSION] = 1
        }
    }
    
    /**
     * Get preset Pomodoro configurations
     */
    fun getPresets(): List<PomodoroPreset> = listOf(
        PomodoroPreset(
            name = "Classic",
            emoji = "⏱️",
            description = "Traditional 25/5/15 Pomodoro",
            settings = PomodoroSettings()
        ),
        PomodoroPreset(
            name = "Short Focus",
            emoji = "⚡",
            description = "15-minute focused bursts",
            settings = PomodoroSettings(
                workDuration = 15,
                shortBreak = 3,
                longBreak = 10,
                sessionsBeforeLong = 4
            )
        ),
        PomodoroPreset(
            name = "Deep Work",
            emoji = "🎯",
            description = "50-minute deep focus sessions",
            settings = PomodoroSettings(
                workDuration = 50,
                shortBreak = 10,
                longBreak = 30,
                sessionsBeforeLong = 2
            )
        ),
        PomodoroPreset(
            name = "Study Session",
            emoji = "📚",
            description = "45-minute study blocks",
            settings = PomodoroSettings(
                workDuration = 45,
                shortBreak = 10,
                longBreak = 20,
                sessionsBeforeLong = 3
            )
        )
    )
    
    data class PomodoroPreset(
        val name: String,
        val emoji: String,
        val description: String,
        val settings: PomodoroSettings
    )
}

