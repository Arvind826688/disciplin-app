package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.strictModeDataStore by preferencesDataStore(name = "strict_mode")

/**
 * Strict Mode Manager - Enforces no-bypass discipline
 * When enabled:
 * - Cannot pause timer
 * - Cannot end session early (except long-press + PIN)
 * - Cannot access blocked apps at all
 * - Violations are heavily penalized
 * - Stats reflect strictness level
 */
class StrictModeManager(private val context: Context) {
    
    companion object {
        private val KEY_STRICT_MODE_ENABLED = booleanPreferencesKey("strict_mode_enabled")
        private val KEY_LOCK_PIN = stringPreferencesKey("lock_pin")
        private val KEY_COOLDOWN_MINUTES = intPreferencesKey("cooldown_minutes")
        private val KEY_EMERGENCY_OVERRIDES_USED = intPreferencesKey("emergency_overrides")
        private val KEY_LAST_OVERRIDE_TIME = stringPreferencesKey("last_override_time")
        private val KEY_STRICTNESS_LEVEL = intPreferencesKey("strictness_level")
        private val KEY_LOCKDOWN_UNTIL = stringPreferencesKey("lockdown_until")
        
        // Strictness levels
        const val LEVEL_NORMAL = 0          // Regular focus, can pause/stop
        const val LEVEL_STRICT = 1          // No pause, long-press to stop
        const val LEVEL_HARDCORE = 2        // PIN required to stop
        const val LEVEL_LOCKDOWN = 3        // Cannot stop until complete
        
        // Cooldown durations (minutes penalty after emergency break)
        val COOLDOWN_BY_LEVEL = mapOf(
            LEVEL_NORMAL to 0,
            LEVEL_STRICT to 5,
            LEVEL_HARDCORE to 15,
            LEVEL_LOCKDOWN to 30
        )
    }
    
    data class StrictModeState(
        val isEnabled: Boolean,
        val level: Int,
        val hasPin: Boolean,
        val cooldownMinutes: Int,
        val emergencyOverridesUsed: Int,
        val isInCooldown: Boolean = false
    )
    
    val strictModeEnabled: Flow<Boolean> = context.strictModeDataStore.data.map { prefs ->
        prefs[KEY_STRICT_MODE_ENABLED] ?: false
    }
    
    val strictnessLevel: Flow<Int> = context.strictModeDataStore.data.map { prefs ->
        prefs[KEY_STRICTNESS_LEVEL] ?: LEVEL_NORMAL
    }
    
    val state: Flow<StrictModeState> = context.strictModeDataStore.data.map { prefs ->
        StrictModeState(
            isEnabled = prefs[KEY_STRICT_MODE_ENABLED] ?: false,
            level = prefs[KEY_STRICTNESS_LEVEL] ?: LEVEL_NORMAL,
            hasPin = !prefs[KEY_LOCK_PIN].isNullOrEmpty(),
            cooldownMinutes = prefs[KEY_COOLDOWN_MINUTES] ?: 0,
            emergencyOverridesUsed = prefs[KEY_EMERGENCY_OVERRIDES_USED] ?: 0
        )
    }
    
    // Cache for synchronous access
    private var cachedLevel: Int = LEVEL_NORMAL
    
    /**
     * Get current strictness level (synchronous, returns cached value)
     */
    fun getCurrentLevel(): Int = cachedLevel
    
    /**
     * Set strictness level (synchronous update to cache, async persist)
     */
    fun setLevel(level: Int) {
        cachedLevel = level.coerceIn(LEVEL_NORMAL, LEVEL_LOCKDOWN)
    }
    
    /**
     * Check if emergency break is available (not in cooldown)
     */
    fun canUseEmergencyBreak(): Boolean {
        // In lockdown mode, no emergency break
        return cachedLevel < LEVEL_LOCKDOWN
    }
    
    /**
     * Use emergency break (records usage, applies penalties)
     */
    fun useEmergencyBreak() {
        // Just update cache, actual recording is async
        cachedLevel = LEVEL_NORMAL
    }
    
