package com.example.koskita.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.koskita.ui.screen.home.HomeScreen
import com.example.koskita.ui.screen.kamar.KamarScreen
import com.example.koskita.ui.screen.keluhan.KeluhanScreen
import com.example.koskita.ui.screen.pengumuman.PengumumanScreen
import com.example.koskita.ui.screen.penghuni.PenghuniScreen
import com.example.koskita.ui.screen.pembayaran.PembayaranScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenPemilik(role: String, onLogout: () -> Unit) {
    val navController = rememberNavController()

    // Menu Bottom Nav — role-based
    val items = if (role == "Pemilik") listOf(
        BottomNavItem("Beranda", Icons.Default.Home, "beranda"),
        BottomNavItem("Kamar", Icons.Default.Home, "kamar"),
        BottomNavItem("Penghuni", Icons.Default.List, "penghuni"),
        BottomNavItem("Pembayaran", Icons.Default.Payment, "pembayaran"),
        BottomNavItem("Keluhan", Icons.Default.Report, "keluhan"),
        BottomNavItem("Pengumuman", Icons.Default.Campaign, "pengumuman"),
        BottomNavItem("Profil", Icons.Default.Person, "profil"),
    ) else listOf(
        BottomNavItem("Beranda", Icons.Default.Home, "beranda"),
        BottomNavItem("Kamar", Icons.Default.Home, "kamar"),
        BottomNavItem("Pembayaran", Icons.Default.Payment, "pembayaran"),
        BottomNavItem("Keluhan", Icons.Default.Report, "keluhan"),
        BottomNavItem("Pengumuman", Icons.Default.Campaign, "pengumuman"),
        BottomNavItem("Profil", Icons.Default.Person, "profil"),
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
                HomeScreen(
                    role = role,
                    onLogout = onLogout,
                    onShowAllPengumuman = {
                        navController.navigate("pengumuman") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable("kamar") { KamarScreen() }
            composable("penghuni") { PenghuniScreen() }
            composable("pembayaran") { PembayaranScreen() }
            composable("keluhan") { KeluhanScreen(role = role) }
            composable("pengumuman") { PengumumanScreen(role = role) }
            composable("profil") {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Halaman Profil", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onLogout) { Text("Logout") }
                }
            }
        }
    }
}

data class BottomNavItem(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String
)