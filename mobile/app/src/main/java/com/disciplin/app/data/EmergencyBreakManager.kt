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

private val Context.emergencyDataStore by preferencesDataStore(name = "emergency_break")

/**
 * Emergency Break Manager
 * Handles override requests during focus sessions with penalties
 * Makes override available but visible, logged, and penalized
 */
class EmergencyBreakManager(private val context: Context) {
    
    companion object {
        private val KEY_BREAK_COUNT = intPreferencesKey("break_count")
        private val KEY_LAST_BREAK_TIME = longPreferencesKey("last_break_time")
        private val KEY_COOLDOWN_END = longPreferencesKey("cooldown_end")
        private val KEY_DAILY_BREAKS = intPreferencesKey("daily_breaks")
        private val KEY_LAST_BREAK_DATE = stringPreferencesKey("last_break_date")
        private val KEY_EMERGENCY_PIN = stringPreferencesKey("emergency_pin")
        private val KEY_REQUIRE_LONG_PRESS = booleanPreferencesKey("require_long_press")
        
        // Cooldown durations by strictness level
        const val COOLDOWN_NORMAL = 0L // No cooldown
        const val COOLDOWN_STRICT = 5 * 60 * 1000L // 5 minutes
        const val COOLDOWN_HARDCORE = 15 * 60 * 1000L // 15 minutes
        const val COOLDOWN_LOCKDOWN = 60 * 60 * 1000L // 1 hour
        
        // Score penalties
        const val PENALTY_NORMAL = 0
        const val PENALTY_STRICT = 5
        const val PENALTY_HARDCORE = 15
        const val PENALTY_LOCKDOWN = 30
        
        // Daily limits
        const val MAX_DAILY_BREAKS_STRICT = 3
        const val MAX_DAILY_BREAKS_HARDCORE = 1
    }
    
    data class EmergencyBreakState(
        val totalBreaks: Int = 0,
        val dailyBreaks: Int = 0,
        val cooldownEndTime: Long = 0L,
        val lastBreakTime: Long = 0L,
        val requireLongPress: Boolean = true,
        val hasPin: Boolean = false
    )
    
    data class BreakRequest(
        val allowed: Boolean,
        val reason: String,
        val cooldownRemaining: Long = 0L,
        val penalty: Int = 0,
        val requiresPin: Boolean = false,
        val requiresLongPress: Boolean = true
    )
    
    val state: Flow<EmergencyBreakState> = context.emergencyDataStore.data.map { prefs ->
        EmergencyBreakState(
            totalBreaks = prefs[KEY_BREAK_COUNT] ?: 0,
            dailyBreaks = prefs[KEY_DAILY_BREAKS] ?: 0,
            cooldownEndTime = prefs[KEY_COOLDOWN_END] ?: 0L,
            lastBreakTime = prefs[KEY_LAST_BREAK_TIME] ?: 0L,
            requireLongPress = prefs[KEY_REQUIRE_LONG_PRESS] ?: true,
            hasPin = prefs[KEY_EMERGENCY_PIN]?.isNotEmpty() ?: false
        )
    }
    
