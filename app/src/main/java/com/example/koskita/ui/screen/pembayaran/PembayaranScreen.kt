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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.PembayaranResponse
import java.text.NumberFormat
import java.time.LocalDate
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

    var showCreateDialog by remember { mutableStateOf(false) }
    var showRejectConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var editingPembayaran by remember { mutableStateOf<PembayaranResponse?>(null) }

    var pendingUploadId by remember { mutableStateOf<Int?>(null) }
    var selectedPaymentId by remember { mutableStateOf<Int?>(null) }

    var selectedPembayaran by remember {
        mutableStateOf<PembayaranResponse?>(null)
    }

    var searchNama by remember { mutableStateOf("") }
    var filterBulan by remember { mutableStateOf("") }
    var filterTahun by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("Semua") }
    var showStatusMenu by remember { mutableStateOf(false) }

    val statusOptions = listOf("Semua", "Belum", "Menunggu", "Lunas")

    val filteredData = remember(
        state.data,
        searchNama,
        filterBulan,
        filterTahun,
        filterStatus,
        isPemilik
    ) {
        state.data.filter { item ->
            val cocokNama = !isPemilik || searchNama.isBlank() ||
                    item.namaPenghuni.contains(searchNama.trim(), ignoreCase = true)

            val bulan = filterBulan.toIntOrNull()
            val cocokBulan = !isPemilik || filterBulan.isBlank() ||
                    (bulan != null && item.bulan == bulan)

            val tahun = filterTahun.toIntOrNull()
            val cocokTahun = !isPemilik || filterTahun.isBlank() ||
                    (tahun != null && item.tahun == tahun)

            val cocokStatus = !isPemilik || filterStatus == "Semua" ||
                    item.status.equals(filterStatus, ignoreCase = true)

            cocokNama && cocokBulan && cocokTahun && cocokStatus
        }
    }

    val adaFilterAktif = searchNama.isNotBlank() ||
            filterBulan.isNotBlank() ||
            filterTahun.isNotBlank() ||
            filterStatus != "Semua"

    fun resetFilter() {
        searchNama = ""
        filterBulan = ""
        filterTahun = ""
        filterStatus = "Semua"
    }

    BackHandler(enabled = selectedPembayaran != null) {
        selectedPembayaran = null
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val id = pendingUploadId
        pendingUploadId = null

        if (uri != null && id != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = context.contentResolver
                .openInputStream(uri)
                ?.use { it.readBytes() }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Scaffold(
            containerColor = Background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (isPemilik) {
                    FloatingActionButton(
                        onClick = { showCreateDialog = true },
                        containerColor = RoyalBlue,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Buat Tagihan"
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isPemilik) "Daftar Pembayaran" else "Tagihan Saya",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Text(
                            text = if (isPemilik) {
                                "Kelola dan pantau pembayaran kos"
                            } else {
                                "Pantau tagihan dan unggah bukti transfer Anda"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                    }
                }

                if (isPemilik) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = DeepNavy,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = "Pencarian dan Filter",
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (adaFilterAktif) {
                                    TextButton(
                                        onClick = { resetFilter() },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                    ) {
                                        Text(
                                            text = "Reset",
                                            color = RoyalBlue,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(7.dp))

                            OutlinedTextField(
                                value = searchNama,
                                onValueChange = { searchNama = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("Cari nama penghuni...") },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = Muted)
                                },
                                shape = RoundedCornerShape(11.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalBlue,
                                    unfocusedBorderColor = Color(0xFFE2E8F0)
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = filterBulan,
                                    onValueChange = {
                                        filterBulan = it.filter(Char::isDigit).take(2)
                                    },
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

                                OutlinedTextField(
                                    value = filterTahun,
                                    onValueChange = {
                                        filterTahun = it.filter(Char::isDigit).take(4)
                                    },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    label = { Text("Tahun") },
                                    placeholder = { Text("2026") },
                                    shape = RoundedCornerShape(11.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalBlue,
                                        unfocusedBorderColor = Color(0xFFE2E8F0)
                                    )
                                )

                                Box(modifier = Modifier.weight(1.2f)) {
                                    OutlinedButton(
                                        onClick = { showStatusMenu = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp),
                                        contentPadding = PaddingValues(horizontal = 7.dp),
                                        shape = RoundedCornerShape(11.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepNavy)
                                    ) {
                                        Text(
                                            text = filterStatus,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Default.FilterAlt,
                                            contentDescription = "Pilih status",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = showStatusMenu,
                                        onDismissRequest = { showStatusMenu = false }
                                    ) {
                                        statusOptions.forEach { status ->
                                            DropdownMenuItem(
                                                text = { Text(status) },
                                                onClick = {
                                                    filterStatus = status
                                                    showStatusMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPemilik) "Riwayat Pembayaran" else "Daftar Tagihan",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        color = RoyalBlue.copy(alpha = 0.09f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${filteredData.size} data",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = RoyalBlue,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when {
                        state.isLoading -> PembayaranLoadingState()
                        state.error != null -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = state.error ?: "Terjadi kesalahan",
                                    color = DangerRed
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = viewModel::loadPembayaran,
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                                ) {
                                    Text("Coba Lagi")
                                }
                            }
                        }
                        state.data.isEmpty() -> {
                            EmptyPembayaran(
                                title = "Belum ada pembayaran",
                                description = "Data pembayaran akan muncul di sini."
                            )
                        }
                        filteredData.isEmpty() -> {
                            EmptyPembayaran(
                                title = "Pembayaran tidak ditemukan",
                                description = "Coba ubah kata kunci atau filter pencarian.",
                                onReset = if (isPemilik) { { resetFilter() } } else null
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 14.dp,
                                    end = 14.dp,
                                    top = 2.dp,
                                    bottom = 90.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = filteredData,
                                    key = { it.id }
                                ) { item ->
                                    PembayaranAnimatedItem {
                                        PembayaranCard(
                                            item = item,
                                            userRole = state.userRole,
                                            isSubmitting = state.isSubmitting,
                                            onUpload = {
                                                pendingUploadId = item.id
                                                launcher.launch("image/*")
                                            },
                                            onApprove = {
                                                viewModel.verifyPembayaran(id = item.id, approve = true)
                                            },
                                            onReject = {
                                                selectedPaymentId = item.id
                                                showRejectConfirmDialog = true
                                            },
                                            onEdit = {
                                                editingPembayaran = item
                                            },
                                            onDelete = {
                                                selectedPaymentId = item.id
                                                showDeleteDialog = true
                                            },
                                            onDetail = {
                                                selectedPembayaran = item
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.isSubmitting) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            color = RoyalBlue
                        )
                    }
                }
            }
        }

        selectedPembayaran?.let { pembayaran ->
            DetailPembayaranScreen(
                pembayaran = pembayaran,
                onBack = { selectedPembayaran = null }
            )
        }

        // DIALOG BUAT TAGIHAN MANUAL (100% SRS: REQ-BYR-01 & 02)
        if (showCreateDialog) {
            val now = LocalDate.now()

            var selectedPenghuniId by remember {
                mutableStateOf(state.penghuniAktif.firstOrNull()?.id)
            }
            var expandedPenghuni by remember { mutableStateOf(false) }

            var bulan by remember { mutableStateOf(now.monthValue.toString()) }
            var tahun by remember { mutableStateOf(now.year.toString()) }
            var jumlah by remember { mutableStateOf("") }
            var validationMsg by remember { mutableStateOf<String?>(null) }

            val selectedPenghuni = state.penghuniAktif.find { it.id == selectedPenghuniId }

            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.White,
                title = {
                    Text("Buat Tagihan", fontWeight = FontWeight.Bold, color = DeepNavy)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expandedPenghuni = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepNavy)
                            ) {
                                Text(
                                    text = selectedPenghuni?.let {
                                        "${it.namaLengkap} (Kamar ${it.nomorKamar})"
                                    } ?: "Pilih penghuni aktif...",
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.FilterAlt, contentDescription = null)
                            }

                            DropdownMenu(
                                expanded = expandedPenghuni,
                                onDismissRequest = { expandedPenghuni = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                if (state.penghuniAktif.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Tidak ada penghuni aktif") },
                                        onClick = { expandedPenghuni = false }
                                    )
                                } else {
                                    state.penghuniAktif.forEach { p ->
                                        DropdownMenuItem(
                                            text = {
                                                Text("${p.namaLengkap} - Kamar ${p.nomorKamar}")
                                            },
                                            onClick = {
                                                selectedPenghuniId = p.id
                                                expandedPenghuni = false
                                                validationMsg = null
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = jumlah,
                            onValueChange = {
                                jumlah = it.filter(Char::isDigit)
                                validationMsg = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Jumlah Pembayaran (Rp)") },
                            placeholder = { Text("Contoh: 750000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = bulan,
                                onValueChange = {
                                    bulan = it.filter(Char::isDigit).take(2)
                                    validationMsg = null
                                },
                                modifier = Modifier.weight(1f),
                                label = { Text("Bulan (1-12)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = tahun,
                                onValueChange = {
                                    tahun = it.filter(Char::isDigit).take(4)
                                    validationMsg = null
                                },
                                modifier = Modifier.weight(1f),
                                label = { Text("Tahun") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }

                        if (validationMsg != null) {
                            Text(
                                text = validationMsg.orEmpty(),
                                color = DangerRed,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        onClick = {
                            val pId = selectedPenghuniId
                            val b = bulan.toIntOrNull()
                            val t = tahun.toIntOrNull()
                            val j = jumlah.toDoubleOrNull()
                            when {
                                pId == null -> validationMsg = "Silakan pilih penghuni terlebih dahulu."
                                b == null || b !in 1..12 -> validationMsg = "Bulan harus antara 1 sampai 12."
                                t == null || t !in 2000..9999 -> validationMsg = "Tahun tidak valid."
                                j == null || j <= 0.0 -> validationMsg = "Jumlah pembayaran harus lebih dari 0."
                                else -> {
                                    viewModel.createPembayaran(pId, b, t, j)
                                    showCreateDialog = false
                                }
                            }
                        }
                    ) {
                        Text("Simpan", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("Batal", color = DeepNavy)
                    }
                }
            )
        }

        // DIALOG EDIT TAGIHAN (REQ-BYR-08)
        editingPembayaran?.let { target ->
            var bulanText by remember(target.id) { mutableStateOf(target.bulan.toString()) }
            var tahunText by remember(target.id) { mutableStateOf(target.tahun.toString()) }
            var jumlahText by remember(target.id) { mutableStateOf(target.jumlah.toLong().toString()) }
            var errorMsg by remember(target.id) { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { editingPembayaran = null },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.White,
                title = {
                    Text("Edit Tagihan", fontWeight = FontWeight.Bold, color = DeepNavy)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Penghuni: ${target.namaPenghuni} (Kamar ${target.nomorKamar})",
                            color = Muted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = bulanText,
                            onValueChange = {
                                bulanText = it.filter(Char::isDigit).take(2)
                                errorMsg = null
                            },
                            label = { Text("Bulan (1-12)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tahunText,
                            onValueChange = {
                                tahunText = it.filter(Char::isDigit).take(4)
                                errorMsg = null
                            },
                            label = { Text("Tahun") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = jumlahText,
                            onValueChange = {
                                jumlahText = it.filter(Char::isDigit)
                                errorMsg = null
                            },
                            label = { Text("Jumlah Pembayaran (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        if (errorMsg != null) {
                            Text(errorMsg.orEmpty(), color = DangerRed, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        onClick = {
                            val b = bulanText.toIntOrNull()
                            val t = tahunText.toIntOrNull()
                            val j = jumlahText.toDoubleOrNull()
                            when {
                                b == null || b !in 1..12 -> errorMsg = "Bulan harus 1 sampai 12."
                                t == null || t !in 2000..9999 -> errorMsg = "Tahun tidak valid."
                                j == null || j <= 0.0 -> errorMsg = "Jumlah harus lebih dari 0."
                                else -> {
                                    viewModel.updatePembayaran(target.id, b, t, j)
                                    editingPembayaran = null
                                }
                            }
                        }
                    ) {
                        Text("Simpan", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingPembayaran = null }) {
                        Text("Batal", color = DeepNavy)
                    }
                }
            )
        }

        // DIALOG KONFIRMASI TOLAK BUKTI (TANPA ALASAN PENOLAKAN - REQ-BYR-11)
        if (showRejectConfirmDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!state.isSubmitting) showRejectConfirmDialog = false
                },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.White,
                title = {
                    Text("Tolak Pembayaran", fontWeight = FontWeight.Bold, color = DeepNavy)
                },
                text = {
                    Text(
                        "Status pembayaran akan dikembalikan menjadi Belum agar Penghuni dapat mengunggah ulang bukti transfer.",
                        color = Muted
                    )
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        onClick = {
                            val id = selectedPaymentId
                            if (id != null) {
                                viewModel.verifyPembayaran(id = id, approve = false)
                                showRejectConfirmDialog = false
                            }
                        }
                    ) {
                        Text("Tolak Pembayaran", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !state.isSubmitting,
                        onClick = { showRejectConfirmDialog = false }
                    ) {
                        Text("Batal", color = DeepNavy)
                    }
                }
            )
        }

        // DIALOG KONFIRMASI HAPUS
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!state.isSubmitting) showDeleteDialog = false
                },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.White,
                title = {
                    Text("Hapus Tagihan", fontWeight = FontWeight.Bold, color = DeepNavy)
                },
                text = {
                    Text(
                        "Apakah kamu yakin ingin menghapus tagihan ini? Data yang sudah dihapus tidak dapat dikembalikan.",
                        color = Muted
                    )
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        onClick = {
                            val id = selectedPaymentId
                            if (id != null) {
                                viewModel.deletePembayaran(id)
                                showDeleteDialog = false
                            }
                        }
                    ) {
                        Text("Ya, Hapus", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Batal", color = DeepNavy)
                    }
                }
            )
        }
    }
}

@Composable
private fun PembayaranAnimatedItem(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(300),
        label = "paymentAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 24f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "paymentTranslation"
    )

    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = translationY
        }
    ) {
        content()
    }
}

@Composable
private fun PembayaranCard(
    item: PembayaranResponse,
    userRole: String,
    isSubmitting: Boolean,
    onUpload: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDetail: () -> Unit
) {
    var revealed by remember(item.id) { mutableStateOf(false) }
    var dragDistance by remember(item.id) { mutableFloatStateOf(0f) }
    val isPemilik = userRole.equals("Pemilik", ignoreCase = true)

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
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
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(105.dp)
                        .background(Brush.linearGradient(colors = listOf(DeepNavy, RoyalBlue)))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(
                            text = item.namaPenghuni,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kamar ${item.nomorKamar}",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd),
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text(
                            text = item.status,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Column(modifier = Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Periode Pembayaran", color = Muted, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${item.bulan}/${item.tahun}",
                                color = DeepNavy,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Tagihan", color = Muted, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(item.jumlah),
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(11.dp))
                    HorizontalDivider(color = Color(0xFFEEF1F5))

                    if (item.buktiPath != null) {
                        Spacer(modifier = Modifier.height(9.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Green,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Bukti pembayaran sudah diunggah",
                                color = Green,
                                style = MaterialTheme.typography.bodySmall
                            )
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
                            Text(
                                text = "Bukti sedang menunggu verifikasi Pemilik.",
                                color = Gold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (isPemilik) {
                        if (item.status == "Menunggu") {
                            Spacer(modifier = Modifier.height(11.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onApprove,
                                    modifier = Modifier.weight(1f),
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Setujui")
                                }
                                OutlinedButton(
                                    onClick = onReject,
                                    modifier = Modifier.weight(1f),
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tolak")
                                }
                            }
                        }

                        if (item.status == "Belum") {
                            Spacer(modifier = Modifier.height(11.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onEdit,
                                    modifier = Modifier.weight(1f),
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit")
                                }
                                OutlinedButton(
                                    onClick = onDelete,
                                    modifier = Modifier.weight(1f),
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Hapus")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(9.dp))
                    Text(
                        text = if (revealed) "Geser ke kanan untuk menutup" else "Geser ke kiri untuk melihat detail",
                        color = Muted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        AnimatedVisibility(visible = revealed) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    modifier = Modifier
                        .width(105.dp)
                        .clickable {
                            revealed = false
                            onDetail()
                        },
                    color = RoyalBlue,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Detail",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Detail",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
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
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .background(Color(0xFFE7EDF5))
                    )
                    Column(modifier = Modifier.padding(15.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE7EDF5))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE7EDF5))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPembayaran(
    title: String,
    description: String,
    onReset: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, color = DeepNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(5.dp))
        Text(description, color = Muted, style = MaterialTheme.typography.bodySmall)
        if (onReset != null) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onReset) { Text("Reset Filter") }
        }
    }
}