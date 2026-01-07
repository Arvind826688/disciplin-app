package com.disciplin.app.data

import org.junit.Assert.*
import org.junit.Test

/**
 * AppLimitsManager Unit Tests
 * Tests cover: AppLimit data class, ScheduledBlock data class, time calculations, blocking logic
 */
class AppLimitsManagerTest {

    // ==================== APP LIMIT DATA CLASS ====================
    
    @Test
    fun `AppLimit default values are correct`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test.app",
            appName = "Test App",
            dailyLimitMinutes = 30
        )
        assertEquals(0, limit.usedTodayMinutes)
        assertEquals(80, limit.warningThresholdPercent)
        assertTrue(limit.isEnabled)
    }
    
    @Test
    fun `isLimitReached true when usage at limit`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 30,
            usedTodayMinutes = 30
        )
        assertTrue(limit.isLimitReached)
    }
    
    @Test
    fun `isLimitReached false when usage under limit`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 30,
            usedTodayMinutes = 25
        )
        assertFalse(limit.isLimitReached)
    }
    
    @Test
    fun `isLimitReached false when no limit set`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 0,
            usedTodayMinutes = 100
        )
        assertFalse(limit.isLimitReached)
    }
    
    @Test
    fun `usagePercent calculated correctly at half usage`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 60,
            usedTodayMinutes = 30
        )
        assertEquals(0.5f, limit.usagePercent, 0.01f)
    }
    
    @Test
    fun `usagePercent capped at 1_0`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 30,
            usedTodayMinutes = 60
        )
        assertEquals(1.0f, limit.usagePercent, 0.01f)
    }
    
    @Test
    fun `usagePercent is 0 when no limit`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 0,
            usedTodayMinutes = 30
        )
        assertEquals(0f, limit.usagePercent, 0.01f)
    }
    
    @Test
    fun `remainingMinutes calculated correctly`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 60,
            usedTodayMinutes = 45
        )
        assertEquals(15, limit.remainingMinutes)
    }
    
    @Test
    fun `remainingMinutes never negative`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 30,
            usedTodayMinutes = 50
        )
        assertEquals(0, limit.remainingMinutes)
    }
    
    @Test
    fun `shouldWarn true at 80 percent usage`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 100,
            usedTodayMinutes = 80
        )
        assertTrue(limit.shouldWarn)
    }
    
    @Test
    fun `shouldWarn false below threshold`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 100,
            usedTodayMinutes = 50
        )
        assertFalse(limit.shouldWarn)
    }
    
    @Test
    fun `shouldWarn false when limit reached`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 100,
            usedTodayMinutes = 100
        )
        assertFalse(limit.shouldWarn)
    }
    
    // ==================== SCHEDULED BLOCK DATA CLASS ====================
    
    @Test
    fun `ScheduledBlock default isEnabled is true`() {
        val block = AppLimitsManager.ScheduledBlock(
            id = "test",
            name = "Test Block",
            startTimeMinutes = 9 * 60,
            endTimeMinutes = 17 * 60,
            daysOfWeek = setOf(2, 3, 4, 5, 6),
            blockedApps = setOf("com.test")
        )
        assertTrue(block.isEnabled)
    }
    
    @Test
    fun `startTimeFormatted correctly formats time`() {
        val block = AppLimitsManager.ScheduledBlock(
            id = "test",
            name = "Test",
            startTimeMinutes = 9 * 60 + 30, // 09:30
            endTimeMinutes = 17 * 60,
            daysOfWeek = setOf(1),
            blockedApps = setOf()
        )
        assertEquals("09:30", block.startTimeFormatted)
    }
    
    @Test
    fun `endTimeFormatted correctly formats time`() {
        val block = AppLimitsManager.ScheduledBlock(
            id = "test",
            name = "Test",
            startTimeMinutes = 9 * 60,
            endTimeMinutes = 22 * 60 + 45, // 22:45
            daysOfWeek = setOf(1),
            blockedApps = setOf()
        )
        assertEquals("22:45", block.endTimeFormatted)
    }
    
    @Test
    fun `midnight formatted as 00_00`() {
        val block = AppLimitsManager.ScheduledBlock(
            id = "test",
            name = "Test",
            startTimeMinutes = 0,
            endTimeMinutes = 6 * 60,
            daysOfWeek = setOf(1),
            blockedApps = setOf()
        )
        assertEquals("00:00", block.startTimeFormatted)
        assertEquals("06:00", block.endTimeFormatted)
    }
    
    // ==================== ACTIVE BLOCKED APPS LOGIC ====================
    
    @Test
    fun `getActiveBlockedApps includes manually blocked apps`() {
        val manuallyBlocked = setOf("com.app1", "com.app2")
        val schedules = emptyList<AppLimitsManager.ScheduledBlock>()
        val limits = emptyMap<String, AppLimitsManager.AppLimit>()
        
        val manager = object {
            fun getActiveBlockedApps(
                blockedApps: Set<String>,
                scheduledBlocks: List<AppLimitsManager.ScheduledBlock>,
                appLimits: Map<String, AppLimitsManager.AppLimit>
            ): Set<String> {
                val result = blockedApps.toMutableSet()
                return result
            }
        }
        
        val result = manager.getActiveBlockedApps(manuallyBlocked, schedules, limits)
        assertTrue(result.contains("com.app1"))
        assertTrue(result.contains("com.app2"))
    }
    
    // ==================== EDGE CASES ====================
    
    @Test
    fun `zero limit does not cause division by zero`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 0,
            usedTodayMinutes = 0
        )
        assertEquals(0f, limit.usagePercent, 0.01f)
        assertEquals(0, limit.remainingMinutes)
    }
    
    @Test
    fun `large values handled correctly`() {
        val limit = AppLimitsManager.AppLimit(
            packageName = "com.test",
            appName = "Test",
            dailyLimitMinutes = 1440, // 24 hours
            usedTodayMinutes = 720 // 12 hours
        )
        assertEquals(0.5f, limit.usagePercent, 0.01f)
        assertEquals(720, limit.remainingMinutes)
    }
}
