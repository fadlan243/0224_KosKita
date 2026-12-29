package com.example.koskita.ui.screen.kamar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.ui.components.KosKitaSnackbarHost
import com.example.koskita.ui.components.showKosKitaSnackbar
import com.example.koskita.ui.screen.auth.KosKitaMorphingButton
import com.example.koskita.ui.screen.penghuni.PenghuniViewModel
import java.text.NumberFormat
import java.util.Locale

private val DetailNavy = Color(0xFF0D2C54)
private val DetailBlue = Color(0xFF2563EB)
private val DetailGold = Color(0xFFF59E0B)
private val DetailGreen = Color(0xFF10B981)
private val DetailBackground = Color(0xFFF4F7FC)
private val DetailRed = Color(0xFFDC2626)

@Composable
fun DetailKamarScreen(
    kamarId: Int,
    onBack: () -> Unit,
    kamarViewModel: KamarViewModel = hiltViewModel(),
    penghuniViewModel: PenghuniViewModel = hiltViewModel()
) {
    val kamarState by kamarViewModel.state.collectAsStateWithLifecycle()
    val penghuniState by penghuniViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showEditScreen by remember { mutableStateOf(false) }
    var awaitingEditResult by remember { mutableStateOf(false) }
    var showTandaiKeluarDialog by remember { mutableStateOf(false) }
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { showContent = true }

    val kamar = kamarState.data.firstOrNull { it.id == kamarId }
    val penghuniAktif = penghuniState.data.firstOrNull { it.kamarId == kamarId && it.status == "Aktif" }
    val isOccupied = penghuniAktif != null || kamar?.status.equals("Terisi", ignoreCase = true)

    LaunchedEffect(penghuniState.actionSuccess) {
        penghuniState.actionSuccess?.let { msg ->
            kamarViewModel.loadKamar()
            scope.showKosKitaSnackbar(snackbarHostState, msg)
            penghuniViewModel.clearMessages()
        }
    }

    LaunchedEffect(kamarState.actionSuccess, awaitingEditResult) {
        if (awaitingEditResult && kamarState.actionSuccess != null) {
            val msg = kamarState.actionSuccess ?: "Informasi kamar diperbarui"
            awaitingEditResult = false
            showEditScreen = false
            kamarViewModel.loadKamar()
            scope.showKosKitaSnackbar(snackbarHostState, msg)
        }
    }

    LaunchedEffect(kamarState.actionError, awaitingEditResult) {
        if (kamarState.actionError != null) {
            awaitingEditResult = false
            if (!showEditScreen) {
                scope.showKosKitaSnackbar(snackbarHostState, kamarState.actionError!!)
            }
        }
    }

    // Halaman penuh Edit Kamar (tetap terbuka jika gagal / duplikat)
    if (showEditScreen && kamar != null) {
        KamarFormScreen(
            initial = kamar,
            onBack = {
                awaitingEditResult = false
                kamarViewModel.clearActionError()
                showEditScreen = false
            },
            onSubmit = { request, foto ->
                kamarViewModel.clearActionError()
                awaitingEditResult = true
                kamarViewModel.updateKamarWithFoto(kamar.id, request, foto)
            }
        )
        return
    }

    Scaffold(
        containerColor = DetailBackground,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { KosKitaSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DetailBackground)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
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
                    text = "Informasi lengkap kamar kos",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            when {
                kamarState.isLoading && kamarState.data.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DetailBlue)
                    }
                }
                kamarState.error != null && kamar == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(kamarState.error ?: "Gagal memuat kamar.", color = DetailRed)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { kamarViewModel.loadKamar() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                kamar == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Data kamar tidak ditemukan.", color = Color.Gray)
                    }
                }
                else -> {
                    AnimatedVisibility(
                        visible = showContent,
                        enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { 36 }
                    ) {
                        DetailKamarContent(
                            kamar = kamar,
                            namaPenghuni = penghuniAktif?.namaLengkap,
                            tanggalMasuk = penghuniAktif?.tanggalMasuk,
                            noHpPenghuni = penghuniAktif?.noHp,
                            isOccupied = isOccupied,
                            role = kamarState.userRole,
                            isTandaiKeluarLoading = penghuniState.isLoading,
                            actionError = kamarState.actionError,
                            onEdit = {
                                kamarViewModel.clearActionError()
                                awaitingEditResult = false
                                showEditScreen = true
                            },
                            onTandaiKeluar = { showTandaiKeluarDialog = true },
                            onNotifyBlocked = {
                                scope.showKosKitaSnackbar(
                                    snackbarHostState,
                                    "Kamar yang sedang ditempati penghuni aktif tidak dapat dinonaktifkan atau dihapus."
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (!showEditScreen && kamarState.actionError != null) {
        AlertDialog(
            onDismissRequest = { kamarViewModel.clearActionError() },
            shape = RoundedCornerShape(22.dp),
            containerColor = Color.White,
            title = { Text("Operasi Gagal", fontWeight = FontWeight.Bold, color = DetailNavy) },
            text = { Text(kamarState.actionError ?: "Terjadi kesalahan.", color = Color.DarkGray) },
            confirmButton = {
                Button(
                    onClick = { kamarViewModel.clearActionError() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DetailBlue)
                ) { Text("Mengerti", color = Color.White) }
            }
        )
    }

    if (showTandaiKeluarDialog && penghuniAktif != null) {
        AlertDialog(
            onDismissRequest = { showTandaiKeluarDialog = false },
            shape = RoundedCornerShape(22.dp),
            containerColor = Color.White,
            title = {
                Text(
                    "Konfirmasi Penghuni Keluar",
                    color = DetailNavy,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Apakah kamu yakin ingin menandai ${penghuniAktif.namaLengkap} sebagai penghuni keluar?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        penghuniViewModel.tandaiKeluar(penghuniAktif.id)
                        showTandaiKeluarDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DetailRed)
                ) {
                    Text("Ya, Tandai Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTandaiKeluarDialog = false }) {
                    Text("Batal", color = DetailNavy)
                }
            }
        )
    }
}

@Composable
private fun DetailKamarContent(
    kamar: KamarResponse,
    namaPenghuni: String?,
    tanggalMasuk: String?,
    noHpPenghuni: String?,
    isOccupied: Boolean,
    role: String,
    isTandaiKeluarLoading: Boolean,
    actionError: String?,
    onEdit: () -> Unit,
    onTandaiKeluar: () -> Unit,
    onNotifyBlocked: () -> Unit
) {
    val currency = NumberFormat.getNumberInstance(Locale("id", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFD6D7D9))
        ) {
            KamarFoto(fotoPath = kamar.fotoPath, modifier = Modifier.fillMaxSize())
        }

        Text(
            "Data Kamar",
            color = DetailNavy,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Nomor Kamar", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                        Text(
                            "Kamar ${kamar.nomorKamar}",
                            color = DetailNavy,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    val statusColor = when (kamar.status) {
                        "Kosong" -> DetailGreen
                        "Terisi" -> DetailBlue
                        else -> DetailGold
                    }
                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            kamar.status,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(color = DetailBackground)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tipe Kamar", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                        Text(kamar.tipe, color = DetailNavy, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Harga / Bulan", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                        Text(
                            "Rp ${currency.format(kamar.hargaPerBulan)}",
                            color = DetailBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val facilities = kamar.fasilitas
                    ?.split(",")
                    ?.map { it.trim() }
                    ?.filter { it.isNotBlank() }
                    .orEmpty()

                if (facilities.isNotEmpty()) {
                    Text("Fasilitas", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        facilities.take(3).forEach { fac ->
                            Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(12.dp)) {
                                Text(
                                    fac,
                                    color = DetailNavy,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            "Informasi Penghuni",
            color = DetailNavy,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                if (namaPenghuni != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFFE0E7FF)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = DetailBlue)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(namaPenghuni, color = DetailNavy, fontWeight = FontWeight.Bold)
                            Text(
                                buildString {
                                    if (!tanggalMasuk.isNullOrBlank()) append("Masuk $tanggalMasuk")
                                    if (!noHpPenghuni.isNullOrBlank()) {
                                        if (isNotEmpty()) append(" · ")
                                        append(noHpPenghuni)
                                    }
                                }.ifBlank { "Penghuni Aktif" },
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Surface(color = Color(0xFFD1FAE5), shape = RoundedCornerShape(20.dp)) {
                            Text(
                                "Aktif",
                                color = Color(0xFF065F46),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        "Belum ada penghuni aktif di kamar ini.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (role.equals("Pemilik", ignoreCase = true)) {
            Text(
                "Kelola Status Kamar",
                color = DetailNavy,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isOccupied) {
                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = Color(0xFF92400E),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Kamar yang sedang ditempati penghuni aktif tidak dapat dinonaktifkan atau dihapus permanen.",
                                    color = Color(0xFF92400E),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    KosKitaMorphingButton(
                        text = "Ubah Informasi Kamar",
                        icon = Icons.Rounded.Edit,
                        isLoading = false,
                        onClick = onEdit,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { if (isOccupied) onNotifyBlocked() else onEdit() },
                        enabled = !isOccupied,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF1F5F9),
                            contentColor = Color(0xFF64748B)
                        )
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Nonaktifkan Kamar", fontWeight = FontWeight.SemiBold)
                    }

                    if (namaPenghuni != null) {
                        Button(
                            onClick = onTandaiKeluar,
                            enabled = !isTandaiKeluarLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DetailRed)
                        ) {
                            if (isTandaiKeluarLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("Tandai Keluar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (actionError != null) {
            Text(actionError, color = DetailRed, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(12.dp))
    }
}