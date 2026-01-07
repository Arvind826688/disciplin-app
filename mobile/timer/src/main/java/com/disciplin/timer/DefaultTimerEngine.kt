package com.disciplin.timer

class DefaultTimerEngine : TimerEngine {

    override var currentState: TimerState = TimerState.IDLE
        private set

    override var remainingSeconds: Int = 0
        private set

    override var totalSeconds: Int = 0
        private set

    override fun start(durationSeconds: Int) {
        require(durationSeconds > 0) { "Duration must be positive" }
        require(currentState == TimerState.IDLE || currentState == TimerState.COMPLETE) {
            "Cannot start timer from state $currentState"
        }

        totalSeconds = durationSeconds
        remainingSeconds = durationSeconds
        currentState = TimerState.RUNNING
    }

    override fun pause() {
        require(currentState == TimerState.RUNNING) {
            "Cannot pause timer from state $currentState"
        }
        currentState = TimerState.PAUSED
    }

    override fun resume() {
        require(currentState == TimerState.PAUSED) {
            "Cannot resume timer from state $currentState"
        }
        currentState = TimerState.RUNNING
    }

    override fun tick(seconds: Int) {
        require(seconds >= 0) { "Tick seconds cannot be negative" }
        require(currentState == TimerState.RUNNING) {
            "Cannot tick timer from state $currentState"
        }

        remainingSeconds = maxOf(0, remainingSeconds - seconds)

        if (remainingSeconds == 0) {
            currentState = TimerState.COMPLETE
        }
    }

    override fun stop() {
        remainingSeconds = 0
        totalSeconds = 0
        currentState = TimerState.IDLE
    }
}