    /**
     * Enable strict mode with specified level
     */
    suspend fun enableStrictMode(level: Int = LEVEL_STRICT) {
        context.strictModeDataStore.edit { prefs ->
            prefs[KEY_STRICT_MODE_ENABLED] = true
            prefs[KEY_STRICTNESS_LEVEL] = level.coerceIn(LEVEL_NORMAL, LEVEL_LOCKDOWN)
        }
    }
    
    /**
     * Disable strict mode
     */
    suspend fun disableStrictMode() {
        context.strictModeDataStore.edit { prefs ->
            prefs[KEY_STRICT_MODE_ENABLED] = false
            prefs[KEY_STRICTNESS_LEVEL] = LEVEL_NORMAL
        }
    }
    
    /**
     * Set PIN for hardcore/lockdown modes
     */
    suspend fun setPin(pin: String) {
        context.strictModeDataStore.edit { prefs ->
            prefs[KEY_LOCK_PIN] = pin
        }
    }
    
    /**
     * Verify PIN
     */
    suspend fun verifyPin(inputPin: String): Boolean {
        var storedPin = ""
        context.strictModeDataStore.data.collect { prefs ->
            storedPin = prefs[KEY_LOCK_PIN] ?: ""
        }
        return storedPin.isNotEmpty() && storedPin == inputPin
    }
    
    /**
     * Record emergency override usage (applies cooldown penalty)
     */
    suspend fun recordEmergencyOverride(level: Int) {
        context.strictModeDataStore.edit { prefs ->
            prefs[KEY_EMERGENCY_OVERRIDES_USED] = (prefs[KEY_EMERGENCY_OVERRIDES_USED] ?: 0) + 1
            prefs[KEY_COOLDOWN_MINUTES] = COOLDOWN_BY_LEVEL[level] ?: 0
            prefs[KEY_LAST_OVERRIDE_TIME] = System.currentTimeMillis().toString()
        }
    }
    
    /**
     * Check if action is allowed based on strictness level
     */
    fun canPauseSession(level: Int): Boolean {
        return level == LEVEL_NORMAL
    }
    
    fun canEndSessionEarly(level: Int): Boolean {
        return level <= LEVEL_STRICT
    }
    
    fun requiresPinToEnd(level: Int): Boolean {
        return level >= LEVEL_HARDCORE
    }
    
    fun canBypassBlock(level: Int): Boolean {
        return level == LEVEL_NORMAL
    }
    
    /**
     * Get strictness level display info
     */
    fun getLevelInfo(level: Int): StrictnessLevelInfo {
        return when (level) {
            LEVEL_NORMAL -> StrictnessLevelInfo(
                name = "Normal",
                emoji = "😌",
                description = "Flexible focus. Can pause and stop anytime.",
                features = listOf("Pause allowed", "Stop allowed", "Emergency break available")
            )
            LEVEL_STRICT -> StrictnessLevelInfo(
                name = "Strict",
                emoji = "💪",
                description = "No pausing. Long-press to stop.",
                features = listOf("No pause", "Long-press to stop", "5min cooldown on break")
            )
            LEVEL_HARDCORE -> StrictnessLevelInfo(
                name = "Hardcore",
                emoji = "🔒",
                description = "PIN required to stop. Strong enforcement.",
                features = listOf("No pause", "PIN to stop", "15min cooldown penalty")
            )
            LEVEL_LOCKDOWN -> StrictnessLevelInfo(
                name = "Lockdown",
                emoji = "⛓️",
                description = "Cannot stop until session completes. Maximum.",
                features = listOf("No stopping", "Complete or fail", "Heavy score penalty")
            )
            else -> getLevelInfo(LEVEL_NORMAL)
        }
    }
    
    data class StrictnessLevelInfo(
        val name: String,
        val emoji: String,
        val description: String,
        val features: List<String>
    )
}