    /**
     * Check if emergency break is allowed
     */
    suspend fun requestBreak(strictnessLevel: Int): BreakRequest {
        var result: BreakRequest? = null
        
        context.emergencyDataStore.edit { prefs ->
            val now = System.currentTimeMillis()
            val cooldownEnd = prefs[KEY_COOLDOWN_END] ?: 0L
            val dailyBreaks = prefs[KEY_DAILY_BREAKS] ?: 0
            val hasPin = prefs[KEY_EMERGENCY_PIN]?.isNotEmpty() ?: false
            
            // Check cooldown
            if (now < cooldownEnd) {
                result = BreakRequest(
                    allowed = false,
                    reason = "Cooldown active",
                    cooldownRemaining = cooldownEnd - now
                )
                return@edit
            }
            
            // Check daily limit based on strictness
            val maxDaily = when (strictnessLevel) {
                2 -> MAX_DAILY_BREAKS_STRICT // Strict
                3 -> MAX_DAILY_BREAKS_HARDCORE // Hardcore
                4 -> 0 // Lockdown - no breaks
                else -> Int.MAX_VALUE // Normal
            }
            
            if (dailyBreaks >= maxDaily) {
                result = BreakRequest(
                    allowed = false,
                    reason = "Daily break limit reached (${dailyBreaks}/$maxDaily)"
                )
                return@edit
            }
            
            // Lockdown mode never allows breaks
            if (strictnessLevel >= 4) {
                result = BreakRequest(
                    allowed = false,
                    reason = "Lockdown mode - breaks disabled"
                )
                return@edit
            }
            
            // Determine penalty and requirements
            val penalty = when (strictnessLevel) {
                1 -> PENALTY_NORMAL
                2 -> PENALTY_STRICT
                3 -> PENALTY_HARDCORE
                else -> PENALTY_LOCKDOWN
            }
            
            result = BreakRequest(
                allowed = true,
                reason = "Break allowed with penalty",
                penalty = penalty,
                requiresPin = hasPin && strictnessLevel >= 2,
                requiresLongPress = strictnessLevel >= 2
            )
        }
        
        return result ?: BreakRequest(allowed = false, reason = "Unknown error")
    }
    
    /**
     * Execute emergency break - log and apply cooldown
     */
    suspend fun executeBreak(strictnessLevel: Int): Int {
        var penalty = 0
        
        context.emergencyDataStore.edit { prefs ->
            val now = System.currentTimeMillis()
            val previousCount = prefs[KEY_BREAK_COUNT] ?: 0
            val previousDaily = prefs[KEY_DAILY_BREAKS] ?: 0
            
            // Calculate cooldown
            val cooldown = when (strictnessLevel) {
                1 -> COOLDOWN_NORMAL
                2 -> COOLDOWN_STRICT
                3 -> COOLDOWN_HARDCORE
                else -> COOLDOWN_LOCKDOWN
            }
            
            penalty = when (strictnessLevel) {
                1 -> PENALTY_NORMAL
                2 -> PENALTY_STRICT
                3 -> PENALTY_HARDCORE
                else -> PENALTY_LOCKDOWN
            }
            
            prefs[KEY_BREAK_COUNT] = previousCount + 1
            prefs[KEY_DAILY_BREAKS] = previousDaily + 1
            prefs[KEY_LAST_BREAK_TIME] = now
            prefs[KEY_COOLDOWN_END] = now + cooldown
            prefs[KEY_LAST_BREAK_DATE] = java.text.SimpleDateFormat(
                "yyyy-MM-dd", java.util.Locale.getDefault()
            ).format(java.util.Date(now))
        }
        
        return penalty
    }
    
    /**
     * Set emergency PIN
     */
    suspend fun setPin(pin: String) {
        context.emergencyDataStore.edit { prefs ->
            prefs[KEY_EMERGENCY_PIN] = pin
        }
    }
    
    /**
     * Verify PIN
     */
    suspend fun verifyPin(input: String): Boolean {
        var result = false
        context.emergencyDataStore.data.collect { prefs ->
            result = prefs[KEY_EMERGENCY_PIN] == input
        }
        return result
    }
    
    /**
     * Reset daily counters (called at midnight)
     */
    suspend fun resetDaily() {
        context.emergencyDataStore.edit { prefs ->
            prefs[KEY_DAILY_BREAKS] = 0
        }
    }
    
    /**
     * Get remaining cooldown time
     */
    suspend fun getCooldownRemaining(): Long {
        var remaining = 0L
        context.emergencyDataStore.data.collect { prefs ->
            val cooldownEnd = prefs[KEY_COOLDOWN_END] ?: 0L
            remaining = (cooldownEnd - System.currentTimeMillis()).coerceAtLeast(0L)
        }
        return remaining
    }
}

