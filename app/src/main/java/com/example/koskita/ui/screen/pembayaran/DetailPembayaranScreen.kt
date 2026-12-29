package com.example.koskita.ui.screen.pembayaran

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.PembayaranResponse
import java.text.NumberFormat
import java.util.Locale

private val DetailNavy = Color(0xFF0D2C54)
private val DetailBlue = Color(0xFF2563EB)
private val DetailGreen = Color(0xFF059669)
private val DetailOrange = Color(0xFFD97706)
private val DetailRed = Color(0xFFDC2626)
private val DetailBackground = Color(0xFFF4F7FC)
private val DetailMuted = Color(0xFF64748B)

@Composable
fun DetailPembayaranScreen(
    pembayaran: PembayaranResponse,
    isPemilik: Boolean,
    isSubmitting: Boolean = false,
    onBack: () -> Unit,
    onUpload: () -> Unit = {},
    onApprove: () -> Unit = {},
    onReject: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    BackHandler { onBack() }

    val badgeBg = when (pembayaran.status) {
        "Lunas" -> Color(0xFFD1FAE5)
        "Menunggu" -> Color(0xFFFEF3C7)
        else -> Color(0xFFFEE2E2)
    }
    val badgeText = when (pembayaran.status) {
        "Lunas" -> Color(0xFF065F46)
        "Menunggu" -> Color(0xFF92400E)
        else -> Color(0xFF991B1B)
    }
    val formattedJumlah = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(pembayaran.jumlah)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = DetailNavy)
            }
            Text("Detail Tagihan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DetailNavy)
        }

        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(DetailNavy, DetailBlue))).padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tagihan Sewa Bulanan", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                        Text(pembayaran.namaPenghuni, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Kamar ${pembayaran.nomorKamar} · Periode ${pembayaran.bulan}/${pembayaran.tahun}", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(color = badgeBg, shape = RoundedCornerShape(30.dp)) {
                        Text(pembayaran.status, color = badgeText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text("Total Tagihan", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    Text(formattedJumlah, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Rincian Tagihan", color = DetailNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailPembayaranRow("Penghuni", pembayaran.namaPenghuni)
                HorizontalDivider(color = DetailBackground)
                DetailPembayaranRow("Bulan / Tahun", "${pembayaran.bulan} / ${pembayaran.tahun}")
                HorizontalDivider(color = DetailBackground)
                DetailPembayaranRow("Tanggal Bayar", formatTanggalBayar(pembayaran.tanggalBayar))
                HorizontalDivider(color = DetailBackground)
                DetailPembayaranRow(
                    "Bukti Transfer",
                    pembayaran.buktiPath?.substringAfterLast("/") ?: "Belum diunggah",
                    valueColor = if (pembayaran.buktiPath.isNullOrBlank()) DetailMuted else DetailBlue
                )
            }
        }

        Text("Bukti Transfer", color = DetailNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = DetailBackground) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = DetailBlue, modifier = Modifier.size(32.dp))
                        Text(
                            text = if (pembayaran.buktiPath.isNullOrBlank()) "Belum ada bukti pembayaran" else "Bukti transfer sudah diunggah",
                            color = DetailNavy,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text("Format JPG / PNG · Maksimal 2 MB", color = DetailMuted, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        if (!isPemilik && pembayaran.status == "Belum") {
            Button(
                onClick = onUpload,
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DetailBlue)
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Upload Bukti Pembayaran", fontWeight = FontWeight.Bold)
            }
        }

        if (isPemilik) {
            if (pembayaran.status == "Menunggu") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onApprove,
                        enabled = !isSubmitting,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD1FAE5), contentColor = DetailGreen)
                    ) {
                        Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Setujui (Lunas)", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onReject,
                        enabled = !isSubmitting,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF3C7), contentColor = DetailOrange)
                    ) {
                        Icon(Icons.Rounded.Cancel, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tolak", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (pembayaran.status == "Belum") {
                Button(
                    onClick = onEdit,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF3C7), contentColor = DetailOrange)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Edit Tagihan", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onDelete,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2), contentColor = DetailRed)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Hapus Tagihan", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DetailPembayaranRow(label: String, value: String, valueColor: Color = DetailNavy) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = DetailMuted, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}