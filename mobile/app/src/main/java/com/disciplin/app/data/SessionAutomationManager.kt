package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionAutoDataStore by preferencesDataStore(name = "session_auto")

/**
 * Session Automation Manager
 * Handles auto-start, auto-pause on inactivity, loophole-free blocking
 * Ensures blocking stays active during breaks
 */
class SessionAutomationManager(private val context: Context) {
    
    companion object {
        private val KEY_AUTO_START_SCHEDULED = booleanPreferencesKey("auto_start_scheduled")
        private val KEY_AUTO_PAUSE_INACTIVITY = booleanPreferencesKey("auto_pause_inactivity")
        private val KEY_INACTIVITY_TIMEOUT = intPreferencesKey("inactivity_timeout_minutes")
        private val KEY_LOOPHOLE_FREE = booleanPreferencesKey("loophole_free_blocking")
        private val KEY_BLOCK_DURING_BREAKS = booleanPreferencesKey("block_during_breaks")
        private val KEY_LAST_ACTIVITY = longPreferencesKey("last_activity_time")
        private val KEY_AUTO_RESUME = booleanPreferencesKey("auto_resume_after_break")
        private val KEY_NOTIFICATION_DURING_BLOCK = booleanPreferencesKey("block_notifications")
        private val KEY_GRADUAL_UNLOCK = booleanPreferencesKey("gradual_unlock")
        
        // Default timeout: 5 minutes
        const val DEFAULT_INACTIVITY_TIMEOUT = 5
    }
    
    data class AutomationSettings(
        val autoStartScheduled: Boolean = true,
        val autoPauseOnInactivity: Boolean = false,
        val inactivityTimeoutMinutes: Int = DEFAULT_INACTIVITY_TIMEOUT,
        val loopholeFreeBlocking: Boolean = true,
        val blockDuringBreaks: Boolean = true,
        val autoResumeAfterBreak: Boolean = true,
        val blockNotifications: Boolean = false,
        val gradualUnlock: Boolean = false
    )
    
    val settings: Flow<AutomationSettings> = context.sessionAutoDataStore.data.map { prefs ->
        AutomationSettings(
            autoStartScheduled = prefs[KEY_AUTO_START_SCHEDULED] ?: true,
            autoPauseOnInactivity = prefs[KEY_AUTO_PAUSE_INACTIVITY] ?: false,
            inactivityTimeoutMinutes = prefs[KEY_INACTIVITY_TIMEOUT] ?: DEFAULT_INACTIVITY_TIMEOUT,
            loopholeFreeBlocking = prefs[KEY_LOOPHOLE_FREE] ?: true,
            blockDuringBreaks = prefs[KEY_BLOCK_DURING_BREAKS] ?: true,
            autoResumeAfterBreak = prefs[KEY_AUTO_RESUME] ?: true,
            blockNotifications = prefs[KEY_NOTIFICATION_DURING_BLOCK] ?: false,
            gradualUnlock = prefs[KEY_GRADUAL_UNLOCK] ?: false
        )
    }
    
    suspend fun updateSettings(settings: AutomationSettings) {
        context.sessionAutoDataStore.edit { prefs ->
            prefs[KEY_AUTO_START_SCHEDULED] = settings.autoStartScheduled
            prefs[KEY_AUTO_PAUSE_INACTIVITY] = settings.autoPauseOnInactivity
            prefs[KEY_INACTIVITY_TIMEOUT] = settings.inactivityTimeoutMinutes
            prefs[KEY_LOOPHOLE_FREE] = settings.loopholeFreeBlocking
            prefs[KEY_BLOCK_DURING_BREAKS] = settings.blockDuringBreaks
            prefs[KEY_AUTO_RESUME] = settings.autoResumeAfterBreak
            prefs[KEY_NOTIFICATION_DURING_BLOCK] = settings.blockNotifications
            prefs[KEY_GRADUAL_UNLOCK] = settings.gradualUnlock
        }
    }
    
