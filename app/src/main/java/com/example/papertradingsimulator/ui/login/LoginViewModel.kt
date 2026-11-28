package com.example.papertradingsimulator.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.papertradingsimulator.data.repository.UserRepository
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isChecking: Boolean = false,
    val hasError: Boolean = false,
    val isLoggedIn: Boolean = false
) {
    val canSubmit: Boolean
        get() = username.isNotBlank() && password.isNotEmpty() && !isChecking
}

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onUsernameChange(value: String) {
        uiState = uiState.copy(username = value, hasError = false)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, hasError = false)
    }

    fun login() {
        if (!uiState.canSubmit) return
        val username = uiState.username
        val password = uiState.password
        uiState = uiState.copy(isChecking = true, hasError = false)
        viewModelScope.launch {
            val success = userRepository.login(username, password)
            uiState = uiState.copy(isChecking = false, isLoggedIn = success, hasError = !success)
        }
    }
}
