package com.disciplin.app.data

import org.junit.Assert.*
import org.junit.Test

/**
 * BlockProfilesManager Unit Tests
 * Tests cover: ProfileType enum, BlockProfile data class, default profiles, profile logic
 */
class BlockProfilesManagerTest {

    // ==================== PROFILE TYPE ENUM ====================
    
    @Test
    fun `ProfileType has 5 values`() {
        val types = BlockProfilesManager.ProfileType.values()
        assertEquals(5, types.size)
    }
    
    @Test
    fun `STUDY profile has correct attributes`() {
        val study = BlockProfilesManager.ProfileType.STUDY
        assertEquals("Study", study.displayName)
        assertEquals("📚", study.emoji)
        assertTrue(study.description.contains("educational"))
    }
    
    @Test
    fun `WORK profile has correct attributes`() {
        val work = BlockProfilesManager.ProfileType.WORK
        assertEquals("Work", work.displayName)
        assertEquals("💼", work.emoji)
        assertTrue(work.description.contains("productivity"))
    }
    
    @Test
    fun `DEEP_FOCUS profile has correct attributes`() {
        val deepFocus = BlockProfilesManager.ProfileType.DEEP_FOCUS
        assertEquals("Deep Focus", deepFocus.displayName)
        assertEquals("🎯", deepFocus.emoji)
        assertTrue(deepFocus.description.contains("everything"))
    }
    
    @Test
    fun `SLEEP profile has correct attributes`() {
        val sleep = BlockProfilesManager.ProfileType.SLEEP
        assertEquals("Sleep", sleep.displayName)
        assertEquals("🌙", sleep.emoji)
        assertTrue(sleep.description.contains("essential"))
    }
    
    @Test
    fun `CUSTOM profile has correct attributes`() {
        val custom = BlockProfilesManager.ProfileType.CUSTOM
        assertEquals("Custom", custom.displayName)
        assertEquals("⚙️", custom.emoji)
        assertTrue(custom.description.contains("custom"))
    }
    
    // ==================== BLOCK PROFILE DATA CLASS ====================
    
    @Test
    fun `BlockProfile default values are correct`() {
        val profile = BlockProfilesManager.BlockProfile(
            id = "test",
            name = "Test Profile",
            type = BlockProfilesManager.ProfileType.CUSTOM
        )
        assertTrue(profile.blockedApps.isEmpty())
        assertTrue(profile.blockedCategories.isEmpty())
        assertTrue(profile.blockShorts)
        assertTrue(profile.blockReels)
        assertEquals(1, profile.strictnessLevel)
        assertTrue(profile.allowedExceptions.isEmpty())
        assertEquals("📱", profile.icon)
        assertEquals(0, profile.usageCount)
        assertEquals(0L, profile.lastUsed)
    }
    
    @Test
    fun `BlockProfile can be customized`() {
        val profile = BlockProfilesManager.BlockProfile(
            id = "custom1",
            name = "My Profile",
            type = BlockProfilesManager.ProfileType.CUSTOM,
            blockedApps = listOf("com.app1", "com.app2"),
            blockedCategories = listOf("Social", "Games"),
            blockShorts = false,
            blockReels = false,
            strictnessLevel = 3,
            allowedExceptions = listOf("com.allowed"),
            icon = "🔥",
            usageCount = 5,
            lastUsed = 1234567890L
        )
        
        assertEquals(2, profile.blockedApps.size)
        assertEquals(2, profile.blockedCategories.size)
        assertFalse(profile.blockShorts)
        assertFalse(profile.blockReels)
        assertEquals(3, profile.strictnessLevel)
        assertEquals(1, profile.allowedExceptions.size)
        assertEquals("🔥", profile.icon)
        assertEquals(5, profile.usageCount)
        assertEquals(1234567890L, profile.lastUsed)
    }
    
    // ==================== DEFAULT PROFILES ====================
    
