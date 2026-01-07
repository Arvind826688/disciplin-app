package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.crashRecoveryDataStore by preferencesDataStore(name = "crash_recovery")

/**
 * Crash Recovery Manager
 * Handles session persistence and recovery after app crash/force-stop
 * Ensures blocking state is restored on restart
 */
class CrashRecoveryManager(private val context: Context) {
    
    companion object {
        private val KEY_SESSION_ACTIVE = booleanPreferencesKey("session_active")
        private val KEY_SESSION_START = longPreferencesKey("session_start_time")
        private val KEY_SESSION_DURATION = intPreferencesKey("session_duration_minutes")
        private val KEY_SESSION_ELAPSED = intPreferencesKey("session_elapsed_seconds")
        private val KEY_BLOCKING_ACTIVE = booleanPreferencesKey("blocking_active")
        private val KEY_PROFILE_ID = stringPreferencesKey("active_profile_id")
        private val KEY_STRICTNESS_LEVEL = intPreferencesKey("strictness_level")
        private val KEY_LAST_HEARTBEAT = longPreferencesKey("last_heartbeat")
        private val KEY_CRASH_COUNT = intPreferencesKey("crash_count")
        private val KEY_SESSION_DATA = stringPreferencesKey("session_data_json")
        
        private val gson = Gson()
        
        // Heartbeat interval (ms)
        const val HEARTBEAT_INTERVAL = 30_000L
        // Max time without heartbeat to consider crashed
        const val CRASH_THRESHOLD = 60_000L
    }
    
    data class SessionState(
        val isActive: Boolean = false,
        val startTime: Long = 0L,
        val durationMinutes: Int = 0,
        val elapsedSeconds: Int = 0,
        val blockingActive: Boolean = false,
        val profileId: String? = null,
        val strictnessLevel: Int = 1,
        val lastHeartbeat: Long = 0L
    )
    
    data class RecoveryResult(
        val shouldRecover: Boolean,
        val sessionState: SessionState?,
        val reason: String
    )
    
    val sessionState: Flow<SessionState> = context.crashRecoveryDataStore.data.map { prefs ->
        SessionState(
            isActive = prefs[KEY_SESSION_ACTIVE] ?: false,
            startTime = prefs[KEY_SESSION_START] ?: 0L,
            durationMinutes = prefs[KEY_SESSION_DURATION] ?: 0,
            elapsedSeconds = prefs[KEY_SESSION_ELAPSED] ?: 0,
            blockingActive = prefs[KEY_BLOCKING_ACTIVE] ?: false,
            profileId = prefs[KEY_PROFILE_ID],
            strictnessLevel = prefs[KEY_STRICTNESS_LEVEL] ?: 1,
            lastHeartbeat = prefs[KEY_LAST_HEARTBEAT] ?: 0L
        )
    }
    
    /**
     * Start tracking a session for recovery
     */
    suspend fun startSession(
        durationMinutes: Int,
        profileId: String?,
        strictnessLevel: Int
    ) {
        context.crashRecoveryDataStore.edit { prefs ->
            prefs[KEY_SESSION_ACTIVE] = true
            prefs[KEY_SESSION_START] = System.currentTimeMillis()
            prefs[KEY_SESSION_DURATION] = durationMinutes
            prefs[KEY_SESSION_ELAPSED] = 0
            prefs[KEY_BLOCKING_ACTIVE] = true
            prefs[KEY_PROFILE_ID] = profileId ?: ""
            prefs[KEY_STRICTNESS_LEVEL] = strictnessLevel
            prefs[KEY_LAST_HEARTBEAT] = System.currentTimeMillis()
        }
    }
    
    /**
     * Update session progress (call periodically)
     */
    suspend fun updateProgress(elapsedSeconds: Int) {
        context.crashRecoveryDataStore.edit { prefs ->
            prefs[KEY_SESSION_ELAPSED] = elapsedSeconds
            prefs[KEY_LAST_HEARTBEAT] = System.currentTimeMillis()
        }
    }
    
    /**
     * Record heartbeat to detect crashes
     */
    suspend fun heartbeat() {
        context.crashRecoveryDataStore.edit { prefs ->
            prefs[KEY_LAST_HEARTBEAT] = System.currentTimeMillis()
        }
    }
    
    /**
     * Convenience method to update heartbeat from non-coroutine context
     * (Used in Activity lifecycle callbacks)
     */
    fun updateHeartbeat() {
        CoroutineScope(Dispatchers.IO).launch {
            heartbeat()
        }
    }
    
    /**
     * End session normally
     */
    suspend fun endSession() {
        context.crashRecoveryDataStore.edit { prefs ->
            prefs[KEY_SESSION_ACTIVE] = false
            prefs[KEY_BLOCKING_ACTIVE] = false
            prefs.remove(KEY_PROFILE_ID)
        }
    }
    
    /**
     * Check if recovery is needed on app start
     */
    suspend fun checkRecovery(): RecoveryResult {
        val state = sessionState.first()
        
        if (!state.isActive) {
            return RecoveryResult(
                shouldRecover = false,
                sessionState = null,
                reason = "No active session"
            )
        }
        
        val now = System.currentTimeMillis()
        val timeSinceHeartbeat = now - state.lastHeartbeat
        
        // Check if session should have ended
        val expectedEnd = state.startTime + (state.durationMinutes * 60 * 1000L)
        if (now > expectedEnd) {
            // Session would have completed - mark as done
            endSession()
            return RecoveryResult(
                shouldRecover = false,
                sessionState = state,
                reason = "Session time completed during interruption"
            )
        }
        
        // Check if was likely a crash
        if (timeSinceHeartbeat > CRASH_THRESHOLD) {
            incrementCrashCount()
            return RecoveryResult(
                shouldRecover = true,
                sessionState = state,
                reason = "App was unexpectedly terminated"
            )
        }
        
        return RecoveryResult(
            shouldRecover = true,
            sessionState = state,
            reason = "Session was interrupted"
        )
    }
    
    /**
     * Calculate remaining time for a recovered session
     */
    fun calculateRemainingTime(state: SessionState): Int {
        val now = System.currentTimeMillis()
        val elapsedMs = now - state.startTime
        val totalMs = state.durationMinutes * 60 * 1000L
        val remainingMs = totalMs - elapsedMs
        return (remainingMs / 1000).toInt().coerceAtLeast(0)
    }
    
    /**
     * Track crash count for analytics
     */
    private suspend fun incrementCrashCount() {
        context.crashRecoveryDataStore.edit { prefs ->
            val count = prefs[KEY_CRASH_COUNT] ?: 0
            prefs[KEY_CRASH_COUNT] = count + 1
        }
    }
    
    /**
     * Get crash statistics
     */
    suspend fun getCrashCount(): Int {
        return context.crashRecoveryDataStore.data.first()[KEY_CRASH_COUNT] ?: 0
    }
    
    /**
     * Clear recovery state (call when user dismisses)
     */
    suspend fun clearRecoveryState() {
        context.crashRecoveryDataStore.edit { prefs ->
            prefs[KEY_SESSION_ACTIVE] = false
            prefs[KEY_BLOCKING_ACTIVE] = false
        }
    }
}

