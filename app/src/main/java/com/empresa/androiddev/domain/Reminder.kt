package com.empresa.androiddev.domain

data class Reminder(
    val id: String,
    val title: String,
    val description: String? = null,
    val priority: Priority,
    val category: Category,
    val isCompleted: Boolean = false,
    val dueAt: Long? = null
)
