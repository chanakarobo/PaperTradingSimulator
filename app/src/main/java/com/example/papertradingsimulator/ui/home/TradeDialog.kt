package com.example.papertradingsimulator.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.papertradingsimulator.R
import com.example.papertradingsimulator.data.local.entity.TradeType
import com.example.papertradingsimulator.data.model.Wallet
import com.example.papertradingsimulator.domain.TradeError
import com.example.papertradingsimulator.domain.TradeResult
import com.example.papertradingsimulator.domain.TradingEngine
import com.example.papertradingsimulator.ui.common.util.formatBtc
import com.example.papertradingsimulator.ui.common.util.formatUsd
import com.example.papertradingsimulator.ui.theme.BuyGreen
import com.example.papertradingsimulator.ui.theme.SellRed
import java.math.BigDecimal

@Composable
fun TradeDialog(
    form: TradeForm,
    wallet: Wallet,
    livePrice: BigDecimal?,
    onAmountChange: (String) -> Unit,
    onMax: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val isBuy = form.type == TradeType.BUY
    val estimate = livePrice?.let { price ->
        form.amount.toBigDecimalOrNull()?.let { amount ->
            TradingEngine.execute(wallet, form.type, amount, price) as? TradeResult.Success
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (isBuy) R.string.buy_title else R.string.sell_title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    livePrice?.let { stringResource(R.string.market_price, formatUsd(it)) }
                        ?: stringResource(R.string.waiting_for_price)
                )
                Text(
                    stringResource(
                        R.string.available,
                        if (isBuy) formatUsd(wallet.usd) else "${formatBtc(wallet.btc)} BTC"
                    )
                )
                OutlinedTextField(
                    value = form.amount,
                    onValueChange = onAmountChange,
                    label = {
                        Text(
                            stringResource(
                                if (isBuy) R.string.amount_usd else R.string.amount_btc
                            )
                        )
                    },
                    singleLine = true,
                    isError = form.error != null,
                    supportingText = form.error?.let { error ->
                        { Text(stringResource(error.messageRes)) }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    trailingIcon = {
                        TextButton(onClick = onMax) { Text(stringResource(R.string.max)) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (estimate != null) {
                    Text(
                        stringResource(
                            R.string.you_receive,
                            if (isBuy) "${formatBtc(estimate.btcAmount)} BTC"
                            else formatUsd(estimate.usdAmount)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = livePrice != null && form.amount.isNotEmpty() && !form.isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBuy) BuyGreen else SellRed,
                    contentColor = Color.White
                )
            ) {
                Text(stringResource(if (isBuy) R.string.buy else R.string.sell))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

private val TradeError.messageRes: Int
    get() = when (this) {
        TradeError.INVALID_AMOUNT -> R.string.error_invalid_amount
        TradeError.INSUFFICIENT_FUNDS -> R.string.error_insufficient_funds
        TradeError.AMOUNT_TOO_SMALL -> R.string.error_amount_too_small
    }
