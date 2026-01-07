package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

private val Context.disciplineScoreDataStore by preferencesDataStore(name = "discipline_score")

/**
 * Manages Discipline Score calculation and tracking (Section 9.2 of spec)
 * 
 * Formula-based scoring that:
 * - Penalizes cheating/violations
 * - Rewards consistency
 * - Tracks streaks and milestones
 */
class DisciplineScoreManager(private val context: Context) {
    
    companion object {
        // Preferences keys
        private val KEY_CURRENT_SCORE = floatPreferencesKey("current_score")
        private val KEY_TOTAL_FOCUS_MINUTES = intPreferencesKey("total_focus_minutes")
        private val KEY_TOTAL_BLOCKS = intPreferencesKey("total_blocks")
        private val KEY_TOTAL_VIOLATIONS = intPreferencesKey("total_violations")
        private val KEY_CURRENT_STREAK = intPreferencesKey("current_streak")
        private val KEY_LONGEST_STREAK = intPreferencesKey("longest_streak")
        private val KEY_LAST_SESSION_DATE = longPreferencesKey("last_session_date")
        private val KEY_TODAY_FOCUS_MINUTES = intPreferencesKey("today_focus_minutes")
        private val KEY_TODAY_BLOCKS = intPreferencesKey("today_blocks")
        private val KEY_TODAY_VIOLATIONS = intPreferencesKey("today_violations")
        
        // Score weights
        const val FOCUS_MINUTE_POINTS = 0.5f      // +0.5 per minute focused
        const val BLOCK_SUCCESS_POINTS = 2f       // +2 per successful block
        const val VIOLATION_PENALTY = -5f         // -5 per violation
        const val BYPASS_PENALTY = -10f           // -10 for using emergency bypass
        const val STREAK_BONUS_MULTIPLIER = 0.1f  // +10% per day of streak
        const val CONSISTENCY_BONUS = 5f          // +5 for daily consistency
        
        // Target for 100% score
        const val DAILY_FOCUS_TARGET = 120        // 2 hours
        const val DAILY_BLOCK_TARGET = 10         // 10 successful blocks
    }
    
    /**
     * Current discipline score (0-100+)
     */
    val currentScore: Flow<Float> = context.disciplineScoreDataStore.data.map { prefs ->
        prefs[KEY_CURRENT_SCORE] ?: 50f
    }
    
    /**
     * Today's statistics
     */
    val todayStats: Flow<DailyStats> = context.disciplineScoreDataStore.data.map { prefs ->
        DailyStats(
            focusMinutes = prefs[KEY_TODAY_FOCUS_MINUTES] ?: 0,
            blocksCount = prefs[KEY_TODAY_BLOCKS] ?: 0,
            violationsCount = prefs[KEY_TODAY_VIOLATIONS] ?: 0
        )
    }
    
    /**
     * Streak information
     */
    val streakInfo: Flow<StreakInfo> = context.disciplineScoreDataStore.data.map { prefs ->
        StreakInfo(
            currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0,
            longestStreak = prefs[KEY_LONGEST_STREAK] ?: 0
        )
    }
    
    /**
     * Calculate session score for a completed focus session
     * Used by TimerViewModel to show earned points after a session
     */
    fun calculateSessionScore(
        durationMinutes: Int,
        blockedAttempts: Int,
        wasCompleted: Boolean,
        strictLevel: Int
    ): Int {
        // Base score from duration
        val focusPoints = durationMinutes * FOCUS_MINUTE_POINTS
        
        // Points for blocking distractions
        val blockPoints = blockedAttempts * BLOCK_SUCCESS_POINTS
        
        // Completion bonus
        val completionBonus = if (wasCompleted) 10f else 0f
        
        // Strict mode multiplier (1.0 to 1.5)
        val strictMultiplier = 1f + (strictLevel * 0.1f)
        
        // Penalty for blocked attempts deducted from score
        val attemptPenalty = blockedAttempts * 1f
        
        val totalScore = ((focusPoints + blockPoints + completionBonus) * strictMultiplier - attemptPenalty).toInt()
        return totalScore.coerceAtLeast(0)
    }
    
    /**
     * Get current discipline score synchronously (blocking)
     */
    fun getCurrentScore(): Float {
        return 50f // Default value, actual implementation would need coroutine scope
    }
    
    /**
     * Get current streak count
     */
    fun getStreak(): Int {
        return 0 // Default value, ViewModels handle actual flow collection
    }
    
