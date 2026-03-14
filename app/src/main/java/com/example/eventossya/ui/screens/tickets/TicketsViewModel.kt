package com.example.eventossya.ui.screens.tickets

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventossya.data.model.Ticket
import com.example.eventossya.data.repository.TicketRepository
import com.example.eventossya.domain.GetWalletSaveUrlUseCase
import kotlinx.coroutines.launch

data class TicketsUiState(
    val tickets: List<Ticket> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val walletUrl: String? = null
)

class TicketsViewModel(
    private val ticketRepository: TicketRepository = TicketRepository(),
    private val getWalletSaveUrlUseCase: GetWalletSaveUrlUseCase = GetWalletSaveUrlUseCase()
) : ViewModel() {

    var uiState by mutableStateOf(TicketsUiState())
        private set

    init {
        loadTickets()
    }

    fun loadTickets() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            ticketRepository.getTicketsForUser()
                .onSuccess { tickets ->
                    uiState = uiState.copy(tickets = tickets, isLoading = false)
                }
                .onFailure { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.localizedMessage)
                }
        }
    }

    fun onSaveToWallet(ticketId: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            getWalletSaveUrlUseCase(ticketId)
                .onSuccess { url ->
                    uiState = uiState.copy(walletUrl = url, isLoading = false)
                }
                .onFailure { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.localizedMessage)
                }
        }
    }

    fun clearWalletUrl() {
        uiState = uiState.copy(walletUrl = null)
    }

    fun clearErrorMessage() {
        uiState = uiState.copy(errorMessage = null)
    }
}
