package com.example.eventossya.ui.screens.tickets

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventossya.data.model.Ticket
import com.example.eventossya.data.model.TicketStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(
    viewModel: TicketsViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState = viewModel.uiState

    // RECARGA AUTOMÁTICA: Refrescar tickets cada vez que se abre la pestaña
    LaunchedEffect(Unit) {
        viewModel.loadTickets()
    }

    // Lanzar URL de Google Wallet cuando esté disponible
    LaunchedEffect(uiState.walletUrl) {
        uiState.walletUrl?.let { url ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            viewModel.clearWalletUrl()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Mis Tickets") })
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.tickets.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tienes tickets todavía", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.tickets) { ticket ->
                    TicketItem(
                        ticket = ticket,
                        onSaveToWallet = { viewModel.onSaveToWallet(ticket.id) }
                    )
                }
            }
        }

        uiState.errorMessage?.let { error ->
            AlertDialog(
                onDismissRequest = { viewModel.clearErrorMessage() },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearErrorMessage() }) { Text("OK") }
                },
                title = { Text("Error") },
                text = { Text(error) }
            )
        }
    }
}

@Composable
fun TicketItem(
    ticket: Ticket,
    onSaveToWallet: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = ticket.eventTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = ticket.ticketTypeName,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(32.dp))
            }

            Spacer(Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = ticket.status)
                
                Button(
                    onClick = onSaveToWallet,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Google Wallet", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: TicketStatus) {
    val color = when (status) {
        TicketStatus.ISSUED -> Color(0xFF4CAF50)
        TicketStatus.USED -> Color.Gray
        TicketStatus.REFUNDED -> MaterialTheme.colorScheme.error
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.extraSmall,
        border = androidx.compose.foundation.BorderStroke(1.dp, color)
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
