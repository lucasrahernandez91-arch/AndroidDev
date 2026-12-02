package com.empresa.androiddev.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.empresa.androiddev.data.UserPreferences
import com.empresa.androiddev.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserPreferencesViewModel(
    private val repository: UserPreferencesRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> =
        repository.userPreferencesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences(
                isDarkMode = false,
                showCompleted = true,
                sortOrder = "BY_DATE"
            )
        )

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveDarkModePreference(enabled)
        }
    }

    fun setShowCompleted(show: Boolean) {
        viewModelScope.launch {
            repository.saveShowCompletedPreference(show)
        }
    }

    fun setSortOrder(order: String) {
        viewModelScope.launch {
            repository.saveSortOrder(order)
        }
    }
}