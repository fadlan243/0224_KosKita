package com.example.koskita

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.koskita.ui.screen.auth.LoginScreen
import com.example.koskita.ui.screen.home.HomeScreen
import com.example.koskita.ui.theme.KosKitaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KosKitaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        // Variabel untuk menyimpan status login
                        var isLoggedIn by remember { mutableStateOf(false) }
                        var userRole by remember { mutableStateOf("") }

                        if (isLoggedIn) {
                            // Jika sudah login, tampilkan Home
                            HomeScreen(
                                role = userRole,
                                onLogout = {
                                    // Kembali ke halaman Login
                                    isLoggedIn = false
                                    userRole = ""
                                }
                            )
                        } else {
                            // Jika belum login, tampilkan Login
                            LoginScreen(
                                onLoginSuccess = { role ->
                                    userRole = role
                                    isLoggedIn = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}