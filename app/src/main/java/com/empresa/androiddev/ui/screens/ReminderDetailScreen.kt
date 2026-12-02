package com.empresa.androiddev.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.empresa.androiddev.domain.Category
import com.empresa.androiddev.domain.Priority
import com.empresa.androiddev.domain.Reminder
import com.empresa.androiddev.domain.ReminderRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDetailScreen(
    reminderId: String,
    repository: ReminderRepository,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var reminder by remember { mutableStateOf<Reminder?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isEditing by remember { mutableStateOf(false) }

    var titleDraft by remember { mutableStateOf("") }
    var descriptionDraft by remember { mutableStateOf("") }
    var categoryDraft by remember { mutableStateOf<Category?>(null) }
    var priorityDraft by remember { mutableStateOf<Priority?>(null) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(reminderId) {
        val loadedReminder = repository.getReminderById(reminderId)
        reminder = loadedReminder
        titleDraft = loadedReminder?.title.orEmpty()
        descriptionDraft = loadedReminder?.description.orEmpty()
        categoryDraft = loadedReminder?.category
        priorityDraft = loadedReminder?.priority
        isLoading = false
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditing) "Editar Recordatorio" else "Detalle del Recordatorio")
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
                )
            } else if (reminder == null) {
                Text(
                    text = "No se encontró el recordatorio especificado.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                val currentReminder = reminder!!

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isEditing) {
                            OutlinedTextField(
                                value = titleDraft,
                                onValueChange = { titleDraft = it },
                                label = { Text("Título") },
                                supportingText = {
                                    if (titleDraft.trim().length < 4) {
                                        Text("El título debe tener al menos 4 caracteres")
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = currentReminder.title,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }

                        HorizontalDivider()

                        Text(
                            text = "Descripción",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (isEditing) {
                            OutlinedTextField(
                                value = descriptionDraft,
                                onValueChange = { descriptionDraft = it },
                                label = { Text("Descripción") },
                                supportingText = {
                                    if (descriptionDraft.length > 200) {
                                        Text("La descripción no debe superar los 200 caracteres")
                                    }
                                },
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = currentReminder.description
                                    .takeUnless { it.isNullOrBlank() }
                                    ?: "Sin descripción",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        HorizontalDivider()

                        Text(
                            text = "Categoría",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (isEditing) {
                            Category.entries.chunked(2).forEach { categories ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    categories.forEach { category ->
                                        FilterChip(
                                            selected = categoryDraft == category,
                                            onClick = { categoryDraft = category },
                                            label = { Text(category.displayName) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(currentReminder.category.displayName)
                        }

                        Text(
                            text = "Prioridad",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (isEditing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Priority.entries.forEach { priority ->
                                    FilterChip(
                                        selected = priorityDraft == priority,
                                        onClick = { priorityDraft = priority },
                                        label = { Text(priority.displayName) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Text(currentReminder.priority.displayName)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Estado")
                            Text(
                                if (currentReminder.isCompleted) "Completado" else "Pendiente"
                            )
                        }

                        if (isEditing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        titleDraft = currentReminder.title
                                        descriptionDraft =
                                            currentReminder.description.orEmpty()
                                        categoryDraft = currentReminder.category
                                        priorityDraft = currentReminder.priority
                                        isEditing = false
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancelar")
                                }

                                Button(
                                    onClick = {
                                        val category = categoryDraft
                                        val priority = priorityDraft

                                        if (
                                            titleDraft.trim().length >= 4 &&
                                            descriptionDraft.length <= 200 &&
                                            category != null &&
                                            priority != null
                                        ) {
                                            val updatedReminder = currentReminder.copy(
                                                title = titleDraft.trim(),
                                                description = descriptionDraft,
                                                category = category,
                                                priority = priority
                                            )

                                            coroutineScope.launch {
                                                repository.updateReminder(updatedReminder)
                                                reminder = updatedReminder
                                                isEditing = false
                                            }
                                        }
                                    },
                                    enabled = titleDraft.trim().length >= 4 &&
                                            descriptionDraft.length <= 200 &&
                                            categoryDraft != null &&
                                            priorityDraft != null,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Guardar cambios")
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    titleDraft = currentReminder.title
                                    descriptionDraft =
                                        currentReminder.description.orEmpty()
                                    categoryDraft = currentReminder.category
                                    priorityDraft = currentReminder.priority
                                    isEditing = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Editar")
                            }

                            OutlinedButton(
                                onClick = {
                                    val updatedReminder = currentReminder.copy(
                                        isCompleted = !currentReminder.isCompleted
                                    )

                                    coroutineScope.launch {
                                        repository.updateReminder(updatedReminder)
                                        reminder = updatedReminder
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (currentReminder.isCompleted) {
                                        "Marcar como pendiente"
                                    } else {
                                        "Marcar como completado"
                                    }
                                )
                            }

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        repository.deleteReminder(currentReminder)
                                        onVolver()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}