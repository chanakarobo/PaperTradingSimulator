package com.example.papertradingsimulator.domain

import com.example.papertradingsimulator.data.local.entity.TradeType
import com.example.papertradingsimulator.data.model.Wallet
import java.math.BigDecimal
import java.math.RoundingMode

enum class TradeError { INVALID_AMOUNT, INSUFFICIENT_FUNDS, AMOUNT_TOO_SMALL }

sealed interface TradeResult {
    data class Success(
        val type: TradeType,
        val btcAmount: BigDecimal,
        val usdAmount: BigDecimal,
        val price: BigDecimal,
        val walletAfter: Wallet
    ) : TradeResult

    data class Failure(val error: TradeError) : TradeResult
}

object TradingEngine {
    const val USD_DECIMALS = 2
    const val BTC_DECIMALS = 8

    fun execute(
        wallet: Wallet,
        type: TradeType,
        amount: BigDecimal,
        price: BigDecimal
    ): TradeResult {
        val maxDecimals = if (type == TradeType.BUY) USD_DECIMALS else BTC_DECIMALS
        if (amount.signum() <= 0 || price.signum() <= 0 ||
            amount.stripTrailingZeros().scale() > maxDecimals
        ) {
            return TradeResult.Failure(TradeError.INVALID_AMOUNT)
        }

        val available = if (type == TradeType.BUY) wallet.usd else wallet.btc
        if (amount > available) return TradeResult.Failure(TradeError.INSUFFICIENT_FUNDS)

        val btc: BigDecimal
        val usd: BigDecimal
        if (type == TradeType.BUY) {
            usd = amount
            btc = amount.divide(price, BTC_DECIMALS, RoundingMode.DOWN)
        } else {
            btc = amount
            usd = amount.multiply(price).setScale(USD_DECIMALS, RoundingMode.DOWN)
        }
        if (btc.signum() == 0 || usd.signum() == 0) {
            return TradeResult.Failure(TradeError.AMOUNT_TOO_SMALL)
        }

        val walletAfter = if (type == TradeType.BUY) {
            Wallet(usd = wallet.usd - usd, btc = wallet.btc + btc)
        } else {
            Wallet(usd = wallet.usd + usd, btc = wallet.btc - btc)
        }
        return TradeResult.Success(type, btc, usd, price, walletAfter)
    }
}
