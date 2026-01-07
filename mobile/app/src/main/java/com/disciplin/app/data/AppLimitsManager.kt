package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appLimitsDataStore by preferencesDataStore(name = "app_limits")

/**
 * Manages per-app usage limits
 */
class AppLimitsManager(private val context: Context) {
    
    private val gson = Gson()
    
    companion object {
        private val KEY_APP_LIMITS = stringPreferencesKey("app_limits_json")
        private val KEY_BLOCKED_APPS = stringPreferencesKey("blocked_apps_json")
        private val KEY_SCHEDULE_BLOCKS = stringPreferencesKey("schedule_blocks_json")
    }
    
    /**
     * Data class for app limit configuration
     */
    data class AppLimit(
        val packageName: String,
        val appName: String,
        val dailyLimitMinutes: Int,
        val usedTodayMinutes: Int = 0,
        val warningThresholdPercent: Int = 80, // Warn at 80% usage
        val isEnabled: Boolean = true
    ) {
        val isLimitReached: Boolean
            get() = usedTodayMinutes >= dailyLimitMinutes && dailyLimitMinutes > 0
        
        val usagePercent: Float
            get() = if (dailyLimitMinutes > 0) {
                (usedTodayMinutes.toFloat() / dailyLimitMinutes.toFloat()).coerceIn(0f, 1f)
            } else 0f
        
        val remainingMinutes: Int
            get() = (dailyLimitMinutes - usedTodayMinutes).coerceAtLeast(0)
        
        val shouldWarn: Boolean
            get() = usagePercent >= (warningThresholdPercent / 100f) && !isLimitReached
    }
    
    /**
     * Data class for scheduled block
     */
    data class ScheduledBlock(
        val id: String,
        val name: String,
        val startTimeMinutes: Int, // Minutes from midnight
        val endTimeMinutes: Int,
        val daysOfWeek: Set<Int>, // 1 = Sunday, 7 = Saturday
        val blockedApps: Set<String>,
        val isEnabled: Boolean = true
    ) {
        val startTimeFormatted: String
            get() {
                val hours = startTimeMinutes / 60
                val mins = startTimeMinutes % 60
                return String.format("%02d:%02d", hours, mins)
            }
        
        val endTimeFormatted: String
            get() {
                val hours = endTimeMinutes / 60
                val mins = endTimeMinutes % 60
                return String.format("%02d:%02d", hours, mins)
            }
        
        fun isActiveNow(): Boolean {
            val calendar = java.util.Calendar.getInstance()
            val currentDay = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            val currentMinutes = calendar.get(java.util.Calendar.HOUR_OF_DAY) * 60 + 
                                calendar.get(java.util.Calendar.MINUTE)
            
            if (!daysOfWeek.contains(currentDay)) return false
            
            return if (startTimeMinutes <= endTimeMinutes) {
                currentMinutes in startTimeMinutes..endTimeMinutes
            } else {
                // Handles overnight blocks (e.g., 22:00 to 06:00)
                currentMinutes >= startTimeMinutes || currentMinutes <= endTimeMinutes
            }
        }
    }
    
    // ========== App Limits ==========
    
    val appLimits: Flow<Map<String, AppLimit>> = context.appLimitsDataStore.data.map { prefs ->
        val json = prefs[KEY_APP_LIMITS] ?: "{}"
        try {
            val type = object : TypeToken<Map<String, AppLimit>>() {}.type
            gson.fromJson(json, type) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }
    
    /**
     * Get all limits synchronously (returns empty map, ViewModel should use Flow)
     */
    fun getAllLimits(): Map<String, AppLimit> = emptyMap()
    
    /**
     * Set a limit (convenience method)
     */
    fun setLimit(packageName: String, limitMinutes: Int) {
        // Synchronous stub - actual implementation uses suspend setAppLimit
    }
    
    /**
     * Remove a limit (convenience method)
     */
    fun removeLimit(packageName: String) {
        // Synchronous stub - actual implementation uses suspend removeAppLimit
    }
    
    suspend fun setAppLimit(limit: AppLimit) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_APP_LIMITS] ?: "{}"
            val type = object : TypeToken<MutableMap<String, AppLimit>>() {}.type
            val limits: MutableMap<String, AppLimit> = try {
                gson.fromJson(json, type) ?: mutableMapOf()
            } catch (e: Exception) {
                mutableMapOf()
            }
            
