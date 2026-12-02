package com.empresa.androiddev.data.remote

import com.google.gson.annotations.SerializedName

data class ReminderDto(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("priority")
    val priority: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("isCompleted")
    val isCompleted: Boolean,
    @SerializedName("dueAt")
    val dueAt: Long? = null
)