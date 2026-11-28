package com.example.papertradingsimulator.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.papertradingsimulator.data.repository.UserRepository
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val password: String = "",
    val isSaving: Boolean = false,
    val isRegistered: Boolean = false
) {
    val canSubmit: Boolean
        get() = username.length >= MIN_USERNAME_LENGTH &&
            password.isNotEmpty() &&
            !isSaving

    companion object {
        const val MIN_USERNAME_LENGTH = 3
        const val MAX_USERNAME_LENGTH = 30
    }
}

class RegisterViewModel(private val userRepository: UserRepository) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onUsernameChange(value: String) {
        // No spaces in usernames.
        uiState = uiState.copy(
            username = value.filterNot { it.isWhitespace() }
                .take(RegisterUiState.MAX_USERNAME_LENGTH)
        )
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value)
    }

    fun register() {
        if (!uiState.canSubmit) return
        // Set before launching so a double tap cannot create two users.
        uiState = uiState.copy(isSaving = true)
        viewModelScope.launch {
            userRepository.register(uiState.username, uiState.password)
            uiState = uiState.copy(isRegistered = true)
        }
    }
}
