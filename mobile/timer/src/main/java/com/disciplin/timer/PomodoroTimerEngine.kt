package com.disciplin.timer

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Session type for Pomodoro
 */
enum class PomodoroSessionType {
    WORK,
    SHORT_BREAK,
    LONG_BREAK
}

/**
 * Complete timer state for UI observation
 */
data class PomodoroTimerState(
    val timerState: TimerState = TimerState.IDLE,
    val sessionType: PomodoroSessionType = PomodoroSessionType.WORK,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val completedPomodoros: Int = 0,
    val currentPomodoroInCycle: Int = 1,
    val cycleLengthForLongBreak: Int = 4,
    val isStrictMode: Boolean = false,
    val sessionId: String? = null
) {
    val progress: Float
        get() = if (totalSeconds > 0) {
            1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())
        } else 0f
    
    val remainingFormatted: String
        get() {
            val minutes = remainingSeconds / 60
            val seconds = remainingSeconds % 60
            return String.format("%02d:%02d", minutes, seconds)
        }
    
    val isRunning: Boolean
        get() = timerState == TimerState.RUNNING
    
    val isPaused: Boolean
        get() = timerState == TimerState.PAUSED
    
    val isComplete: Boolean
        get() = timerState == TimerState.COMPLETE
    
    val isIdle: Boolean
        get() = timerState == TimerState.IDLE
}

/**
 * Configuration for Pomodoro sessions
 */
data class PomodoroConfig(
    val workDurationMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val longBreakInterval: Int = 4,
    val autoStartBreak: Boolean = false,
    val autoStartWork: Boolean = false
)

/**
 * Callback interface for timer events
 */
interface PomodoroTimerCallback {
    fun onSessionComplete(sessionType: PomodoroSessionType, elapsedSeconds: Int)
    fun onSessionAbandoned(sessionType: PomodoroSessionType, elapsedSeconds: Int)
    fun onTick(remainingSeconds: Int)
    fun onStateChange(state: PomodoroTimerState)
}

/**
 * Enhanced Pomodoro timer engine with StateFlow for reactive UI updates
 */
