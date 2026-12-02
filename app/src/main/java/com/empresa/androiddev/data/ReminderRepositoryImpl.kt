package com.empresa.androiddev.data

import com.empresa.androiddev.data.auth.AuthRepository
import com.empresa.androiddev.data.remote.FirestoreReminderDataSource
import com.empresa.androiddev.domain.Reminder
import com.empresa.androiddev.domain.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout
import java.util.UUID

class ReminderRepositoryImpl(
    private val dao: ReminderDao,
    private val remoteDataSource: FirestoreReminderDataSource,
    private val authRepository: AuthRepository
) : ReminderRepository {

    override fun getReminders(): Flow<List<Reminder>> {
        return dao.getAllReminders().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getReminderById(id: String): Reminder? {
        return dao.getReminderById(id)?.toDomain()
    }

    // Escucha cambios en la nube en tiempo real y actualiza Room (multi-dispositivo)
    suspend fun startCloudSync() {
        val uid = authRepository.currentUserId ?: return
        remoteDataSource.observeRemoteReminders(uid).collect { remoteList ->
            dao.upsertAll(remoteList.map { it.toEntity(isPendingSync = false) })
        }
    }

    // Sube los registros creados/editados sin conexión cuando vuelve internet
    suspend fun syncPendingReminders() {
        val uid = authRepository.currentUserId ?: return
        val pending = dao.getPendingSyncReminders()
        for (entity in pending) {
            try {
                withTimeout(3000L) {
                    remoteDataSource.upsertReminder(uid, entity.toDomain())
                    dao.upsertReminder(entity.copy(isPendingSync = false))
                }
            } catch (_: Exception) {
                // Sigue sin red; queda pendiente para el próximo intento
            }
        }
    }

    override suspend fun saveReminder(reminder: Reminder) {
        val uid = authRepository.currentUserId ?: throw IllegalStateException("Usuario no autenticado")
        val reminderWithId = if (reminder.id.isBlank()) {
            reminder.copy(id = UUID.randomUUID().toString())
        } else {
            reminder
        }

        dao.upsertReminder(reminderWithId.toEntity(isPendingSync = true))
        try {
            withTimeout(5000L) {
                remoteDataSource.upsertReminder(uid, reminderWithId)
                dao.upsertReminder(reminderWithId.toEntity(isPendingSync = false))
            }
        } catch (e: Exception) {
            android.util.Log.e("FirestoreSync", "Error al subir recordatorio: ${e.message}", e)
        }
    }

    override suspend fun updateReminder(reminder: Reminder) {
        // Como upsertReminder usa el ID estable, crear y actualizar hacen lo mismo
        saveReminder(reminder)
    }

    override suspend fun deleteReminder(reminder: Reminder) {
        val uid = authRepository.currentUserId ?: throw IllegalStateException("Usuario no autenticado")
        dao.deleteReminder(reminder.toEntity())
        try {
            withTimeout(3000L) {
                remoteDataSource.deleteReminder(uid, reminder.id)
            }
        } catch (_: Exception) { }
    }
}