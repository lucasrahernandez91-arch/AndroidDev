package com.empresa.androiddev.ui.screens.auth

sealed interface AuthUiState {
    data object Loading : AuthUiState          // Verificando sesión inicial o procesando login
    data object Unauthenticated : AuthUiState  // Sin sesión activa -> mostrar Login/Registro
    data class Authenticated(val uid: String, val email: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}