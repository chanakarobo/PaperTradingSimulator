package com.example.papertradingsimulator.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.papertradingsimulator.data.repository.UserRepository
import kotlinx.coroutines.launch

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val isSaving: Boolean = false,
    val isRegistered: Boolean = false
) {
    val canSubmit: Boolean
        get() = firstName.isNotBlank() && lastName.isNotBlank() && !isSaving
}

class RegisterViewModel(private val userRepository: UserRepository) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onFirstNameChange(value: String) {
        uiState = uiState.copy(firstName = value.take(MAX_NAME_LENGTH))
    }

    fun onLastNameChange(value: String) {
        uiState = uiState.copy(lastName = value.take(MAX_NAME_LENGTH))
    }

    fun register() {
        if (!uiState.canSubmit) return
        // Set before launching so a double tap cannot create two users.
        uiState = uiState.copy(isSaving = true)
        viewModelScope.launch {
            userRepository.createUser(uiState.firstName, uiState.lastName)
            uiState = uiState.copy(isRegistered = true)
        }
    }

    private companion object {
        const val MAX_NAME_LENGTH = 50
    }
}
