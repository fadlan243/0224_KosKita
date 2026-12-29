package com.example.koskita.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Menampilkan snackbar KosKita yang otomatis hilang dalam 5 detik.
 */
fun CoroutineScope.showKosKitaSnackbar(
    snackbarHostState: SnackbarHostState,
    message: String,
    durationMillis: Long = 5000L
) {
    launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        val job = launch {
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Indefinite
            )
        }
        delay(durationMillis)
        snackbarHostState.currentSnackbarData?.dismiss()
        job.cancel()
    }
}

@Composable
fun KosKitaSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFF0D2C54),
    contentColor: Color = Color.White
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data ->
        Snackbar(
            shape = RoundedCornerShape(12.dp),
            containerColor = containerColor,
            contentColor = contentColor
        ) {
            Text(
                text = data.visuals.message,
                fontWeight = FontWeight.Medium
            )
        }
    }
}