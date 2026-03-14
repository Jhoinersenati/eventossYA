package com.example.eventossya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventossya.data.model.Event

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    canCreateEvents: Boolean,
    onEditEvent: (Event) -> Unit,
    viewModel: AdminHomeViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadEvents() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Título dinámico según el rol
        Text(
            text = if (canCreateEvents) "Panel de Administrador" else "Eventos Disponibles", 
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            label = { Text("Buscar eventos...") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = viewModel.uiState) {
            is AdminHomeUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            is AdminHomeUiState.Empty -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Sin eventos") }
            is AdminHomeUiState.Content -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.filteredEvents) { event ->
                        AdminEventItem(
                            event = event,
                            isAdmin = canCreateEvents, // Pasamos el permiso de administrador
                            onEdit = { onEditEvent(event) },
                            onDelete = { viewModel.deleteEvent(event.id) },
                            onAutoTicket = { viewModel.autoGenerateTicket(event) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminEventItem(
    event: Event, 
    isAdmin: Boolean, 
    onEdit: () -> Unit, 
    onDelete: () -> Unit, 
    onAutoTicket: () -> Unit
) {
    var showConfirmDelete by remember { mutableStateOf(false) }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("Eliminar Evento") },
            text = { Text("¿Seguro que quieres borrar '${event.title}'?") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showConfirmDelete = false }) { Text("Borrar", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) { Text("Cancelar") }
            }
        )
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.titleLarge)
                Text(event.venueName, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            
            // Si es administrador, mostramos botones de editar y borrar
            if (isAdmin) {
                // BOTÓN MÁGICO: Generar ticket automático
                val context = androidx.compose.ui.platform.LocalContext.current
                IconButton(onClick = {
                    onAutoTicket()
                    android.widget.Toast.makeText(context, "¡Ticket generado! Revisa la pestaña Tickets", android.widget.Toast.LENGTH_SHORT).show()
                }) { 
                    Icon(Icons.Default.ConfirmationNumber, "Auto Ticket", tint = MaterialTheme.colorScheme.primary) 
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar") }
                IconButton(onClick = { showConfirmDelete = true }) { Icon(Icons.Default.Delete, "Eliminar", tint = Color.Red) }
            } else {
                // Si es usuario normal, solo mostramos el icono de ticket (o podrías no mostrar nada)
                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
