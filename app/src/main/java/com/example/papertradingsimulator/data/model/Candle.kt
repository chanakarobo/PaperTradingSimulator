package com.example.papertradingsimulator.data.model

import java.math.BigDecimal

data class Candle(
    val openTime: Long,
    val open: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val close: BigDecimal
)
