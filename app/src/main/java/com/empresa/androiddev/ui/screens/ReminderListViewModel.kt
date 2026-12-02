package com.empresa.androiddev.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.empresa.androiddev.data.UserPreferences
import com.empresa.androiddev.domain.Priority
import com.empresa.androiddev.domain.ReminderRepository
import kotlinx.coroutines.flow.*

class ReminderListViewModel(
    private val repository: ReminderRepository,
    preferencesFlow: Flow<UserPreferences>
) : ViewModel() {

    val uiState: StateFlow<ReminderListUiState> =
        combine(repository.getReminders(), preferencesFlow) { reminders, preferences ->
            val visibleReminders =
                if (preferences.showCompleted) reminders
                else reminders.filterNot { it.isCompleted }

            val displayedReminders = when (preferences.sortOrder) {
                "BY_PRIORITY" -> visibleReminders.sortedBy { priorityRank(it.priority) }
                "BY_DATE" -> visibleReminders.sortedBy { it.dueAt ?: Long.MAX_VALUE }
                else -> visibleReminders
            }

            if (displayedReminders.isEmpty()) {
                ReminderListUiState.Empty
            } else {
                ReminderListUiState.Success(displayedReminders)
            }
        }
            .catch {
                emit(ReminderListUiState.Error("Error al cargar los recordatorios"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ReminderListUiState.Loading
            )

    private fun priorityRank(priority: Priority): Int =
        when (priority) {
            Priority.ALTA -> 0
            Priority.MEDIA -> 1
            Priority.BAJA -> 2
        }
}