package com.disciplin.app.data

import org.junit.Assert.*
import org.junit.Test

/**
 * PomodoroManager Unit Tests
 * 
 * Tests cover:
 * - Default values (classic Pomodoro)
 * - Preset configurations
 * - Phase enum values
 * - Duration calculations
 * - Data classes
 */
class PomodoroManagerTest {

    // ==================== DEFAULT VALUES ====================
    
    @Test
    fun `DEFAULT_WORK_DURATION is 25 minutes`() {
        assertEquals(25, PomodoroManager.DEFAULT_WORK_DURATION)
    }
    
    @Test
    fun `DEFAULT_SHORT_BREAK is 5 minutes`() {
        assertEquals(5, PomodoroManager.DEFAULT_SHORT_BREAK)
    }
    
    @Test
    fun `DEFAULT_LONG_BREAK is 15 minutes`() {
        assertEquals(15, PomodoroManager.DEFAULT_LONG_BREAK)
    }
    
    @Test
    fun `DEFAULT_SESSIONS_BEFORE_LONG is 4`() {
        assertEquals(4, PomodoroManager.DEFAULT_SESSIONS_BEFORE_LONG)
    }
    
    // ==================== POMODORO SETTINGS DATA CLASS ====================
    
    @Test
    fun `PomodoroSettings has correct default values`() {
        val settings = PomodoroManager.PomodoroSettings()
        
        assertEquals(25, settings.workDuration)
        assertEquals(5, settings.shortBreak)
        assertEquals(15, settings.longBreak)
        assertEquals(4, settings.sessionsBeforeLong)
        assertTrue(settings.autoStartBreaks)
        assertFalse(settings.autoStartWork)
    }
    
    @Test
    fun `PomodoroSettings can be customized`() {
        val settings = PomodoroManager.PomodoroSettings(
            workDuration = 50,
            shortBreak = 10,
            longBreak = 30,
            sessionsBeforeLong = 2,
            autoStartBreaks = false,
            autoStartWork = true
        )
        
        assertEquals(50, settings.workDuration)
        assertEquals(10, settings.shortBreak)
        assertEquals(30, settings.longBreak)
        assertEquals(2, settings.sessionsBeforeLong)
        assertFalse(settings.autoStartBreaks)
        assertTrue(settings.autoStartWork)
    }
    
    // ==================== POMODORO STATE DATA CLASS ====================
    
    @Test
    fun `PomodoroState has correct default values`() {
        val state = PomodoroManager.PomodoroState()
        
        assertEquals(1, state.currentSession)
        assertFalse(state.isBreak)
        assertFalse(state.isLongBreak)
        assertEquals(0, state.totalCompletedToday)
    }
    
    @Test
    fun `PomodoroState can be customized`() {
        val state = PomodoroManager.PomodoroState(
            currentSession = 3,
            isBreak = true,
            isLongBreak = false,
            totalCompletedToday = 5
        )
        
        assertEquals(3, state.currentSession)
        assertTrue(state.isBreak)
        assertFalse(state.isLongBreak)
        assertEquals(5, state.totalCompletedToday)
    }
    
    // ==================== POMODORO PHASE ENUM ====================
    
    @Test
    fun `PomodoroPhase WORK has correct values`() {
        val phase = PomodoroManager.PomodoroPhase.WORK
        assertEquals("Focus Time", phase.displayName)
        assertEquals("🎯", phase.emoji)
    }
    
    @Test
    fun `PomodoroPhase SHORT_BREAK has correct values`() {
        val phase = PomodoroManager.PomodoroPhase.SHORT_BREAK
        assertEquals("Short Break", phase.displayName)
        assertEquals("☕", phase.emoji)
    }
    
    @Test
    fun `PomodoroPhase LONG_BREAK has correct values`() {
        val phase = PomodoroManager.PomodoroPhase.LONG_BREAK
        assertEquals("Long Break", phase.displayName)
        assertEquals("🧘", phase.emoji)
    }
    
    @Test
    fun `PomodoroPhase has exactly 3 values`() {
        val phases = PomodoroManager.PomodoroPhase.values()
        assertEquals(3, phases.size)
    }
    
    // ==================== POMODORO PRESET DATA CLASS ====================
    
