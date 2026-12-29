package com.example.koskita.ui.screen.pembayaran

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.PembayaranResponse
import java.text.NumberFormat
import java.util.Locale

private val DetailNavy = Color(0xFF0D2C54)
private val DetailBackground = Color(0xFFF4F7FC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPembayaranScreen(
    pembayaran: PembayaranResponse,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val statusColor = when (pembayaran.status) {
        "Lunas" -> Color(0xFF10B981)
        "Menunggu" -> Color(0xFFF59E0B)
        else -> Color(0xFFDC2626)
    }

    Scaffold(
        containerColor = DetailBackground,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                title = { Text("Detail Pembayaran", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DetailNavy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Informasi Pembayaran",
                        color = DetailNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    DetailPembayaranRow("ID Pembayaran", pembayaran.id.toString())
                    DetailPembayaranRow("Nama Penghuni", pembayaran.namaPenghuni)
                    DetailPembayaranRow("Nomor Kamar", pembayaran.nomorKamar)
                    DetailPembayaranRow("Periode", "${pembayaran.bulan}/${pembayaran.tahun}")
                    DetailPembayaranRow(
                        "Jumlah Pembayaran",
                        NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(pembayaran.jumlah)
                    )
                    DetailPembayaranRow("Tanggal Bayar", formatTanggalBayar(pembayaran.tanggalBayar))
                    HorizontalDivider(color = Color(0xFFE5E7EB))
                    Column {
                        Text("Status Pembayaran", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = statusColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(30.dp)
                        ) {
                            Text(
                                pembayaran.status,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Bukti Pembayaran",
                        color = DetailNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        if (pembayaran.buktiPath.isNullOrBlank()) {
                            "Belum ada bukti pembayaran yang diunggah."
                        } else {
                            "Bukti pembayaran sudah diunggah."
                        },
                        color = if (pembayaran.buktiPath.isNullOrBlank()) Color.Gray else Color(0xFF10B981)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailPembayaranRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = DetailNavy, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
    }
}