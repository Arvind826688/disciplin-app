package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.focusTagsDataStore by preferencesDataStore(name = "focus_tags")

/**
 * Manages focus tags for session categorization
 */
class FocusTagsManager(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val KEY_TAGS = stringPreferencesKey("tags_json")
        private val KEY_RECENT_TAGS = stringPreferencesKey("recent_tags_json")
        
        // Default suggested tags
        val DEFAULT_TAGS = listOf(
            FocusTag("work", "Work", "💼", "#4285F4"),
            FocusTag("study", "Study", "📚", "#EA4335"),
            FocusTag("coding", "Coding", "💻", "#34A853"),
            FocusTag("reading", "Reading", "📖", "#FBBC04"),
            FocusTag("writing", "Writing", "✍️", "#9C27B0"),
            FocusTag("exercise", "Exercise", "🏃", "#00BCD4"),
            FocusTag("meditation", "Meditation", "🧘", "#673AB7"),
            FocusTag("creative", "Creative", "🎨", "#FF5722"),
            FocusTag("learning", "Learning", "🎓", "#795548"),
            FocusTag("project", "Project", "🚀", "#607D8B"),
            FocusTag("homework", "Homework", "📝", "#3F51B5"),
            FocusTag("revision", "Revision", "🔄", "#009688"),
            FocusTag("meeting", "Meeting", "👥", "#FF9800"),
            FocusTag("planning", "Planning", "📋", "#8BC34A"),
            FocusTag("research", "Research", "🔬", "#E91E63")
        )
    }
    
    /**
     * Data class for focus tag
     */
    data class FocusTag(
        val id: String,
        val name: String,
        val emoji: String,
        val color: String,
        val isCustom: Boolean = false,
        val usageCount: Int = 0
    )
    
    /**
     * Get all available tags (default + custom)
     */
    val allTags: Flow<List<FocusTag>> = context.focusTagsDataStore.data.map { prefs ->
        val json = prefs[KEY_TAGS] ?: "[]"
        val customTags: List<FocusTag> = try {
            val type = object : TypeToken<List<FocusTag>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        
        // Combine default and custom tags
        DEFAULT_TAGS + customTags
    }
    
    /**
     * Get recently used tags
     */
    val recentTags: Flow<List<String>> = context.focusTagsDataStore.data.map { prefs ->
        val json = prefs[KEY_RECENT_TAGS] ?: "[]"
        try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Add a custom tag
     */
    suspend fun addCustomTag(tag: FocusTag) {
        context.focusTagsDataStore.edit { prefs ->
            val json = prefs[KEY_TAGS] ?: "[]"
            val type = object : TypeToken<MutableList<FocusTag>>() {}.type
            val tags: MutableList<FocusTag> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            // Only add if not exists
            if (tags.none { it.id == tag.id }) {
                tags.add(tag.copy(isCustom = true))
            }
            
            prefs[KEY_TAGS] = gson.toJson(tags)
        }
    }
    
    /**
     * Remove a custom tag
     */
    suspend fun removeCustomTag(tagId: String) {
        context.focusTagsDataStore.edit { prefs ->
            val json = prefs[KEY_TAGS] ?: "[]"
            val type = object : TypeToken<MutableList<FocusTag>>() {}.type
            val tags: MutableList<FocusTag> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            tags.removeAll { it.id == tagId }
            prefs[KEY_TAGS] = gson.toJson(tags)
        }
    }
    
    /**
     * Record tag usage
     */
    suspend fun recordTagUsage(tagIds: List<String>) {
        if (tagIds.isEmpty()) return
        
        context.focusTagsDataStore.edit { prefs ->
            // Update recent tags
            val recentJson = prefs[KEY_RECENT_TAGS] ?: "[]"
            val type = object : TypeToken<MutableList<String>>() {}.type
            val recentTags: MutableList<String> = try {
                gson.fromJson(recentJson, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            // Add new tags to front, keep max 10
            for (tagId in tagIds.reversed()) {
                recentTags.remove(tagId)
                recentTags.add(0, tagId)
            }
            
            while (recentTags.size > 10) {
                recentTags.removeAt(recentTags.size - 1)
            }
            
            prefs[KEY_RECENT_TAGS] = gson.toJson(recentTags)
            
            // Update usage counts for custom tags
            val tagsJson = prefs[KEY_TAGS] ?: "[]"
            val tagsType = object : TypeToken<MutableList<FocusTag>>() {}.type
            val customTags: MutableList<FocusTag> = try {
                gson.fromJson(tagsJson, tagsType) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            for ((index, tag) in customTags.withIndex()) {
                if (tagIds.contains(tag.id)) {
                    customTags[index] = tag.copy(usageCount = tag.usageCount + 1)
                }
            }
            
            prefs[KEY_TAGS] = gson.toJson(customTags)
        }
    }
    
    /**
     * Get tags by IDs
     */
    fun getTagsByIds(allTags: List<FocusTag>, ids: List<String>): List<FocusTag> {
        return allTags.filter { it.id in ids }
    }
    
    /**
     * Get suggested tags based on time of day and past usage
     */
    fun getSuggestedTags(recentTags: List<String>, allTags: List<FocusTag>): List<FocusTag> {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        
        // Start with recent tags
        val suggestions = mutableListOf<FocusTag>()
        
        for (tagId in recentTags.take(3)) {
            allTags.find { it.id == tagId }?.let { suggestions.add(it) }
        }
        
        // Add time-based suggestions
        when (hour) {
            in 6..9 -> {
                // Morning: suggest exercise, meditation
                allTags.find { it.id == "exercise" }?.let { if (it !in suggestions) suggestions.add(it) }
                allTags.find { it.id == "meditation" }?.let { if (it !in suggestions) suggestions.add(it) }
            }
            in 9..12, in 14..17 -> {
                // Work hours: suggest work, coding
                allTags.find { it.id == "work" }?.let { if (it !in suggestions) suggestions.add(it) }
                allTags.find { it.id == "coding" }?.let { if (it !in suggestions) suggestions.add(it) }
            }
            in 17..21 -> {
                // Evening: suggest study, reading
                allTags.find { it.id == "study" }?.let { if (it !in suggestions) suggestions.add(it) }
                allTags.find { it.id == "reading" }?.let { if (it !in suggestions) suggestions.add(it) }
            }
        }
        
        return suggestions.take(5)
    }
}

