package com.example.koskita

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import com.example.koskita.data.local.TokenManager
import com.example.koskita.ui.navigation.AppNavigation
import com.example.koskita.ui.theme.KosKitaTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            KosKitaTheme {
                AppNavigation(
                    tokenManager = tokenManager
                )
            }
        }
    }
}