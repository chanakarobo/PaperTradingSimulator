package com.example.papertradingsimulator.data.repository

import com.example.papertradingsimulator.data.local.dao.TransactionDao
import com.example.papertradingsimulator.data.local.entity.TradeType
import com.example.papertradingsimulator.data.local.entity.TransactionEntity
import com.example.papertradingsimulator.data.model.Wallet
import com.example.papertradingsimulator.domain.TradeResult
import com.example.papertradingsimulator.domain.TradingEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.math.BigDecimal

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private val tradeMutex = Mutex()

    fun observeTransactions(userId: String): Flow<List<TransactionEntity>> =
        transactionDao.observeByUser(userId)

    suspend fun executeTrade(
        userId: String,
        type: TradeType,
        amount: BigDecimal,
        price: BigDecimal
    ): TradeResult = tradeMutex.withLock {
        val latest = transactionDao.getLatest(userId)
        val wallet = Wallet.from(listOfNotNull(latest))
        val result = TradingEngine.execute(wallet, type, amount, price)
        if (result is TradeResult.Success) {
            transactionDao.insert(
                TransactionEntity(
                    userId = userId,
                    type = result.type,
                    btcAmount = result.btcAmount,
                    price = result.price,
                    usdAmount = result.usdAmount,
                    usdBalanceAfter = result.walletAfter.usd,
                    btcBalanceAfter = result.walletAfter.btc,
                    timestamp = clock()
                )
            )
        }
        result
    }
}
