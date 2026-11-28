package com.example.papertradingsimulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.papertradingsimulator.ui.navigation.AppNavHost
import com.example.papertradingsimulator.ui.theme.PaperTradingSimulatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PaperTradingSimulatorTheme {
                AppNavHost()
            }
        }
    }
}