    /**
     * Record activity to reset inactivity timer
     */
    suspend fun recordActivity() {
        context.sessionAutoDataStore.edit { prefs ->
            prefs[KEY_LAST_ACTIVITY] = System.currentTimeMillis()
        }
    }
    
    /**
     * Check if session should auto-pause due to inactivity
     */
    suspend fun shouldAutoPause(): Boolean {
        var should = false
        context.sessionAutoDataStore.data.collect { prefs ->
            val autoPause = prefs[KEY_AUTO_PAUSE_INACTIVITY] ?: false
            if (!autoPause) {
                should = false
                return@collect
            }
            
            val lastActivity = prefs[KEY_LAST_ACTIVITY] ?: System.currentTimeMillis()
            val timeout = prefs[KEY_INACTIVITY_TIMEOUT] ?: DEFAULT_INACTIVITY_TIMEOUT
            val elapsed = System.currentTimeMillis() - lastActivity
            
            should = elapsed > timeout * 60 * 1000L
        }
        return should
    }
    
    /**
     * Check if blocking should apply during break period
     */
    suspend fun shouldBlockDuringBreak(): Boolean {
        var result = true
        context.sessionAutoDataStore.data.collect { prefs ->
            result = prefs[KEY_BLOCK_DURING_BREAKS] ?: true
        }
        return result
    }
    
    /**
     * Set auto-start for scheduled sessions
     */
    suspend fun setAutoStartScheduled(enabled: Boolean) {
        context.sessionAutoDataStore.edit { prefs ->
            prefs[KEY_AUTO_START_SCHEDULED] = enabled
        }
    }
    
    /**
     * Set loophole-free blocking (blocks remain during breaks)
     */
    suspend fun setLoopholeFreeBlocking(enabled: Boolean) {
        context.sessionAutoDataStore.edit { prefs ->
            prefs[KEY_LOOPHOLE_FREE] = enabled
            if (enabled) {
                prefs[KEY_BLOCK_DURING_BREAKS] = true
            }
        }
    }
    
    /**
     * Configure inactivity timeout
     */
    suspend fun setInactivityTimeout(minutes: Int) {
        context.sessionAutoDataStore.edit { prefs ->
            prefs[KEY_INACTIVITY_TIMEOUT] = minutes.coerceIn(1, 30)
        }
    }
    
    /**
     * Enable/disable auto-pause on inactivity
     */
    suspend fun setAutoPauseOnInactivity(enabled: Boolean) {
        context.sessionAutoDataStore.edit { prefs ->
            prefs[KEY_AUTO_PAUSE_INACTIVITY] = enabled
        }
    }
    
    /**
     * Get automation status for UI display
     */
    fun getAutomationStatus(settings: AutomationSettings): List<AutomationFeature> {
        return listOf(
            AutomationFeature(
                name = "Auto-Start Scheduled",
                description = "Sessions start automatically at scheduled times",
                enabled = settings.autoStartScheduled,
                icon = "⏰"
            ),
            AutomationFeature(
                name = "Loophole-Free Blocking",
                description = "Blocks stay active during breaks and transitions",
                enabled = settings.loopholeFreeBlocking,
                icon = "🔒"
            ),
            AutomationFeature(
                name = "Auto-Pause on Inactivity",
                description = "Pause timer when phone is idle for ${settings.inactivityTimeoutMinutes}min",
                enabled = settings.autoPauseOnInactivity,
                icon = "⏸️"
            ),
            AutomationFeature(
                name = "Block Notifications",
                description = "Hide notifications from blocked apps",
                enabled = settings.blockNotifications,
                icon = "🔕"
            ),
            AutomationFeature(
                name = "Gradual Unlock",
                description = "Slowly restore access after session ends",
                enabled = settings.gradualUnlock,
                icon = "🔓"
            )
        )
    }
    
    data class AutomationFeature(
        val name: String,
        val description: String,
        val enabled: Boolean,
        val icon: String
    )
}

