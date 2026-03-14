package com.example.eventossya.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.eventossya.R
import com.example.eventossya.data.model.Event
import com.example.eventossya.ui.screens.scanner.ScannerScreen
import com.example.eventossya.ui.screens.tickets.TicketsScreen

sealed class AdminScreen(val route: String, val titleRes: Int, val icon: ImageVector) {
    object Home : AdminScreen("admin_home", R.string.nav_events, Icons.Default.Event)
    object Scanner : AdminScreen("admin_scanner", R.string.nav_scanner, Icons.Default.QrCodeScanner)
    object Tickets : AdminScreen("admin_tickets", R.string.nav_tickets, Icons.Default.ConfirmationNumber)
    object Profile : AdminScreen("admin_profile", R.string.nav_profile, Icons.Default.Person)
}

@Composable
fun AdminNavigation(
    userRole: String = "user",
    canCreateEvents: Boolean = false,
    onLogout: () -> Unit
) {
    var currentScreen by remember { mutableStateOf<AdminScreen>(AdminScreen.Home) }
    var eventToEdit by remember { mutableStateOf<Event?>(null) }
    var showCreateEvent by remember { mutableStateOf(false) }

    // Filtrar las pantallas según el rol
    val menuItems = remember(userRole) {
        val list = mutableListOf(AdminScreen.Home, AdminScreen.Tickets, AdminScreen.Profile)
        val normalizedRole = userRole.trim().lowercase()
        // Solo administradores y staff ven el escáner
        if (normalizedRole == "admin" || normalizedRole == "administrador" || normalizedRole == "staff") {
            list.add(1, AdminScreen.Scanner)
        }
        list
    }

    if (showCreateEvent || eventToEdit != null) {
        BackHandler { 
            showCreateEvent = false 
            eventToEdit = null
        }
        CreateEventScreen(
            eventToEdit = eventToEdit,
            onSuccess = { 
                showCreateEvent = false 
                eventToEdit = null
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    menuItems.forEach { screen ->
                        NavigationBarItem(
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            icon = { Icon(screen.icon, contentDescription = stringResource(screen.titleRes)) },
                            label = { Text(stringResource(screen.titleRes)) }
                        )
                    }
                }
            },
            floatingActionButton = {
                // Solo administradores pueden ver el botón flotante (+) para crear eventos
                if (currentScreen == AdminScreen.Home && canCreateEvents) {
                    FloatingActionButton(onClick = { showCreateEvent = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Crear Evento")
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                Crossfade(targetState = currentScreen, label = "main_nav") { screen ->
                    when (screen) {
                        is AdminScreen.Home -> AdminHomeScreen(
                            canCreateEvents = canCreateEvents,
                            onEditEvent = { eventToEdit = it }
                        )
                        is AdminScreen.Scanner -> ScannerScreen()
                        is AdminScreen.Tickets -> TicketsScreen()
                        is AdminScreen.Profile -> AdminProfileScreen(
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }
}
