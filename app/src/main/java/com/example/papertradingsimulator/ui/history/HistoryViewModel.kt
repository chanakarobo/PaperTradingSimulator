package com.example.papertradingsimulator.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.papertradingsimulator.data.local.entity.TransactionEntity
import com.example.papertradingsimulator.data.repository.TransactionRepository
import com.example.papertradingsimulator.data.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    userRepository: UserRepository,
    transactionRepository: TransactionRepository
) : ViewModel() {

    val transactions: StateFlow<List<TransactionEntity>?> = userRepository.observeUser()
        .filterNotNull()
        .flatMapLatest { transactionRepository.observeTransactions(it.id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )
}