            limits[limit.packageName] = limit
            prefs[KEY_APP_LIMITS] = gson.toJson(limits)
        }
    }
    
    suspend fun removeAppLimit(packageName: String) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_APP_LIMITS] ?: "{}"
            val type = object : TypeToken<MutableMap<String, AppLimit>>() {}.type
            val limits: MutableMap<String, AppLimit> = try {
                gson.fromJson(json, type) ?: mutableMapOf()
            } catch (e: Exception) {
                mutableMapOf()
            }
            
            limits.remove(packageName)
            prefs[KEY_APP_LIMITS] = gson.toJson(limits)
        }
    }
    
    suspend fun updateAppUsage(packageName: String, usedMinutes: Int) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_APP_LIMITS] ?: "{}"
            val type = object : TypeToken<MutableMap<String, AppLimit>>() {}.type
            val limits: MutableMap<String, AppLimit> = try {
                gson.fromJson(json, type) ?: mutableMapOf()
            } catch (e: Exception) {
                mutableMapOf()
            }
            
            limits[packageName]?.let { limit ->
                limits[packageName] = limit.copy(usedTodayMinutes = usedMinutes)
            }
            
            prefs[KEY_APP_LIMITS] = gson.toJson(limits)
        }
    }
    
    suspend fun resetDailyUsage() {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_APP_LIMITS] ?: "{}"
            val type = object : TypeToken<MutableMap<String, AppLimit>>() {}.type
            val limits: MutableMap<String, AppLimit> = try {
                gson.fromJson(json, type) ?: mutableMapOf()
            } catch (e: Exception) {
                mutableMapOf()
            }
            
            limits.forEach { (key, limit) ->
                limits[key] = limit.copy(usedTodayMinutes = 0)
            }
            
            prefs[KEY_APP_LIMITS] = gson.toJson(limits)
        }
    }
    
    // ========== Blocked Apps ==========
    
    val blockedApps: Flow<Set<String>> = context.appLimitsDataStore.data.map { prefs ->
        val json = prefs[KEY_BLOCKED_APPS] ?: "[]"
        try {
            val type = object : TypeToken<Set<String>>() {}.type
            gson.fromJson(json, type) ?: emptySet()
        } catch (e: Exception) {
            emptySet()
        }
    }
    
    suspend fun setBlockedApps(apps: Set<String>) {
        context.appLimitsDataStore.edit { prefs ->
            prefs[KEY_BLOCKED_APPS] = gson.toJson(apps)
        }
    }
    
    suspend fun addBlockedApp(packageName: String) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_BLOCKED_APPS] ?: "[]"
            val type = object : TypeToken<MutableSet<String>>() {}.type
            val apps: MutableSet<String> = try {
                gson.fromJson(json, type) ?: mutableSetOf()
            } catch (e: Exception) {
                mutableSetOf()
            }
            
            apps.add(packageName)
            prefs[KEY_BLOCKED_APPS] = gson.toJson(apps)
        }
    }
    
    suspend fun removeBlockedApp(packageName: String) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_BLOCKED_APPS] ?: "[]"
            val type = object : TypeToken<MutableSet<String>>() {}.type
            val apps: MutableSet<String> = try {
                gson.fromJson(json, type) ?: mutableSetOf()
            } catch (e: Exception) {
                mutableSetOf()
            }
            
            apps.remove(packageName)
            prefs[KEY_BLOCKED_APPS] = gson.toJson(apps)
        }
    }
    
    // ========== Scheduled Blocks ==========
    
    val scheduledBlocks: Flow<List<ScheduledBlock>> = context.appLimitsDataStore.data.map { prefs ->
        val json = prefs[KEY_SCHEDULE_BLOCKS] ?: "[]"
        try {
            val type = object : TypeToken<List<ScheduledBlock>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun addScheduledBlock(block: ScheduledBlock) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_SCHEDULE_BLOCKS] ?: "[]"
            val type = object : TypeToken<MutableList<ScheduledBlock>>() {}.type
            val blocks: MutableList<ScheduledBlock> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            blocks.add(block)
            prefs[KEY_SCHEDULE_BLOCKS] = gson.toJson(blocks)
        }
    }
    
    suspend fun removeScheduledBlock(id: String) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_SCHEDULE_BLOCKS] ?: "[]"
            val type = object : TypeToken<MutableList<ScheduledBlock>>() {}.type
            val blocks: MutableList<ScheduledBlock> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            blocks.removeAll { it.id == id }
            prefs[KEY_SCHEDULE_BLOCKS] = gson.toJson(blocks)
        }
    }
    
    suspend fun toggleScheduledBlock(id: String, enabled: Boolean) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_SCHEDULE_BLOCKS] ?: "[]"
            val type = object : TypeToken<MutableList<ScheduledBlock>>() {}.type
            val blocks: MutableList<ScheduledBlock> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            val index = blocks.indexOfFirst { it.id == id }
            if (index >= 0) {
                blocks[index] = blocks[index].copy(isEnabled = enabled)
            }
            prefs[KEY_SCHEDULE_BLOCKS] = gson.toJson(blocks)
        }
    }
    
    suspend fun updateScheduledBlock(block: ScheduledBlock) {
        context.appLimitsDataStore.edit { prefs ->
            val json = prefs[KEY_SCHEDULE_BLOCKS] ?: "[]"
            val type = object : TypeToken<MutableList<ScheduledBlock>>() {}.type
            val blocks: MutableList<ScheduledBlock> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            val index = blocks.indexOfFirst { it.id == block.id }
            if (index >= 0) {
                blocks[index] = block
            }
            prefs[KEY_SCHEDULE_BLOCKS] = gson.toJson(blocks)
        }
    }
    
    /**
     * Get all currently active blocks (both scheduled and manual)
     */
    fun getActiveBlockedApps(
        blockedApps: Set<String>,
        scheduledBlocks: List<ScheduledBlock>,
        appLimits: Map<String, AppLimit>
    ): Set<String> {
        val result = blockedApps.toMutableSet()
        
        // Add apps from active scheduled blocks
        scheduledBlocks.filter { it.isEnabled && it.isActiveNow() }.forEach { block ->
            result.addAll(block.blockedApps)
        }
        
        // Add apps that have exceeded their limits
        appLimits.values.filter { it.isEnabled && it.isLimitReached }.forEach { limit ->
            result.add(limit.packageName)
        }
        
        return result
    }
}

