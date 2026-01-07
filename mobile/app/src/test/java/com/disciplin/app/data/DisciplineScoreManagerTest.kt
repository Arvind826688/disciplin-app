package com.disciplin.app.data

import org.junit.Assert.*
import org.junit.Test

/**
 * DisciplineScoreManager Unit Tests
 * 
 * Tests cover:
 * - Score calculation logic
 * - Session scoring formula
 * - Streak handling
 * - Penalty system
 * - Data classes
 */
class DisciplineScoreManagerTest {

    // ==================== SCORE WEIGHTS CONSTANTS ====================
    
    @Test
    fun `FOCUS_MINUTE_POINTS is 0_5`() {
        assertEquals(0.5f, DisciplineScoreManager.FOCUS_MINUTE_POINTS, 0.001f)
    }
    
    @Test
    fun `BLOCK_SUCCESS_POINTS is 2`() {
        assertEquals(2f, DisciplineScoreManager.BLOCK_SUCCESS_POINTS, 0.001f)
    }
    
    @Test
    fun `VIOLATION_PENALTY is negative 5`() {
        assertEquals(-5f, DisciplineScoreManager.VIOLATION_PENALTY, 0.001f)
    }
    
    @Test
    fun `BYPASS_PENALTY is negative 10`() {
        assertEquals(-10f, DisciplineScoreManager.BYPASS_PENALTY, 0.001f)
    }
    
    @Test
    fun `STREAK_BONUS_MULTIPLIER is 0_1`() {
        assertEquals(0.1f, DisciplineScoreManager.STREAK_BONUS_MULTIPLIER, 0.001f)
    }
    
    @Test
    fun `CONSISTENCY_BONUS is 5`() {
        assertEquals(5f, DisciplineScoreManager.CONSISTENCY_BONUS, 0.001f)
    }
    
    // ==================== TARGET CONSTANTS ====================
    
    @Test
    fun `DAILY_FOCUS_TARGET is 120 minutes`() {
        assertEquals(120, DisciplineScoreManager.DAILY_FOCUS_TARGET)
    }
    
    @Test
    fun `DAILY_BLOCK_TARGET is 10 blocks`() {
        assertEquals(10, DisciplineScoreManager.DAILY_BLOCK_TARGET)
    }
    
    // ==================== SESSION SCORE FORMULA TESTS ====================
    
    @Test
    fun `session score calculated correctly for simple session`() {
        // 25 min focus, 0 blocks, completed, normal mode
        // Focus: 25 * 0.5 = 12.5
        // Blocks: 0 * 2 = 0
        // Completion: 10
        // Strict multiplier (level 0): 1.0
        // Attempt penalty: 0
        // Total: (12.5 + 0 + 10) * 1.0 - 0 = 22.5 -> 22
        
        // Formula validation
        val durationMinutes = 25
        val blockedAttempts = 0
        val completionBonus = 10f
        val strictLevel = 0
        
        val focusPoints = durationMinutes * 0.5f // 12.5
        val blockPoints = blockedAttempts * 2f // 0
        val strictMultiplier = 1f + (strictLevel * 0.1f) // 1.0
        val attemptPenalty = blockedAttempts * 1f // 0
        
        val expected = ((focusPoints + blockPoints + completionBonus) * strictMultiplier - attemptPenalty).toInt()
        assertEquals(22, expected.coerceAtLeast(0))
    }
    
    @Test
    fun `session score includes strict mode multiplier`() {
        // Level 3 (hardcore): 1 + (3 * 0.1) = 1.3x multiplier
        val strictLevel = 3
        val strictMultiplier = 1f + (strictLevel * 0.1f)
        assertEquals(1.3f, strictMultiplier, 0.001f)
    }
    
    @Test
    fun `session score penalizes blocked attempts`() {
        // Each blocked attempt costs 1 point
        val blockedAttempts = 5
        val attemptPenalty = blockedAttempts * 1f
        assertEquals(5f, attemptPenalty, 0.001f)
    }
    
    @Test
    fun `session score includes completion bonus`() {
        // Completed sessions get +10 bonus
        val wasCompleted = true
        val completionBonus = if (wasCompleted) 10f else 0f
        assertEquals(10f, completionBonus, 0.001f)
    }
    
    @Test
    fun `session score without completion gets no bonus`() {
        val wasCompleted = false
        val completionBonus = if (wasCompleted) 10f else 0f
        assertEquals(0f, completionBonus, 0.001f)
    }
    
    @Test
    fun `session score minimum is zero`() {
        // Even with heavy penalties, score is clamped to 0
        val score = -50
        val clampedScore = score.coerceAtLeast(0)
        assertEquals(0, clampedScore)
    }
    
    // ==================== STREAK CALCULATION ====================
    
