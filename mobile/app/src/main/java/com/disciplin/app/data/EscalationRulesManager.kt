package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.escalationDataStore by preferencesDataStore(name = "escalation_rules")

/**
 * Escalation Rules Manager
 * Progressive blocking severity based on violation patterns
 * Increases strictness when user repeatedly tries to bypass
 */
class EscalationRulesManager(private val context: Context) {
    
    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("escalation_enabled")
        private val KEY_CURRENT_LEVEL = intPreferencesKey("current_level")
        private val KEY_VIOLATIONS_TODAY = intPreferencesKey("violations_today")
        private val KEY_VIOLATIONS_THIS_SESSION = intPreferencesKey("violations_session")
        private val KEY_LAST_VIOLATION = longPreferencesKey("last_violation_time")
        private val KEY_LOCKOUT_UNTIL = longPreferencesKey("lockout_until")
        private val KEY_AUTO_ESCALATE = booleanPreferencesKey("auto_escalate")
        
        // Violation thresholds for escalation
        const val LEVEL_1_THRESHOLD = 3 // 3 violations → Level 2
        const val LEVEL_2_THRESHOLD = 5 // 5 more → Level 3
        const val LEVEL_3_THRESHOLD = 8 // 8 more → Level 4 (max)
        
        // Cooldown periods (ms)
        const val LEVEL_1_COOLDOWN = 0L // No cooldown
        const val LEVEL_2_COOLDOWN = 30_000L // 30 seconds
        const val LEVEL_3_COOLDOWN = 2 * 60_000L // 2 minutes
        const val LEVEL_4_COOLDOWN = 5 * 60_000L // 5 minutes
    }
    
    enum class EscalationLevel(
        val level: Int,
        val displayName: String,
        val description: String,
        val cooldownMs: Long,
        val requiresLongPress: Boolean,
        val requiresPin: Boolean,
        val scoreMultiplier: Float // Penalty multiplier
    ) {
        LEVEL_1(1, "Normal", "Standard blocking, easy override", LEVEL_1_COOLDOWN, false, false, 1.0f),
        LEVEL_2(2, "Elevated", "30s cooldown, must confirm", LEVEL_2_COOLDOWN, true, false, 1.5f),
        LEVEL_3(3, "High", "2min cooldown, long-press required", LEVEL_3_COOLDOWN, true, false, 2.0f),
        LEVEL_4(4, "Maximum", "5min cooldown, PIN required", LEVEL_4_COOLDOWN, true, true, 3.0f)
    }
    
    data class EscalationState(
        val enabled: Boolean = true,
        val currentLevel: EscalationLevel = EscalationLevel.LEVEL_1,
        val violationsToday: Int = 0,
        val violationsThisSession: Int = 0,
        val lastViolationTime: Long = 0L,
        val lockoutUntil: Long = 0L,
        val autoEscalate: Boolean = true
    )
    
    val state: Flow<EscalationState> = context.escalationDataStore.data.map { prefs ->
        val levelInt = prefs[KEY_CURRENT_LEVEL] ?: 1
        val level = EscalationLevel.entries.find { it.level == levelInt } ?: EscalationLevel.LEVEL_1
        
        EscalationState(
            enabled = prefs[KEY_ENABLED] ?: true,
            currentLevel = level,
            violationsToday = prefs[KEY_VIOLATIONS_TODAY] ?: 0,
            violationsThisSession = prefs[KEY_VIOLATIONS_THIS_SESSION] ?: 0,
            lastViolationTime = prefs[KEY_LAST_VIOLATION] ?: 0L,
            lockoutUntil = prefs[KEY_LOCKOUT_UNTIL] ?: 0L,
            autoEscalate = prefs[KEY_AUTO_ESCALATE] ?: true
        )
    }
    
    /**
     * Record a violation (app bypass attempt, override, etc.)
     */
    suspend fun recordViolation(): EscalationLevel {
        var newLevel = EscalationLevel.LEVEL_1
        
        context.escalationDataStore.edit { prefs ->
            val enabled = prefs[KEY_ENABLED] ?: true
            val autoEscalate = prefs[KEY_AUTO_ESCALATE] ?: true
            
            // Increment counters
            val todayViolations = (prefs[KEY_VIOLATIONS_TODAY] ?: 0) + 1
            val sessionViolations = (prefs[KEY_VIOLATIONS_THIS_SESSION] ?: 0) + 1
            
            prefs[KEY_VIOLATIONS_TODAY] = todayViolations
            prefs[KEY_VIOLATIONS_THIS_SESSION] = sessionViolations
            prefs[KEY_LAST_VIOLATION] = System.currentTimeMillis()
            
            // Calculate new level based on violations
            if (enabled && autoEscalate) {
                newLevel = when {
                    sessionViolations >= LEVEL_3_THRESHOLD -> EscalationLevel.LEVEL_4
                    sessionViolations >= LEVEL_2_THRESHOLD -> EscalationLevel.LEVEL_3
                    sessionViolations >= LEVEL_1_THRESHOLD -> EscalationLevel.LEVEL_2
                    else -> EscalationLevel.LEVEL_1
                }
                
                prefs[KEY_CURRENT_LEVEL] = newLevel.level
                
                // Apply cooldown/lockout
                if (newLevel.cooldownMs > 0) {
                    prefs[KEY_LOCKOUT_UNTIL] = System.currentTimeMillis() + newLevel.cooldownMs
                }
            } else {
                val currentLevel = prefs[KEY_CURRENT_LEVEL] ?: 1
                newLevel = EscalationLevel.entries.find { it.level == currentLevel } ?: EscalationLevel.LEVEL_1
            }
        }
        
        return newLevel
    }
    
    /**
     * Check if currently in lockout period
     */
    suspend fun isLockedOut(): Pair<Boolean, Long> {
        var lockedOut = false
        var remaining = 0L
        
        context.escalationDataStore.data.collect { prefs ->
            val lockoutUntil = prefs[KEY_LOCKOUT_UNTIL] ?: 0L
            val now = System.currentTimeMillis()
            
            lockedOut = now < lockoutUntil
            remaining = if (lockedOut) lockoutUntil - now else 0L
        }
        
        return Pair(lockedOut, remaining)
    }
    
    /**
     * Get current escalation requirements
     */
    suspend fun getRequirements(): EscalationLevel {
        var level = EscalationLevel.LEVEL_1
        
        context.escalationDataStore.data.collect { prefs ->
            val levelInt = prefs[KEY_CURRENT_LEVEL] ?: 1
            level = EscalationLevel.entries.find { it.level == levelInt } ?: EscalationLevel.LEVEL_1
        }
        
        return level
    }
    
    /**
     * Reset session violations (call when session ends)
     */
    suspend fun resetSessionViolations() {
        context.escalationDataStore.edit { prefs ->
            prefs[KEY_VIOLATIONS_THIS_SESSION] = 0
            prefs[KEY_CURRENT_LEVEL] = 1
            prefs.remove(KEY_LOCKOUT_UNTIL)
        }
    }
    
    /**
     * Reset daily violations (call at midnight)
     */
    suspend fun resetDailyViolations() {
        context.escalationDataStore.edit { prefs ->
            prefs[KEY_VIOLATIONS_TODAY] = 0
        }
    }
    
    /**
     * Manually set escalation level
     */
    suspend fun setLevel(level: EscalationLevel) {
        context.escalationDataStore.edit { prefs ->
            prefs[KEY_CURRENT_LEVEL] = level.level
        }
    }
    
    /**
     * Enable/disable escalation
     */
    suspend fun setEnabled(enabled: Boolean) {
        context.escalationDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = enabled
        }
    }
    
    /**
     * Get escalation status message for UI
     */
    fun getStatusMessage(state: EscalationState): String {
        return when (state.currentLevel) {
            EscalationLevel.LEVEL_1 -> "Normal protection active"
            EscalationLevel.LEVEL_2 -> "⚠️ Protection elevated (${state.violationsThisSession} attempts)"
            EscalationLevel.LEVEL_3 -> "🔒 High protection (${state.violationsThisSession} attempts)"
            EscalationLevel.LEVEL_4 -> "🔐 Maximum protection - cooling down"
        }
    }
}

