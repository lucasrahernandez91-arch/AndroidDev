package com.empresa.androiddev.data

import com.empresa.androiddev.domain.Category
import com.empresa.androiddev.domain.Priority
import com.empresa.androiddev.domain.Reminder
import com.empresa.androiddev.domain.ReminderRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class MockReminderRepository : ReminderRepository {

    // Lista mutable inicial con datos de prueba
    private val _reminders = MutableStateFlow<List<Reminder>>(
        listOf(
            Reminder(
                id = "1",
                title = "Entregar Actividad 2",
                description = "Completar componentes, ViewModel y Navigation Compose",
                category = Category.ESTUDIO,
                priority = Priority.ALTA,
                isCompleted = false
            ),
            Reminder(
                id = "2",
                title = "Comprar insumos de oficina",
                description = "Hojas A4 y cartuchos de impresora",
                category = Category.TRABAJO,
                priority = Priority.MEDIA,
                isCompleted = false
            )
        )
    )

    override fun getReminders(): Flow<List<Reminder>> = _reminders.asStateFlow()

    override suspend fun getReminderById(id: String): Reminder? {
        delay(400) // Simulación de latencia
        return _reminders.value.find { it.id == id }
    }

    override suspend fun saveReminder(reminder: Reminder) {
        delay(800) // Simulación de tiempo de guardado
        val currentList = _reminders.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == reminder.id }

        if (index != -1) {
            currentList[index] = reminder
        } else {
            // Si el ID viene vacío, le generamos uno nuevo
            val newReminder = if (reminder.id.isBlank()) {
                reminder.copy(id = UUID.randomUUID().toString())
            } else {
                reminder
            }
            currentList.add(0, newReminder)
        }

        _reminders.update { currentList }
    }
    override suspend fun updateReminder(reminder: Reminder) {
        _reminders.value = _reminders.value.map { actual ->
            if (actual.id == reminder.id) reminder else actual
        }
    }

    override suspend fun deleteReminder(reminder: Reminder) {
        _reminders.value = _reminders.value.filterNot { actual ->
            actual.id == reminder.id
        }
    }
}