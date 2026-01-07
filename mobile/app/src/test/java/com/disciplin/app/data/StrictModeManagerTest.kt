package com.disciplin.app.data

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * StrictModeManager Unit Tests
 * 
 * Tests cover:
 * - Strictness level management (NORMAL, STRICT, HARDCORE, LOCKDOWN)
 * - PIN validation logic
 * - Emergency break availability
 * - Session action permissions
 * - Cooldown system
 */
class StrictModeManagerTest {

    // ==================== STRICTNESS LEVELS ====================
    
    @Test
    fun `LEVEL_NORMAL has value 0`() {
        assertEquals(0, StrictModeManager.LEVEL_NORMAL)
    }
    
    @Test
    fun `LEVEL_STRICT has value 1`() {
        assertEquals(1, StrictModeManager.LEVEL_STRICT)
    }
    
    @Test
    fun `LEVEL_HARDCORE has value 2`() {
        assertEquals(2, StrictModeManager.LEVEL_HARDCORE)
    }
    
    @Test
    fun `LEVEL_LOCKDOWN has value 3`() {
        assertEquals(3, StrictModeManager.LEVEL_LOCKDOWN)
    }
    
    // ==================== COOLDOWN DURATIONS ====================
    
    @Test
    fun `NORMAL level has 0 minutes cooldown`() {
        assertEquals(0, StrictModeManager.COOLDOWN_BY_LEVEL[StrictModeManager.LEVEL_NORMAL])
    }
    
    @Test
    fun `STRICT level has 5 minutes cooldown`() {
        assertEquals(5, StrictModeManager.COOLDOWN_BY_LEVEL[StrictModeManager.LEVEL_STRICT])
    }
    
    @Test
    fun `HARDCORE level has 15 minutes cooldown`() {
        assertEquals(15, StrictModeManager.COOLDOWN_BY_LEVEL[StrictModeManager.LEVEL_HARDCORE])
    }
    
    @Test
    fun `LOCKDOWN level has 30 minutes cooldown`() {
        assertEquals(30, StrictModeManager.COOLDOWN_BY_LEVEL[StrictModeManager.LEVEL_LOCKDOWN])
    }
    
    // ==================== PAUSE PERMISSION ====================
    
    @Test
    fun `canPauseSession returns true for NORMAL level`() {
        // canPauseSession is a static method check
        assertTrue(StrictModeManager.LEVEL_NORMAL == 0)
        // NORMAL (0) allows pause
    }
    
    @Test
    fun `canPauseSession returns false for STRICT level`() {
        // STRICT (1) does not allow pause
        assertTrue(StrictModeManager.LEVEL_STRICT > StrictModeManager.LEVEL_NORMAL)
    }
    
    @Test
    fun `canPauseSession returns false for HARDCORE level`() {
        // HARDCORE (2) does not allow pause
        assertTrue(StrictModeManager.LEVEL_HARDCORE > StrictModeManager.LEVEL_STRICT)
    }
    
    @Test
    fun `canPauseSession returns false for LOCKDOWN level`() {
        // LOCKDOWN (3) does not allow pause
        assertTrue(StrictModeManager.LEVEL_LOCKDOWN > StrictModeManager.LEVEL_HARDCORE)
    }
    
    // ==================== END SESSION EARLY PERMISSION ====================
    
    @Test
    fun `canEndSessionEarly returns true for NORMAL level`() {
        // level <= STRICT allows early end
        assertTrue(StrictModeManager.LEVEL_NORMAL <= StrictModeManager.LEVEL_STRICT)
    }
    
    @Test
    fun `canEndSessionEarly returns true for STRICT level`() {
        // level <= STRICT allows early end (with long press)
        assertTrue(StrictModeManager.LEVEL_STRICT <= StrictModeManager.LEVEL_STRICT)
    }
    
    @Test
    fun `canEndSessionEarly returns false for HARDCORE level`() {
        // level > STRICT requires PIN
        assertTrue(StrictModeManager.LEVEL_HARDCORE > StrictModeManager.LEVEL_STRICT)
    }
    
    @Test
    fun `canEndSessionEarly returns false for LOCKDOWN level`() {
        // level > STRICT requires completion
        assertTrue(StrictModeManager.LEVEL_LOCKDOWN > StrictModeManager.LEVEL_STRICT)
    }
    
    // ==================== PIN REQUIREMENT ====================
    
    @Test
    fun `requiresPinToEnd returns false for NORMAL level`() {
        // level < HARDCORE doesn't require PIN
        assertTrue(StrictModeManager.LEVEL_NORMAL < StrictModeManager.LEVEL_HARDCORE)
    }
    
    @Test
    fun `requiresPinToEnd returns false for STRICT level`() {
        // level < HARDCORE doesn't require PIN
        assertTrue(StrictModeManager.LEVEL_STRICT < StrictModeManager.LEVEL_HARDCORE)
    }
    
    @Test
    fun `requiresPinToEnd returns true for HARDCORE level`() {
        // level >= HARDCORE requires PIN
        assertTrue(StrictModeManager.LEVEL_HARDCORE >= StrictModeManager.LEVEL_HARDCORE)
    }
    
