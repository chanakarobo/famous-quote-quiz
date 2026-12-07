package com.flatrock.famousquotequiz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.flatrock.famousquotequiz.ui.login.LoginScreen
import com.flatrock.famousquotequiz.ui.main.MainScreen
import com.flatrock.famousquotequiz.ui.splash.SplashScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    fun navigateClearingBackStack(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = SplashRoute, modifier = modifier) {
        composable<SplashRoute> {
            SplashScreen(
                onLoggedIn = { navigateClearingBackStack(MainRoute) },
                onLoggedOut = { navigateClearingBackStack(LoginRoute) },
            )
        }
        composable<LoginRoute> {
            LoginScreen(onLoggedIn = { navigateClearingBackStack(MainRoute) })
        }
        composable<MainRoute> {
            MainScreen(onLoggedOut = { navigateClearingBackStack(LoginRoute) })
        }
    }
}
