package com.example.papertradingsimulator.data.model

import com.example.papertradingsimulator.data.local.entity.TransactionEntity
import java.math.BigDecimal

data class Wallet(
    val usd: BigDecimal,
    val btc: BigDecimal
) {
    companion object {
        val STARTING = Wallet(usd = BigDecimal("10000"), btc = BigDecimal.ZERO)

        fun from(transactions: List<TransactionEntity>): Wallet {
            val latest = transactions.firstOrNull() ?: return STARTING
            return Wallet(usd = latest.usdBalanceAfter, btc = latest.btcBalanceAfter)
        }
    }
}
