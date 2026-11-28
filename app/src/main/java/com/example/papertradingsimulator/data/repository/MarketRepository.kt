package com.example.papertradingsimulator.data.repository

import com.example.papertradingsimulator.data.model.Candle
import com.example.papertradingsimulator.data.model.ConnectionStatus
import com.example.papertradingsimulator.data.model.MarketData
import com.example.papertradingsimulator.data.remote.BinanceApi
import com.example.papertradingsimulator.data.remote.BinanceStream
import com.example.papertradingsimulator.data.remote.KlineParser
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.timeout
import kotlin.time.Duration.Companion.seconds

class MarketRepository(
    private val api: BinanceApi,
    private val stream: BinanceStream
) {
    @Volatile
    private var cachedCandles: List<Candle> = emptyList()

    @OptIn(FlowPreview::class)
    fun marketData(): Flow<MarketData> = flow {
        var retryDelay = MIN_RETRY_DELAY
        var status = ConnectionStatus.CONNECTING
        while (true) {
            emit(MarketData(cachedCandles, status))
            try {
                var candles = api.getKlines(SYMBOL, INTERVAL, CANDLE_LIMIT)
                    .map(KlineParser::fromRest)
                cachedCandles = candles
                emit(MarketData(candles, status))

                // A silent connection counts as lost: its price would be stale.
                stream.candles().timeout(STREAM_TIMEOUT).collect { update ->
                    candles = merge(candles, update, CANDLE_LIMIT)
                    cachedCandles = candles
                    retryDelay = MIN_RETRY_DELAY
                    emit(MarketData(candles, ConnectionStatus.LIVE))
                }
            } catch (e: Exception) {
                // Rethrows if the collector cancelled us; otherwise it is a network problem.
                currentCoroutineContext().ensureActive()
            }
            status = ConnectionStatus.RECONNECTING
            emit(MarketData(cachedCandles, status))
            delay(retryDelay)
            retryDelay = minOf(retryDelay * 2, MAX_RETRY_DELAY)
        }
    }

    companion object {
        private const val SYMBOL = "BTCUSDT"
        private const val INTERVAL = "1m"
        const val CANDLE_LIMIT = 100
        private val MIN_RETRY_DELAY = 1.seconds
        private val MAX_RETRY_DELAY = 10.seconds
        private val STREAM_TIMEOUT = 15.seconds

        fun merge(candles: List<Candle>, update: Candle, limit: Int): List<Candle> {
            val last = candles.lastOrNull() ?: return listOf(update)
            return when {
                update.openTime == last.openTime -> candles.dropLast(1) + update
                update.openTime > last.openTime -> (candles + update).takeLast(limit)
                else -> candles
            }
        }
    }
}
