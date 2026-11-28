package com.example.papertradingsimulator.di

import android.content.Context
import com.example.papertradingsimulator.data.local.AppDatabase
import com.example.papertradingsimulator.data.remote.BinanceApi
import com.example.papertradingsimulator.data.remote.BinanceStream
import com.example.papertradingsimulator.data.repository.MarketRepository
import com.example.papertradingsimulator.data.repository.PortfolioRepository
import com.example.papertradingsimulator.data.repository.TransactionRepository
import com.example.papertradingsimulator.data.repository.UserRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val database by lazy { AppDatabase.create(context) }

    private val httpClient by lazy {
        OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS).build()
    }

    private val binanceApi by lazy {
        Retrofit.Builder()
            .baseUrl(REST_URL)
            .client(httpClient)
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(BinanceApi::class.java)
    }

    val userRepository by lazy { UserRepository(database.userDao()) }
    val transactionRepository by lazy { TransactionRepository(database.transactionDao()) }
    val portfolioRepository by lazy { PortfolioRepository(database.portfolioDao()) }
    val marketRepository by lazy {
        MarketRepository(binanceApi, BinanceStream(httpClient, STREAM_URL))
    }

    private companion object {
        const val REST_URL = "https://data-api.binance.vision/"
        const val STREAM_URL = "wss://data-stream.binance.vision/ws/btcusdt@kline_1m"
    }
}
