package com.disciplin.core.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/**
 * Repository for session data operations
 */
class SessionRepository(private val sessionDao: SessionDao) {

    // ========== Session Operations ==========

    suspend fun saveSession(session: SessionEntity) {
        sessionDao.insertSession(session)
    }

    suspend fun updateSession(session: SessionEntity) {
        sessionDao.updateSession(session)
    }

    suspend fun deleteSession(session: SessionEntity) {
        sessionDao.deleteSession(session)
    }

    suspend fun getSessionById(id: String): SessionEntity? {
        return sessionDao.getSessionById(id)
    }

    fun getAllSessions(): Flow<List<SessionEntity>> {
        return sessionDao.getAllSessions()
    }

    fun getRecentSessions(limit: Int = 20): Flow<List<SessionEntity>> {
        return sessionDao.getRecentSessions(limit)
    }

    // ========== Today's Sessions ==========

    fun getTodaySessions(): Flow<List<SessionEntity>> {
        val (startOfDay, endOfDay) = getTodayRange()
        return sessionDao.getSessionsForDay(startOfDay, endOfDay)
    }

    suspend fun getTodayFocusTimeSeconds(): Int {
        val (startOfDay, endOfDay) = getTodayRange()
        return sessionDao.getTodayFocusTime(startOfDay, endOfDay) ?: 0
    }

    // ========== This Week's Sessions ==========

    fun getThisWeekSessions(): Flow<List<SessionEntity>> {
        val startOfWeek = getStartOfWeek()
        return sessionDao.getSessionsSince(startOfWeek)
    }

    suspend fun getWeekFocusTimeSeconds(): Int {
        val startOfWeek = getStartOfWeek()
        return sessionDao.getTotalFocusTimeSince(startOfWeek) ?: 0
    }

    // ========== Statistics ==========

    suspend fun getCompletedSessionsCount(): Int {
        return sessionDao.getCompletedWorkSessionsCount()
    }

    suspend fun getAbandonedSessionsCount(): Int {
        return sessionDao.getAbandonedSessionsCount()
    }

    /**
     * Calculate current streak (consecutive days with completed sessions)
     */
    suspend fun calculateCurrentStreak(): Int {
        val completedDays = sessionDao.getCompletedSessionDays()
        if (completedDays.isEmpty()) return 0

        val today = System.currentTimeMillis() / (24 * 60 * 60 * 1000)
        var streak = 0
        var expectedDay = today

        for (day in completedDays) {
            if (day == expectedDay || day == expectedDay - 1) {
                streak++
                expectedDay = day - 1
            } else {
                break
            }
        }

        return streak
    }

    /**
     * Get focus time for each day of the week (for bar chart)
     * Returns a map of day index (0 = Sunday) to focus seconds
     */
    suspend fun getWeeklyFocusBreakdown(): Map<Int, Int> {
        val startOfWeek = getStartOfWeek()
        val endOfWeek = startOfWeek + (7 * 24 * 60 * 60 * 1000)
        
        val result = mutableMapOf<Int, Int>()
        for (i in 0..6) {
            result[i] = 0
        }
        
        // We'll calculate this from the sessions flow
        // For now, return empty map - will be populated in ViewModel
        return result
    }

    // ========== Tags ==========

    fun getSessionsByTag(tag: String): Flow<List<SessionEntity>> {
        return sessionDao.getSessionsByTag(tag)
    }

    suspend fun getAllTags(): List<String> {
        val tagStrings = sessionDao.getAllUsedTags()
        return tagStrings.flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    }

    // ========== Helper Functions ==========

    private fun getTodayRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        val endOfDay = startOfDay + (24 * 60 * 60 * 1000)
        return Pair(startOfDay, endOfDay)
    }

    private fun getStartOfWeek(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        }
        return calendar.timeInMillis
    }
}
