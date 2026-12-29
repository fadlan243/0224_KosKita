package com.example.koskita.ui.screen.pembayaran

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.PembayaranResponse
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val Gold = Color(0xFFF59E0B)
private val Green = Color(0xFF10B981)
private val Background = Color(0xFFF4F7FC)
private val DangerRed = Color(0xFFDC2626)
private val Muted = Color(0xFF64748B)

internal fun formatTanggalBayar(raw: String?): String {
    if (raw.isNullOrBlank()) return "Belum tercatat"
    val outFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    return runCatching {
        OffsetDateTime.parse(raw).toLocalDateTime().format(outFormatter)
    }.recoverCatching {
        LocalDateTime.parse(raw).format(outFormatter)
    }.getOrElse { raw }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembayaranScreen(
    viewModel: PembayaranViewModel = hiltViewModel(),
    onBackToDashboard: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val isPemilik = state.userRole.equals("Pemilik", ignoreCase = true)

    var showCreateForm by remember { mutableStateOf(false) }
    var editingPembayaran by remember { mutableStateOf<PembayaranResponse?>(null) }
    var showRejectConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var pendingUploadId by remember { mutableStateOf<Int?>(null) }
    var selectedPaymentId by remember { mutableStateOf<Int?>(null) }
    var selectedPembayaran by remember { mutableStateOf<PembayaranResponse?>(null) }

    var searchNama by remember { mutableStateOf("") }
    var filterBulan by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("Semua") }
    var showStatusMenu by remember { mutableStateOf(false) }

    val statusOptions = listOf("Semua", "Belum", "Menunggu", "Lunas")

    val filteredData = remember(state.data, searchNama, filterBulan, filterStatus, isPemilik) {
        state.data.filter { item ->
            val cocokNama = !isPemilik || searchNama.isBlank() ||
                    item.namaPenghuni.contains(searchNama.trim(), ignoreCase = true)
            val bulan = filterBulan.toIntOrNull()
            val cocokBulan = filterBulan.isBlank() || (bulan != null && item.bulan == bulan)
            val cocokStatus = filterStatus == "Semua" || item.status.equals(filterStatus, ignoreCase = true)
            cocokNama && cocokBulan && cocokStatus
        }
    }

    val adaFilterAktif = (isPemilik && searchNama.isNotBlank()) ||
            filterBulan.isNotBlank() ||
            filterStatus != "Semua"

    fun resetFilter() {
        searchNama = ""
        filterBulan = ""
        filterStatus = "Semua"
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val id = pendingUploadId
        pendingUploadId = null
        if (uri != null && id != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) {
                viewModel.uploadBukti(id, bytes, mime)
            }
        }
    }

    LaunchedEffect(state.actionError) {
        state.actionError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(state.actionSuccess) {
        state.actionSuccess?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    if (showCreateForm || editingPembayaran != null) {
        PembayaranFormScreen(
            editing = editingPembayaran,
            penghuniAktif = state.penghuniAktif,
            isSubmitting = state.isSubmitting,
            onBack = {
                showCreateForm = false
                editingPembayaran = null
            },
            onCreate = { penghuniId, bulan, tahun, jumlah ->
                viewModel.createPembayaran(penghuniId, bulan, tahun, jumlah)
                showCreateForm = false
            },
            onUpdate = { id, bulan, tahun, jumlah ->
                viewModel.updatePembayaran(id, bulan, tahun, jumlah)
                editingPembayaran = null
            }
        )
        return
    }

    selectedPembayaran?.let { pembayaran ->
        val currentItem = state.data.firstOrNull { it.id == pembayaran.id } ?: pembayaran
        DetailPembayaranScreen(
            pembayaran = currentItem,
            isPemilik = isPemilik,
            isSubmitting = state.isSubmitting,
            onBack = { selectedPembayaran = null },
            onUpload = {
                pendingUploadId = currentItem.id
                launcher.launch("image/*")
            },
            onApprove = { viewModel.verifyPembayaran(id = currentItem.id, approve = true) },
            onReject = {
                selectedPaymentId = currentItem.id
                showRejectConfirmDialog = true
            },
            onEdit = {
                editingPembayaran = currentItem
                selectedPembayaran = null
            },
            onDelete = {
                selectedPaymentId = currentItem.id
                showDeleteDialog = true
            }
        )
        return
    }

    BackHandler(enabled = adaFilterAktif) { resetFilter() }

    Box(modifier = Modifier.fillMaxSize().background(Background)) {
        Scaffold(
            containerColor = Background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (isPemilik) {
                    FloatingActionButton(
                        onClick = {
                            editingPembayaran = null
                            showCreateForm = true
                        },
                        containerColor = RoyalBlue,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Buat Tagihan")
                    }
                }
            }
        ) { innerPadding ->
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(7.dp))
                            Text("Pencarian dan Filter", fontWeight = FontWeight.Bold, color = DeepNavy, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.weight(1f))
                            if (adaFilterAktif) {
                                TextButton(onClick = { resetFilter() }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                                    Text("Reset", color = RoyalBlue, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (isPemilik) {
                            Spacer(modifier = Modifier.height(7.dp))
                            OutlinedTextField(
                                value = searchNama,
                                onValueChange = { searchNama = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("Cari nama penghuni...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted) },
                                shape = RoundedCornerShape(11.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalBlue,
                                    unfocusedBorderColor = Color(0xFFE2E8F0)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = filterBulan,
                                onValueChange = { filterBulan = it.filter(Char::isDigit).take(2) },
                                modifier = Modifier.weight(0.8f),
                                singleLine = true,
                                label = { Text("Bulan") },
                                placeholder = { Text("1-12") },
                                shape = RoundedCornerShape(11.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalBlue,
                                    unfocusedBorderColor = Color(0xFFE2E8F0)
                                )
                            )

                            Box(modifier = Modifier.weight(1.2f)) {
                                OutlinedButton(
                                    onClick = { showStatusMenu = true },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    contentPadding = PaddingValues(horizontal = 7.dp),
                                    shape = RoundedCornerShape(11.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepNavy)
                                ) {
                                    Text(filterStatus, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(Icons.Default.FilterAlt, contentDescription = "Pilih status", modifier = Modifier.size(16.dp))
                                }
                                DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
                                    statusOptions.forEach { status ->
                                        DropdownMenuItem(
                                            text = { Text(status) },
                                            onClick = { filterStatus = status; showStatusMenu = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isPemilik) "Riwayat Pembayaran" else "Daftar Tagihan", fontWeight = FontWeight.Bold, color = DeepNavy, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(color = RoyalBlue.copy(alpha = 0.09f), shape = RoundedCornerShape(50)) {
                        Text("${filteredData.size} data", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = RoyalBlue, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    when {
                        state.isLoading -> PembayaranLoadingState()
                        state.error != null -> {
                            Column(modifier = Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = state.error ?: "Terjadi kesalahan", color = DangerRed)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = viewModel::loadPembayaran, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)) {
                                    Text("Coba Lagi")
                                }
                            }
                        }
                        state.data.isEmpty() -> EmptyPembayaran("Belum ada pembayaran", "Data pembayaran akan muncul di sini.")
                        filteredData.isEmpty() -> EmptyPembayaran("Pembayaran tidak ditemukan", "Coba ubah kata kunci atau filter pencarian.") { resetFilter() }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 90.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(items = filteredData, key = { it.id }) { item ->
                                    PembayaranAnimatedItem {
                                        PembayaranCard(
                                            item = item,
                                            userRole = state.userRole,
                                            isSubmitting = state.isSubmitting,
                                            onUpload = {
                                                pendingUploadId = item.id
                                                launcher.launch("image/*")
                                            },
                                            onDetail = { selectedPembayaran = item }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.isSubmitting) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter), color = RoyalBlue)
                    }
                }
            }
        }

        if (showRejectConfirmDialog) {
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) showRejectConfirmDialog = false },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.White,
                title = { Text("Tolak Pembayaran", fontWeight = FontWeight.Bold, color = DeepNavy) },
                text = { Text("Status pembayaran akan dikembalikan menjadi Belum agar Penghuni dapat mengunggah ulang bukti transfer.", color = Muted) },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        onClick = {
                            val id = selectedPaymentId
                            if (id != null) {
                                viewModel.verifyPembayaran(id = id, approve = false)
                                showRejectConfirmDialog = false
                                if (selectedPembayaran?.id == id) selectedPembayaran = null
                            }
                        }
                    ) { Text("Tolak Pembayaran", color = Color.White) }
                },
                dismissButton = {
                    TextButton(enabled = !state.isSubmitting, onClick = { showRejectConfirmDialog = false }) {
                        Text("Batal", color = DeepNavy)
                    }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { if (!state.isSubmitting) showDeleteDialog = false },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.White,
                title = { Text("Hapus Tagihan", fontWeight = FontWeight.Bold, color = DeepNavy) },
                text = { Text("Apakah kamu yakin ingin menghapus tagihan ini? Data yang sudah dihapus tidak dapat dikembalikan.", color = Muted) },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        onClick = {
                            val id = selectedPaymentId
                            if (id != null) {
                                viewModel.deletePembayaran(id)
                                showDeleteDialog = false
                                if (selectedPembayaran?.id == id) selectedPembayaran = null
                            }
                        }
                    ) { Text("Ya, Hapus", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Batal", color = DeepNavy) }
                }
            )
        }
    }
}

@Composable
private fun PembayaranAnimatedItem(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(300), label = "paymentAlpha")
    val translationY by animateFloatAsState(if (visible) 0f else 24f, tween(300, easing = FastOutSlowInEasing), label = "paymentTranslation")
    LaunchedEffect(Unit) { visible = true }
    Box(modifier = Modifier.graphicsLayer { this.alpha = alpha; this.translationY = translationY }) { content() }
}

@Composable
private fun PembayaranCard(
    item: PembayaranResponse,
    userRole: String,
    isSubmitting: Boolean,
    onUpload: () -> Unit,
    onDetail: () -> Unit
) {
    var revealed by remember(item.id) { mutableStateOf(false) }
    var dragDistance by remember(item.id) { mutableFloatStateOf(0f) }
    val isPemilik = userRole.equals("Pemilik", ignoreCase = true)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .pointerInput(item.id) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount -> dragDistance += dragAmount },
                    onDragEnd = {
                        if (dragDistance < -30f) revealed = true
                        else if (dragDistance > 30f) revealed = false
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            modifier = Modifier.weight(1f).clickable { if (revealed) revealed = false else onDetail() },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier.fillMaxWidth().height(105.dp)
                        .background(Brush.linearGradient(listOf(DeepNavy, RoyalBlue)))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(item.namaPenghuni, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Kamar ${item.nomorKamar}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(modifier = Modifier.align(Alignment.TopEnd), color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(30.dp)) {
                        Text(item.status, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Column(modifier = Modifier.padding(15.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Periode Pembayaran", color = Muted, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text("${item.bulan}/${item.tahun}", color = DeepNavy, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Tagihan", color = Muted, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(item.jumlah), color = DeepNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(11.dp))
                    HorizontalDivider(color = Color(0xFFEEF1F5))

                    if (item.buktiPath != null) {
                        Spacer(modifier = Modifier.height(9.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bukti pembayaran sudah diunggah", color = Green, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (!isPemilik) {
                        if (item.status == "Belum") {
                            Spacer(modifier = Modifier.height(11.dp))
                            Button(
                                onClick = onUpload,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                shape = RoundedCornerShape(11.dp)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null)
                                Spacer(modifier = Modifier.width(7.dp))
                                Text("Upload Bukti Pembayaran")
                            }
                        }
                        if (item.status == "Menunggu") {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Bukti sedang menunggu verifikasi Pemilik.", color = Gold, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(9.dp))
                    Text(
                        text = if (revealed) "Geser kanan untuk tutup" else "Geser kiri untuk Detail",
                        color = Muted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        AnimatedVisibility(visible = revealed) {
            Surface(
                modifier = Modifier.width(84.dp).fillMaxHeight().clip(RoundedCornerShape(18.dp))
                    .clickable { revealed = false; onDetail() },
                shape = RoundedCornerShape(18.dp),
                color = RoyalBlue
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = "Detail", tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Detail", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun PembayaranLoadingState() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(4) {
            Card(modifier = Modifier.fillMaxWidth().height(185.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column {
                    Box(Modifier.fillMaxWidth().height(90.dp).background(Color(0xFFE7EDF5)))
                    Column(Modifier.padding(15.dp)) {
                        Box(Modifier.fillMaxWidth(0.5f).height(14.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE7EDF5)))
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE7EDF5)))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPembayaran(title: String, description: String, onReset: (() -> Unit)? = null) {
    Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = DeepNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(5.dp))
        Text(description, color = Muted, style = MaterialTheme.typography.bodySmall)
        if (onReset != null) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onReset) { Text("Reset Filter") }
        }
    }
}