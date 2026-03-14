package com.example.eventossya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventossya.data.model.Event
import com.example.eventossya.data.model.TicketType
import com.example.eventossya.data.repository.EventRepository
import com.example.eventossya.data.repository.OrderRepository
import kotlinx.coroutines.launch

sealed class AdminHomeUiState {
    object Loading : AdminHomeUiState()
    data class Content(val events: List<Event>, val filteredEvents: List<Event>) : AdminHomeUiState()
    object Empty : AdminHomeUiState()
}

class AdminHomeViewModel(
    private val eventRepository: EventRepository = EventRepository(),
    private val orderRepository: OrderRepository = OrderRepository()
) : ViewModel() {
    var uiState by mutableStateOf<AdminHomeUiState>(AdminHomeUiState.Loading)
        private set

    private var allEvents: List<Event> = emptyList()
    var searchQuery by mutableStateOf("")
        private set

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            uiState = AdminHomeUiState.Loading
            eventRepository.getEvents()
                .onSuccess { events ->
                    allEvents = events
                    applyFilter()
                }
                .onFailure {
                    uiState = AdminHomeUiState.Empty
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilter()
    }

    private fun applyFilter() {
        if (allEvents.isEmpty()) {
            uiState = AdminHomeUiState.Empty
            return
        }
        val filtered = if (searchQuery.isBlank()) {
            allEvents
        } else {
            allEvents.filter { 
                it.title.contains(searchQuery, ignoreCase = true) || 
                it.venueName.contains(searchQuery, ignoreCase = true) 
            }
        }
        uiState = AdminHomeUiState.Content(allEvents, filtered)
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.deleteEvent(eventId).onSuccess { loadEvents() }
        }
    }

    // AUTOMATIZACIÓN: Generar ticket para el admin actual
    fun autoGenerateTicket(event: Event) {
        viewModelScope.launch {
            // Creamos un ticket tipo "Cortesia" automáticamente
            val dummyType = TicketType(name = "Cortesía Admin", price = 0.0)
            orderRepository.createOrderAndTicket(event, dummyType)
        }
    }
}
