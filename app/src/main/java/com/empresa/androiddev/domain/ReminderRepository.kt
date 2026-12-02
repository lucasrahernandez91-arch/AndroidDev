package com.empresa.androiddev.domain

import  kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun getReminders(): Flow<List<Reminder>>

    suspend fun getReminderById(id: String): Reminder?

    suspend fun saveReminder(reminder: Reminder)

    suspend fun updateReminder(reminder: Reminder)

    suspend fun deleteReminder(reminder: Reminder)

}