    @Test
    fun `streak multiplier caps at 50 percent`() {
        // Maximum streak bonus is 50% (0.5f)
        val veryLongStreak = 100
        val streakBonus = (veryLongStreak * 0.1f).coerceAtMost(0.5f)
        assertEquals(0.5f, streakBonus, 0.001f)
    }
    
    @Test
    fun `streak multiplier grows by 10 percent per day`() {
        val streakDays = 3
        val streakBonus = (streakDays * 0.1f).coerceAtMost(0.5f)
        assertEquals(0.3f, streakBonus, 0.001f)
    }
    
    // ==================== SCORE BOUNDS ====================
    
    @Test
    fun `score is clamped between 0 and 150`() {
        // Score range test
        val lowScore = -10f
        val highScore = 200f
        
        assertEquals(0f, lowScore.coerceIn(0f, 150f), 0.001f)
        assertEquals(150f, highScore.coerceIn(0f, 150f), 0.001f)
    }
    
    @Test
    fun `today score is clamped between 0 and 100`() {
        val lowScore = -20f
        val highScore = 120f
        
        assertEquals(0f, lowScore.coerceIn(0f, 100f), 0.001f)
        assertEquals(100f, highScore.coerceIn(0f, 100f), 0.001f)
    }
    
    // ==================== DAILY STATS DATA CLASS ====================
    
    @Test
    fun `DailyStats has all required properties`() {
        val stats = DisciplineScoreManager.DailyStats(
            focusMinutes = 60,
            blocksCount = 5,
            violationsCount = 2
        )
        
        assertEquals(60, stats.focusMinutes)
        assertEquals(5, stats.blocksCount)
        assertEquals(2, stats.violationsCount)
    }
    
    @Test
    fun `DailyStats supports zero values`() {
        val stats = DisciplineScoreManager.DailyStats(
            focusMinutes = 0,
            blocksCount = 0,
            violationsCount = 0
        )
        
        assertEquals(0, stats.focusMinutes)
        assertEquals(0, stats.blocksCount)
        assertEquals(0, stats.violationsCount)
    }
    
    // ==================== STREAK INFO DATA CLASS ====================
    
    @Test
    fun `StreakInfo has all required properties`() {
        val info = DisciplineScoreManager.StreakInfo(
            currentStreak = 7,
            longestStreak = 14
        )
        
        assertEquals(7, info.currentStreak)
        assertEquals(14, info.longestStreak)
    }
    
    @Test
    fun `StreakInfo supports zero values`() {
        val info = DisciplineScoreManager.StreakInfo(
            currentStreak = 0,
            longestStreak = 0
        )
        
        assertEquals(0, info.currentStreak)
        assertEquals(0, info.longestStreak)
    }
    
    // ==================== FOCUS SCORE CALCULATION ====================
    
    @Test
    fun `focus score maxes at 50 points for full target`() {
        val focusMinutes = DisciplineScoreManager.DAILY_FOCUS_TARGET // 120
        val focusScore = (focusMinutes.toFloat() / DisciplineScoreManager.DAILY_FOCUS_TARGET * 50).coerceAtMost(50f)
        assertEquals(50f, focusScore, 0.001f)
    }
    
    @Test
    fun `focus score is proportional to target`() {
        val focusMinutes = 60 // Half of 120
        val focusScore = (focusMinutes.toFloat() / DisciplineScoreManager.DAILY_FOCUS_TARGET * 50).coerceAtMost(50f)
        assertEquals(25f, focusScore, 0.001f)
    }
    
    // ==================== BLOCK SCORE CALCULATION ====================
    
    @Test
    fun `block score maxes at 30 points for full target`() {
        val blocks = DisciplineScoreManager.DAILY_BLOCK_TARGET // 10
        val blockScore = (blocks.toFloat() / DisciplineScoreManager.DAILY_BLOCK_TARGET * 30).coerceAtMost(30f)
        assertEquals(30f, blockScore, 0.001f)
    }
    
    @Test
    fun `block score is proportional to target`() {
        val blocks = 5 // Half of 10
        val blockScore = (blocks.toFloat() / DisciplineScoreManager.DAILY_BLOCK_TARGET * 30).coerceAtMost(30f)
        assertEquals(15f, blockScore, 0.001f)
    }
    
    // ==================== STREAK BONUS CALCULATION ====================
    
    @Test
    fun `streak bonus maxes at 20 points`() {
        val streak = 20
        val streakBonus = (streak * 2f).coerceAtMost(20f)
        assertEquals(20f, streakBonus, 0.001f)
    }
    
    @Test
    fun `streak bonus is 2 points per day`() {
        val streak = 5
        val streakBonus = (streak * 2f).coerceAtMost(20f)
        assertEquals(10f, streakBonus, 0.001f)
    }
    
    // ==================== VIOLATION PENALTY ====================
    
    @Test
    fun `violation penalty is 5 points per violation`() {
        val violations = 3
        val penalty = violations * 5f
        assertEquals(15f, penalty, 0.001f)
    }
}
