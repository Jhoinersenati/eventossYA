package com.example.eventossya.ui.screens.scanner

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventossya.domain.ScanTicketUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ScannerUiState(
    val isLoading: Boolean = false,
    val scanResult: String? = null,
    val errorMessage: String? = null,
    val isScanningEnabled: Boolean = true
)

class ScannerViewModel(
    private val scanTicketUseCase: ScanTicketUseCase = ScanTicketUseCase()
) : ViewModel() {

    var uiState by mutableStateOf(ScannerUiState())
        private set

    fun onCodeScanned(code: String) {
        if (!uiState.isScanningEnabled || uiState.isLoading) return

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, isScanningEnabled = false)
            scanTicketUseCase(code)
                .onSuccess { message ->
                    uiState = uiState.copy(scanResult = message, isLoading = false)
                    delay(3000) // Mostrar resultado por 3 segundos antes de permitir escaneo de nuevo
                    resetScan()
                }
                .onFailure { error ->
                    uiState = uiState.copy(errorMessage = error.localizedMessage, isLoading = false)
                    delay(3000)
                    resetScan()
                }
        }
    }

    private fun resetScan() {
        uiState = uiState.copy(
            scanResult = null,
            errorMessage = null,
            isScanningEnabled = true
        )
    }
}
