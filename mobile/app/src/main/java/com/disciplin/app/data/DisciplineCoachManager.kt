package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import kotlin.random.Random

private val Context.coachDataStore by preferencesDataStore(name = "discipline_coach")

/**
 * Discipline Coach - Your Focus Buddy
 * Motivational guide that encourages you during focus journey
 * Sends nudges, reminders, celebrates milestones
 */
class DisciplineCoachManager(private val context: Context) {
    
    companion object {
        private val KEY_LAST_MESSAGE_ID = intPreferencesKey("last_message_id")
        private val KEY_MOOD = stringPreferencesKey("rega_mood")
        private val KEY_TOTAL_ENCOURAGEMENTS = intPreferencesKey("total_encouragements")
        private val KEY_STREAK_CELEBRATED = intPreferencesKey("streak_celebrated")
        
        // Motivational messages by context
        val SESSION_START_MESSAGES = listOf(
            "Let's lock in! 🔒 You've got this.",
            "Time to focus. Zero distractions. 💪",
            "Your future self will thank you. Start strong!",
            "Discipline mode: ACTIVATED 🎯",
            "Block the noise. Own this session.",
            "Every minute counts. Let's make them count."
        )
        
        val SESSION_PROGRESS_MESSAGES = listOf(
            "Halfway there! Keep pushing 🚀",
            "You're doing amazing. Stay focused!",
            "Distractions blocked. You're unstoppable.",
            "Focus is a superpower. You have it. 💪",
            "The grind is silent. Keep going."
        )
        
        val SESSION_COMPLETE_MESSAGES = listOf(
            "Session complete! You crushed it 🎉",
            "Another one in the books. Well done!",
            "That's discipline right there. Proud of you!",
            "Focus mastered. Take a well-earned break.",
            "Victory! You stayed committed. 🏆"
        )
        
        val STREAK_MESSAGES = mapOf(
            3 to "🔥 3-day streak! You're building momentum!",
            7 to "🌟 One week strong! Discipline pays off!",
            14 to "💪 Two weeks! You're becoming unstoppable!",
            21 to "🏆 21 days! A habit is forming!",
            30 to "👑 One month of discipline! Legendary!",
            60 to "🚀 60 days! You're in the top 1%!",
            100 to "💎 100 days! Absolute discipline master!"
        )
        
        val VIOLATION_MESSAGES = listOf(
            "Stay strong. That app isn't worth it.",
            "Remember why you started. Focus!",
            "Blocked for a reason. Trust the process.",
            "Discipline > Distraction. Every time.",
            "You're better than this distraction."
        )
        
        val MORNING_NUDGES = listOf(
            "Good morning! Ready to own today? ☀️",
            "New day, new focus. Let's go!",
            "Morning discipline sets the tone. Start strong!"
        )
        
        val EVENING_NUDGES = listOf(
            "Evening check-in: How was your focus today?",
            "Wind down with one more session?",
            "Reflect on today's wins before bed. 🌙"
        )
        
        val IDLE_NUDGES = listOf(
            "Haven't focused in a while. Ready to start?",
            "Your focus streak is waiting for you...",
            "A quick 15-minute session can make a difference!"
        )
    }
    
    enum class RegaMood(val emoji: String) {
        HAPPY("😊"),
        PROUD("🤩"),
        ENCOURAGING("💪"),
        CONCERNED("🤔"),
        CELEBRATING("🎉"),
        FOCUSED("🎯")
    }
    
    data class RegaMessage(
        val text: String,
        val mood: RegaMood,
        val context: MessageContext
    )
    
    enum class MessageContext {
        SESSION_START,
        SESSION_PROGRESS,
        SESSION_COMPLETE,
        STREAK_MILESTONE,
        VIOLATION_BLOCKED,
        MORNING_NUDGE,
        EVENING_NUDGE,
        IDLE_REMINDER
    }
    
    val currentMood: Flow<RegaMood> = context.coachDataStore.data.map { prefs ->
        val moodName = prefs[KEY_MOOD] ?: RegaMood.HAPPY.name
        RegaMood.valueOf(moodName)
    }
    
