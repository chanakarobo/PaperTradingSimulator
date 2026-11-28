package com.example.papertradingsimulator.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.papertradingsimulator.data.repository.UserRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

enum class SplashDestination { REGISTER, LOGIN }

class SplashViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val registered = async { userRepository.isRegistered() }
            delay(SPLASH_DURATION_MS.milliseconds)
            _destination.value =
                if (registered.await()) SplashDestination.LOGIN else SplashDestination.REGISTER
        }
    }

    private companion object {
        const val SPLASH_DURATION_MS = 1500L
    }
}
