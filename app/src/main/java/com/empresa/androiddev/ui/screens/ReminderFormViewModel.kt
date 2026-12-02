package com.empresa.androiddev.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.empresa.androiddev.domain.ReminderRepository
import com.empresa.androiddev.domain.Category
import com.empresa.androiddev.domain.Priority
import com.empresa.androiddev.domain.Reminder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReminderFormViewModel(
    private val repository: ReminderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReminderFormUiState())
    val uiState: StateFlow<ReminderFormUiState> = _uiState.asStateFlow()

    fun onTitleChange(newTitle: String) {
        val error = if (newTitle.trim().length < 4) {
            "El título debe contener al menos 4 caracteres"
        } else null
        _uiState.update { it.copy(title = newTitle, titleError = error) }
    }

    fun onDescriptionChange(newDesc: String) {
        val error = if (newDesc.length > 200) {
            "La descripción no debe superar los 200 caracteres"
        } else null
        _uiState.update { it.copy(description = newDesc, descriptionError = error) }
    }

    fun onCategoryChange(category: Category) {
        _uiState.update { it.copy(category = category) }
    }

    fun onPriorityChange(priority: Priority) {
        _uiState.update { it.copy(priority = priority) }
    }

    fun saveReminder() {
        val currentState = _uiState.value
        if (!currentState.isValid) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                repository.saveReminder(
                    Reminder(
                        id = "",
                        title = currentState.title.trim(),
                        description = currentState.description,
                        category = currentState.category!!,
                        priority = currentState.priority!!
                    )
                )
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = "Ocurrió un error al guardar el recordatorio"
                    )
                }
            }
        }
    }
}