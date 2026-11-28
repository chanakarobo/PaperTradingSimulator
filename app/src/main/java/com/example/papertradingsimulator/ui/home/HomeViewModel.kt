package com.example.papertradingsimulator.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.papertradingsimulator.data.local.entity.PortfolioEntity
import com.example.papertradingsimulator.data.local.entity.TradeType
import com.example.papertradingsimulator.data.local.entity.UserEntity
import com.example.papertradingsimulator.data.model.MarketData
import com.example.papertradingsimulator.data.model.Wallet
import com.example.papertradingsimulator.data.repository.MarketRepository
import com.example.papertradingsimulator.data.repository.PortfolioRepository
import com.example.papertradingsimulator.data.repository.TransactionRepository
import com.example.papertradingsimulator.data.repository.UserRepository
import com.example.papertradingsimulator.domain.TradeError
import com.example.papertradingsimulator.domain.TradeResult
import com.example.papertradingsimulator.domain.TradingEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class HomeUiState(
    val user: UserEntity? = null,
    val wallet: Wallet = Wallet.STARTING,
    val market: MarketData = MarketData(),

    val savedPortfolio: PortfolioEntity? = null
) {

    val totalValue: BigDecimal?
        get() = market.livePrice?.let { wallet.usd + wallet.btc * it }
}

data class TradeForm(
    val type: TradeType,
    val amount: String = "",
    val error: TradeError? = null,
    val isSubmitting: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    userRepository: UserRepository,
    private val transactionRepository: TransactionRepository,
    marketRepository: MarketRepository,
    private val portfolioRepository: PortfolioRepository
) : ViewModel() {

    private val user = userRepository.observeUser().filterNotNull()

    private val account = user.flatMapLatest { user ->
        transactionRepository.observeTransactions(user.id)
            .map { user to Wallet.from(it) }
    }

    private val liveState =
        combine(account, marketRepository.marketData()) { (user, wallet), market ->
            HomeUiState(user, wallet, market)
        }.onEach(::savePortfolio)

    private val savedPortfolio = user.flatMapLatest {
        portfolioRepository.observePortfolio(it.id)
    }

    val uiState: StateFlow<HomeUiState> =
        // Combined after saving, so a database update cannot trigger another save.
        combine(liveState, savedPortfolio) { state, saved ->
            state.copy(savedPortfolio = saved)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    var tradeForm by mutableStateOf<TradeForm?>(null)
        private set

    var completedTrade by mutableStateOf<TradeResult.Success?>(null)
        private set

    fun openTrade(type: TradeType) {
        tradeForm = TradeForm(type)
    }

    fun closeTrade() {
        if (tradeForm?.isSubmitting != true) tradeForm = null
    }

    fun onAmountChange(value: String) {
        val form = tradeForm ?: return
        val normalized = value.replace(',', '.')
        if (normalized.length <= MAX_INPUT_LENGTH && AMOUNT_PATTERN.matches(normalized)) {
            tradeForm = form.copy(amount = normalized, error = null)
        }
    }

    fun useMaxAmount() {
        val form = tradeForm ?: return
        val wallet = uiState.value.wallet
        val max = if (form.type == TradeType.BUY) wallet.usd else wallet.btc
        tradeForm = form.copy(amount = max.stripTrailingZeros().toPlainString(), error = null)
    }

    fun confirmTrade() {
        val form = tradeForm ?: return
        if (form.isSubmitting) return
        val state = uiState.value
        val user = state.user ?: return
        val price = state.market.livePrice ?: return
        val amount = form.amount.toBigDecimalOrNull()
        if (amount == null) {
            tradeForm = form.copy(error = TradeError.INVALID_AMOUNT)
            return
        }

        tradeForm = form.copy(isSubmitting = true)
        viewModelScope.launch {
            when (val result =
                transactionRepository.executeTrade(user.id, form.type, amount, price)) {
                is TradeResult.Success -> {
                    tradeForm = null
                    completedTrade = result
                }

                is TradeResult.Failure -> tradeForm = form.copy(error = result.error)
            }
        }
    }

    fun onTradeMessageShown() {
        completedTrade = null
    }

    private suspend fun savePortfolio(state: HomeUiState) {
        val user = state.user ?: return
        val price = state.market.livePrice ?: return
        val total = state.totalValue ?: return
        portfolioRepository.savePortfolio(user.id, total, price)
    }

    private companion object {
        const val MAX_INPUT_LENGTH = 18
        val AMOUNT_PATTERN =
            Regex("""\d*(\.\d{0,${TradingEngine.BTC_DECIMALS}})?""")
    }
}
