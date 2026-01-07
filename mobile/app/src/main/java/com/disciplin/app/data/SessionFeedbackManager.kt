package com.disciplin.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.UUID

private val Context.sessionFeedbackDataStore by preferencesDataStore(name = "session_feedback")

/**
 * Session Feedback Manager
 * Post-session feedback loop for habit reinforcement
 * - Completion celebrations
 * - Rating prompts
 * - Notes/reflections
 * - Mood tracking
 */
class SessionFeedbackManager(private val context: Context) {
    
    private val gson = Gson()
    
    companion object {
        private val KEY_TOTAL_SESSIONS = intPreferencesKey("total_sessions")
        private val KEY_SESSIONS_HISTORY = stringPreferencesKey("sessions_history")
        private val KEY_AVERAGE_RATING = stringPreferencesKey("average_rating")
        private val KEY_MOOD_TREND = stringPreferencesKey("mood_trend")
    }
    
    data class SessionSummary(
        val id: String = UUID.randomUUID().toString(),
        val startTime: Long,
        val endTime: Long,
        val durationMinutes: Int,
        val type: SessionType,
        val profileName: String? = null,
        val focusTag: String? = null,
        val blocksTriggered: Int = 0,
        val violationAttempts: Int = 0,
        val wasCompleted: Boolean = true,
        val rating: Int? = null,            // 1-5 stars
        val mood: SessionMood? = null,
        val note: String? = null,
        val disciplineScoreEarned: Float = 0f
    )
    
    enum class SessionType(val displayName: String, val emoji: String) {
        FOCUS("Focus Session", "🎯"),
        POMODORO_WORK("Pomodoro Work", "🍅"),
        POMODORO_BREAK("Pomodoro Break", "☕"),
        SCHEDULED("Scheduled Block", "📅"),
        MULTIPLAYER("Focus Room", "👥")
    }
    
    enum class SessionMood(val emoji: String, val label: String) {
        VERY_PRODUCTIVE("🔥", "Very Productive"),
        PRODUCTIVE("✅", "Productive"),
        NEUTRAL("😐", "Neutral"),
        DISTRACTED("😓", "Distracted"),
        STRUGGLED("😣", "Struggled")
    }
    
    data class SessionFeedback(
        val sessionId: String,
        val rating: Int,
        val mood: SessionMood,
        val note: String?,
        val timestamp: Long = System.currentTimeMillis()
    )
    
    data class DailyInsight(
        val date: String,
        val totalSessions: Int,
        val totalFocusMinutes: Int,
        val averageMood: SessionMood?,
        val completionRate: Float,
        val topTag: String?
    )
    
    val totalSessions: Flow<Int> = context.sessionFeedbackDataStore.data.map { prefs ->
        prefs[KEY_TOTAL_SESSIONS] ?: 0
    }
    