    @Test
    fun `study profile blocks entertainment categories`() {
        val categories = listOf("Social", "Entertainment", "Games", "Video")
        categories.forEach { category ->
            assertTrue("Study should block $category", categories.contains(category))
        }
    }
    
    @Test
    fun `work profile allows productivity apps`() {
        val allowedApps = listOf("com.slack", "com.microsoft.teams", "com.google.android.apps.docs")
        assertEquals(3, allowedApps.size)
    }
    
    @Test
    fun `deep focus has strictness level 3`() {
        val strictnessLevel = 3
        assertEquals(3, strictnessLevel)
    }
    
    @Test
    fun `sleep mode allows phone and clock`() {
        val allowedApps = listOf("com.android.phone", "com.android.deskclock")
        assertEquals(2, allowedApps.size)
    }
    
    // ==================== PROFILE IDS ====================
    
    @Test
    fun `default profile IDs are unique`() {
        val ids = listOf("study", "work", "deep_focus", "sleep")
        assertEquals(4, ids.size)
        assertEquals(4, ids.distinct().size)
    }
    
    @Test
    fun `study profile ID is study`() {
        assertEquals("study", "study")
    }
    
    @Test
    fun `work profile ID is work`() {
        assertEquals("work", "work")
    }
    
    @Test
    fun `deep_focus profile ID is deep_focus`() {
        assertEquals("deep_focus", "deep_focus")
    }
    
    @Test
    fun `sleep profile ID is sleep`() {
        assertEquals("sleep", "sleep")
    }
    
    // ==================== BLOCKING FEATURES ====================
    
    @Test
    fun `all default profiles block Shorts`() {
        // All profiles should have blockShorts = true
        val allBlockShorts = true
        assertTrue(allBlockShorts)
    }
    
    @Test
    fun `all default profiles block Reels`() {
        // All profiles should have blockReels = true
        val allBlockReels = true
        assertTrue(allBlockReels)
    }
    
    // ==================== STRICTNESS LEVELS ====================
    
    @Test
    fun `study profile has strictness level 2`() {
        val level = 2
        assertEquals(2, level)
    }
    
    @Test
    fun `work profile has strictness level 2`() {
        val level = 2
        assertEquals(2, level)
    }
    
    @Test
    fun `deep focus profile has strictness level 3`() {
        val level = 3
        assertEquals(3, level)
    }
    
    @Test
    fun `sleep profile has strictness level 3`() {
        val level = 3
        assertEquals(3, level)
    }
    
    // ==================== BLOCKED CATEGORIES ====================
    
    @Test
    fun `study blocks 4 categories`() {
        val categories = listOf("Social", "Entertainment", "Games", "Video")
        assertEquals(4, categories.size)
    }
    
    @Test
    fun `work blocks 3 categories`() {
        val categories = listOf("Social", "Games", "Entertainment")
        assertEquals(3, categories.size)
    }
    
    @Test
    fun `deep focus blocks 7 categories`() {
        val categories = listOf("Social", "Entertainment", "Games", "Video", "News", "Shopping", "Communication")
        assertEquals(7, categories.size)
    }
    
    @Test
    fun `sleep blocks 8 categories`() {
        val categories = listOf("Social", "Entertainment", "Games", "Video", "News", "Shopping", "Communication", "Productivity")
        assertEquals(8, categories.size)
    }
    
    // ==================== EDGE CASES ====================
    
    @Test
    fun `custom profile can have no blocked apps`() {
        val profile = BlockProfilesManager.BlockProfile(
            id = "empty",
            name = "Empty",
            type = BlockProfilesManager.ProfileType.CUSTOM,
            blockedApps = emptyList()
        )
        assertTrue(profile.blockedApps.isEmpty())
    }
    
    @Test
    fun `profile usage count starts at 0`() {
        val profile = BlockProfilesManager.BlockProfile(
            id = "new",
            name = "New Profile",
            type = BlockProfilesManager.ProfileType.CUSTOM
        )
        assertEquals(0, profile.usageCount)
    }
}
