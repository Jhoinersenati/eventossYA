package com.example.eventossya.ui.screens.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventossya.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onNameChange(value: String) { uiState = uiState.copy(name = value) }
    fun onEmailChange(value: String) { uiState = uiState.copy(email = value) }
    fun onPasswordChange(value: String) { uiState = uiState.copy(password = value) }

    fun register() {
        if (uiState.name.isBlank() || uiState.email.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            authRepository.registerWithEmail(uiState.name, uiState.email, uiState.password)
                .onSuccess {
                    uiState = uiState.copy(isLoading = false, isSuccess = true)
                }
                .onFailure { error ->
                    uiState = uiState.copy(isLoading = false, errorMessage = error.localizedMessage)
                }
        }
    }
}
