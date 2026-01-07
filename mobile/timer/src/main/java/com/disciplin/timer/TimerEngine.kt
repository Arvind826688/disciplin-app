package com.disciplin.timer

interface TimerEngine {
    val currentState: TimerState
    val remainingSeconds: Int
    val totalSeconds: Int

    fun start(durationSeconds: Int)
    fun pause()
    fun resume()
    fun tick(seconds: Int)
    fun stop()
}
