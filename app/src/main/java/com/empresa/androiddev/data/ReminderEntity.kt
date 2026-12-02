package com.empresa.androiddev.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String?,
    val priority: String,
    val category: String,
    val isCompleted: Boolean = false,
    val isPendingSync: Boolean = false,
    val dueAt: Long? = null
)