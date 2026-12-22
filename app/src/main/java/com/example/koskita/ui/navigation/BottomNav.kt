
package com.example.koskita.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.koskita.ui.screen.profil.ProfilScreen
import kotlinx.coroutines.launch
import com.example.koskita.ui.screen.kamar.DetailKamarScreen

private val DeepNavy = Color(0xFF0B1F35)
private val RoyalBlue = Color(0xFF1E3A8A)
private val RoyalGold = Color(0xFFD4AF37)
private val IvoryWhite = Color(0xFFF8F6F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenPemilik(
    role: String,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Menu berdasarkan role pengguna
    val items = if (role == "Pemilik") {
        listOf(
            BottomNavItem("Beranda", Icons.Default.Home, "beranda"),
            BottomNavItem("Kamar", Icons.Default.Home, "kamar"),
            BottomNavItem("Penghuni", Icons.Default.List, "penghuni"),
            BottomNavItem("Pembayaran", Icons.Default.Payment, "pembayaran"),
            BottomNavItem("Keluhan", Icons.Default.Report, "keluhan"),
            BottomNavItem("Pengumuman", Icons.Default.Campaign, "pengumuman"),
            BottomNavItem("Profil", Icons.Default.Person, "profil")
        )
    } else {
        listOf(
            BottomNavItem("Beranda", Icons.Default.Home, "beranda"),
            BottomNavItem("Kamar", Icons.Default.Home, "kamar"),
            BottomNavItem("Pembayaran", Icons.Default.Payment, "pembayaran"),
            BottomNavItem("Keluhan", Icons.Default.Report, "keluhan"),
            BottomNavItem("Pengumuman", Icons.Default.Campaign, "pengumuman"),
            BottomNavItem("Profil", Icons.Default.Person, "profil")
        )
    }

    val currentTitle = when {
        currentRoute == "kamar" -> "Daftar Kamar"
        currentRoute?.startsWith("detail_kamar") == true -> "Detail Kamar"
        else -> items.find {
            it.route == currentRoute
        }?.title ?: "KosKita"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = IvoryWhite
            ) {
                // Header Sidebar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepNavy)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "KosKita",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryWhite
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (role == "Pemilik") {
                            "PANEL PEMILIK"
                        } else {
                            "PANEL PENGHUNI"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalGold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "MENU UTAMA",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalBlue,
                    modifier = Modifier.padding(
                        horizontal = 28.dp,
                        vertical = 8.dp
                    )
                )

                // Daftar Menu Sidebar
                items.forEach { item ->
                    NavigationDrawerItem(
                        label = {
                            Text(text = item.title)
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },
                        selected = currentRoute == item.route,
                        onClick = {
                            scope.launch {
                                drawerState.close()
                            }

                            navController.navigate(item.route) {
                                popUpTo(
                                    navController.graph.findStartDestination().id
                                ) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 2.dp
                        ),
                        colors = androidx.compose.material3.NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = RoyalBlue.copy(alpha = 0.12f),
                            selectedIconColor = RoyalBlue,
                            selectedTextColor = RoyalBlue,
                            unselectedIconColor = DeepNavy,
                            unselectedTextColor = DeepNavy
                        )
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "KosKita • Manajemen Kos",
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepNavy.copy(alpha = 0.6f),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = currentTitle,
                            color = IvoryWhite
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerState.open()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Buka menu navigasi",
                                tint = IvoryWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepNavy,
                        titleContentColor = IvoryWhite
                    )
                )
            },
            containerColor = IvoryWhite
        ) { innerPadding ->

            NavHost(
                navController = navController,
                startDestination = "beranda",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("beranda") {
                    HomeScreen(
                        role = role,
                        onLogout = onLogout,
                        onShowAllPengumuman = {
                            navController.navigate("pengumuman") {
                                popUpTo(
                                    navController.graph.findStartDestination().id
                                ) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable("kamar") {
                    KamarScreen(
                        onKamarClick = { kamarId ->
                            navController.navigate("detail_kamar/$kamarId")
                        }
                    )
                }

                composable("detail_kamar/{kamarId}") { backStackEntry ->
                    val kamarId = backStackEntry.arguments
                        ?.getString("kamarId")
                        ?.toIntOrNull()

                    if (kamarId != null) {
                        DetailKamarScreen(
                            kamarId = kamarId,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }

                composable("penghuni") {
                    PenghuniScreen()
                }

                composable("pembayaran") {
                    PembayaranScreen()
                }

                composable("keluhan") {
                    KeluhanScreen(role = role)
                }

                composable("pengumuman") {
                    PengumumanScreen(role = role)
                }

                composable("profil") {
                    ProfilScreen(
                        role = role,
                        onLogout = onLogout
                    )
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
