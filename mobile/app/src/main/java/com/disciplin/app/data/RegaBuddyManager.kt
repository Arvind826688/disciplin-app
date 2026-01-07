package com.disciplin.app.data

import android.content.Context

/**
 * Rega Buddy Manager
 * Provides motivational messages and feedback during focus sessions
 */
class RegaBuddyManager(private val context: Context) {
    
    private val startupMessages = listOf(
        "Ready to focus? Let's crush it! 💪",
        "Time to build that discipline! 🎯",
        "Another day, another chance to grow! 🌱",
        "Focus mode: activated! 🔥",
        "Let's make today count! ⭐"
    )
    
    private val sessionMessages = mapOf(
        0.0..0.25 to listOf(
            "Great start! Keep going! 🚀",
            "You've got this! 💪",
            "Building momentum! 🌊"
        ),
        0.25..0.5 to listOf(
            "Halfway there! Stay strong! 💪",
            "You're doing amazing! ⭐",
            "Keep that focus! 🎯"
        ),
        0.5..0.75 to listOf(
            "Almost there! Don't give up! 🏃",
            "The finish line is in sight! 🏁",
            "Push through! 💪"
        ),
        0.75..1.0 to listOf(
            "Final stretch! You've got this! 🔥",
            "So close to victory! 🏆",
            "Finish strong! 💪"
        )
    )
    
    private val completionMessages = listOf(
        "Session complete! You're a champion! 🏆",
        "Excellent work! Take a well-deserved break! ☕",
        "Another session crushed! 💪",
        "You did it! Discipline is building! 🎯",
        "Fantastic focus! Keep it up! ⭐"
    )
    
    fun getStartupMessage(): String {
        return startupMessages.random()
    }
    
    fun getSessionMessage(remainingSeconds: Int, totalSeconds: Int): String {
        if (totalSeconds == 0) return getStartupMessage()
        
        val progress = 1.0 - (remainingSeconds.toDouble() / totalSeconds)
        
        for ((range, messages) in sessionMessages) {
            if (progress in range) {
                return messages.random()
            }
        }
        
        return "Keep focusing! 🎯"
    }
    
    fun getCompletionMessage(): String {
        return completionMessages.random()
    }
    
    /**
     * Record user feedback about the session
     */
    suspend fun recordFeedback(sessionId: String, rating: Int, notes: String?) {
        // TODO: Implement feedback storage
    }
    
    /**
     * Get buddy personality settings
     */
    fun getBuddySettings(): BuddySettings {
        return BuddySettings()
    }
    
    /**
     * Update buddy personality
     */
    fun updateBuddySettings(settings: BuddySettings) {
        // TODO: Implement settings storage
    }
    
    data class BuddySettings(
        val name: String = "Rega",
        val personality: Personality = Personality.ENCOURAGING,
        val notificationsEnabled: Boolean = true
    )
    
    enum class Personality {
        ENCOURAGING,
        STRICT,
        CALM,
        PLAYFUL
    }
}