class PomodoroTimerEngine(
    private val callback: PomodoroTimerCallback? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null
    
    private val _state = MutableStateFlow(PomodoroTimerState())
    val state: StateFlow<PomodoroTimerState> = _state.asStateFlow()
    
    private var config = PomodoroConfig()
    private var startTimeNanos: Long = 0
    private var pauseTimeNanos: Long = 0
    private var totalPausedNanos: Long = 0
    
    /**
     * Update timer configuration
     */
    fun updateConfig(newConfig: PomodoroConfig) {
        config = newConfig
        _state.value = _state.value.copy(
            cycleLengthForLongBreak = newConfig.longBreakInterval
        )
    }
    
    /**
     * Start a work session
     */
    fun startWork(strictMode: Boolean = false, sessionId: String? = null) {
        startSession(
            sessionType = PomodoroSessionType.WORK,
            durationMinutes = config.workDurationMinutes,
            strictMode = strictMode,
            sessionId = sessionId
        )
    }
    
    /**
     * Start a short break
     */
    fun startShortBreak(sessionId: String? = null) {
        startSession(
            sessionType = PomodoroSessionType.SHORT_BREAK,
            durationMinutes = config.shortBreakMinutes,
            strictMode = false,
            sessionId = sessionId
        )
    }
    
    /**
     * Start a long break
     */
    fun startLongBreak(sessionId: String? = null) {
        startSession(
            sessionType = PomodoroSessionType.LONG_BREAK,
            durationMinutes = config.longBreakMinutes,
            strictMode = false,
            sessionId = sessionId
        )
    }
    
    /**
     * Start a custom duration session
     */
    fun startCustom(
        durationMinutes: Int,
        sessionType: PomodoroSessionType = PomodoroSessionType.WORK,
        strictMode: Boolean = false,
        sessionId: String? = null
    ) {
        startSession(
            sessionType = sessionType,
            durationMinutes = durationMinutes,
            strictMode = strictMode,
            sessionId = sessionId
        )
    }
    
    private fun startSession(
        sessionType: PomodoroSessionType,
        durationMinutes: Int,
        strictMode: Boolean,
        sessionId: String?
    ) {
        // Cancel any existing timer
        tickJob?.cancel()
        
        val totalSeconds = durationMinutes * 60
        startTimeNanos = System.nanoTime()
        totalPausedNanos = 0
        
        _state.value = _state.value.copy(
            timerState = TimerState.RUNNING,
            sessionType = sessionType,
            remainingSeconds = totalSeconds,
            totalSeconds = totalSeconds,
            elapsedSeconds = 0,
            isStrictMode = strictMode,
            sessionId = sessionId
        )
        
        callback?.onStateChange(_state.value)
        startTicking()
    }
    
    /**
     * Pause the timer (not allowed in strict mode)
     */
    fun pause(): Boolean {
        if (_state.value.isStrictMode) {
            return false // Cannot pause in strict mode
        }
        
        if (_state.value.timerState != TimerState.RUNNING) {
            return false
        }
        
        tickJob?.cancel()
        pauseTimeNanos = System.nanoTime()
        
        _state.value = _state.value.copy(timerState = TimerState.PAUSED)
        callback?.onStateChange(_state.value)
        return true
    }
    
    /**
     * Resume from pause
     */
    fun resume() {
        if (_state.value.timerState != TimerState.PAUSED) {
            return
        }
        
        totalPausedNanos += System.nanoTime() - pauseTimeNanos
        
        _state.value = _state.value.copy(timerState = TimerState.RUNNING)
        callback?.onStateChange(_state.value)
        startTicking()
    }
    
    /**
     * Stop/abandon the current session
     */
    fun stop(): Boolean {
        if (_state.value.isStrictMode && _state.value.timerState == TimerState.RUNNING) {
            return false // Cannot stop in strict mode while running
        }
        
        tickJob?.cancel()
        
        val currentState = _state.value
        if (currentState.timerState == TimerState.RUNNING || currentState.timerState == TimerState.PAUSED) {
            callback?.onSessionAbandoned(currentState.sessionType, currentState.elapsedSeconds)
        }
        
        _state.value = PomodoroTimerState(
            completedPomodoros = currentState.completedPomodoros,
            currentPomodoroInCycle = currentState.currentPomodoroInCycle,
            cycleLengthForLongBreak = config.longBreakInterval
        )
        callback?.onStateChange(_state.value)
        return true
    }
    
    /**
     * Add time to the current session
     */
    fun addTime(minutes: Int) {
        if (_state.value.timerState == TimerState.IDLE || _state.value.timerState == TimerState.COMPLETE) {
            return
        }
        
        val additionalSeconds = minutes * 60
        _state.value = _state.value.copy(
            remainingSeconds = _state.value.remainingSeconds + additionalSeconds,
            totalSeconds = _state.value.totalSeconds + additionalSeconds
        )
    }
    
    /**
     * Skip to the next session (break -> work or work -> break)
     */
    fun skipToNext() {
        tickJob?.cancel()
        
        val currentState = _state.value
        val nextSessionType = when (currentState.sessionType) {
            PomodoroSessionType.WORK -> {
                // After work, go to break
                if (currentState.currentPomodoroInCycle >= config.longBreakInterval) {
                    PomodoroSessionType.LONG_BREAK
                } else {
                    PomodoroSessionType.SHORT_BREAK
                }
            }
            PomodoroSessionType.SHORT_BREAK, PomodoroSessionType.LONG_BREAK -> {
                PomodoroSessionType.WORK
            }
        }
        
        when (nextSessionType) {
            PomodoroSessionType.WORK -> startWork()
            PomodoroSessionType.SHORT_BREAK -> startShortBreak()
            PomodoroSessionType.LONG_BREAK -> startLongBreak()
        }
    }
    
    /**
     * Reset all counters
     */
    fun resetAll() {
        tickJob?.cancel()
        _state.value = PomodoroTimerState(cycleLengthForLongBreak = config.longBreakInterval)
        callback?.onStateChange(_state.value)
    }
    
    private fun startTicking() {
        tickJob = scope.launch {
            while (_state.value.remainingSeconds > 0 && _state.value.timerState == TimerState.RUNNING) {
                delay(1000)
                
                if (_state.value.timerState == TimerState.RUNNING) {
                    val elapsedNanos = System.nanoTime() - startTimeNanos - totalPausedNanos
                    val elapsedSeconds = (elapsedNanos / 1_000_000_000).toInt()
                    val remaining = (_state.value.totalSeconds - elapsedSeconds).coerceAtLeast(0)
                    
                    _state.value = _state.value.copy(
                        remainingSeconds = remaining,
                        elapsedSeconds = elapsedSeconds
                    )
                    
                    callback?.onTick(remaining)
                    
                    if (remaining == 0) {
                        onSessionComplete()
                    }
                }
            }
        }
    }
    
    private fun onSessionComplete() {
        val currentState = _state.value
        
        // Update pomodoro count
        val newCompletedPomodoros: Int
        val newCurrentInCycle: Int
        
        if (currentState.sessionType == PomodoroSessionType.WORK) {
            newCompletedPomodoros = currentState.completedPomodoros + 1
            newCurrentInCycle = if (currentState.currentPomodoroInCycle >= config.longBreakInterval) {
                1
            } else {
                currentState.currentPomodoroInCycle + 1
            }
        } else {
            newCompletedPomodoros = currentState.completedPomodoros
            newCurrentInCycle = currentState.currentPomodoroInCycle
        }
        
        _state.value = currentState.copy(
            timerState = TimerState.COMPLETE,
            remainingSeconds = 0,
            completedPomodoros = newCompletedPomodoros,
            currentPomodoroInCycle = newCurrentInCycle
        )
        
        callback?.onSessionComplete(currentState.sessionType, currentState.elapsedSeconds)
        callback?.onStateChange(_state.value)
        
        // Auto-start next session if configured
        if (config.autoStartBreak && currentState.sessionType == PomodoroSessionType.WORK) {
            if (currentState.currentPomodoroInCycle >= config.longBreakInterval) {
                startLongBreak()
            } else {
                startShortBreak()
            }
        } else if (config.autoStartWork && currentState.sessionType != PomodoroSessionType.WORK) {
            startWork()
        }
    }
    
    /**
     * Clean up resources
     */
    fun destroy() {
        tickJob?.cancel()
    }
}
