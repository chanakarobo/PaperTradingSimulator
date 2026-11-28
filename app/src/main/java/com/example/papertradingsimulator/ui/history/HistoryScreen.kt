package com.example.papertradingsimulator.ui.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.papertradingsimulator.R
import com.example.papertradingsimulator.data.local.entity.TradeType
import com.example.papertradingsimulator.data.local.entity.TransactionEntity
import com.example.papertradingsimulator.ui.AppViewModelProvider
import com.example.papertradingsimulator.ui.common.util.formatBtc
import com.example.papertradingsimulator.ui.common.util.formatDateTime
import com.example.papertradingsimulator.ui.common.util.formatUsd
import com.example.papertradingsimulator.ui.theme.BuyGreen
import com.example.papertradingsimulator.ui.theme.SellRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.transaction_history)) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
                }
            )
        }
    ) { innerPadding ->
        val list = transactions ?: return@Scaffold
        if (list.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.no_transactions))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = innerPadding
            ) {
                items(list, key = { it.id }) {
                    TransactionRow(it)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(transaction: TransactionEntity) {
    val isBuy = transaction.type == TradeType.BUY
    val time = formatDateTime(transaction.timestamp)

    ListItem(
        overlineContent = {
            Text(
                text = stringResource(if (isBuy) R.string.buy else R.string.sell),
                color = if (isBuy) BuyGreen else SellRed,
                fontWeight = FontWeight.Bold
            )
        },
        headlineContent = { Text("${formatBtc(transaction.btcAmount)} BTC") },
        supportingContent = {
            Text("@ ${formatUsd(transaction.price)}\n$time")
        },
        trailingContent = {
            // A buy spends USD; a sell receives it.
            Text((if (isBuy) "−" else "+") + formatUsd(transaction.usdAmount))
        }
    )
}
