package com.example.papertradingsimulator.data.model

import java.math.BigDecimal

enum class ConnectionStatus { CONNECTING, LIVE, RECONNECTING }

data class MarketData(
    val candles: List<Candle> = emptyList(),
    val status: ConnectionStatus = ConnectionStatus.CONNECTING
) {
    val livePrice: BigDecimal?
        get() = if (status == ConnectionStatus.LIVE) candles.lastOrNull()?.close else null
}
