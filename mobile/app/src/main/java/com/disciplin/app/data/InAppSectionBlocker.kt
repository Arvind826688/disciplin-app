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

private val Context.inAppBlockerDataStore by preferencesDataStore(name = "in_app_blocker")

/**
 * In-App Section Blocker Manager
 * Blocks specific sections/features within apps (e.g., Shorts tab, Reels, Explore)
 * Uses Accessibility Service for detection
 */
class InAppSectionBlocker(private val context: Context) {
    
    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("in_app_blocker_enabled")
        private val KEY_BLOCKED_SECTIONS = stringPreferencesKey("blocked_sections")
        
        private val gson = Gson()
    }
    
    /**
     * Predefined blockable sections within popular apps
     */
    enum class AppSection(
        val packageName: String,
        val sectionName: String,
        val displayName: String,
        val description: String,
        val identifiers: List<String>, // UI element identifiers to detect
        val icon: String
    ) {
        // YouTube
        YOUTUBE_SHORTS(
            "com.google.android.youtube",
            "shorts",
            "YouTube Shorts",
            "Block short-form vertical videos",
            listOf("shorts_video", "shorts_container", "reel_player_page", "shorts_pivot_button"),
            "📺"
        ),
        YOUTUBE_HOME_FEED(
            "com.google.android.youtube",
            "home_feed",
            "YouTube Home Feed",
            "Block recommendations on home",
            listOf("home_container", "rich_grid_renderer"),
            "🏠"
        ),
        YOUTUBE_COMMENTS(
            "com.google.android.youtube",
            "comments",
            "YouTube Comments",
            "Block comment sections",
            listOf("comment_section", "comments_entry_point"),
            "💬"
        ),
        
        // Instagram
        INSTAGRAM_REELS(
            "com.instagram.android",
            "reels",
            "Instagram Reels",
            "Block short-form videos",
            listOf("clips_viewer", "reels_viewer", "reel_item"),
            "🎬"
        ),
        INSTAGRAM_EXPLORE(
            "com.instagram.android",
            "explore",
            "Instagram Explore",
            "Block discovery/explore tab",
            listOf("explore_container", "search_and_explore"),
            "🔍"
        ),
        INSTAGRAM_STORIES(
            "com.instagram.android",
            "stories",
            "Instagram Stories",
            "Block story viewing",
            listOf("story_viewer", "reel_viewer_container"),
            "⭕"
        ),
        
        // TikTok
        TIKTOK_FOR_YOU(
            "com.zhiliaoapp.musically",
            "for_you",
            "TikTok For You",
            "Block main feed",
            listOf("for_you_feed", "main_feed_container"),
            "📱"
        ),
        TIKTOK_DISCOVER(
            "com.zhiliaoapp.musically",
            "discover",
            "TikTok Discover",
            "Block discovery page",
            listOf("discover_container", "search_discover"),
            "🔍"
        ),
        
        // Twitter/X
        TWITTER_TIMELINE(
            "com.twitter.android",
            "timeline",
            "Twitter Timeline",
            "Block main timeline",
            listOf("timeline_container", "home_timeline"),
            "🐦"
        ),
        TWITTER_EXPLORE(
            "com.twitter.android",
            "explore",
            "Twitter Explore",
            "Block trending/explore",
            listOf("explore_container", "trends"),
            "🔍"
        ),
        
        // Facebook
        FACEBOOK_NEWS_FEED(
            "com.facebook.katana",
            "news_feed",
            "Facebook News Feed",
            "Block main feed",
            listOf("feed_container", "news_feed"),
            "📘"
        ),
        FACEBOOK_REELS(
            "com.facebook.katana",
            "reels",
            "Facebook Reels",
            "Block short videos",
            listOf("reels_viewer", "reels_container"),
            "🎬"
        ),
        
        // Snapchat
        SNAPCHAT_DISCOVER(
            "com.snapchat.android",
            "discover",
            "Snapchat Discover",
            "Block discover stories",
            listOf("discover_feed", "discover_container"),
            "👻"
        ),
        SNAPCHAT_SPOTLIGHT(
            "com.snapchat.android",
            "spotlight",
            "Snapchat Spotlight",
            "Block spotlight videos",
            listOf("spotlight_container", "spotlight_feed"),
            "⭐"
        ),
        
        // Reddit
        REDDIT_FEED(
            "com.reddit.frontpage",
            "feed",
            "Reddit Feed",
            "Block main feed",
            listOf("post_list", "feed_container"),
            "📖"
        ),
        REDDIT_POPULAR(
            "com.reddit.frontpage",
            "popular",
            "Reddit Popular",
            "Block popular tab",
            listOf("popular_container", "popular_posts"),
            "🔥"
        )
    }
    
    data class BlockedSection(
        val appSection: AppSection,
        val enabled: Boolean = true
    )
    
    data class BlockerState(
        val enabled: Boolean = false,
        val blockedSections: List<BlockedSection> = emptyList()
    )
    
    val state: Flow<BlockerState> = context.inAppBlockerDataStore.data.map { prefs ->
        val sectionsJson = prefs[KEY_BLOCKED_SECTIONS] ?: "[]"
        val sections: List<BlockedSection> = try {
            val type = object : TypeToken<List<BlockedSection>>() {}.type
            gson.fromJson(sectionsJson, type) ?: getDefaultBlockedSections()
        } catch (e: Exception) { getDefaultBlockedSections() }
        
        BlockerState(
            enabled = prefs[KEY_ENABLED] ?: false,
            blockedSections = sections
        )
    }
    
    /**
     * Enable/disable in-app blocker
     */
    suspend fun setEnabled(enabled: Boolean) {
        context.inAppBlockerDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = enabled
        }
    }
    
    /**
     * Toggle specific section blocking
     */
    suspend fun toggleSection(section: AppSection, enabled: Boolean) {
        context.inAppBlockerDataStore.edit { prefs ->
            val json = prefs[KEY_BLOCKED_SECTIONS] ?: "[]"
            val type = object : TypeToken<MutableList<BlockedSection>>() {}.type
            val sections: MutableList<BlockedSection> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) { mutableListOf() }
            
            val index = sections.indexOfFirst { it.appSection == section }
            if (index >= 0) {
                sections[index] = sections[index].copy(enabled = enabled)
            } else {
                sections.add(BlockedSection(section, enabled))
            }
            
            prefs[KEY_BLOCKED_SECTIONS] = gson.toJson(sections)
        }
    }
    
    /**
     * Check if a UI element should be blocked
     */
    fun shouldBlockElement(packageName: String, viewId: String?, contentDesc: String?): Boolean {
        val matchingSection = AppSection.entries.find { section ->
            section.packageName == packageName &&
            section.identifiers.any { identifier ->
                viewId?.contains(identifier, ignoreCase = true) == true ||
                contentDesc?.contains(identifier, ignoreCase = true) == true
            }
        }
        
        return matchingSection != null
    }
    
    /**
     * Get sections grouped by app
     */
    fun getSectionsByApp(): Map<String, List<AppSection>> {
        return AppSection.entries.groupBy { it.packageName }
    }
    
    /**
     * Get display name for package
     */
    fun getAppDisplayName(packageName: String): String {
        return when (packageName) {
            "com.google.android.youtube" -> "YouTube"
            "com.instagram.android" -> "Instagram"
            "com.zhiliaoapp.musically" -> "TikTok"
            "com.twitter.android" -> "Twitter/X"
            "com.facebook.katana" -> "Facebook"
            "com.snapchat.android" -> "Snapchat"
            "com.reddit.frontpage" -> "Reddit"
            else -> packageName
        }
    }
    
    /**
     * Default blocked sections (Shorts, Reels)
     */
    private fun getDefaultBlockedSections(): List<BlockedSection> {
        return listOf(
            BlockedSection(AppSection.YOUTUBE_SHORTS, true),
            BlockedSection(AppSection.INSTAGRAM_REELS, true),
            BlockedSection(AppSection.TIKTOK_FOR_YOU, false),
            BlockedSection(AppSection.FACEBOOK_REELS, true),
            BlockedSection(AppSection.SNAPCHAT_SPOTLIGHT, true)
        )
    }
}

