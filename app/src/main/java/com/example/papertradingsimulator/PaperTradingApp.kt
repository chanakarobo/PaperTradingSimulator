package com.example.papertradingsimulator

import android.app.Application
import com.example.papertradingsimulator.di.AppContainer

class PaperTradingApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
