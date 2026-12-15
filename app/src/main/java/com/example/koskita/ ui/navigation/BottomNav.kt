package com.example.koskita.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.koskita.ui.screen.home.HomeScreen
import com.example.koskita.ui.screen.penghuni.PenghuniScreen
import com.example.koskita.ui.screen.pembayaran.PembayaranScreen
import androidx.compose.ui.unit.dp
import com.example.koskita.ui.screen.kamar.KamarScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenPemilik(role: String, onLogout: () -> Unit) {
    val navController = rememberNavController()

    // Daftar menu di Bottom Navigation
    val items = listOf(
        BottomNavItem("Beranda", Icons.Default.Home, "beranda"),
        BottomNavItem("Penghuni", Icons.Default.List, "penghuni"),
        BottomNavItem("Profil", Icons.Default.Person, "profil"),
        BottomNavItem("Pembayaran", Icons.Default.Payment, "pembayaran"),
        BottomNavItem("Kamar", Icons.Default.Home, "kamar"),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = "beranda", modifier = Modifier.padding(innerPadding)) {
            composable("beranda") {
                HomeScreen(role = role, onLogout = onLogout)
            }

            // Halaman Penghuni yang baru kita buat
            composable("penghuni") {
                PenghuniScreen()
            }

            composable("profil") {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Halaman Profil",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            }

            composable("pembayaran") {
                PembayaranScreen()
            }

            composable("kamar") {
                KamarScreen()
            }
        }
    }
}

data class BottomNavItem(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val route: String)