package com.example.papertradingsimulator.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.papertradingsimulator.R
import com.example.papertradingsimulator.data.local.entity.TradeType
import com.example.papertradingsimulator.data.model.ConnectionStatus
import com.example.papertradingsimulator.data.model.MarketData
import com.example.papertradingsimulator.ui.AppViewModelProvider
import com.example.papertradingsimulator.ui.common.util.formatBtc
import com.example.papertradingsimulator.ui.common.util.formatDateTime
import com.example.papertradingsimulator.ui.common.util.formatUsd
import com.example.papertradingsimulator.ui.theme.BuyGreen
import com.example.papertradingsimulator.ui.theme.SellRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenHistory: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val completedTrade = viewModel.completedTrade
    LaunchedEffect(completedTrade) {
        if (completedTrade != null) {
            val message = context.getString(
                if (completedTrade.type == TradeType.BUY) R.string.bought else R.string.sold,
                formatBtc(completedTrade.btcAmount),
                formatUsd(completedTrade.price)
            )
            snackbarHostState.showSnackbar(message)
            viewModel.onTradeMessageShown()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    uiState.user?.let {
                        Text(stringResource(R.string.greeting, it.username))
                    }
                },
                actions = {
                    TextButton(onClick = onOpenHistory) { Text(stringResource(R.string.history)) }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val user = uiState.user ?: return@Scaffold
        val canTrade = uiState.market.livePrice != null

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Wallet details
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.total_value),
                        style = MaterialTheme.typography.labelLarge
                    )
                    val liveTotal = uiState.totalValue
                    val saved = uiState.savedPortfolio
                    Text(
                        text = (liveTotal ?: saved?.totalValue)?.let { formatUsd(it) } ?: "—",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    if (liveTotal == null && saved != null) {
                        Text(
                            text = stringResource(
                                R.string.last_known_value,
                                formatUsd(saved.btcPrice),
                                formatDateTime(saved.updatedAt)
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(stringResource(R.string.usd_balance, formatUsd(uiState.wallet.usd)))
                    Text(stringResource(R.string.btc_balance, formatBtc(uiState.wallet.btc)))
                    Text(
                        text = stringResource(R.string.user_id, user.id),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            PriceHeader(uiState.market)

            if (uiState.market.candles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(CHART_HEIGHT),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                CandlestickChart(
                    candles = uiState.market.candles,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(CHART_HEIGHT)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TradeButton(
                    text = stringResource(R.string.buy),
                    color = BuyGreen,
                    enabled = canTrade,
                    onClick = { viewModel.openTrade(TradeType.BUY) },
                    modifier = Modifier.weight(1f)
                )
                TradeButton(
                    text = stringResource(R.string.sell),
                    color = SellRed,
                    enabled = canTrade,
                    onClick = { viewModel.openTrade(TradeType.SELL) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    viewModel.tradeForm?.let { form ->
        TradeDialog(
            form = form,
            wallet = uiState.wallet,
            livePrice = uiState.market.livePrice,
            onAmountChange = viewModel::onAmountChange,
            onMax = viewModel::useMaxAmount,
            onConfirm = viewModel::confirmTrade,
            onDismiss = viewModel::closeTrade
        )
    }
}

private val CHART_HEIGHT = 300.dp

@Composable
private fun PriceHeader(market: MarketData) {
    Column {
        Text(
            text = stringResource(R.string.chart_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            // The last known price stays visible while reconnecting, labelled below.
            text = market.candles.lastOrNull()?.let { formatUsd(it.close) } ?: "—",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(
                when (market.status) {
                    ConnectionStatus.CONNECTING -> R.string.status_connecting
                    ConnectionStatus.LIVE -> R.string.status_live
                    ConnectionStatus.RECONNECTING -> R.string.status_reconnecting
                }
            ),
            color = when (market.status) {
                ConnectionStatus.LIVE -> BuyGreen
                else -> MaterialTheme.colorScheme.error
            },
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun TradeButton(
    text: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            // Faded, but still recognisably green or red.
            disabledContainerColor = color.copy(alpha = 0.4f),
            disabledContentColor = Color.White
        ),
        modifier = modifier.height(52.dp)
    ) {
        Text(text)
    }
}
