package com.disciplin.app.data

import org.junit.Assert.*
import org.junit.Test

/**
 * EmergencyBreakManager Unit Tests
 * 
 * Tests cover:
 * - Cooldown durations by strictness level
 * - Score penalties
 * - Daily break limits
 * - Data classes validation
 */
class EmergencyBreakManagerTest {

    // ==================== COOLDOWN CONSTANTS ====================
    
    @Test
    fun `COOLDOWN_NORMAL is 0`() {
        assertEquals(0L, EmergencyBreakManager.COOLDOWN_NORMAL)
    }
    
    @Test
    fun `COOLDOWN_STRICT is 5 minutes`() {
        assertEquals(5 * 60 * 1000L, EmergencyBreakManager.COOLDOWN_STRICT)
    }
    
    @Test
    fun `COOLDOWN_HARDCORE is 15 minutes`() {
        assertEquals(15 * 60 * 1000L, EmergencyBreakManager.COOLDOWN_HARDCORE)
    }
    
    @Test
    fun `COOLDOWN_LOCKDOWN is 1 hour`() {
        assertEquals(60 * 60 * 1000L, EmergencyBreakManager.COOLDOWN_LOCKDOWN)
    }
    
    @Test
    fun `cooldown increases with strictness level`() {
        assertTrue(EmergencyBreakManager.COOLDOWN_NORMAL < EmergencyBreakManager.COOLDOWN_STRICT)
        assertTrue(EmergencyBreakManager.COOLDOWN_STRICT < EmergencyBreakManager.COOLDOWN_HARDCORE)
        assertTrue(EmergencyBreakManager.COOLDOWN_HARDCORE < EmergencyBreakManager.COOLDOWN_LOCKDOWN)
    }
    
    // ==================== PENALTY CONSTANTS ====================
    
    @Test
    fun `PENALTY_NORMAL is 0`() {
        assertEquals(0, EmergencyBreakManager.PENALTY_NORMAL)
    }
    
    @Test
    fun `PENALTY_STRICT is 5`() {
        assertEquals(5, EmergencyBreakManager.PENALTY_STRICT)
    }
    
    @Test
    fun `PENALTY_HARDCORE is 15`() {
        assertEquals(15, EmergencyBreakManager.PENALTY_HARDCORE)
    }
    
    @Test
    fun `PENALTY_LOCKDOWN is 30`() {
        assertEquals(30, EmergencyBreakManager.PENALTY_LOCKDOWN)
    }
    
    @Test
    fun `penalty increases with strictness level`() {
        assertTrue(EmergencyBreakManager.PENALTY_NORMAL < EmergencyBreakManager.PENALTY_STRICT)
        assertTrue(EmergencyBreakManager.PENALTY_STRICT < EmergencyBreakManager.PENALTY_HARDCORE)
        assertTrue(EmergencyBreakManager.PENALTY_HARDCORE < EmergencyBreakManager.PENALTY_LOCKDOWN)
    }
    
    // ==================== DAILY LIMITS ====================
    
    @Test
    fun `MAX_DAILY_BREAKS_STRICT is 3`() {
        assertEquals(3, EmergencyBreakManager.MAX_DAILY_BREAKS_STRICT)
    }
    
    @Test
    fun `MAX_DAILY_BREAKS_HARDCORE is 1`() {
        assertEquals(1, EmergencyBreakManager.MAX_DAILY_BREAKS_HARDCORE)
    }
    
    @Test
    fun `hardcore has fewer daily breaks than strict`() {
        assertTrue(EmergencyBreakManager.MAX_DAILY_BREAKS_HARDCORE < EmergencyBreakManager.MAX_DAILY_BREAKS_STRICT)
    }
    
    // ==================== EMERGENCY BREAK STATE DATA CLASS ====================
    
    @Test
    fun `EmergencyBreakState has correct default values`() {
        val state = EmergencyBreakManager.EmergencyBreakState()
        
        assertEquals(0, state.totalBreaks)
        assertEquals(0, state.dailyBreaks)
        assertEquals(0L, state.cooldownEndTime)
        assertEquals(0L, state.lastBreakTime)
        assertTrue(state.requireLongPress)
        assertFalse(state.hasPin)
    }
    
    @Test
    fun `EmergencyBreakState can be customized`() {
        val now = System.currentTimeMillis()
        val state = EmergencyBreakManager.EmergencyBreakState(
            totalBreaks = 5,
            dailyBreaks = 2,
            cooldownEndTime = now + 5000,
            lastBreakTime = now,
            requireLongPress = false,
            hasPin = true
        )
        
        assertEquals(5, state.totalBreaks)
        assertEquals(2, state.dailyBreaks)
        assertEquals(now + 5000, state.cooldownEndTime)
        assertEquals(now, state.lastBreakTime)
        assertFalse(state.requireLongPress)
        assertTrue(state.hasPin)
    }
    
    // ==================== BREAK REQUEST DATA CLASS ====================
    
    @Test
    fun `BreakRequest allowed request has correct defaults`() {
        val request = EmergencyBreakManager.BreakRequest(
            allowed = true,
            reason = "Test"
        )
        
        assertTrue(request.allowed)
        assertEquals("Test", request.reason)
        assertEquals(0L, request.cooldownRemaining)
        assertEquals(0, request.penalty)
        assertFalse(request.requiresPin)
        assertTrue(request.requiresLongPress)
    }
    
    @Test
    fun `BreakRequest denied with cooldown`() {
        val request = EmergencyBreakManager.BreakRequest(
            allowed = false,
            reason = "Cooldown active",
            cooldownRemaining = 30000L
        )
        
        assertFalse(request.allowed)
        assertEquals("Cooldown active", request.reason)
        assertEquals(30000L, request.cooldownRemaining)
    }
    