    /**
     * Record completed session
     */
    suspend fun recordSession(summary: SessionSummary) {
        context.sessionFeedbackDataStore.edit { prefs ->
            // Update total
            prefs[KEY_TOTAL_SESSIONS] = (prefs[KEY_TOTAL_SESSIONS] ?: 0) + 1
            
            // Add to history (keep last 100 sessions)
            val historyJson = prefs[KEY_SESSIONS_HISTORY] ?: "[]"
            val type = object : TypeToken<MutableList<SessionSummary>>() {}.type
            val history: MutableList<SessionSummary> = try {
                gson.fromJson(historyJson, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            history.add(0, summary)
            if (history.size > 100) {
                history.subList(100, history.size).clear()
            }
            
            prefs[KEY_SESSIONS_HISTORY] = gson.toJson(history)
        }
    }
    
    /**
     * Add feedback to a session
     */
    suspend fun addFeedback(feedback: SessionFeedback) {
        context.sessionFeedbackDataStore.edit { prefs ->
            val historyJson = prefs[KEY_SESSIONS_HISTORY] ?: "[]"
            val type = object : TypeToken<MutableList<SessionSummary>>() {}.type
            val history: MutableList<SessionSummary> = try {
                gson.fromJson(historyJson, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            
            val index = history.indexOfFirst { it.id == feedback.sessionId }
            if (index >= 0) {
                history[index] = history[index].copy(
                    rating = feedback.rating,
                    mood = feedback.mood,
                    note = feedback.note
                )
            }
            
            prefs[KEY_SESSIONS_HISTORY] = gson.toJson(history)
            
            // Update average rating
            val ratedSessions = history.filter { it.rating != null }
            if (ratedSessions.isNotEmpty()) {
                val avg = ratedSessions.mapNotNull { it.rating }.average()
                prefs[KEY_AVERAGE_RATING] = "$avg"
            }
        }
    }
    
    /**
     * Get recent sessions
     */
    val recentSessions: Flow<List<SessionSummary>> = context.sessionFeedbackDataStore.data.map { prefs ->
        val historyJson = prefs[KEY_SESSIONS_HISTORY] ?: "[]"
        val type = object : TypeToken<List<SessionSummary>>() {}.type
        try {
            gson.fromJson(historyJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Get today's insights
     */
    suspend fun getTodayInsight(): DailyInsight? {
        var insight: DailyInsight? = null
        
        context.sessionFeedbackDataStore.data.collect { prefs ->
            val historyJson = prefs[KEY_SESSIONS_HISTORY] ?: "[]"
            val type = object : TypeToken<List<SessionSummary>>() {}.type
            val history: List<SessionSummary> = try {
                gson.fromJson(historyJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
            
            val todayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
            
            val todaySessions = history.filter { it.startTime >= todayStart }
            
            if (todaySessions.isNotEmpty()) {
                val moods = todaySessions.mapNotNull { it.mood }
                val avgMood = if (moods.isNotEmpty()) {
                    val avgOrdinal = moods.map { it.ordinal }.average().toInt()
                    SessionMood.entries.getOrNull(avgOrdinal)
                } else null
                
                val completedCount = todaySessions.count { it.wasCompleted }
                
                insight = DailyInsight(
                    date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                        .format(java.util.Date()),
                    totalSessions = todaySessions.size,
                    totalFocusMinutes = todaySessions.sumOf { it.durationMinutes },
                    averageMood = avgMood,
                    completionRate = completedCount.toFloat() / todaySessions.size,
                    topTag = todaySessions.mapNotNull { it.focusTag }.groupingBy { it }.eachCount()
                        .maxByOrNull { it.value }?.key
                )
            }
        }
        
        return insight
    }
    
    /**
     * Simple convenience method to record feedback from a session
     * This matches the signature expected by TimerViewModel
     */
    suspend fun recordFeedback(
        sessionMinutes: Int,
        rating: Int,
        mood: String,
        notes: String
    ) {
        val sessionId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        
        // Create and record the session summary
        val summary = SessionSummary(
            id = sessionId,
            startTime = now - (sessionMinutes * 60 * 1000L),
            endTime = now,
            durationMinutes = sessionMinutes,
            type = SessionType.FOCUS,
            rating = rating,
            mood = SessionMood.entries.find { it.label.lowercase() == mood.lowercase() } ?: SessionMood.NEUTRAL,
            note = notes.ifBlank { null }
        )
        
        recordSession(summary)
    }
    
    /**
     * Generate celebration message for session completion
     */
    fun getCelebrationMessage(summary: SessionSummary): String {
        val base = when {
            summary.durationMinutes >= 60 -> "🏆 Epic focus session! ${summary.durationMinutes}min of pure discipline!"
            summary.durationMinutes >= 45 -> "💪 Great session! Almost an hour of focus!"
            summary.durationMinutes >= 25 -> "✅ Solid focus block complete!"
            else -> "👍 Nice quick focus session!"
        }
        
        val bonuses = mutableListOf<String>()
        if (summary.violationAttempts == 0) {
            bonuses.add("Zero violations!")
        }
        if (summary.blocksTriggered > 0) {
            bonuses.add("${summary.blocksTriggered} distractions blocked")
        }
        
        return if (bonuses.isNotEmpty()) {
            "$base\n${bonuses.joinToString(" • ")}"
        } else {
            base
        }
    }
}

