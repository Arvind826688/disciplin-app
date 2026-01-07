package com.disciplin.timer

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TimerEngineTest {

    private lateinit var timer: TimerEngine

    @Before
    fun setup() {
        timer = DefaultTimerEngine()
    }

    @Test
    fun `initial state is IDLE`() {
        assertEquals(TimerState.IDLE, timer.currentState)
        assertEquals(0, timer.remainingSeconds)
        assertEquals(0, timer.totalSeconds)
    }

    @Test
    fun `start transitions from IDLE to RUNNING`() {
        timer.start(durationSeconds = 60)

        assertEquals(TimerState.RUNNING, timer.currentState)
        assertEquals(60, timer.remainingSeconds)
        assertEquals(60, timer.totalSeconds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `start with zero duration throws exception`() {
        timer.start(durationSeconds = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `start with negative duration throws exception`() {
        timer.start(durationSeconds = -10)
    }

    @Test
    fun `pause transitions from RUNNING to PAUSED`() {
        timer.start(durationSeconds = 60)
        timer.pause()

        assertEquals(TimerState.PAUSED, timer.currentState)
        assertEquals(60, timer.remainingSeconds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `pause from IDLE throws exception`() {
        timer.pause()
    }

    @Test
    fun `resume transitions from PAUSED to RUNNING`() {
        timer.start(durationSeconds = 60)
        timer.pause()
        timer.resume()

        assertEquals(TimerState.RUNNING, timer.currentState)
        assertEquals(60, timer.remainingSeconds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `resume from IDLE throws exception`() {
        timer.resume()
    }

    @Test
    fun `tick decreases remaining time correctly`() {
        timer.start(durationSeconds = 60)
        timer.tick(seconds = 10)

        assertEquals(TimerState.RUNNING, timer.currentState)
        assertEquals(50, timer.remainingSeconds)
    }

    @Test
    fun `tick to completion transitions to COMPLETE`() {
        timer.start(durationSeconds = 30)
        timer.tick(seconds = 30)

        assertEquals(TimerState.COMPLETE, timer.currentState)
        assertEquals(0, timer.remainingSeconds)
    }

    @Test
    fun `tick beyond duration clamps to zero`() {
        timer.start(durationSeconds = 20)
        timer.tick(seconds = 50)

        assertEquals(TimerState.COMPLETE, timer.currentState)
        assertEquals(0, timer.remainingSeconds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `tick from PAUSED throws exception`() {
        timer.start(durationSeconds = 60)
        timer.pause()
        timer.tick(seconds = 10)
    }

    @Test
    fun `stop resets timer to IDLE`() {
        timer.start(durationSeconds = 60)
        timer.tick(seconds = 20)
        timer.stop()

        assertEquals(TimerState.IDLE, timer.currentState)
        assertEquals(0, timer.remainingSeconds)
        assertEquals(0, timer.totalSeconds)
    }

    @Test
    fun `pause and resume preserves remaining time`() {
        timer.start(durationSeconds = 100)
        timer.tick(seconds = 30)

        assertEquals(70, timer.remainingSeconds)

        timer.pause()
        timer.resume()

        assertEquals(70, timer.remainingSeconds)
        assertEquals(TimerState.RUNNING, timer.currentState)
    }

    @Test
    fun `multiple tick operations accumulate correctly`() {
        timer.start(durationSeconds = 100)
        timer.tick(seconds = 20)
        timer.tick(seconds = 30)
        timer.tick(seconds = 10)

        assertEquals(TimerState.RUNNING, timer.currentState)
        assertEquals(40, timer.remainingSeconds)
    }

    @Test
    fun `can restart timer after completion`() {
        timer.start(durationSeconds = 10)
        timer.tick(seconds = 10)

        assertEquals(TimerState.COMPLETE, timer.currentState)

        timer.start(durationSeconds = 20)

        assertEquals(TimerState.RUNNING, timer.currentState)
        assertEquals(20, timer.remainingSeconds)
    }
}
