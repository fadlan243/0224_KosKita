package com.example.koskita.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.koskita.data.local.TokenManager
import com.example.koskita.ui.screen.auth.LoginScreen
import com.example.koskita.ui.screen.auth.RegisterScreen

import kotlinx.coroutines.launch

// =====================================================
// ROUTES
// =====================================================

object Routes {

    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home/{role}"

    fun home(role: String) = "home/$role"
}

// =====================================================
// APP NAVIGATION
// =====================================================

@Composable
fun AppNavigation(
    tokenManager: TokenManager
) {

    val navController = rememberNavController()

    val scope = rememberCoroutineScope()

    // =================================================
    // OBSERVE ACCESS TOKEN
    // =================================================

    val accessToken by tokenManager.accessTokenFlow
        .collectAsState(initial = null)

    // =================================================
    // CURRENT ROUTE
    // =================================================

    val currentBackStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        currentBackStackEntry?.destination?.route

    // =================================================
    // HANDLE EXPIRED SESSION
    // =================================================

    LaunchedEffect(accessToken, currentRoute) {

        if (
            accessToken.isNullOrBlank() &&
            currentRoute == Routes.HOME
        ) {

            navController.navigate(Routes.LOGIN) {

                popUpTo(Routes.HOME) {
                    inclusive = true
                }

                launchSingleTop = true
            }
        }
    }

    // =================================================
    // NAVIGATION HOST
    // =================================================

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {

        // =============================================
        // LOGIN
        // =============================================

        composable(Routes.LOGIN) {

            LoginScreen(

                onLoginSuccess = { role ->

                    navController.navigate(
                        Routes.home(role)
                    ) {

                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onNavigateToRegister = {

                    navController.navigate(
                        Routes.REGISTER
                    )
                }
            )
        }

        // =============================================
        // REGISTER
        // =============================================

        composable(Routes.REGISTER) {

            RegisterScreen(

                role = "Penghuni",

                onRegisterSuccess = {

                    navController.navigate(
                        Routes.LOGIN
                    ) {

                        popUpTo(Routes.REGISTER) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onNavigateToLogin = {

                    navController.navigate(
                        Routes.LOGIN
                    ) {

                        popUpTo(Routes.REGISTER) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // =============================================
        // HOME BERDASARKAN ROLE
        // =============================================

        composable(

            route = Routes.HOME,

            arguments = listOf(
                navArgument("role") {
                    type = NavType.StringType
                }
            )

        ) { backStackEntry ->

            val role = backStackEntry.arguments
                ?.getString("role") ?: "Penghuni"

            MainScreenWithSidebar(

                role = role,

                onLogout = {

                    scope.launch {

                        // Hapus access token dan refresh token
                        tokenManager.clear()

                        // Kembali ke halaman Login
                        navController.navigate(
                            Routes.LOGIN
                        ) {

                            popUpTo(Routes.HOME) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    }
}