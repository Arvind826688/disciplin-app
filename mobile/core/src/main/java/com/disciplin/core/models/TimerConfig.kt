package com.disciplin.core.models

data class TimerConfig(
    val workDurationSeconds: Int,
    val breakDurationSeconds: Int,
    val longBreakDurationSeconds: Int,
    val sessionsBeforeLongBreak: Int = 4,
    val enableNotifications: Boolean = true,
    val enableSounds: Boolean = true,
) {
    init {
        require(workDurationSeconds > 0) { "Work duration must be positive" }
        require(breakDurationSeconds > 0) { "Break duration must be positive" }
        require(longBreakDurationSeconds > 0) { "Long break duration must be positive" }
        require(sessionsBeforeLongBreak > 0) { "Sessions before long break must be positive" }
    }
}
