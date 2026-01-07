package com.disciplin.core.models

data class Session(
    val id: String,
    val userId: String,
    val startTime: Long,
    val endTime: Long? = null,
    val plannedDurationSeconds: Int,
    val actualDurationSeconds: Int? = null,
    val completed: Boolean = false,
    val taskName: String? = null,
) {
    val isActive: Boolean
        get() = endTime == null && !completed
}