    val totalEncouragements: Flow<Int> = context.coachDataStore.data.map { prefs ->
        prefs[KEY_TOTAL_ENCOURAGEMENTS] ?: 0
    }
    
    /**
     * Get message for session start
     */
    fun getSessionStartMessage(): RegaMessage {
        val message = SESSION_START_MESSAGES[Random.nextInt(SESSION_START_MESSAGES.size)]
        return RegaMessage(message, RegaMood.FOCUSED, MessageContext.SESSION_START)
    }
    
    /**
     * Get message for session progress (called periodically during session)
     */
    fun getProgressMessage(progressPercent: Float): RegaMessage {
        val message = if (progressPercent > 0.5f) {
            SESSION_PROGRESS_MESSAGES[Random.nextInt(SESSION_PROGRESS_MESSAGES.size)]
        } else {
            "Keep going! You're ${(progressPercent * 100).toInt()}% through."
        }
        return RegaMessage(message, RegaMood.ENCOURAGING, MessageContext.SESSION_PROGRESS)
    }
    
    /**
     * Get message for session completion
     */
    fun getSessionCompleteMessage(durationMinutes: Int): RegaMessage {
        val baseMessage = SESSION_COMPLETE_MESSAGES[Random.nextInt(SESSION_COMPLETE_MESSAGES.size)]
        val fullMessage = "$baseMessage\n${durationMinutes}min of pure focus!"
        return RegaMessage(fullMessage, RegaMood.CELEBRATING, MessageContext.SESSION_COMPLETE)
    }
    
    /**
     * Get streak celebration message
     */
    fun getStreakMessage(streakDays: Int): RegaMessage? {
        val message = STREAK_MESSAGES.entries
            .filter { it.key <= streakDays }
            .maxByOrNull { it.key }
            ?.value
            ?: return null
        
        return RegaMessage(message, RegaMood.CELEBRATING, MessageContext.STREAK_MILESTONE)
    }
    
    /**
     * Get message when violation is blocked
     */
    fun getViolationBlockedMessage(appName: String): RegaMessage {
        val baseMessage = VIOLATION_MESSAGES[Random.nextInt(VIOLATION_MESSAGES.size)]
        val fullMessage = "$baseMessage\n($appName blocked)"
        return RegaMessage(fullMessage, RegaMood.CONCERNED, MessageContext.VIOLATION_BLOCKED)
    }
    
    /**
     * Get time-based nudge
     */
    fun getTimeBasedNudge(): RegaMessage? {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        
        return when (hour) {
            in 6..9 -> {
                val msg = MORNING_NUDGES[Random.nextInt(MORNING_NUDGES.size)]
                RegaMessage(msg, RegaMood.HAPPY, MessageContext.MORNING_NUDGE)
            }
            in 20..23 -> {
                val msg = EVENING_NUDGES[Random.nextInt(EVENING_NUDGES.size)]
                RegaMessage(msg, RegaMood.ENCOURAGING, MessageContext.EVENING_NUDGE)
            }
            else -> null
        }
    }
    
    /**
     * Get idle reminder after no activity
     */
    fun getIdleReminder(): RegaMessage {
        val msg = IDLE_NUDGES[Random.nextInt(IDLE_NUDGES.size)]
        return RegaMessage(msg, RegaMood.ENCOURAGING, MessageContext.IDLE_REMINDER)
    }
    
    suspend fun recordEncouragement() {
        context.coachDataStore.edit { prefs ->
            prefs[KEY_TOTAL_ENCOURAGEMENTS] = (prefs[KEY_TOTAL_ENCOURAGEMENTS] ?: 0) + 1
        }
    }
    
    suspend fun updateMood(mood: RegaMood) {
        context.coachDataStore.edit { prefs ->
            prefs[KEY_MOOD] = mood.name
        }
    }
    
    suspend fun recordStreakCelebrated(streakDays: Int) {
        context.coachDataStore.edit { prefs ->
            prefs[KEY_STREAK_CELEBRATED] = streakDays
        }
    }
}

