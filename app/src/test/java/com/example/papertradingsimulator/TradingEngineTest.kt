package com.example.papertradingsimulator

import com.example.papertradingsimulator.data.local.entity.TradeType
import com.example.papertradingsimulator.data.model.Wallet
import com.example.papertradingsimulator.domain.TradeError
import com.example.papertradingsimulator.domain.TradeResult
import com.example.papertradingsimulator.domain.TradingEngine
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class TradingEngineTest {

    private val price = BigDecimal("50000")

    private fun trade(wallet: Wallet, type: TradeType, amount: String) =
        TradingEngine.execute(wallet, type, BigDecimal(amount), price)

    private fun assertAmount(expected: String, actual: BigDecimal) =
        assertEquals("expected $expected but was $actual", 0, BigDecimal(expected).compareTo(actual))

    private fun assertError(expected: TradeError, result: TradeResult) =
        assertEquals(TradeResult.Failure(expected), result)

    @Test
    fun buyThenSellMovesMoneyBetweenWallets() {
        val bought = trade(Wallet.STARTING, TradeType.BUY, "1000") as TradeResult.Success
        assertAmount("9000", bought.walletAfter.usd)
        assertAmount("0.02", bought.walletAfter.btc)

        val sold = trade(bought.walletAfter, TradeType.SELL, "0.01") as TradeResult.Success
        assertAmount("9500", sold.walletAfter.usd)
        assertAmount("0.01", sold.walletAfter.btc)
    }

    @Test
    fun canSpendTheWholeBalance() {
        val result = trade(Wallet.STARTING, TradeType.BUY, "10000") as TradeResult.Success
        assertAmount("0", result.walletAfter.usd)
        assertAmount("0.2", result.walletAfter.btc)
    }

    @Test
    fun rejectsMoreThanTheBalance() {
        assertError(
            TradeError.INSUFFICIENT_FUNDS,
            trade(Wallet.STARTING, TradeType.BUY, "10000.01")
        )
        assertError(
            TradeError.INSUFFICIENT_FUNDS,
            trade(Wallet.STARTING, TradeType.SELL, "0.00000001")
        )
    }

    @Test
    fun rejectsZeroNegativeAndTooManyDecimals() {
        assertError(TradeError.INVALID_AMOUNT, trade(Wallet.STARTING, TradeType.BUY, "0"))
        assertError(TradeError.INVALID_AMOUNT, trade(Wallet.STARTING, TradeType.BUY, "-5"))
        assertError(TradeError.INVALID_AMOUNT, trade(Wallet.STARTING, TradeType.BUY, "1.001"))
    }

    @Test
    fun rejectsTradesThatWouldReceiveNothing() {
        val wallet = Wallet(usd = BigDecimal.ZERO, btc = BigDecimal("1"))
        assertError(TradeError.AMOUNT_TOO_SMALL, trade(wallet, TradeType.SELL, "0.00000001"))
    }

    @Test
    fun roundsReceivedBtcDown() {
        val result = TradingEngine.execute(
            Wallet.STARTING, TradeType.BUY, BigDecimal("100"), BigDecimal("30000")
        ) as TradeResult.Success
        assertAmount("0.00333333", result.btcAmount)
    }
}