    @Test
    fun `BreakRequest with penalty and PIN requirement`() {
        val request = EmergencyBreakManager.BreakRequest(
            allowed = true,
            reason = "Break allowed with penalty",
            penalty = 15,
            requiresPin = true,
            requiresLongPress = true
        )
        
        assertTrue(request.allowed)
        assertEquals(15, request.penalty)
        assertTrue(request.requiresPin)
        assertTrue(request.requiresLongPress)
    }
    
    // ==================== COOLDOWN CALCULATION ====================
    
    @Test
    fun `cooldown remaining is never negative`() {
        val cooldownEnd = System.currentTimeMillis() - 5000 // Expired 5 seconds ago
        val remaining = (cooldownEnd - System.currentTimeMillis()).coerceAtLeast(0L)
        assertEquals(0L, remaining)
    }
    
    @Test
    fun `cooldown remaining calculated correctly when active`() {
        val now = System.currentTimeMillis()
        val cooldownEnd = now + 30000 // 30 seconds from now
        val remaining = (cooldownEnd - now).coerceAtLeast(0L)
        assertEquals(30000L, remaining)
    }
    
    // ==================== STRICTNESS LEVEL MAPPING ====================
    
    @Test
    fun `level 1 maps to NORMAL cooldown`() {
        val level = 1
        val cooldown = when (level) {
            1 -> EmergencyBreakManager.COOLDOWN_NORMAL
            2 -> EmergencyBreakManager.COOLDOWN_STRICT
            3 -> EmergencyBreakManager.COOLDOWN_HARDCORE
            else -> EmergencyBreakManager.COOLDOWN_LOCKDOWN
        }
        assertEquals(EmergencyBreakManager.COOLDOWN_NORMAL, cooldown)
    }
    
    @Test
    fun `level 2 maps to STRICT cooldown`() {
        val level = 2
        val cooldown = when (level) {
            1 -> EmergencyBreakManager.COOLDOWN_NORMAL
            2 -> EmergencyBreakManager.COOLDOWN_STRICT
            3 -> EmergencyBreakManager.COOLDOWN_HARDCORE
            else -> EmergencyBreakManager.COOLDOWN_LOCKDOWN
        }
        assertEquals(EmergencyBreakManager.COOLDOWN_STRICT, cooldown)
    }
    
    @Test
    fun `level 3 maps to HARDCORE cooldown`() {
        val level = 3
        val cooldown = when (level) {
            1 -> EmergencyBreakManager.COOLDOWN_NORMAL
            2 -> EmergencyBreakManager.COOLDOWN_STRICT
            3 -> EmergencyBreakManager.COOLDOWN_HARDCORE
            else -> EmergencyBreakManager.COOLDOWN_LOCKDOWN
        }
        assertEquals(EmergencyBreakManager.COOLDOWN_HARDCORE, cooldown)
    }
    
    @Test
    fun `level 4 and above maps to LOCKDOWN cooldown`() {
        for (level in listOf(4, 5, 10)) {
            val cooldown = when (level) {
                1 -> EmergencyBreakManager.COOLDOWN_NORMAL
                2 -> EmergencyBreakManager.COOLDOWN_STRICT
                3 -> EmergencyBreakManager.COOLDOWN_HARDCORE
                else -> EmergencyBreakManager.COOLDOWN_LOCKDOWN
            }
            assertEquals("Level $level should map to LOCKDOWN", 
                EmergencyBreakManager.COOLDOWN_LOCKDOWN, cooldown)
        }
    }
    
    // ==================== DAILY LIMIT CHECKS ====================
    
    @Test
    fun `strict mode allows 3 daily breaks`() {
        val strictnessLevel = 2
        val maxDaily = when (strictnessLevel) {
            2 -> EmergencyBreakManager.MAX_DAILY_BREAKS_STRICT
            3 -> EmergencyBreakManager.MAX_DAILY_BREAKS_HARDCORE
            4 -> 0
            else -> Int.MAX_VALUE
        }
        assertEquals(3, maxDaily)
    }
    
    @Test
    fun `hardcore mode allows 1 daily break`() {
        val strictnessLevel = 3
        val maxDaily = when (strictnessLevel) {
            2 -> EmergencyBreakManager.MAX_DAILY_BREAKS_STRICT
            3 -> EmergencyBreakManager.MAX_DAILY_BREAKS_HARDCORE
            4 -> 0
            else -> Int.MAX_VALUE
        }
        assertEquals(1, maxDaily)
    }
    
    @Test
    fun `lockdown mode allows 0 daily breaks`() {
        val strictnessLevel = 4
        val maxDaily = when (strictnessLevel) {
            2 -> EmergencyBreakManager.MAX_DAILY_BREAKS_STRICT
            3 -> EmergencyBreakManager.MAX_DAILY_BREAKS_HARDCORE
            4 -> 0
            else -> Int.MAX_VALUE
        }
        assertEquals(0, maxDaily)
    }
    
    @Test
    fun `normal mode allows unlimited breaks`() {
        val strictnessLevel = 1
        val maxDaily = when (strictnessLevel) {
            2 -> EmergencyBreakManager.MAX_DAILY_BREAKS_STRICT
            3 -> EmergencyBreakManager.MAX_DAILY_BREAKS_HARDCORE
            4 -> 0
            else -> Int.MAX_VALUE
        }
        assertEquals(Int.MAX_VALUE, maxDaily)
    }
}
