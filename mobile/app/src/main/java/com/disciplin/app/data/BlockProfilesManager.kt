package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.blockProfilesDataStore by preferencesDataStore(name = "block_profiles")

/**
 * Block Profiles Manager
 * Manages Study/Work/Deep Focus/Custom blocking presets
 * Quick switching between different blocking configurations
 */
class BlockProfilesManager(private val context: Context) {
    
    companion object {
        private val KEY_ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        private val KEY_CUSTOM_PROFILES = stringPreferencesKey("custom_profiles")
        private val KEY_PROFILE_USAGE = stringPreferencesKey("profile_usage")
        private val KEY_LAST_USED = longPreferencesKey("last_used")
        
        private val gson = Gson()
    }
    
    /**
     * Predefined block profiles
     */
    enum class ProfileType(val displayName: String, val emoji: String, val description: String) {
        STUDY("Study", "📚", "Block entertainment, allow educational apps"),
        WORK("Work", "💼", "Block social media, allow productivity tools"),
        DEEP_FOCUS("Deep Focus", "🎯", "Block almost everything"),
        SLEEP("Sleep", "🌙", "Block all apps except essential"),
        CUSTOM("Custom", "⚙️", "Your custom configuration")
    }
    
    data class BlockProfile(
        val id: String,
        val name: String,
        val type: ProfileType,
        val blockedApps: List<String> = emptyList(),
        val blockedCategories: List<String> = emptyList(),
        val blockShorts: Boolean = true,
        val blockReels: Boolean = true,
        val strictnessLevel: Int = 1,
        val allowedExceptions: List<String> = emptyList(),
        val icon: String = "📱",
        val usageCount: Int = 0,
        val lastUsed: Long = 0L
    )
    
    // Default profiles
    val defaultProfiles = listOf(
        BlockProfile(
            id = "study",
            name = "Study",
            type = ProfileType.STUDY,
            blockedCategories = listOf("Social", "Entertainment", "Games", "Video"),
            blockShorts = true,
            blockReels = true,
            strictnessLevel = 2,
            allowedExceptions = listOf("com.google.android.youtube"), // Allow YouTube (blocked in-app)
            icon = "📚"
        ),
        BlockProfile(
            id = "work",
            name = "Work",
            type = ProfileType.WORK,
            blockedCategories = listOf("Social", "Games", "Entertainment"),
            blockShorts = true,
            blockReels = true,
            strictnessLevel = 2,
            allowedExceptions = listOf(
                "com.slack", "com.microsoft.teams", "com.google.android.apps.docs"
            ),
            icon = "💼"
        ),
        BlockProfile(
            id = "deep_focus",
            name = "Deep Focus",
            type = ProfileType.DEEP_FOCUS,
            blockedCategories = listOf(
                "Social", "Entertainment", "Games", "Video", 
                "News", "Shopping", "Communication"
            ),
            blockShorts = true,
            blockReels = true,
            strictnessLevel = 3,
            allowedExceptions = listOf("com.android.phone", "com.android.contacts"),
            icon = "🎯"
        ),
        BlockProfile(
            id = "sleep",
            name = "Sleep Mode",
            type = ProfileType.SLEEP,
            blockedCategories = listOf(
                "Social", "Entertainment", "Games", "Video", 
                "News", "Shopping", "Communication", "Productivity"
            ),
            blockShorts = true,
            blockReels = true,
            strictnessLevel = 3,
            allowedExceptions = listOf(
                "com.android.phone", "com.android.deskclock"
            ),
            icon = "🌙"
        )
    )
    
    val activeProfile: Flow<BlockProfile?> = context.blockProfilesDataStore.data.map { prefs ->
        val profileId = prefs[KEY_ACTIVE_PROFILE]
        if (profileId != null) {
            getProfileById(profileId)
        } else {
            null
        }
    }
    
    val customProfiles: Flow<List<BlockProfile>> = context.blockProfilesDataStore.data.map { prefs ->
        val json = prefs[KEY_CUSTOM_PROFILES] ?: "[]"
        try {
            val type = object : TypeToken<List<BlockProfile>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Get profile by ID
     */
    fun getProfileById(id: String): BlockProfile? {
        return defaultProfiles.find { it.id == id }
    }
    
    /**
     * Set active profile
     */
    suspend fun setActiveProfile(profileId: String) {
        context.blockProfilesDataStore.edit { prefs ->
            prefs[KEY_ACTIVE_PROFILE] = profileId
            prefs[KEY_LAST_USED] = System.currentTimeMillis()
            
            // Update usage count
            val usageJson = prefs[KEY_PROFILE_USAGE] ?: "{}"
            try {
                val type = object : TypeToken<MutableMap<String, Int>>() {}.type
                val usage: MutableMap<String, Int> = gson.fromJson(usageJson, type) ?: mutableMapOf()
                usage[profileId] = (usage[profileId] ?: 0) + 1
                prefs[KEY_PROFILE_USAGE] = gson.toJson(usage)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
    
    /**
     * Clear active profile
     */
    suspend fun clearActiveProfile() {
        context.blockProfilesDataStore.edit { prefs ->
            prefs.remove(KEY_ACTIVE_PROFILE)
        }
    }
    
    /**
     * Save custom profile
     */
    suspend fun saveCustomProfile(profile: BlockProfile) {
        context.blockProfilesDataStore.edit { prefs ->
            val json = prefs[KEY_CUSTOM_PROFILES] ?: "[]"
            val type = object : TypeToken<MutableList<BlockProfile>>() {}.type
            val profiles: MutableList<BlockProfile> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            // Update or add
            val index = profiles.indexOfFirst { it.id == profile.id }
            if (index >= 0) {
                profiles[index] = profile
            } else {
                profiles.add(profile.copy(id = "custom_${System.currentTimeMillis()}"))
            }
            
            prefs[KEY_CUSTOM_PROFILES] = gson.toJson(profiles)
        }
    }
    
    /**
     * Delete custom profile
     */
    suspend fun deleteCustomProfile(profileId: String) {
        context.blockProfilesDataStore.edit { prefs ->
            val json = prefs[KEY_CUSTOM_PROFILES] ?: "[]"
            val type = object : TypeToken<MutableList<BlockProfile>>() {}.type
            val profiles: MutableList<BlockProfile> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            profiles.removeAll { it.id == profileId }
            prefs[KEY_CUSTOM_PROFILES] = gson.toJson(profiles)
        }
    }
    
    /**
     * Get all profiles (default + custom)
     */
    fun getAllProfiles(): List<BlockProfile> {
        return defaultProfiles
    }
    
    /**
     * Get most used profiles
     */
    suspend fun getMostUsedProfiles(limit: Int = 3): List<BlockProfile> {
        var result = listOf<BlockProfile>()
        context.blockProfilesDataStore.data.collect { prefs ->
            val usageJson = prefs[KEY_PROFILE_USAGE] ?: "{}"
            try {
                val type = object : TypeToken<Map<String, Int>>() {}.type
                val usage: Map<String, Int> = gson.fromJson(usageJson, type) ?: mapOf()
                result = usage.entries
                    .sortedByDescending { it.value }
                    .take(limit)
                    .mapNotNull { getProfileById(it.key) }
            } catch (e: Exception) {
                result = defaultProfiles.take(limit)
            }
        }
        return result.ifEmpty { defaultProfiles.take(limit) }
    }
}

