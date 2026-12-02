package com.empresa.androiddev.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.empresa.androiddev.data.ReminderDao
import com.empresa.androiddev.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val reminderDao: ReminderDao
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Loading)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.authStateFlow.collect { user ->
                _uiState.value = if (user != null) {
                    AuthUiState.Authenticated(user.uid, user.email ?: "")
                } else {
                    AuthUiState.Unauthenticated
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _uiState.value = AuthUiState.Error("Ingresá un correo válido y una contraseña de al menos 6 caracteres.")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.login(email, password).onFailure {
                _uiState.value = AuthUiState.Error("Credenciales incorrectas o error de conexión.")
            }
        }
    }

    fun register(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _uiState.value = AuthUiState.Error("Ingresá un correo válido y una contraseña de al menos 6 caracteres.")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.register(email, password).onFailure {
                _uiState.value = AuthUiState.Error("No se pudo crear la cuenta. Verificá si el correo ya está en uso.")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            // Limpiamos la caché local de Room antes de cerrar sesión para aislar cuentas
            reminderDao.deleteAll()
            authRepository.logout()
        }
    }
}