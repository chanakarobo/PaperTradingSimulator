package com.example.papertradingsimulator.ui.common.util

import com.example.papertradingsimulator.domain.TradingEngine
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

fun formatUsd(value: BigDecimal): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(value)

fun formatDateTime(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMillis))

fun formatBtc(value: BigDecimal): String =
    value.setScale(TradingEngine.BTC_DECIMALS, RoundingMode.DOWN).toPlainString()
