package com.empresa.androiddev.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.empresa.androiddev.ui.components.*
import com.empresa.androiddev.data.UserPreferences
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen(
    viewModel: ReminderListViewModel,
    userPreferences: UserPreferences,
    onDarkModeChange: (Boolean) -> Unit,
    onShowCompletedChange: (Boolean) -> Unit,
    onSortOrderChange: (String) -> Unit,
    onCrearRecordatorio: () -> Unit,
    onRecordatorioClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showPreferences by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Mis Recordatorios") },
                actions = {
                    TextButton(onClick = { showPreferences = true }) {
                        Text("Preferencias")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCrearRecordatorio) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Recordatorio")
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .padding(horizontal = 16.dp)
        if (showPreferences) {
            AlertDialog(
                onDismissRequest = { showPreferences = false },
                title = { Text("Preferencias") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tema oscuro")
                            Switch(
                                checked = userPreferences.isDarkMode,
                                onCheckedChange = onDarkModeChange
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mostrar completados")
                            Switch(
                                checked = userPreferences.showCompleted,
                                onCheckedChange = onShowCompletedChange
                            )
                        }

                        Text("Ordenar por")

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = userPreferences.sortOrder == "BY_DATE",
                                onClick = { onSortOrderChange("BY_DATE") },
                                label = { Text("Fecha") }
                            )
                            FilterChip(
                                selected = userPreferences.sortOrder == "BY_PRIORITY",
                                onClick = { onSortOrderChange("BY_PRIORITY") },
                                label = { Text("Prioridad") }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showPreferences = false }) {
                        Text("Cerrar")
                    }
                }
            )
        }
        when (val state = uiState) {
            is ReminderListUiState.Loading -> {
                LoadingState(modifier = contentModifier)
            }
            is ReminderListUiState.Empty -> {
                EmptyState(
                    onActionClick = onCrearRecordatorio,
                    modifier = contentModifier
                )
            }
            is ReminderListUiState.Success -> {
                LazyColumn(
                    modifier = contentModifier,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.reminders, key = { it.id }) { reminder ->
                        ReminderItem(
                            reminder = reminder,
                            onClick = { onRecordatorioClick(reminder.id) }
                        )
                    }
                }
            }
            is ReminderListUiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = { /* Reintento */ },
                    modifier = contentModifier
                )
            }
        }
    }
}