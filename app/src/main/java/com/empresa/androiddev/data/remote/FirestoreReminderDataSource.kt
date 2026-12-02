package com.empresa.androiddev.data.remote

import com.empresa.androiddev.domain.Category
import com.empresa.androiddev.domain.Priority
import com.empresa.androiddev.domain.Reminder
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreReminderDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // Ruta aislada por usuario: users/{uid}/reminders
    private fun collection(uid: String) =
        firestore.collection("users").document(uid).collection("reminders")

    // Crea o actualiza usando el ID estable de Room
    suspend fun upsertReminder(uid: String, reminder: Reminder) {
        val data = mapOf(
            "id" to reminder.id,
            "title" to reminder.title,
            "description" to reminder.description,
            "dueAt" to reminder.dueAt,
            "category" to reminder.category.name,
            "priority" to reminder.priority.name,
            "isCompleted" to reminder.isCompleted
        )
        collection(uid).document(reminder.id).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteReminder(uid: String, reminderId: String) {
        collection(uid).document(reminderId).delete().await()
    }

    // Escucha cambios en la nube en tiempo real (ej. si agregás algo desde otro celular)
    fun observeRemoteReminders(uid: String): Flow<List<Reminder>> = callbackFlow {
        val listener = collection(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                try {
                    Reminder(
                        id = doc.getString("id") ?: doc.id,
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        dueAt = doc.getLong("dueAt"),
                        category = Category.valueOf(doc.getString("category") ?: Category.PERSONAL.name),
                        priority = Priority.valueOf(doc.getString("priority") ?: Priority.MEDIA.name),
                        isCompleted = doc.getBoolean("isCompleted") ?: false
                    )
                } catch (e: Exception) { null }
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }
}