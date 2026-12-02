package com.empresa.androiddev.validation

import com.empresa.androiddev.domain.Reminder

sealed class ValidarResultado {
    object Success : ValidarResultado()
    data class Error(val message: String) : ValidarResultado()
}

object ReminderValidator {

    fun validarTitulo(title: String): ValidarResultado {
        if (title.trim().isEmpty()) {
            return ValidarResultado.Error("El título no puede estar vacío")
        }
        if (title.length > 20) {
            return ValidarResultado.Error("El título no puede tener más de 20 caracteres")
        }
        return ValidarResultado.Success
    }

    fun isValid(reminder: Reminder): Boolean {
        return validarTitulo(reminder.title) is ValidarResultado.Success
    }
}
