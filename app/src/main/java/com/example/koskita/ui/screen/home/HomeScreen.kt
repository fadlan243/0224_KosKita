package com.example.koskita.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.DashboardOwnerResponse
import com.example.koskita.data.remote.dto.DashboardPenghuniResponse
import com.example.koskita.data.remote.dto.PengumumanResponse
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

@Composable
fun HomeScreen(
    role: String,
    onLogout: () -> Unit,
    onShowAllPengumuman: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Beranda",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        if (state.isLoading) {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.error != null) {
            Text(
                "Error: ${state.error}",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            if (role == "Pemilik" && state.ownerDashboard != null) {
                OwnerDashboardSection(state.ownerDashboard!!)
            }
            if (role == "Penghuni" && state.penghuniDashboard != null) {
                PenghuniDashboardSection(state.penghuniDashboard!!)
            }

            Spacer(Modifier.height(20.dp))
            PengumumanSection(
                pengumuman = state.pengumuman,
                onShowAll = onShowAllPengumuman
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Logout")
        }
    }
}

@Composable
private fun OwnerDashboardSection(d: DashboardOwnerResponse) {
    Text("Ringkasan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoCard("Total Kamar", d.totalKamar.toString(), Modifier.weight(1f))
        InfoCard("Terisi", d.terisi.toString(), Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoCard("Kosong", d.kosong.toString(), Modifier.weight(1f))
        InfoCard("Penghuni Aktif", d.penghuniAktif.toString(), Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoCard("Tagihan Belum", d.belum.toString(), Modifier.weight(1f))
        InfoCard("Menunggu Verifikasi", d.menunggu.toString(), Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth()) {
        InfoCard("Keluhan Baru", d.keluhanBaru.toString(), Modifier.weight(1f))
    }

    Spacer(Modifier.height(16.dp))
    BarChartCard(
        title = "Status Kamar",
        bars = listOf(
            Triple("Terisi", d.terisi, MaterialTheme.colorScheme.primary),
            Triple("Kosong", d.kosong, MaterialTheme.colorScheme.tertiary),
            Triple("Nonaktif", (d.totalKamar - d.terisi - d.kosong).coerceAtLeast(0), MaterialTheme.colorScheme.outline)
        )
    )
    Spacer(Modifier.height(8.dp))
    BarChartCard(
        title = "Status Pembayaran",
        bars = listOf(
            Triple("Belum", d.belum, MaterialTheme.colorScheme.error),
            Triple("Menunggu", d.menunggu, MaterialTheme.colorScheme.tertiary)
        )
    )
}

@Composable
private fun PenghuniDashboardSection(d: DashboardPenghuniResponse) {
    Text("Kamar Saya", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))

    if (!d.adaKamar || d.kamar == null) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Belum menempati kamar",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Kamar ${d.kamar.nomorKamar}",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${d.kamar.tipe} · Rp ${formatRp(d.kamar.hargaPerBulan)}/bulan",
                    style = MaterialTheme.typography.bodyMedium)
                if (!d.kamar.fasilitas.isNullOrBlank()) {
                    Text("Fasilitas: ${d.kamar.fasilitas}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    Text("Tagihan Bulan Ini", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))

    Card(modifier = Modifier.fillMaxWidth()) {
        if (d.tagihanBulanIni == null) {
            Text(
                "Belum ada tagihan",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(Modifier.padding(16.dp)) {
                Text("Rp ${formatRp(d.tagihanBulanIni.jumlah)}",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                val statusColor = when (d.tagihanBulanIni.status) {
                    "Lunas" -> MaterialTheme.colorScheme.primary
                    "Menunggu" -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.error
                }
                Text("Status: ${d.tagihanBulanIni.status}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusColor,
                    fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun PengumumanSection(
    pengumuman: List<PengumumanResponse>,
    onShowAll: () -> Unit
) {
    Text("Pengumuman", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))

    if (pengumuman.isEmpty()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Belum ada pengumuman",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        // Tampilkan 1 terbaru (pengumuman sudah di-sort dari backend)
        val latest = pengumuman.first()
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onShowAll
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(latest.judul, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(latest.isi, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${latest.createdAt.take(10)} · ${latest.namaPembuat}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onShowAll,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lihat Semua Pengumuman →")
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatRp(amount: Double): String {
    return NumberFormat.getNumberInstance(Locale("id", "ID")).format(amount)
}

@Composable
private fun BarChartCard(title: String, bars: List<Triple<String, Int, Color>>) {
    val max = (bars.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            bars.forEach { (label, value, color) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, modifier = Modifier.width(72.dp), style = MaterialTheme.typography.bodySmall)
                    Box(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((value.toFloat() / max).coerceAtLeast(0.02f))
                                .height(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(value.toString(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}