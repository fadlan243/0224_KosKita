package com.example.koskita.ui.screen.kamar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent

private const val FOTO_BASE_URL = "http://10.0.2.2:5204/"

@Composable
fun KamarFoto(
    fotoPath: String?,
    modifier: Modifier = Modifier
) {
    val imageUrl = fotoPath?.let { path ->
        if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else {
            FOTO_BASE_URL + path.trimStart('/')
        }
    }

    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = "Foto kamar",
        modifier = modifier
            .clip(RoundedCornerShape(16.dp)),
        contentScale = ContentScale.Crop,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFE8EDF5)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier,
                    color = Color(0xFF2563EB),
                    strokeWidth = 2.dp
                )
            }
        },
        error = {
            FotoKamarFallback()
        },
        success = {
            SubcomposeAsyncImageContent()
        }
    )
}

@Composable
private fun FotoKamarFallback() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EDF5)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = "Foto kamar tidak tersedia",
            tint = Color(0xFF2563EB)
        )
    }
}