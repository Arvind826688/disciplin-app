package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.UUID

private val Context.achievementsDataStore by preferencesDataStore(name = "achievements")

/**
 * Manages achievements, streaks, and gamification features
 */
class AchievementManager(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val KEY_ACHIEVEMENTS = stringPreferencesKey("achievements_json")
        private val KEY_CURRENT_STREAK = intPreferencesKey("current_streak")
        private val KEY_LONGEST_STREAK = intPreferencesKey("longest_streak")
        private val KEY_LAST_ACTIVE_DATE = longPreferencesKey("last_active_date")
        private val KEY_TOTAL_FOCUS_MINUTES = intPreferencesKey("total_focus_minutes")
        private val KEY_TOTAL_SESSIONS = intPreferencesKey("total_sessions")
        private val KEY_LEVEL = intPreferencesKey("level")
        private val KEY_XP = intPreferencesKey("xp")
    }

    /**
     * Achievement definition
     */
    data class Achievement(
        val id: String,
        val title: String,
        val description: String,
        val icon: String,
        val category: AchievementCategory,
        val requirement: Int,
        val xpReward: Int = 50,
        val unlockedAt: Long? = null,
        val isUnlocked: Boolean = false,
        val progress: Int = 0
    ) {
        val progressPercent: Float
            get() = if (requirement > 0) {
                (progress.toFloat() / requirement.toFloat()).coerceIn(0f, 1f)
            } else 0f
    }

    enum class AchievementCategory {
        STREAK,
        FOCUS_TIME,
        SESSIONS,
        SPECIAL,
        LEVEL
    }

    /**
     * All available achievements
     */
    val allAchievements = listOf(
        // Streak achievements
        Achievement("streak_3", "Getting Started", "Maintain a 3-day streak", "🔥", AchievementCategory.STREAK, 3, 50),
        Achievement("streak_7", "Week Warrior", "Maintain a 7-day streak", "🔥", AchievementCategory.STREAK, 7, 100),
        Achievement("streak_14", "Two Week Champion", "Maintain a 14-day streak", "🔥", AchievementCategory.STREAK, 14, 200),
        Achievement("streak_30", "Monthly Master", "Maintain a 30-day streak", "🔥", AchievementCategory.STREAK, 30, 500),
        Achievement("streak_100", "Centurion", "Maintain a 100-day streak", "🔥", AchievementCategory.STREAK, 100, 1000),
        
        // Focus time achievements
        Achievement("focus_60", "First Hour", "Focus for 1 hour total", "⏱️", AchievementCategory.FOCUS_TIME, 60, 25),
        Achievement("focus_300", "5 Hour Club", "Focus for 5 hours total", "⏱️", AchievementCategory.FOCUS_TIME, 300, 75),
        Achievement("focus_600", "10 Hour Hero", "Focus for 10 hours total", "⏱️", AchievementCategory.FOCUS_TIME, 600, 150),
        Achievement("focus_1500", "Day of Focus", "Focus for 25 hours total", "⏱️", AchievementCategory.FOCUS_TIME, 1500, 300),
        Achievement("focus_6000", "100 Hour Legend", "Focus for 100 hours total", "⏱️", AchievementCategory.FOCUS_TIME, 6000, 1000),
        
        // Session achievements
        Achievement("sessions_1", "First Session", "Complete your first focus session", "✅", AchievementCategory.SESSIONS, 1, 10),
        Achievement("sessions_10", "Double Digits", "Complete 10 focus sessions", "✅", AchievementCategory.SESSIONS, 10, 50),
        Achievement("sessions_50", "Fifty Strong", "Complete 50 focus sessions", "✅", AchievementCategory.SESSIONS, 50, 150),
        Achievement("sessions_100", "Century Club", "Complete 100 focus sessions", "✅", AchievementCategory.SESSIONS, 100, 300),
        Achievement("sessions_500", "Elite Focuser", "Complete 500 focus sessions", "✅", AchievementCategory.SESSIONS, 500, 750),
        
        // Special achievements
        Achievement("early_bird", "Early Bird", "Start a session before 7 AM", "🌅", AchievementCategory.SPECIAL, 1, 100),
        Achievement("night_owl", "Night Owl", "Complete a session after 10 PM", "🦉", AchievementCategory.SPECIAL, 1, 100),
        Achievement("no_distractions", "Distraction Free", "Complete 10 sessions without checking blocked apps", "🛡️", AchievementCategory.SPECIAL, 10, 200),
        Achievement("pomodoro_master", "Pomodoro Master", "Complete 4 Pomodoro cycles in one day", "🍅", AchievementCategory.SPECIAL, 4, 150),
        Achievement("weekend_warrior", "Weekend Warrior", "Focus on Saturday AND Sunday", "🏆", AchievementCategory.SPECIAL, 2, 100),
        Achievement("strict_mode", "Strict Discipline", "Complete 5 sessions in strict mode", "🔒", AchievementCategory.SPECIAL, 5, 200),
        
        // Level achievements
        Achievement("level_5", "Apprentice", "Reach level 5", "⭐", AchievementCategory.LEVEL, 5, 100),
        Achievement("level_10", "Journeyman", "Reach level 10", "⭐", AchievementCategory.LEVEL, 10, 250),
        Achievement("level_25", "Expert", "Reach level 25", "⭐", AchievementCategory.LEVEL, 25, 500),
        Achievement("level_50", "Master", "Reach level 50", "⭐", AchievementCategory.LEVEL, 50, 1000)
    )

    // ========== User Stats ==========
    
    data class UserStats(
        val currentStreak: Int = 0,
        val longestStreak: Int = 0,
        val totalFocusMinutes: Int = 0,
        val totalSessions: Int = 0,
        val level: Int = 1,
        val xp: Int = 0,
        val lastActiveDate: Long = 0
    ) {
        val xpForNextLevel: Int
            get() = level * 100
        
        val xpProgress: Float
            get() = if (xpForNextLevel > 0) {
                (xp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)
            } else 0f
    }
    
    val userStats: Flow<UserStats> = context.achievementsDataStore.data.map { prefs ->
        UserStats(
            currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0,
            longestStreak = prefs[KEY_LONGEST_STREAK] ?: 0,
            totalFocusMinutes = prefs[KEY_TOTAL_FOCUS_MINUTES] ?: 0,
            totalSessions = prefs[KEY_TOTAL_SESSIONS] ?: 0,
            level = prefs[KEY_LEVEL] ?: 1,
            xp = prefs[KEY_XP] ?: 0,
            lastActiveDate = prefs[KEY_LAST_ACTIVE_DATE] ?: 0
        )
    }

    val unlockedAchievements: Flow<List<Achievement>> = context.achievementsDataStore.data.map { prefs ->
        val json = prefs[KEY_ACHIEVEMENTS] ?: "{}"
        try {
            val type = object : TypeToken<Map<String, Achievement>>() {}.type
            val achievements: Map<String, Achievement> = gson.fromJson(json, type) ?: emptyMap()
            achievements.values.filter { it.isUnlocked }.toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ========== Recording Progress ==========
    
    /**
     * Record a completed session
     */
    suspend fun recordSession(durationMinutes: Int, isStrictMode: Boolean, isEarlyMorning: Boolean, isLateNight: Boolean) {
        context.achievementsDataStore.edit { prefs ->
            // Update totals
            val totalMinutes = (prefs[KEY_TOTAL_FOCUS_MINUTES] ?: 0) + durationMinutes
            val totalSessions = (prefs[KEY_TOTAL_SESSIONS] ?: 0) + 1
            prefs[KEY_TOTAL_FOCUS_MINUTES] = totalMinutes
            prefs[KEY_TOTAL_SESSIONS] = totalSessions
            
            // Update streak
            val today = getTodayStart()
            val lastActive = prefs[KEY_LAST_ACTIVE_DATE] ?: 0L
            val yesterday = today - (24 * 60 * 60 * 1000)
            
            var currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0
            if (lastActive < yesterday) {
                // Streak broken
                currentStreak = 1
            } else if (lastActive < today) {
                // New day, increment streak
                currentStreak++
            }
            // If lastActive >= today, don't change streak (already active today)
            
            prefs[KEY_CURRENT_STREAK] = currentStreak
            prefs[KEY_LAST_ACTIVE_DATE] = System.currentTimeMillis()
            
            val longestStreak = prefs[KEY_LONGEST_STREAK] ?: 0
            if (currentStreak > longestStreak) {
                prefs[KEY_LONGEST_STREAK] = currentStreak
            }
            
            // Check and unlock achievements
            checkAndUnlockAchievements(prefs, totalMinutes, totalSessions, currentStreak, isStrictMode, isEarlyMorning, isLateNight)
        }
    }
    
    /**
     * Add XP and level up if needed
     */
    suspend fun addXp(amount: Int) {
        context.achievementsDataStore.edit { prefs ->
            var xp = (prefs[KEY_XP] ?: 0) + amount
            var level = prefs[KEY_LEVEL] ?: 1
            var xpForNextLevel = level * 100
            
            // Level up loop
            while (xp >= xpForNextLevel) {
                xp -= xpForNextLevel
                level++
                xpForNextLevel = level * 100
            }
            
            prefs[KEY_XP] = xp
            prefs[KEY_LEVEL] = level
        }
    }
    
    private suspend fun checkAndUnlockAchievements(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        totalMinutes: Int,
        totalSessions: Int,
        currentStreak: Int,
        isStrictMode: Boolean,
        isEarlyMorning: Boolean,
        isLateNight: Boolean
    ) {
        val json = prefs[KEY_ACHIEVEMENTS] ?: "{}"
        val type = object : TypeToken<MutableMap<String, Achievement>>() {}.type
        val achievements: MutableMap<String, Achievement> = try {
            gson.fromJson(json, type) ?: mutableMapOf()
        } catch (e: Exception) {
            mutableMapOf()
        }
        
        var xpToAdd = 0
        
        // Check streak achievements
        for (achievement in allAchievements.filter { it.category == AchievementCategory.STREAK }) {
            val existing = achievements[achievement.id]
            if (existing?.isUnlocked != true && currentStreak >= achievement.requirement) {
                achievements[achievement.id] = achievement.copy(
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis(),
                    progress = currentStreak
                )
                xpToAdd += achievement.xpReward
            } else if (existing == null) {
                achievements[achievement.id] = achievement.copy(progress = currentStreak)
            }
        }
        
        // Check focus time achievements
        for (achievement in allAchievements.filter { it.category == AchievementCategory.FOCUS_TIME }) {
            val existing = achievements[achievement.id]
            if (existing?.isUnlocked != true && totalMinutes >= achievement.requirement) {
                achievements[achievement.id] = achievement.copy(
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis(),
                    progress = totalMinutes
                )
                xpToAdd += achievement.xpReward
            } else if (existing == null) {
                achievements[achievement.id] = achievement.copy(progress = totalMinutes)
            }
        }
        
        // Check session achievements
        for (achievement in allAchievements.filter { it.category == AchievementCategory.SESSIONS }) {
            val existing = achievements[achievement.id]
            if (existing?.isUnlocked != true && totalSessions >= achievement.requirement) {
                achievements[achievement.id] = achievement.copy(
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis(),
                    progress = totalSessions
                )
                xpToAdd += achievement.xpReward
            } else if (existing == null) {
                achievements[achievement.id] = achievement.copy(progress = totalSessions)
            }
        }
        
        // Check special achievements
        if (isEarlyMorning) {
            val earlyBird = allAchievements.find { it.id == "early_bird" }
            if (earlyBird != null && achievements["early_bird"]?.isUnlocked != true) {
                achievements["early_bird"] = earlyBird.copy(
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis(),
                    progress = 1
                )
                xpToAdd += earlyBird.xpReward
            }
        }
        
        if (isLateNight) {
            val nightOwl = allAchievements.find { it.id == "night_owl" }
            if (nightOwl != null && achievements["night_owl"]?.isUnlocked != true) {
                achievements["night_owl"] = nightOwl.copy(
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis(),
                    progress = 1
                )
                xpToAdd += nightOwl.xpReward
            }
        }
        
        prefs[KEY_ACHIEVEMENTS] = gson.toJson(achievements)
        
        // Add XP if any achievements were unlocked
        if (xpToAdd > 0) {
            var xp = (prefs[KEY_XP] ?: 0) + xpToAdd
            var level = prefs[KEY_LEVEL] ?: 1
            var xpForNextLevel = level * 100
            
            while (xp >= xpForNextLevel) {
                xp -= xpForNextLevel
                level++
                xpForNextLevel = level * 100
            }
            
            prefs[KEY_XP] = xp
            prefs[KEY_LEVEL] = level
        }
    }
    
    private fun getTodayStart(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    /**
     * Get all achievements with current progress
     */
    fun getAchievementsWithProgress(
        currentStreak: Int,
        totalMinutes: Int,
        totalSessions: Int,
        level: Int,
        unlockedIds: Set<String>
    ): List<Achievement> {
        return allAchievements.map { achievement ->
            val progress = when (achievement.category) {
                AchievementCategory.STREAK -> currentStreak
                AchievementCategory.FOCUS_TIME -> totalMinutes
                AchievementCategory.SESSIONS -> totalSessions
                AchievementCategory.LEVEL -> level
                AchievementCategory.SPECIAL -> if (unlockedIds.contains(achievement.id)) achievement.requirement else 0
            }
            
            achievement.copy(
                progress = progress,
                isUnlocked = unlockedIds.contains(achievement.id) || progress >= achievement.requirement
            )
        }
    }
}

