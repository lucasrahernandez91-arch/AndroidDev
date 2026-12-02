package com.empresa.androiddev.data

import com.empresa.androiddev.data.remote.ReminderDto
import com.empresa.androiddev.domain.Category
import com.empresa.androiddev.domain.Priority
import com.empresa.androiddev.domain.Reminder

// 1. Convertir de Entidad de Room a Modelo de Dominio (Reminder)
fun ReminderEntity.toDomain(): Reminder {
    return Reminder(
        id = id,
        title = title,
        description = description,
        priority = try { Priority.valueOf(priority) } catch (_: Exception) { Priority.MEDIA },
        category = try { Category.valueOf(category) } catch (_: Exception) { Category.PERSONAL },
        isCompleted = isCompleted,
        dueAt = this.dueAt

    )
}

// 2. Convertir de Modelo de Dominio (Reminder) a Entidad de Room
fun Reminder.toEntity(isPendingSync: Boolean = false): ReminderEntity {
    return ReminderEntity(
        id = id,
        title = title,
        description = description,
        priority = priority.name,
        category = category.name,
        isCompleted = isCompleted,
        isPendingSync = isPendingSync,
        dueAt = this.dueAt
    )
}

// 3. Convertir de Entidad de Room a DTO de Red (Retrofit)
fun ReminderEntity.toDto(): ReminderDto {
    return ReminderDto(
        id = id,
        title = title,
        description = description,
        priority = priority,
        category = category,
        isCompleted = isCompleted,
        dueAt = this.dueAt
    )
}

// 4. Convertir de DTO de Red a Entidad de Room
fun ReminderDto.toEntity(): ReminderEntity {
    return ReminderEntity(
        id = id ?: java.util.UUID.randomUUID().toString(),
        title = title,
        description = description,
        priority = priority,
        category = category,
        isCompleted = isCompleted,
        isPendingSync = false,
        dueAt = this.dueAt
    )
}