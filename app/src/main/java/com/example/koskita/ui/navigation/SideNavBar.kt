
package com.example.koskita.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.koskita.ui.screen.home.HomeScreen
import com.example.koskita.ui.screen.kamar.KamarScreen
import com.example.koskita.ui.screen.kamar.DetailKamarScreen
import com.example.koskita.ui.screen.penghuni.PenghuniScreen
import com.example.koskita.ui.screen.pembayaran.PembayaranScreen
import com.example.koskita.ui.screen.keluhan.KeluhanScreen
import com.example.koskita.ui.screen.pengumuman.PengumumanScreen
import com.example.koskita.ui.screen.profil.ProfilScreen

import kotlinx.coroutines.launch

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
private val BackgroundColor = Color(0xFFF4F7FC)
private val LogoutRed = Color(0xFFDC2626)
private val White = Color.White

data class SidebarMenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenWithSidebar(
    role: String,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )

    val scope = rememberCoroutineScope()

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    val currentBackStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        currentBackStackEntry?.destination?.route ?: "beranda"

    val isPemilik = role.equals(
        "Pemilik",
        ignoreCase = true
    )

    fun backToDashboard() {
        navController.navigate("beranda") {
            popUpTo("beranda") {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    val pemilikMenu = listOf(
        SidebarMenuItem("Dashboard", Icons.Default.Home, "beranda"),
        SidebarMenuItem("Kamar", Icons.Default.List, "kamar"),
        SidebarMenuItem("Penghuni", Icons.Default.People, "penghuni"),
        SidebarMenuItem("Pembayaran", Icons.Default.Payment, "pembayaran"),
        SidebarMenuItem("Keluhan", Icons.Default.Report, "keluhan"),
        SidebarMenuItem("Pengumuman", Icons.Default.Campaign, "pengumuman"),
        SidebarMenuItem("Profil", Icons.Default.Person, "profil")
    )

    val penghuniMenu = listOf(
        SidebarMenuItem("Beranda", Icons.Default.Home, "beranda"),
        SidebarMenuItem("Tagihan Saya", Icons.Default.Payment, "pembayaran"),
        SidebarMenuItem("Keluhan Saya", Icons.Default.Report, "keluhan"),
        SidebarMenuItem("Pengumuman", Icons.Default.Campaign, "pengumuman"),
        SidebarMenuItem("Profil", Icons.Default.Person, "profil")
    )

    val menuItems = if (isPemilik) {
        pemilikMenu
    } else {
        penghuniMenu
    }

    val currentTitle = when {
        currentRoute == "beranda" && isPemilik -> "Dashboard"
        currentRoute == "beranda" -> "Beranda"
        currentRoute.startsWith("detail_kamar/") -> "Detail Kamar"
        currentRoute == "kamar" -> "Data Kamar"
        currentRoute == "penghuni" -> "Data Penghuni"
        currentRoute == "pembayaran" && isPemilik -> "Pembayaran"
        currentRoute == "pembayaran" -> "Tagihan Saya"
        currentRoute == "keluhan" && isPemilik -> "Keluhan"
        currentRoute == "keluhan" -> "Keluhan Saya"
        currentRoute == "pengumuman" -> "Pengumuman"
        currentRoute == "profil" -> "Profil"
        else -> "KosKita"
    }

    // X disembunyikan pada Dashboard/Beranda dan Detail Kamar.
    val showCloseButton =
        currentRoute != "beranda" &&
                !currentRoute.startsWith("detail_kamar/")

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.82f),
                drawerContainerColor = White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepNavy)
                        .padding(
                            horizontal = 20.dp,
                            vertical = 28.dp
                        )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    RoyalGold,
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "K",
                                color = DeepNavy,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "KosKita",
                                color = White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = if (isPemilik) {
                                    "PANEL PEMILIK"
                                } else {
                                    "PANEL PENGHUNI"
                                },
                                color = RoyalGold,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.size(16.dp))

                Text(
                    text = "MENU UTAMA",
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    ),
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    menuItems.forEach { item ->
                        val selected =
                            currentRoute == item.route ||
                                    (
                                            item.route == "kamar" &&
                                                    currentRoute.startsWith("detail_kamar/")
                                            )

                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = item.title,
                                    fontWeight = if (selected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    }
                                )
                            },
                            selected = selected,
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title
                                )
                            },
                            onClick = {
                                scope.launch {
                                    drawerState.close()
                                }

                                navController.navigate(item.route) {
                                    launchSingleTop = true
                                    popUpTo("beranda") {
                                        saveState = true
                                    }
                                    restoreState = true
                                }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = Color(0xFFE8F0FE),
                                selectedIconColor = RoyalBlue,
                                selectedTextColor = DeepNavy,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.DarkGray
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }

                Divider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Color(0xFFE5E7EB)
                )

                NavigationDrawerItem(
                    label = {
                        Text(
                            text = "Logout",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    selected = false,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout"
                        )
                    },
                    onClick = {
                        scope.launch {
                            drawerState.close()
                        }
                        showLogoutDialog = true
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = White,
                        unselectedIconColor = LogoutRed,
                        unselectedTextColor = LogoutRed
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 12.dp
                    )
                )
            }
        }
    ) {
        Scaffold(
            containerColor = BackgroundColor,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = currentTitle,
                            color = White,
                            fontWeight = FontWeight.Bold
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
                                contentDescription = "Buka Menu",
                                tint = White
                            )
                        }
                    },
                    actions = {
                        if (showCloseButton) {
                            IconButton(
                                onClick = {
                                    backToDashboard()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Kembali ke Dashboard",
                                    tint = White
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepNavy,
                        titleContentColor = White,
                        navigationIconContentColor = White
                    )
                )
            }
        ) { innerPadding ->

            NavHost(
                navController = navController,
                startDestination = "beranda",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable("beranda") {
                    HomeScreen(
                        role = role,
                        onLogout = onLogout,
                        onShowAllPengumuman = {
                            navController.navigate("pengumuman") {
                                launchSingleTop = true
                            }
                        },
                        onShowKamar = {
                            navController.navigate("kamar") {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable("kamar") {
                    KamarScreen(
                        onKamarClick = { kamarId ->
                            navController.navigate(
                                "detail_kamar/$kamarId"
                            )
                        }
                    )
                }

                composable(
                    route = "detail_kamar/{kamarId}",
                    arguments = listOf(
                        navArgument("kamarId") {
                            type = NavType.IntType
                        }
                    )
                ) { backStackEntry ->
                    val kamarId = backStackEntry
                        .arguments
                        ?.getInt("kamarId") ?: 0

                    DetailKamarScreen(
                        kamarId = kamarId,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable("penghuni") {
                    PenghuniScreen()
                }

                composable("pembayaran") {
                    PembayaranScreen(
                        onBackToDashboard = {
                            backToDashboard()
                        }
                    )
                }

                composable("keluhan") {
                    KeluhanScreen(
                        role = role,
                        onOpenDrawer = {
                            scope.launch {
                                drawerState.open()
                            }
                        }
                    )
                }

                composable("pengumuman") {
                    PengumumanScreen(
                        role = role
                    )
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

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text(
                    text = "Konfirmasi Logout",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin keluar dari akun KosKita?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Logout",
                        color = LogoutRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = DeepNavy
                    )
                }
            }
        )
    }
}
