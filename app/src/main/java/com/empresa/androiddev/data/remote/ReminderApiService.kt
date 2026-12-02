package com.empresa.androiddev.data.remote

import retrofit2.http.*

interface ReminderApiService {
    @GET("reminders")
    suspend fun getReminders(): List<ReminderDto>

    @GET("reminders/{id}")
    suspend fun getReminderById(@Path("id") id: String): ReminderDto

    @POST("reminders")
    suspend fun createReminder(@Body reminder: ReminderDto): ReminderDto

    @PUT("reminders/{id}")
    suspend fun updateReminder(
        @Path("id") id: String,
        @Body reminder: ReminderDto
    ): ReminderDto

    @DELETE("reminders/{id}")
    suspend fun deleteReminder(@Path("id") id: String)
}