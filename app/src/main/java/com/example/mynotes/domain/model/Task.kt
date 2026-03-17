package com.example.mynotes.domain.model

data class Task(
    val id: Int = 0,
    val content: String,
    val completed: Boolean = false,
    val timestamp: Long
)
