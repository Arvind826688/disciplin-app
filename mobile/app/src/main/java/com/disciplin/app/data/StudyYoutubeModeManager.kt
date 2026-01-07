package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyYoutubeDataStore by preferencesDataStore(name = "study_youtube")

/**
 * Study YouTube Mode Manager
 * Blocks distracting YouTube content while allowing educational videos
 * - Blocks Shorts completely
 * - Allows whitelisted channels/videos
 * - Filters by content category
 */
class StudyYoutubeModeManager(private val context: Context) {
    
    private val gson = Gson()
    
    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("study_youtube_enabled")
        private val KEY_BLOCK_SHORTS = booleanPreferencesKey("block_youtube_shorts")
        private val KEY_BLOCK_RECOMMENDATIONS = booleanPreferencesKey("block_recommendations")
        private val KEY_WHITELIST_CHANNELS = stringPreferencesKey("whitelist_channels")
        private val KEY_ALLOWED_CATEGORIES = stringPreferencesKey("allowed_categories")
        private val KEY_BLOCK_COMMENTS = booleanPreferencesKey("block_comments")
        private val KEY_STRICT_MODE = booleanPreferencesKey("youtube_strict_mode")
        
        // Predefined educational channel categories
        val EDUCATIONAL_CATEGORIES = listOf(
            "Education", "Science & Technology", "Howto & Style", 
            "News & Politics", "Nonprofits & Activism"
        )
        
        // Predefined popular educational channels (by name for display)
        val SUGGESTED_CHANNELS = listOf(
            StudyChannel("3Blue1Brown", "Math visualizations", "🔢"),
            StudyChannel("Veritasium", "Science & engineering", "🔬"),
            StudyChannel("Kurzgesagt", "Animated science", "🌍"),
            StudyChannel("Khan Academy", "All subjects", "📚"),
            StudyChannel("CrashCourse", "Educational crash courses", "💥"),
            StudyChannel("TED-Ed", "TED educational content", "🎓"),
            StudyChannel("Numberphile", "Mathematics", "🔢"),
            StudyChannel("SmarterEveryDay", "Science exploration", "🧠"),
            StudyChannel("Two Minute Papers", "AI research", "🤖"),
            StudyChannel("Fireship", "Programming tutorials", "💻"),
            StudyChannel("freeCodeCamp", "Coding tutorials", "⌨️"),
            StudyChannel("The Coding Train", "Creative coding", "🚂")
        )
    }
    
    data class StudyChannel(
        val name: String,
        val description: String,
        val emoji: String,
        val isWhitelisted: Boolean = false
    )
    
    data class StudyYoutubeSettings(
        val isEnabled: Boolean = false,
        val blockShorts: Boolean = true,
        val blockRecommendations: Boolean = true,
        val blockComments: Boolean = false,
        val strictMode: Boolean = false,
        val whitelistedChannels: List<String> = emptyList(),
        val allowedCategories: List<String> = EDUCATIONAL_CATEGORIES
    )
    
    val settings: Flow<StudyYoutubeSettings> = context.studyYoutubeDataStore.data.map { prefs ->
        val channelsJson = prefs[KEY_WHITELIST_CHANNELS] ?: "[]"
        val categoriesJson = prefs[KEY_ALLOWED_CATEGORIES] ?: "[]"
        
        val channels: List<String> = try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(channelsJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        
        val categories: List<String> = try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(categoriesJson, type) ?: EDUCATIONAL_CATEGORIES
        } catch (e: Exception) {
            EDUCATIONAL_CATEGORIES
        }
        
        StudyYoutubeSettings(
            isEnabled = prefs[KEY_ENABLED] ?: false,
            blockShorts = prefs[KEY_BLOCK_SHORTS] ?: true,
            blockRecommendations = prefs[KEY_BLOCK_RECOMMENDATIONS] ?: true,
            blockComments = prefs[KEY_BLOCK_COMMENTS] ?: false,
            strictMode = prefs[KEY_STRICT_MODE] ?: false,
            whitelistedChannels = channels,
            allowedCategories = categories
        )
    }
    
    val isEnabled: Flow<Boolean> = context.studyYoutubeDataStore.data.map { prefs ->
        prefs[KEY_ENABLED] ?: false
    }
    
    suspend fun setEnabled(enabled: Boolean) {
        context.studyYoutubeDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = enabled
        }
    }
    
    suspend fun updateSettings(settings: StudyYoutubeSettings) {
        context.studyYoutubeDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = settings.isEnabled
            prefs[KEY_BLOCK_SHORTS] = settings.blockShorts
            prefs[KEY_BLOCK_RECOMMENDATIONS] = settings.blockRecommendations
            prefs[KEY_BLOCK_COMMENTS] = settings.blockComments
            prefs[KEY_STRICT_MODE] = settings.strictMode
            prefs[KEY_WHITELIST_CHANNELS] = gson.toJson(settings.whitelistedChannels)
            prefs[KEY_ALLOWED_CATEGORIES] = gson.toJson(settings.allowedCategories)
        }
    }
    
    suspend fun addWhitelistChannel(channelName: String) {
        context.studyYoutubeDataStore.edit { prefs ->
            val json = prefs[KEY_WHITELIST_CHANNELS] ?: "[]"
            val type = object : TypeToken<MutableList<String>>() {}.type
            val channels: MutableList<String> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            if (!channels.contains(channelName)) {
                channels.add(channelName)
            }
            prefs[KEY_WHITELIST_CHANNELS] = gson.toJson(channels)
        }
    }
    
    suspend fun removeWhitelistChannel(channelName: String) {
        context.studyYoutubeDataStore.edit { prefs ->
            val json = prefs[KEY_WHITELIST_CHANNELS] ?: "[]"
            val type = object : TypeToken<MutableList<String>>() {}.type
            val channels: MutableList<String> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            channels.remove(channelName)
            prefs[KEY_WHITELIST_CHANNELS] = gson.toJson(channels)
        }
    }
    
    /**
     * Check if a YouTube element should be blocked
     * Called by AccessibilityService when YouTube is detected
     */
    fun shouldBlockElement(elementType: YoutubeElementType, settings: StudyYoutubeSettings): Boolean {
        if (!settings.isEnabled) return false
        
        return when (elementType) {
            YoutubeElementType.SHORTS_TAB -> settings.blockShorts
            YoutubeElementType.SHORTS_VIDEO -> settings.blockShorts
            YoutubeElementType.RECOMMENDATIONS -> settings.blockRecommendations
            YoutubeElementType.COMMENTS -> settings.blockComments
            YoutubeElementType.SUBSCRIPTIONS -> false // Always allow
            YoutubeElementType.SEARCH -> false // Always allow
            YoutubeElementType.LIBRARY -> false // Always allow
            YoutubeElementType.UNKNOWN -> settings.strictMode
        }
    }
    
    enum class YoutubeElementType {
        SHORTS_TAB,
        SHORTS_VIDEO,
        RECOMMENDATIONS,
        COMMENTS,
        SUBSCRIPTIONS,
        SEARCH,
        LIBRARY,
        UNKNOWN
    }
}

