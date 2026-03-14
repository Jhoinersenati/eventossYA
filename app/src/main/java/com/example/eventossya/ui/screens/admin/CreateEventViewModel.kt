package com.example.eventossya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventossya.data.model.Event
import com.example.eventossya.data.model.TicketType
import com.example.eventossya.data.repository.EventRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.util.Date

data class CreateEventUiState(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val venueName: String = "",
    val venueAddress: String = "",
    val ticketTypes: List<TicketType> = listOf(TicketType(name = "General", price = 10.0, capacity = 100)),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class CreateEventViewModel(
    private val eventRepository: EventRepository = EventRepository()
) : ViewModel() {

    var uiState by mutableStateOf(CreateEventUiState())
        private set

    // NUEVO: Función para precargar datos de un evento existente
    fun loadEventForEdit(event: Event) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            val types = eventRepository.getTicketTypes(event.id).getOrDefault(emptyList())
            uiState = uiState.copy(
                id = event.id,
                title = event.title,
                description = event.description,
                venueName = event.venueName,
                venueAddress = event.venueAddress,
                ticketTypes = if (types.isEmpty()) uiState.ticketTypes else types,
                isLoading = false
            )
        }
    }

    fun onTitleChange(value: String) { uiState = uiState.copy(title = value) }
    fun onDescriptionChange(value: String) { uiState = uiState.copy(description = value) }
    fun onVenueNameChange(value: String) { uiState = uiState.copy(venueName = value) }
    fun onVenueAddressChange(value: String) { uiState = uiState.copy(venueAddress = value) }

    fun addTicketType() {
        uiState = uiState.copy(ticketTypes = uiState.ticketTypes + TicketType())
    }

    fun updateTicketType(index: Int, updatedType: TicketType) {
        val newList = uiState.ticketTypes.toMutableList()
        newList[index] = updatedType
        uiState = uiState.copy(ticketTypes = newList)
    }

    fun saveEvent() {
        if (uiState.title.isBlank() || uiState.venueName.isBlank()) {
            uiState = uiState.copy(errorMessage = "Título y lugar obligatorios")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val event = Event(
                id = uiState.id, // Si tiene ID, Firestore sobreescribirá (Update)
                title = uiState.title,
                description = uiState.description,
                venueName = uiState.venueName,
                venueAddress = uiState.venueAddress,
                startAt = Timestamp(Date())
            )

            // Usamos createEvent que ya maneja set() (sirve para Crear y Actualizar en Firestore)
            eventRepository.createEvent(event, uiState.ticketTypes)
                .onSuccess {
                    uiState = uiState.copy(isLoading = false, isSuccess = true)
                }
                .onFailure { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.localizedMessage)
                }
        }
    }
}
