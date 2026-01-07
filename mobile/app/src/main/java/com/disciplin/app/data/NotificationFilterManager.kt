package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notifFilterDataStore by preferencesDataStore(name = "notification_filter")

/**
 * Notification Filter Manager
 * Filter/block notifications from distracting apps during focus
 * Uses NotificationListenerService when available
 */
class NotificationFilterManager(private val context: Context) {
    
    companion object {
        private val KEY_FILTER_ENABLED = booleanPreferencesKey("filter_enabled")
        private val KEY_FILTER_DURING_FOCUS = booleanPreferencesKey("filter_during_focus")
        private val KEY_FILTER_MODE = stringPreferencesKey("filter_mode")
        private val KEY_BLOCKED_APPS = stringPreferencesKey("blocked_notification_apps")
        private val KEY_ALLOWED_APPS = stringPreferencesKey("allowed_notification_apps")
        private val KEY_SHOW_SUMMARY = booleanPreferencesKey("show_notification_summary")
        private val KEY_TOTAL_BLOCKED = intPreferencesKey("total_notifications_blocked")
        
        private val gson = Gson()
    }
    
    enum class FilterMode(val displayName: String, val description: String) {
        BLOCK_ALL("Block All", "Hide all notifications during focus"),
        BLOCK_SELECTED("Block Selected", "Only block notifications from selected apps"),
        ALLOW_SELECTED("Allow Selected", "Only allow notifications from selected apps"),
        SMART("Smart Filter", "Block entertainment, allow important")
    }
    
    data class FilterSettings(
        val filterEnabled: Boolean = false,
        val filterDuringFocus: Boolean = true,
        val mode: FilterMode = FilterMode.SMART,
        val blockedApps: List<String> = emptyList(),
        val allowedApps: List<String> = emptyList(),
        val showSummaryAfter: Boolean = true,
        val totalBlocked: Int = 0
    )
    
    val settings: Flow<FilterSettings> = context.notifFilterDataStore.data.map { prefs ->
        FilterSettings(
            filterEnabled = prefs[KEY_FILTER_ENABLED] ?: false,
            filterDuringFocus = prefs[KEY_FILTER_DURING_FOCUS] ?: true,
            mode = FilterMode.entries.find { 
                it.name == prefs[KEY_FILTER_MODE] 
            } ?: FilterMode.SMART,
            blockedApps = try {
                val json = prefs[KEY_BLOCKED_APPS] ?: "[]"
                val type = object : TypeToken<List<String>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) { emptyList() },
            allowedApps = try {
                val json = prefs[KEY_ALLOWED_APPS] ?: "[]"
                val type = object : TypeToken<List<String>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) { emptyList() },
            showSummaryAfter = prefs[KEY_SHOW_SUMMARY] ?: true,
            totalBlocked = prefs[KEY_TOTAL_BLOCKED] ?: 0
        )
    }
    
    suspend fun setFilterEnabled(enabled: Boolean) {
        context.notifFilterDataStore.edit { prefs ->
            prefs[KEY_FILTER_ENABLED] = enabled
        }
    }
    
    suspend fun setFilterMode(mode: FilterMode) {
        context.notifFilterDataStore.edit { prefs ->
            prefs[KEY_FILTER_MODE] = mode.name
        }
    }
    
    suspend fun addBlockedApp(packageName: String) {
        context.notifFilterDataStore.edit { prefs ->
            val json = prefs[KEY_BLOCKED_APPS] ?: "[]"
            val type = object : TypeToken<MutableList<String>>() {}.type
            val apps: MutableList<String> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            if (!apps.contains(packageName)) {
                apps.add(packageName)
            }
            prefs[KEY_BLOCKED_APPS] = gson.toJson(apps)
        }
    }
    
    suspend fun removeBlockedApp(packageName: String) {
        context.notifFilterDataStore.edit { prefs ->
            val json = prefs[KEY_BLOCKED_APPS] ?: "[]"
            val type = object : TypeToken<MutableList<String>>() {}.type
            val apps: MutableList<String> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            apps.remove(packageName)
            prefs[KEY_BLOCKED_APPS] = gson.toJson(apps)
        }
    }
    
    suspend fun addAllowedApp(packageName: String) {
        context.notifFilterDataStore.edit { prefs ->
            val json = prefs[KEY_ALLOWED_APPS] ?: "[]"
            val type = object : TypeToken<MutableList<String>>() {}.type
            val apps: MutableList<String> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            if (!apps.contains(packageName)) {
                apps.add(packageName)
            }
            prefs[KEY_ALLOWED_APPS] = gson.toJson(apps)
        }
    }
    
    suspend fun incrementBlockedCount() {
        context.notifFilterDataStore.edit { prefs ->
            val current = prefs[KEY_TOTAL_BLOCKED] ?: 0
            prefs[KEY_TOTAL_BLOCKED] = current + 1
        }
    }
    
    /**
     * Check if notification should be filtered
     */
    fun shouldFilter(packageName: String, settings: FilterSettings): Boolean {
        if (!settings.filterEnabled) return false
        
        return when (settings.mode) {
            FilterMode.BLOCK_ALL -> true
            FilterMode.BLOCK_SELECTED -> settings.blockedApps.contains(packageName)
            FilterMode.ALLOW_SELECTED -> !settings.allowedApps.contains(packageName)
            FilterMode.SMART -> isDistractingApp(packageName)
        }
    }
    
    /**
     * Check if app is typically distracting
     */
    private fun isDistractingApp(packageName: String): Boolean {
        val distractingPatterns = listOf(
            "instagram", "facebook", "twitter", "tiktok", "snapchat",
            "reddit", "youtube", "whatsapp", "telegram", "discord",
            "netflix", "twitch", "game", "dating"
        )
        
        val lowerPackage = packageName.lowercase()
        return distractingPatterns.any { lowerPackage.contains(it) }
    }
    
    /**
     * Apps that should always be allowed (calls, alarms, etc.)
     */
    val essentialApps = listOf(
        "com.android.phone",
        "com.android.dialer",
        "com.android.deskclock",
        "com.google.android.deskclock",
        "com.android.settings",
        "com.android.systemui"
    )
    
    fun isEssentialApp(packageName: String): Boolean {
        return essentialApps.any { packageName.contains(it) }
    }
}

