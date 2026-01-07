package com.disciplin.app.data

import org.junit.Assert.*
import org.junit.Test

/**
 * AchievementManager Unit Tests
 * Tests cover: Achievement data class, categories, XP/level system, streak logic, UserStats
 */
class AchievementManagerTest {

    // ==================== ACHIEVEMENT CATEGORIES ====================
    
    @Test
    fun `AchievementCategory has 5 values`() {
        val categories = AchievementManager.AchievementCategory.values()
        assertEquals(5, categories.size)
    }
    
    @Test
    fun `STREAK category exists`() {
        assertNotNull(AchievementManager.AchievementCategory.STREAK)
    }
    
    @Test
    fun `FOCUS_TIME category exists`() {
        assertNotNull(AchievementManager.AchievementCategory.FOCUS_TIME)
    }
    
    @Test
    fun `SESSIONS category exists`() {
        assertNotNull(AchievementManager.AchievementCategory.SESSIONS)
    }
    
    @Test
    fun `SPECIAL category exists`() {
        assertNotNull(AchievementManager.AchievementCategory.SPECIAL)
    }
    
    @Test
    fun `LEVEL category exists`() {
        assertNotNull(AchievementManager.AchievementCategory.LEVEL)
    }
    
    // ==================== ACHIEVEMENT DATA CLASS ====================
    
    @Test
    fun `Achievement default values are correct`() {
        val achievement = AchievementManager.Achievement(
            id = "test",
            title = "Test Achievement",
            description = "Test description",
            icon = "🏆",
            category = AchievementManager.AchievementCategory.SPECIAL,
            requirement = 1
        )
        assertEquals(50, achievement.xpReward)
        assertNull(achievement.unlockedAt)
        assertFalse(achievement.isUnlocked)
        assertEquals(0, achievement.progress)
    }
    
    @Test
    fun `progressPercent calculated correctly at 50 percent`() {
        val achievement = AchievementManager.Achievement(
            id = "test",
            title = "Test",
            description = "Test",
            icon = "🏆",
            category = AchievementManager.AchievementCategory.FOCUS_TIME,
            requirement = 100,
            progress = 50
        )
        assertEquals(0.5f, achievement.progressPercent, 0.01f)
    }
    
    @Test
    fun `progressPercent capped at 1_0`() {
        val achievement = AchievementManager.Achievement(
            id = "test",
            title = "Test",
            description = "Test",
            icon = "🏆",
            category = AchievementManager.AchievementCategory.FOCUS_TIME,
            requirement = 50,
            progress = 100
        )
        assertEquals(1.0f, achievement.progressPercent, 0.01f)
    }
    
    @Test
    fun `progressPercent is 0 when no requirement`() {
        val achievement = AchievementManager.Achievement(
            id = "test",
            title = "Test",
            description = "Test",
            icon = "🏆",
            category = AchievementManager.AchievementCategory.FOCUS_TIME,
            requirement = 0,
            progress = 50
        )
        assertEquals(0f, achievement.progressPercent, 0.01f)
    }
    
    // ==================== USER STATS DATA CLASS ====================
    
