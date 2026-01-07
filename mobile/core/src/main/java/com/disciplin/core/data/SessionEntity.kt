package com.disciplin.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Session types for focus timer
 */
enum class SessionType {
    WORK,
    SHORT_BREAK,
    LONG_BREAK
}

/**
 * Session completion status
 */
enum class SessionStatus {
    COMPLETED,
    ABANDONED,
    IN_PROGRESS
}

/**
 * Room entity representing a focus session
 */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val startTimeMillis: Long,
    val endTimeMillis: Long? = null,
    val durationSeconds: Int,
    val actualDurationSeconds: Int = 0,
    val type: SessionType,
    val status: SessionStatus = SessionStatus.IN_PROGRESS,
    val tags: String = "", // Comma-separated tags for simplicity
    val notes: String = "",
    val pomodoroCount: Int = 0, // Which pomodoro in the cycle
    val isStrictMode: Boolean = false
) {
    /**
     * Calculate the completed percentage of this session
     */
    fun completionPercentage(): Float {
        return if (durationSeconds > 0) {
            (actualDurationSeconds.toFloat() / durationSeconds.toFloat()).coerceIn(0f, 1f)
        } else 0f
    }

    /**
     * Check if this session was today
     */
    fun isToday(): Boolean {
        val sessionDay = startTimeMillis / (24 * 60 * 60 * 1000)
        val today = System.currentTimeMillis() / (24 * 60 * 60 * 1000)
        return sessionDay == today
    }

    /**
     * Get list of tags
     */
    fun tagsList(): List<String> {
        return if (tags.isBlank()) emptyList() else tags.split(",").map { it.trim() }
    }
}
