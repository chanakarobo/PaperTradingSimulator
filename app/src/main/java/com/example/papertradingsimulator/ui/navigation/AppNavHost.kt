package com.example.papertradingsimulator.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.papertradingsimulator.ui.history.HistoryScreen
import com.example.papertradingsimulator.ui.home.HomeScreen
import com.example.papertradingsimulator.ui.login.LoginScreen
import com.example.papertradingsimulator.ui.register.RegisterScreen
import com.example.papertradingsimulator.ui.splash.SplashDestination
import com.example.papertradingsimulator.ui.splash.SplashScreen
import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object RegisterRoute

@Serializable
data object LoginRoute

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
                        SplashDestination.LOGIN -> LoginRoute
                    }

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
                    navController.navigate(LoginRoute) {
                        popUpTo<RegisterRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(HomeRoute) {
                        popUpTo<LoginRoute> { inclusive = true }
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
                onBack = { navController.popBackStack(HomeRoute, inclusive = false) }
            )
        }
    }
}
