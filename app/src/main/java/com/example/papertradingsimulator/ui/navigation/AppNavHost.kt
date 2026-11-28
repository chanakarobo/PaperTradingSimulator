package com.example.papertradingsimulator.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.papertradingsimulator.ui.history.HistoryScreen
import com.example.papertradingsimulator.ui.home.HomeScreen
import com.example.papertradingsimulator.ui.register.RegisterScreen
import com.example.papertradingsimulator.ui.splash.SplashDestination
import com.example.papertradingsimulator.ui.splash.SplashScreen
import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object RegisterRoute

@Serializable
data object HomeRoute

@Serializable
data object HistoryRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashScreen(
                onNavigate = { destination ->
                    val route: Any = when (destination) {
                        SplashDestination.REGISTER -> RegisterRoute
                        SplashDestination.HOME -> HomeRoute
                    }
                    // Remove the splash so Back does not return to it.
                    navController.navigate(route) {
                        popUpTo<SplashRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<RegisterRoute> {
            RegisterScreen(
                onRegistered = {
                    navController.navigate(HomeRoute) {
                        popUpTo<RegisterRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<HomeRoute> {
            HomeScreen(
                onOpenHistory = {
                    navController.navigate(HistoryRoute) { launchSingleTop = true }
                }
            )
        }
        composable<HistoryRoute> {
            HistoryScreen(
                // popBackStack to Home, so a double tap cannot empty the back stack.
                onBack = { navController.popBackStack(HomeRoute, inclusive = false) }
            )
        }
    }
}
