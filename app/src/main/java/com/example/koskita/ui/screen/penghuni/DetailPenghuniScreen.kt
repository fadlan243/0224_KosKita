package com.example.koskita.ui.screen.penghuni

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.ui.components.KosKitaSnackbarHost
import com.example.koskita.ui.components.showKosKitaSnackbar
import java.text.NumberFormat
import java.util.Locale

private val DetailNavy = Color(0xFF0D2C54)
private val DetailBackground = Color(0xFFF4F7FC)
private val DetailBlue = Color(0xFF2563EB)
private val DetailOrange = Color(0xFFD97706)
private val DetailRed = Color(0xFFDC2626)

@Composable
fun DetailPenghuniScreen(
    penghuni: PenghuniResponse,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTandaiKeluar: () -> Unit = {},
    hargaPerBulan: Double? = null,
    jumlahPembayaran: Int = 0,
    jumlahKeluhan: Int = 0
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { showContent = true }

    val isActive = penghuni.status.equals("Aktif", ignoreCase = true)
    val initials = penghuni.namaLengkap
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "P" }

    val formattedHarga = hargaPerBulan?.let {
        "Rp ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(it.toLong())}/bln"
    }

    Scaffold(
        containerColor = DetailBackground,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { KosKitaSnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { 36 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Bar kembali ringan di bawah KosKitaTopBar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = DetailNavy
                        )
                    }
                    Text(
                        text = "Detail Penghuni",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DetailNavy
                    )
                }

                // Header Gradient Card + Harga Kamar (Poin 11)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(DetailNavy, DetailBlue)))
                        .padding(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = penghuni.namaLengkap,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = penghuni.email,
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(30.dp),
                                color = if (isActive) Color(0xFFD1FAE5) else Color(0xFFE2E8F0)
                            ) {
                                Text(
                                    text = penghuni.status,
                                    color = if (isActive) Color(0xFF065F46) else Color(0xFF475569),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Kamar Ditempati",
                                    color = Color.White.copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "Kamar ${penghuni.nomorKamar}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (formattedHarga != null) {
                                Text(
                                    text = formattedHarga,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Informasi Penghuni
                Text(
                    text = "Informasi Penghuni",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DetailNavy
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailRow("Nama Lengkap", penghuni.namaLengkap)
                        HorizontalDivider(color = DetailBackground)
                        DetailRow("Email Akun", penghuni.email)
                        HorizontalDivider(color = DetailBackground)
                        DetailRow("Nomor HP", penghuni.noHp)
                        HorizontalDivider(color = DetailBackground)
                        DetailRow("Tanggal Masuk", penghuni.tanggalMasuk)
                        HorizontalDivider(color = DetailBackground)
                        DetailRow("Tanggal Keluar", penghuni.tanggalKeluar ?: "– (Masih Aktif)")
                    }
                }

                // Riwayat Terkait (Poin 13: Pembayaran & Keluhan)
                Text(
                    text = "Riwayat Terkait",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DetailNavy
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = DetailBackground
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Pembayaran",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF64748B)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "$jumlahPembayaran Transaksi",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DetailBlue
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = DetailBackground
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Keluhan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF64748B)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "$jumlahKeluhan Laporan",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DetailNavy
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Penghuni dengan riwayat pembayaran atau keluhan tidak dapat dihapus permanen. Gunakan aksi Tandai Keluar jika masa sewa berakhir.",
                            color = Color(0xFF475569),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Tombol Aksi (Poin 12: "Edit Penghuni")
                Button(
                    onClick = onEdit,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DetailBlue)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Edit Penghuni", fontWeight = FontWeight.Bold)
                }

                if (isActive) {
                    Button(
                        onClick = onTandaiKeluar,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFEF3C7),
                            contentColor = DetailOrange
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Tandai Keluar", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        scope.showKosKitaSnackbar(
                            snackbarHostState,
                            "Gunakan aksi Tandai Keluar agar riwayat tetap tersimpan."
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFEE2E2),
                        contentColor = DetailRed
                    )
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Hapus Data Penghuni", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF64748B)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = DetailNavy
        )
    }
}