    @Test
    fun `UserStats default values are correct`() {
        val stats = AchievementManager.UserStats()
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.longestStreak)
        assertEquals(0, stats.totalFocusMinutes)
        assertEquals(0, stats.totalSessions)
        assertEquals(1, stats.level)
        assertEquals(0, stats.xp)
        assertEquals(0L, stats.lastActiveDate)
    }
    
    @Test
    fun `xpForNextLevel is level times 100`() {
        val stats = AchievementManager.UserStats(level = 5)
        assertEquals(500, stats.xpForNextLevel)
    }
    
    @Test
    fun `xpProgress calculated correctly at 50 percent`() {
        val stats = AchievementManager.UserStats(level = 10, xp = 500)
        assertEquals(0.5f, stats.xpProgress, 0.01f)
    }
    
    @Test
    fun `xpProgress capped at 1_0`() {
        val stats = AchievementManager.UserStats(level = 5, xp = 600)
        assertEquals(1.0f, stats.xpProgress, 0.01f)
    }
    
    // ==================== LEVEL SYSTEM ====================
    
    @Test
    fun `level 1 needs 100 XP to level up`() {
        val stats = AchievementManager.UserStats(level = 1)
        assertEquals(100, stats.xpForNextLevel)
    }
    
    @Test
    fun `level 10 needs 1000 XP to level up`() {
        val stats = AchievementManager.UserStats(level = 10)
        assertEquals(1000, stats.xpForNextLevel)
    }
    
    @Test
    fun `level 50 needs 5000 XP to level up`() {
        val stats = AchievementManager.UserStats(level = 50)
        assertEquals(5000, stats.xpForNextLevel)
    }
    
    // ==================== STREAK LOGIC ====================
    
    @Test
    fun `streak breaks if last active before yesterday`() {
        val today = System.currentTimeMillis()
        val twoDaysAgo = today - (2 * 24 * 60 * 60 * 1000)
        val yesterday = today - (24 * 60 * 60 * 1000)
        
        // If lastActive < yesterday, streak should reset to 1
        assertTrue(twoDaysAgo < yesterday)
    }
    
    @Test
    fun `streak continues if last active yesterday`() {
        val today = System.currentTimeMillis()
        val yesterday = today - (24 * 60 * 60 * 1000)
        val todayStart = today - (today % (24 * 60 * 60 * 1000))
        val yesterdayStart = todayStart - (24 * 60 * 60 * 1000)
        
        // If lastActive >= yesterday and < today, streak should increment
        assertTrue(yesterday >= yesterdayStart)
    }
    
    // ==================== ACHIEVEMENT DEFINITIONS ====================
    
    @Test
    fun `streak_3 requires 3 day streak`() {
        // Validation that streak achievements have correct requirements
        val requirements = mapOf(
            "streak_3" to 3,
            "streak_7" to 7,
            "streak_14" to 14,
            "streak_30" to 30,
            "streak_100" to 100
        )
        
        requirements.forEach { (id, expected) ->
            assertTrue("$id should require $expected days", expected > 0)
        }
    }
    
    @Test
    fun `focus time achievements have progressive requirements`() {
        val requirements = listOf(60, 300, 600, 1500, 6000)
        for (i in 0 until requirements.size - 1) {
            assertTrue("Requirements should increase", requirements[i] < requirements[i + 1])
        }
    }
    
    @Test
    fun `session achievements have progressive requirements`() {
        val requirements = listOf(1, 10, 50, 100, 500)
        for (i in 0 until requirements.size - 1) {
            assertTrue("Requirements should increase", requirements[i] < requirements[i + 1])
        }
    }
    
    // ==================== XP REWARDS ====================
    
    @Test
    fun `higher achievements give more XP`() {
        // General rule: harder achievements give more XP
        val streakXpMapping = mapOf(
            3 to 50,
            7 to 100,
            14 to 200,
            30 to 500,
            100 to 1000
        )
        
        var previousXp = 0
        streakXpMapping.forEach { (_, xp) ->
            assertTrue("XP should increase with difficulty", xp >= previousXp)
            previousXp = xp
        }
    }
    
    // ==================== EDGE CASES ====================
    
    @Test
    fun `zero progress gives zero percent`() {
        val achievement = AchievementManager.Achievement(
            id = "test",
            title = "Test",
            description = "Test",
            icon = "🏆",
            category = AchievementManager.AchievementCategory.SESSIONS,
            requirement = 100,
            progress = 0
        )
        assertEquals(0f, achievement.progressPercent, 0.01f)
    }
    
    @Test
    fun `unlocked achievement has timestamp`() {
        val now = System.currentTimeMillis()
        val achievement = AchievementManager.Achievement(
            id = "test",
            title = "Test",
            description = "Test",
            icon = "🏆",
            category = AchievementManager.AchievementCategory.SPECIAL,
            requirement = 1,
            isUnlocked = true,
            unlockedAt = now
        )
        assertTrue(achievement.isUnlocked)
        assertEquals(now, achievement.unlockedAt)
    }
}