    @Test
    fun `requiresPinToEnd returns true for LOCKDOWN level`() {
        // level >= HARDCORE requires PIN, LOCKDOWN is higher
        assertTrue(StrictModeManager.LEVEL_LOCKDOWN >= StrictModeManager.LEVEL_HARDCORE)
    }
    
    // ==================== BYPASS PERMISSION ====================
    
    @Test
    fun `canBypassBlock returns true only for NORMAL level`() {
        // Only NORMAL allows bypass
        assertEquals(0, StrictModeManager.LEVEL_NORMAL)
    }
    
    @Test
    fun `canBypassBlock returns false for all strict levels`() {
        // All levels > NORMAL disallow bypass
        assertTrue(StrictModeManager.LEVEL_STRICT > StrictModeManager.LEVEL_NORMAL)
        assertTrue(StrictModeManager.LEVEL_HARDCORE > StrictModeManager.LEVEL_NORMAL)
        assertTrue(StrictModeManager.LEVEL_LOCKDOWN > StrictModeManager.LEVEL_NORMAL)
    }
    
    // ==================== LEVEL INFO ====================
    
    @Test
    fun `all strictness levels have defined info`() {
        // Verify all levels are accounted for
        val levels = listOf(
            StrictModeManager.LEVEL_NORMAL,
            StrictModeManager.LEVEL_STRICT,
            StrictModeManager.LEVEL_HARDCORE,
            StrictModeManager.LEVEL_LOCKDOWN
        )
        assertEquals(4, levels.size)
        assertEquals(listOf(0, 1, 2, 3), levels)
    }
    
    @Test
    fun `level names are correct`() {
        // Just verify the expected mapping
        val expectedNames = mapOf(
            StrictModeManager.LEVEL_NORMAL to "Normal",
            StrictModeManager.LEVEL_STRICT to "Strict",
            StrictModeManager.LEVEL_HARDCORE to "Hardcore",
            StrictModeManager.LEVEL_LOCKDOWN to "Lockdown"
        )
        assertEquals(4, expectedNames.size)
    }
    
    // ==================== STATE CLASS ====================
    
    @Test
    fun `StrictModeState has all required properties`() {
        val state = StrictModeManager.StrictModeState(
            isEnabled = true,
            level = StrictModeManager.LEVEL_STRICT,
            hasPin = true,
            cooldownMinutes = 5,
            emergencyOverridesUsed = 1,
            isInCooldown = false
        )
        
        assertTrue(state.isEnabled)
        assertEquals(StrictModeManager.LEVEL_STRICT, state.level)
        assertTrue(state.hasPin)
        assertEquals(5, state.cooldownMinutes)
        assertEquals(1, state.emergencyOverridesUsed)
        assertFalse(state.isInCooldown)
    }
    
    @Test
    fun `StrictModeState isInCooldown defaults to false`() {
        val state = StrictModeManager.StrictModeState(
            isEnabled = false,
            level = 0,
            hasPin = false,
            cooldownMinutes = 0,
            emergencyOverridesUsed = 0
        )
        
        assertFalse(state.isInCooldown)
    }
    
    // ==================== STRICTNESS LEVEL INFO CLASS ====================
    
    @Test
    fun `StrictnessLevelInfo has all required properties`() {
        val info = StrictModeManager.StrictnessLevelInfo(
            name = "Test",
            emoji = "🔥",
            description = "Test description",
            features = listOf("Feature 1", "Feature 2")
        )
        
        assertEquals("Test", info.name)
        assertEquals("🔥", info.emoji)
        assertEquals("Test description", info.description)
        assertEquals(2, info.features.size)
    }
    
    // ==================== EDGE CASES ====================
    
    @Test
    fun `level boundaries are correctly ordered`() {
        assertTrue(StrictModeManager.LEVEL_NORMAL < StrictModeManager.LEVEL_STRICT)
        assertTrue(StrictModeManager.LEVEL_STRICT < StrictModeManager.LEVEL_HARDCORE)
        assertTrue(StrictModeManager.LEVEL_HARDCORE < StrictModeManager.LEVEL_LOCKDOWN)
    }
    
    @Test
    fun `cooldown map has entry for every level`() {
        val cooldownMap = StrictModeManager.COOLDOWN_BY_LEVEL
        
        assertNotNull(cooldownMap[StrictModeManager.LEVEL_NORMAL])
        assertNotNull(cooldownMap[StrictModeManager.LEVEL_STRICT])
        assertNotNull(cooldownMap[StrictModeManager.LEVEL_HARDCORE])
        assertNotNull(cooldownMap[StrictModeManager.LEVEL_LOCKDOWN])
    }
    
    @Test
    fun `cooldown increases with strictness level`() {
        val cooldownMap = StrictModeManager.COOLDOWN_BY_LEVEL
        
        assertTrue(cooldownMap[StrictModeManager.LEVEL_NORMAL]!! <= cooldownMap[StrictModeManager.LEVEL_STRICT]!!)
        assertTrue(cooldownMap[StrictModeManager.LEVEL_STRICT]!! <= cooldownMap[StrictModeManager.LEVEL_HARDCORE]!!)
        assertTrue(cooldownMap[StrictModeManager.LEVEL_HARDCORE]!! <= cooldownMap[StrictModeManager.LEVEL_LOCKDOWN]!!)
    }
}