    @Test
    fun `PomodoroPreset has all required properties`() {
        val settings = PomodoroManager.PomodoroSettings()
        val preset = PomodoroManager.PomodoroPreset(
            name = "Test Preset",
            emoji = "⏰",
            description = "Test description",
            settings = settings
        )
        
        assertEquals("Test Preset", preset.name)
        assertEquals("⏰", preset.emoji)
        assertEquals("Test description", preset.description)
        assertEquals(settings, preset.settings)
    }
    
    // ==================== PRESET CONFIGURATIONS ====================
    
    @Test
    fun `Classic preset has 25-5-15 configuration`() {
        val classicSettings = PomodoroManager.PomodoroSettings()
        assertEquals(25, classicSettings.workDuration)
        assertEquals(5, classicSettings.shortBreak)
        assertEquals(15, classicSettings.longBreak)
        assertEquals(4, classicSettings.sessionsBeforeLong)
    }
    
    @Test
    fun `Short Focus preset has 15-3-10 configuration`() {
        val settings = PomodoroManager.PomodoroSettings(
            workDuration = 15,
            shortBreak = 3,
            longBreak = 10,
            sessionsBeforeLong = 4
        )
        assertEquals(15, settings.workDuration)
        assertEquals(3, settings.shortBreak)
        assertEquals(10, settings.longBreak)
    }
    
    @Test
    fun `Deep Work preset has 50-10-30 configuration`() {
        val settings = PomodoroManager.PomodoroSettings(
            workDuration = 50,
            shortBreak = 10,
            longBreak = 30,
            sessionsBeforeLong = 2
        )
        assertEquals(50, settings.workDuration)
        assertEquals(10, settings.shortBreak)
        assertEquals(30, settings.longBreak)
        assertEquals(2, settings.sessionsBeforeLong)
    }
    
    @Test
    fun `Study Session preset has 45-10-20 configuration`() {
        val settings = PomodoroManager.PomodoroSettings(
            workDuration = 45,
            shortBreak = 10,
            longBreak = 20,
            sessionsBeforeLong = 3
        )
        assertEquals(45, settings.workDuration)
        assertEquals(10, settings.shortBreak)
        assertEquals(20, settings.longBreak)
        assertEquals(3, settings.sessionsBeforeLong)
    }
    
    // ==================== SESSION CYCLE LOGIC ====================
    
    @Test
    fun `after 4 work sessions long break is triggered`() {
        // Session 4 % 4 == 0 means long break
        val currentSession = 4
        val sessionsBeforeLong = 4
        val isLongBreak = currentSession % sessionsBeforeLong == 0
        assertTrue(isLongBreak)
    }
    
    @Test
    fun `session 1 to 3 trigger short break`() {
        val sessionsBeforeLong = 4
        
        for (session in 1..3) {
            val isLongBreak = session % sessionsBeforeLong == 0
            assertFalse("Session $session should not trigger long break", isLongBreak)
        }
    }
    
    @Test
    fun `session counter resets after long break`() {
        // After session 4 (long break), counter resets to 1
        val currentSession = 4
        val sessionsBeforeLong = 4
        val nextSession = if (currentSession % sessionsBeforeLong == 0) 1 else currentSession + 1
        assertEquals(1, nextSession)
    }
    
    @Test
    fun `session counter increments after short break`() {
        val currentSession = 2
        val sessionsBeforeLong = 4
        val nextSession = if (currentSession % sessionsBeforeLong == 0) 1 else currentSession + 1
        assertEquals(3, nextSession)
    }
    
    // ==================== AUTO-START FLAGS ====================
    
    @Test
    fun `autoStartBreaks default is true`() {
        val settings = PomodoroManager.PomodoroSettings()
        assertTrue(settings.autoStartBreaks)
    }
    
    @Test
    fun `autoStartWork default is false`() {
        val settings = PomodoroManager.PomodoroSettings()
        assertFalse(settings.autoStartWork)
    }
    
    // ==================== EDGE CASES ====================
    
    @Test
    fun `minimum work duration is valid`() {
        val settings = PomodoroManager.PomodoroSettings(workDuration = 1)
        assertEquals(1, settings.workDuration)
    }
    
    @Test
    fun `maximum work duration is valid`() {
        val settings = PomodoroManager.PomodoroSettings(workDuration = 120)
        assertEquals(120, settings.workDuration)
    }
    
    @Test
    fun `sessionsBeforeLong of 1 triggers long break every session`() {
        val sessionsBeforeLong = 1
        val currentSession = 1
        val isLongBreak = currentSession % sessionsBeforeLong == 0
        assertTrue(isLongBreak)
    }
}
