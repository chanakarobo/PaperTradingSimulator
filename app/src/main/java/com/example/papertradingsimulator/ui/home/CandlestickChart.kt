package com.example.papertradingsimulator.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.papertradingsimulator.data.model.Candle
import com.example.papertradingsimulator.ui.theme.BuyGreen
import com.example.papertradingsimulator.ui.theme.SellRed
import com.patrykandpatrick.vico.compose.cartesian.AutoScrollCondition
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.Scroll
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.candlestickSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.CandlestickCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.absolute
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberCandlestickCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val MILLIS_PER_MINUTE = 60_000L
private const val PRICE_LABELS = 5

private val PriceRange = object : CartesianLayerRangeProvider {
    override fun getMinY(minY: Double, maxY: Double, extraStore: ExtraStore) =
        minY - padding(minY, maxY)

    override fun getMaxY(minY: Double, maxY: Double, extraStore: ExtraStore) =
        maxY + padding(minY, maxY)

    private fun padding(minY: Double, maxY: Double) = ((maxY - minY) * 0.05).coerceAtLeast(1.0)
}

@Composable
fun CandlestickChart(candles: List<Candle>, modifier: Modifier = Modifier) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(candles) {
        if (candles.isEmpty()) return@LaunchedEffect
        modelProducer.runTransaction {
            candlestickSeries(
                x = candles.map { it.openTime / MILLIS_PER_MINUTE },
                opening = candles.map { it.open },
                closing = candles.map { it.close },
                low = candles.map { it.low },
                high = candles.map { it.high }
            )
        }
    }

    val timeFormatter = remember {
        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        CartesianValueFormatter { _, value, _ ->
            format.format(Date(value.toLong() * MILLIS_PER_MINUTE))
        }
    }

    ProvideVicoTheme(rememberM3VicoTheme()) {
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberCandlestickCartesianLayer(
                    candleProvider = CandlestickCartesianLayer.CandleProvider.absolute(
                        bullish = candleStyle(BuyGreen),
                        neutral = candleStyle(Color.Gray),
                        bearish = candleStyle(SellRed)
                    ),
                    rangeProvider = PriceRange
                ),
                endAxis = VerticalAxis.rememberEnd(
                    valueFormatter = remember {
                        CartesianValueFormatter.decimal(decimalCount = 0)
                    },
                    itemPlacer = remember { VerticalAxis.ItemPlacer.count({ PRICE_LABELS }) }
                ),
                bottomAxis = HorizontalAxis.rememberBottom(
                    valueFormatter = timeFormatter,
                    guideline = null
                )
            ),
            modelProducer = modelProducer,
            modifier = modifier,

            scrollState = rememberVicoScrollState(
                initialScroll = Scroll.Absolute.End,
                autoScrollCondition = AutoScrollCondition.OnModelGrowth
            ),
            animationSpec = null
        )
    }
}

@Composable
private fun candleStyle(color: Color) = CandlestickCartesianLayer.Candle(
    body = rememberLineComponent(fill = Fill(color), thickness = 6.dp)
)
