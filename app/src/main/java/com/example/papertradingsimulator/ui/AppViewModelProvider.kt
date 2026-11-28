package com.example.papertradingsimulator.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.papertradingsimulator.PaperTradingApp
import com.example.papertradingsimulator.ui.history.HistoryViewModel
import com.example.papertradingsimulator.ui.home.HomeViewModel
import com.example.papertradingsimulator.ui.login.LoginViewModel
import com.example.papertradingsimulator.ui.register.RegisterViewModel
import com.example.papertradingsimulator.ui.splash.SplashViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { SplashViewModel(container().userRepository) }
        initializer { RegisterViewModel(container().userRepository) }
        initializer { LoginViewModel(container().userRepository) }
        initializer {
            HomeViewModel(
                container().userRepository,
                container().transactionRepository,
                container().marketRepository,
                container().portfolioRepository

            )
        }
        initializer {
            HistoryViewModel(container().userRepository, container().transactionRepository)
        }
    }

    private fun CreationExtras.container() =
        (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PaperTradingApp)
            .container
}
