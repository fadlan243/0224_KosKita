package com.example.koskita.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.koskita.ui.screen.auth.LoginScreen

object Routes {
    const val LOGIN = "login"
    const val HOME = "home/{role}" // Perhatikan ada {role} di sini
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { role ->
                    // Arahkan ke Home dengan membawa role
                    navController.navigate("home/$role") {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Rute Home yang menerima parameter role
        composable(Routes.HOME) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Pemilik"

            MainScreenPemilik(
                role = role,
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}