package com.disciplin.core.models

data class User(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: Long = System.currentTimeMillis(),
)
