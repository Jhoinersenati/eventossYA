package com.example.eventossya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventossya.data.model.Event

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(
    eventToEdit: Event? = null, // NUEVO: Parámetro opcional para editar
    onSuccess: () -> Unit,
    viewModel: CreateEventViewModel = viewModel()
) {
    val uiState = viewModel.uiState

    // NUEVO: Si recibimos un evento, cargarlo en el ViewModel al iniciar
    LaunchedEffect(eventToEdit) {
        eventToEdit?.let { viewModel.loadEventForEdit(it) }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onSuccess()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { 
                Text(if (eventToEdit == null) "Nuevo Evento" else "Editar Evento") 
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.saveEvent() }) {
                Icon(Icons.Default.Save, contentDescription = "Guardar")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = { viewModel.onTitleChange(it) },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { viewModel.onDescriptionChange(it) },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.venueName,
                    onValueChange = { viewModel.onVenueNameChange(it) },
                    label = { Text("Nombre del lugar") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.venueAddress,
                    onValueChange = { viewModel.onVenueAddressChange(it) },
                    label = { Text("Dirección del lugar") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("Tipos de Ticket", style = MaterialTheme.typography.titleMedium)
            }

            itemsIndexed(uiState.ticketTypes) { index, type ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(8.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = type.name,
                                onValueChange = { viewModel.updateTicketType(index, type.copy(name = it)) },
                                label = { Text("Nombre") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = type.price.toString(),
                                onValueChange = { viewModel.updateTicketType(index, type.copy(price = it.toDoubleOrNull() ?: 0.0)) },
                                label = { Text("Precio") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                TextButton(onClick = { viewModel.addTicketType() }) {
                    Icon(Icons.Default.Add, null)
                    Text("Agregar otro tipo de ticket")
                }
            }

            if (uiState.isLoading) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }

            uiState.errorMessage?.let { error ->
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
