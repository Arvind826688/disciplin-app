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

private val Context.leaderboardDataStore by preferencesDataStore(name = "leaderboard")

/**
 * Global Leaderboard Manager
 * Tracks focus time rankings, streaks, discipline scores
 * Local cache + optional server sync
 */
class LeaderboardManager(private val context: Context) {
    
    companion object {
        private val KEY_USER_RANK = intPreferencesKey("user_rank")
        private val KEY_USER_SCORE = intPreferencesKey("user_score")
        private val KEY_TOTAL_FOCUS_MINUTES = longPreferencesKey("total_focus_minutes")
        private val KEY_WEEKLY_FOCUS_MINUTES = longPreferencesKey("weekly_focus_minutes")
        private val KEY_CURRENT_STREAK = intPreferencesKey("current_streak")
        private val KEY_CACHED_LEADERBOARD = stringPreferencesKey("cached_leaderboard")
        private val KEY_LAST_SYNC = longPreferencesKey("last_sync")
        private val KEY_USERNAME = stringPreferencesKey("username")
        
        private val gson = Gson()
    }
    
    data class LeaderboardEntry(
        val rank: Int,
        val username: String,
        val focusMinutesThisWeek: Long,
        val streak: Int,
        val disciplineScore: Int,
        val isCurrentUser: Boolean = false,
        val avatarEmoji: String = "👤"
    )
    
    data class UserStats(
        val rank: Int = 0,
        val score: Int = 0,
        val totalFocusMinutes: Long = 0L,
        val weeklyFocusMinutes: Long = 0L,
        val currentStreak: Int = 0,
        val username: String = "You"
    )
    
    val userStats: Flow<UserStats> = context.leaderboardDataStore.data.map { prefs ->
        UserStats(
            rank = prefs[KEY_USER_RANK] ?: 0,
            score = prefs[KEY_USER_SCORE] ?: 0,
            totalFocusMinutes = prefs[KEY_TOTAL_FOCUS_MINUTES] ?: 0L,
            weeklyFocusMinutes = prefs[KEY_WEEKLY_FOCUS_MINUTES] ?: 0L,
            currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0,
            username = prefs[KEY_USERNAME] ?: "You"
        )
    }
    
    val cachedLeaderboard: Flow<List<LeaderboardEntry>> = context.leaderboardDataStore.data.map { prefs ->
        val json = prefs[KEY_CACHED_LEADERBOARD] ?: "[]"
        try {
            val type = object : TypeToken<List<LeaderboardEntry>>() {}.type
            gson.fromJson(json, type) ?: getDefaultLeaderboard()
        } catch (e: Exception) {
            getDefaultLeaderboard()
        }
    }
    
    /**
     * Update user's focus time and recalculate rank
     */
    suspend fun addFocusTime(minutes: Long) {
        context.leaderboardDataStore.edit { prefs ->
            val currentTotal = prefs[KEY_TOTAL_FOCUS_MINUTES] ?: 0L
            val currentWeekly = prefs[KEY_WEEKLY_FOCUS_MINUTES] ?: 0L
            
            prefs[KEY_TOTAL_FOCUS_MINUTES] = currentTotal + minutes
            prefs[KEY_WEEKLY_FOCUS_MINUTES] = currentWeekly + minutes
            
            // Recalculate score (simple formula)
            val score = calculateScore(
                totalMinutes = currentTotal + minutes,
                weeklyMinutes = currentWeekly + minutes,
                streak = prefs[KEY_CURRENT_STREAK] ?: 0
            )
            prefs[KEY_USER_SCORE] = score
        }
    }
    
    /**
     * Update streak
     */
    suspend fun updateStreak(newStreak: Int) {
        context.leaderboardDataStore.edit { prefs ->
            prefs[KEY_CURRENT_STREAK] = newStreak
        }
    }
    
    /**
     * Set username for leaderboard
     */
    suspend fun setUsername(name: String) {
        context.leaderboardDataStore.edit { prefs ->
            prefs[KEY_USERNAME] = name.take(20)
        }
    }
    
    /**
     * Reset weekly stats (call on Monday)
     */
    suspend fun resetWeeklyStats() {
        context.leaderboardDataStore.edit { prefs ->
            prefs[KEY_WEEKLY_FOCUS_MINUTES] = 0L
        }
    }
    
    /**
     * Cache leaderboard from server
     */
    suspend fun cacheLeaderboard(entries: List<LeaderboardEntry>) {
        context.leaderboardDataStore.edit { prefs ->
            prefs[KEY_CACHED_LEADERBOARD] = gson.toJson(entries)
            prefs[KEY_LAST_SYNC] = System.currentTimeMillis()
        }
    }
    
    /**
     * Calculate discipline score
     */
    private fun calculateScore(totalMinutes: Long, weeklyMinutes: Long, streak: Int): Int {
        val baseScore = (totalMinutes / 10).toInt().coerceAtMost(500)
        val weeklyBonus = (weeklyMinutes / 5).toInt().coerceAtMost(200)
        val streakBonus = streak * 10
        return baseScore + weeklyBonus + streakBonus
    }
    
    /**
     * Get default/sample leaderboard for offline use
     */
    private fun getDefaultLeaderboard(): List<LeaderboardEntry> {
        return listOf(
            LeaderboardEntry(1, "FocusMaster", 1250, 45, 985, avatarEmoji = "🏆"),
            LeaderboardEntry(2, "StudyPro", 1180, 38, 920, avatarEmoji = "📚"),
            LeaderboardEntry(3, "DeepWorker", 1050, 32, 875, avatarEmoji = "💼"),
            LeaderboardEntry(4, "ZenStudent", 980, 28, 810, avatarEmoji = "🧘"),
            LeaderboardEntry(5, "CodeNinja", 920, 25, 780, avatarEmoji = "💻"),
            LeaderboardEntry(6, "Achiever99", 850, 21, 720, avatarEmoji = "⭐"),
            LeaderboardEntry(7, "DisciplineKing", 780, 18, 660, avatarEmoji = "👑"),
            LeaderboardEntry(8, "FocusFlow", 720, 15, 600, avatarEmoji = "🌊"),
            LeaderboardEntry(9, "StudyBuddy", 650, 12, 540, avatarEmoji = "🤝"),
            LeaderboardEntry(10, "TimeWarrior", 580, 10, 480, avatarEmoji = "⚔️")
        )
    }
    
    /**
     * Get user's position with surrounding entries
     */
    fun getUserContext(leaderboard: List<LeaderboardEntry>, userRank: Int): List<LeaderboardEntry> {
        if (leaderboard.isEmpty()) return emptyList()
        
        // Show top 3 + user's position with 2 above/below
        val top3 = leaderboard.take(3)
        
        if (userRank <= 5) {
            return leaderboard.take(7)
        }
        
        val userIndex = (userRank - 1).coerceIn(0, leaderboard.lastIndex)
        val start = (userIndex - 2).coerceAtLeast(3)
        val end = (userIndex + 2).coerceAtMost(leaderboard.lastIndex)
        
        return top3 + listOf(
            LeaderboardEntry(-1, "...", 0, 0, 0) // Separator
        ) + leaderboard.subList(start, end + 1)
    }
}

