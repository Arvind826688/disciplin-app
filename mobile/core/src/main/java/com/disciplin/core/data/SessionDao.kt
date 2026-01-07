package com.disciplin.core.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Session operations
 */
@Dao
interface SessionDao {

    // ========== Insert Operations ==========

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<SessionEntity>)

    // ========== Update Operations ==========

    @Update
    suspend fun updateSession(session: SessionEntity)

    // ========== Delete Operations ==========

    @Delete
    suspend fun deleteSession(session: SessionEntity)

    @Query("DELETE FROM sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: String)

    @Query("DELETE FROM sessions")
    suspend fun deleteAllSessions()

    // ========== Query Operations ==========

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: String): SessionEntity?

    @Query("SELECT * FROM sessions ORDER BY startTimeMillis DESC")
    fun getAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY startTimeMillis DESC LIMIT :limit")
    fun getRecentSessions(limit: Int): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE status = :status ORDER BY startTimeMillis DESC")
    fun getSessionsByStatus(status: SessionStatus): Flow<List<SessionEntity>>

    // ========== Time-based Queries ==========

    @Query("SELECT * FROM sessions WHERE startTimeMillis >= :startOfDay AND startTimeMillis < :endOfDay ORDER BY startTimeMillis DESC")
    fun getSessionsForDay(startOfDay: Long, endOfDay: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE startTimeMillis >= :startTime ORDER BY startTimeMillis DESC")
    fun getSessionsSince(startTime: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE startTimeMillis >= :startTime AND startTimeMillis < :endTime ORDER BY startTimeMillis DESC")
    fun getSessionsInRange(startTime: Long, endTime: Long): Flow<List<SessionEntity>>

    // ========== Statistics Queries ==========

    @Query("SELECT SUM(actualDurationSeconds) FROM sessions WHERE type = :type AND status = 'COMPLETED'")
    suspend fun getTotalFocusTimeByType(type: SessionType): Int?

    @Query("SELECT SUM(actualDurationSeconds) FROM sessions WHERE type = 'WORK' AND status = 'COMPLETED' AND startTimeMillis >= :startOfDay AND startTimeMillis < :endOfDay")
    suspend fun getTodayFocusTime(startOfDay: Long, endOfDay: Long): Int?

    @Query("SELECT SUM(actualDurationSeconds) FROM sessions WHERE type = 'WORK' AND status = 'COMPLETED' AND startTimeMillis >= :startTime")
    suspend fun getTotalFocusTimeSince(startTime: Long): Int?

    @Query("SELECT COUNT(*) FROM sessions WHERE type = 'WORK' AND status = 'COMPLETED'")
    suspend fun getCompletedWorkSessionsCount(): Int

    @Query("SELECT COUNT(*) FROM sessions WHERE type = 'WORK' AND status = 'ABANDONED'")
    suspend fun getAbandonedSessionsCount(): Int

    // ========== Streak Calculation ==========

    @Query("""
        SELECT DISTINCT startTimeMillis / 86400000 as dayNumber 
        FROM sessions 
        WHERE type = 'WORK' AND status = 'COMPLETED'
        ORDER BY dayNumber DESC
    """)
    suspend fun getCompletedSessionDays(): List<Long>

    // ========== Tag Queries ==========

    @Query("SELECT * FROM sessions WHERE tags LIKE '%' || :tag || '%' ORDER BY startTimeMillis DESC")
    fun getSessionsByTag(tag: String): Flow<List<SessionEntity>>

    @Query("SELECT DISTINCT tags FROM sessions WHERE tags != ''")
    suspend fun getAllUsedTags(): List<String>
}