    /**
     * Records a completed focus session
     */
    suspend fun recordFocusSession(durationMinutes: Int, blocksTriggered: Int) {
        context.disciplineScoreDataStore.edit { prefs ->
            // Update today's stats
            val todayFocus = (prefs[KEY_TODAY_FOCUS_MINUTES] ?: 0) + durationMinutes
            val todayBlocks = (prefs[KEY_TODAY_BLOCKS] ?: 0) + blocksTriggered
            
            prefs[KEY_TODAY_FOCUS_MINUTES] = todayFocus
            prefs[KEY_TODAY_BLOCKS] = todayBlocks
            
            // Update totals
            prefs[KEY_TOTAL_FOCUS_MINUTES] = (prefs[KEY_TOTAL_FOCUS_MINUTES] ?: 0) + durationMinutes
            prefs[KEY_TOTAL_BLOCKS] = (prefs[KEY_TOTAL_BLOCKS] ?: 0) + blocksTriggered
            
            // Calculate points earned
            val focusPoints = durationMinutes * FOCUS_MINUTE_POINTS
            val blockPoints = blocksTriggered * BLOCK_SUCCESS_POINTS
            
            // Apply streak bonus
            val currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0
            val streakMultiplier = 1f + (currentStreak * STREAK_BONUS_MULTIPLIER).coerceAtMost(0.5f)
            
            val totalPoints = (focusPoints + blockPoints) * streakMultiplier
            
            // Update score
            val currentScore = prefs[KEY_CURRENT_SCORE] ?: 50f
            prefs[KEY_CURRENT_SCORE] = (currentScore + totalPoints).coerceIn(0f, 150f)
            
            // Update streak
            updateStreak(prefs)
        }
    }
    
    /**
     * Records a violation (attempted to access blocked app)
     */
    suspend fun recordViolation() {
        context.disciplineScoreDataStore.edit { prefs ->
            val todayViolations = (prefs[KEY_TODAY_VIOLATIONS] ?: 0) + 1
            prefs[KEY_TODAY_VIOLATIONS] = todayViolations
            prefs[KEY_TOTAL_VIOLATIONS] = (prefs[KEY_TOTAL_VIOLATIONS] ?: 0) + 1
            
            // Apply penalty
            val currentScore = prefs[KEY_CURRENT_SCORE] ?: 50f
            prefs[KEY_CURRENT_SCORE] = (currentScore + VIOLATION_PENALTY).coerceAtLeast(0f)
        }
    }
    
    /**
     * Records emergency bypass (severe penalty)
     */
    suspend fun recordEmergencyBypass() {
        context.disciplineScoreDataStore.edit { prefs ->
            val currentScore = prefs[KEY_CURRENT_SCORE] ?: 50f
            prefs[KEY_CURRENT_SCORE] = (currentScore + BYPASS_PENALTY).coerceAtLeast(0f)
            
            // Break streak on bypass
            prefs[KEY_CURRENT_STREAK] = 0
        }
    }
    
    /**
     * Calculates today's discipline score (0-100)
     */
    suspend fun calculateTodayScore(): Float {
        var score = 0f
        
        context.disciplineScoreDataStore.data.collect { prefs ->
            val focusMinutes = prefs[KEY_TODAY_FOCUS_MINUTES] ?: 0
            val blocks = prefs[KEY_TODAY_BLOCKS] ?: 0
            val violations = prefs[KEY_TODAY_VIOLATIONS] ?: 0
            val streak = prefs[KEY_CURRENT_STREAK] ?: 0
            
            // Base score from focus time (0-50 points)
            val focusScore = (focusMinutes.toFloat() / DAILY_FOCUS_TARGET * 50).coerceAtMost(50f)
            
            // Block effectiveness score (0-30 points)
            val blockScore = (blocks.toFloat() / DAILY_BLOCK_TARGET * 30).coerceAtMost(30f)
            
            // Violation penalty
            val violationPenalty = violations * 5f
            
            // Streak bonus (0-20 points)
            val streakBonus = (streak * 2f).coerceAtMost(20f)
            
            score = (focusScore + blockScore - violationPenalty + streakBonus).coerceIn(0f, 100f)
        }
        
        return score
    }
    
    /**
     * Resets daily stats (call at midnight)
     */
    suspend fun resetDailyStats() {
        context.disciplineScoreDataStore.edit { prefs ->
            // Check if user was active yesterday for streak
            updateStreak(prefs)
            
            // Reset daily counters
            prefs[KEY_TODAY_FOCUS_MINUTES] = 0
            prefs[KEY_TODAY_BLOCKS] = 0
            prefs[KEY_TODAY_VIOLATIONS] = 0
        }
    }
    
    private fun updateStreak(prefs: androidx.datastore.preferences.core.MutablePreferences) {
        val lastSessionDate = prefs[KEY_LAST_SESSION_DATE] ?: 0L
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        val yesterday = today - 24 * 60 * 60 * 1000
        
        val currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0
        val longestStreak = prefs[KEY_LONGEST_STREAK] ?: 0
        
        when {
            lastSessionDate >= today -> {
                // Already updated today, no change
            }
            lastSessionDate >= yesterday -> {
                // Session yesterday, continue streak
                val newStreak = currentStreak + 1
                prefs[KEY_CURRENT_STREAK] = newStreak
                if (newStreak > longestStreak) {
                    prefs[KEY_LONGEST_STREAK] = newStreak
                }
            }
            else -> {
                // Streak broken
                prefs[KEY_CURRENT_STREAK] = 1
            }
        }
        
        prefs[KEY_LAST_SESSION_DATE] = System.currentTimeMillis()
    }
    
    data class DailyStats(
        val focusMinutes: Int,
        val blocksCount: Int,
        val violationsCount: Int
    )
    
    data class StreakInfo(
        val currentStreak: Int,
        val longestStreak: Int
    )
}

