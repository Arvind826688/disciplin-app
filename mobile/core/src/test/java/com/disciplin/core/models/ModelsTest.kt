package com.disciplin.core.models

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {

    private val gson = Gson()

    @Test
    fun `User serialization and deserialization works correctly`() {
        val user = User(
            id = "user123",
            username = "testuser",
            email = "test@example.com",
            createdAt = 1700000000000L,
        )

        val json = gson.toJson(user)
        val deserializedUser = gson.fromJson(json, User::class.java)

        assertEquals(user.id, deserializedUser.id)
        assertEquals(user.username, deserializedUser.username)
        assertEquals(user.email, deserializedUser.email)
        assertEquals(user.createdAt, deserializedUser.createdAt)
    }

    @Test
    fun `TimerConfig validates positive durations`() {
        val config = TimerConfig(
            workDurationSeconds = 1500,
            breakDurationSeconds = 300,
            longBreakDurationSeconds = 900,
            sessionsBeforeLongBreak = 4,
        )

        assertEquals(1500, config.workDurationSeconds)
        assertEquals(300, config.breakDurationSeconds)
        assertEquals(900, config.longBreakDurationSeconds)
        assertEquals(4, config.sessionsBeforeLongBreak)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `TimerConfig throws exception for invalid work duration`() {
        TimerConfig(
            workDurationSeconds = -1,
            breakDurationSeconds = 300,
            longBreakDurationSeconds = 900,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `TimerConfig throws exception for invalid break duration`() {
        TimerConfig(
            workDurationSeconds = 1500,
            breakDurationSeconds = 0,
            longBreakDurationSeconds = 900,
        )
    }

    @Test
    fun `Session isActive returns true when session is ongoing`() {
        val session = Session(
            id = "session1",
            userId = "user123",
            startTime = System.currentTimeMillis(),
            plannedDurationSeconds = 1500,
        )

        assertTrue(session.isActive)
    }

    @Test
    fun `Session isActive returns false when session is completed`() {
        val session = Session(
            id = "session1",
            userId = "user123",
            startTime = System.currentTimeMillis() - 2000,
            endTime = System.currentTimeMillis(),
            plannedDurationSeconds = 1500,
            actualDurationSeconds = 1500,
            completed = true,
        )

        assertFalse(session.isActive)
    }
}
