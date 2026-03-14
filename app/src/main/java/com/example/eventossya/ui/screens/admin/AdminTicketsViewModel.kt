package com.example.eventossya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class AdminTicketsUiState {
    object Loading : AdminTicketsUiState()
    data class Content(val tickets: List<String>) : AdminTicketsUiState()
    object Empty : AdminTicketsUiState()
}

class AdminTicketsViewModel : ViewModel() {
    var uiState by mutableStateOf<AdminTicketsUiState>(AdminTicketsUiState.Loading)
        private set

    init {
        loadTickets()
    }

    fun loadTickets() {
        viewModelScope.launch {
            uiState = AdminTicketsUiState.Loading
            delay(1500)
            
            val dummyTickets = emptyList<String>() // Simular vacío
            
            uiState = if (dummyTickets.isEmpty()) AdminTicketsUiState.Empty else AdminTicketsUiState.Content(dummyTickets)
        }
    }
}
