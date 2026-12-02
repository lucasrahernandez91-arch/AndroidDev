package com.empresa.androiddev.ui.screens

import com.empresa.androiddev.domain.Category
import com.empresa.androiddev.domain.Priority

data class ReminderFormUiState(
    val title: String = "",
    val titleError: String? = null,
    val description: String = "",
    val descriptionError: String? = null,
    val category: Category? = null,
    val priority: Priority? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val generalError: String? = null
) {
    val isValid: Boolean
        get() = title.trim().length >= 4 &&
                description.length <= 200 &&
                category != null &&
                priority != null
}