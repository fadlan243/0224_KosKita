package com.example.koskita.ui.screen.pembayaran

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val Gold = Color(0xFFF59E0B)
private val Green = Color(0xFF10B981)
private val Background = Color(0xFFF4F7FC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembayaranScreen(
    viewModel: PembayaranViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showGenerateDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var pendingUploadId by remember { mutableStateOf<Int?>(null) }
    var selectedPaymentId by remember { mutableStateOf<Int?>(null) }

    var alasanPenolakan by remember { mutableStateOf("") }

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

    Scaffold(
        containerColor = Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Daftar Pembayaran",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepNavy,
                    titleContentColor = Color.White
                ),
                actions = {
                    if (state.userRole == "Pemilik") {
                        IconButton(
                            onClick = {
                                showGenerateDialog = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Buat Tagihan",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = RoyalBlue
                    )
                }

                state.error != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error ?: "Terjadi kesalahan",
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = viewModel::loadPembayaran
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                state.data.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada tagihan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Data pembayaran akan muncul di sini.",
                            color = Color.Gray
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.data,
                            key = { it.id }
                        ) { item ->

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 3.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {

                                    // INFORMASI PENGHUNI
                                    Text(
                                        text = item.namaPenghuni,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Kamar: ${item.nomorKamar}",
                                        color = Color.DarkGray
                                    )

                                    Text(
                                        text = "Periode: ${item.bulan}/${item.tahun}",
                                        color = Color.DarkGray
                                    )

                                    Text(
                                        text = "Jumlah: ${
                                            NumberFormat.getCurrencyInstance(
                                                Locale("id", "ID")
                                            ).format(item.jumlah)
                                        }",
                                        fontWeight = FontWeight.SemiBold,
                                        color = DeepNavy
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // STATUS PEMBAYARAN
                                    val statusColor = when (item.status) {
                                        "Lunas" -> Green
                                        "Menunggu" -> Gold
                                        else -> Color(0xFFDC2626)
                                    }

                                    Surface(
                                        color = statusColor.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = item.status,
                                            modifier = Modifier.padding(
                                                horizontal = 14.dp,
                                                vertical = 6.dp
                                            ),
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // ALASAN PENOLAKAN
                                    if (!item.alasanPenolakan.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(12.dp))

                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            color = Color(0xFFFFF1F2),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Text(
                                                    text = "Alasan Penolakan",
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB91C1C)
                                                )

                                                Spacer(
                                                    modifier = Modifier.height(4.dp)
                                                )

                                                Text(
                                                    text = item.alasanPenolakan,
                                                    color = Color(0xFF7F1D1D)
                                                )
                                            }
                                        }
                                    }

                                    if (item.buktiPath != null) {
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Bukti pembayaran: Sudah diunggah",
                                            color = Green,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    // AKSI PEMBAYARAN
                                    Spacer(modifier = Modifier.height(12.dp))

                                    HorizontalDivider(
                                        color = Color(0xFFE5E7EB)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    when (state.userRole) {

                                        // AKSI PENGHUNI
                                        "Penghuni" -> {
                                            if (item.status == "Belum") {
                                                Button(
                                                    onClick = {
                                                        pendingUploadId = item.id
                                                        launcher.launch("image/*")
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    enabled = !state.isSubmitting,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = RoyalBlue
                                                    ),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.CloudUpload,
                                                        contentDescription = null
                                                    )

                                                    Spacer(
                                                        modifier = Modifier.width(8.dp)
                                                    )

                                                    Text(
                                                        if (!item.alasanPenolakan.isNullOrBlank()) {
                                                            "Upload Ulang Bukti"
                                                        } else {
                                                            "Upload Bukti Pembayaran"
                                                        }
                                                    )
                                                }
                                            }

                                            if (item.status == "Menunggu") {
                                                Text(
                                                    text = "Bukti sedang menunggu verifikasi Pemilik.",
                                                    color = Gold,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }

                                        // AKSI PEMILIK
                                        "Pemilik" -> {
                                            if (item.status == "Menunggu") {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Button(
                                                        onClick = {
                                                            viewModel.verifyPembayaran(
                                                                id = item.id,
                                                                approve = true
                                                            )
                                                        },
                                                        modifier = Modifier.weight(1f),
                                                        enabled = !state.isSubmitting,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = Green
                                                        ),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.CheckCircle,
                                                            contentDescription = null
                                                        )

                                                        Spacer(
                                                            modifier = Modifier.width(4.dp)
                                                        )

                                                        Text("Setujui")
                                                    }

                                                    OutlinedButton(
                                                        onClick = {
                                                            selectedPaymentId = item.id
                                                            alasanPenolakan = ""
                                                            showRejectDialog = true
                                                        },
                                                        modifier = Modifier.weight(1f),
                                                        enabled = !state.isSubmitting,
                                                        colors = ButtonDefaults.outlinedButtonColors(
                                                            contentColor = Color(0xFFDC2626)
                                                        ),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Close,
                                                            contentDescription = null
                                                        )

                                                        Spacer(
                                                            modifier = Modifier.width(4.dp)
                                                        )

                                                        Text("Tolak")
                                                    }
                                                }
                                            }

                                            if (item.status == "Belum") {
                                                OutlinedButton(
                                                    onClick = {
                                                        selectedPaymentId = item.id
                                                        showDeleteDialog = true
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    enabled = !state.isSubmitting,
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        contentColor = Color(0xFFDC2626)
                                                    ),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = null
                                                    )

                                                    Spacer(
                                                        modifier = Modifier.width(8.dp)
                                                    )

                                                    Text("Hapus Tagihan")
                                                }
                                            }
                                        }
                                    }
                                }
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

        // ========================================================
        // DIALOG GENERATE TAGIHAN
        // ========================================================
        if (showGenerateDialog) {
            val now = LocalDate.now()

            var bulan by remember {
                mutableStateOf(now.monthValue.toString())
            }

            var tahun by remember {
                mutableStateOf(now.year.toString())
            }

            AlertDialog(
                onDismissRequest = {
                    showGenerateDialog = false
                },
                title = {
                    Text(
                        "Buat Tagihan Bulanan",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text(
                            "Membuat tagihan untuk semua penghuni aktif."
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = bulan,
                            onValueChange = {
                                bulan = it.filter(Char::isDigit).take(2)
                            },
                            label = { Text("Bulan (1-12)") },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = tahun,
                            onValueChange = {
                                tahun = it.filter(Char::isDigit).take(4)
                            },
                            label = { Text("Tahun") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !state.isSubmitting,
                        onClick = {
                            val b = bulan.toIntOrNull()
                            val t = tahun.toIntOrNull()

                            if (b != null && t != null &&
                                b in 1..12 && t in 2000..9999
                            ) {
                                viewModel.generateTagihan(b, t)
                                showGenerateDialog = false
                            }
                        }
                    ) {
                        Text("Buat")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showGenerateDialog = false
                        }
                    ) {
                        Text("Batal")
                    }
                }
            )
        }

        // ========================================================
        // DIALOG ALASAN PENOLAKAN
        // ========================================================
        if (showRejectDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!state.isSubmitting) {
                        showRejectDialog = false
                    }
                },
                title = {
                    Text(
                        "Tolak Pembayaran",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text(
                            "Masukkan alasan penolakan agar Penghuni mengetahui bagian yang perlu diperbaiki."
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = alasanPenolakan,
                            onValueChange = {
                                alasanPenolakan = it.take(500)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Alasan Penolakan")
                            },
                            placeholder = {
                                Text("Contoh: Bukti pembayaran tidak jelas.")
                            },
                            minLines = 3,
                            maxLines = 5,
                            supportingText = {
                                Text("${alasanPenolakan.length}/500 karakter")
                            },
                            isError = alasanPenolakan.isBlank()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting &&
                                alasanPenolakan.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626)
                        ),
                        onClick = {
                            val id = selectedPaymentId

                            if (id != null) {
                                viewModel.verifyPembayaran(
                                    id = id,
                                    approve = false,
                                    alasanPenolakan = alasanPenolakan.trim()
                                )

                                showRejectDialog = false
                            }
                        }
                    ) {
                        Text("Tolak Pembayaran")
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !state.isSubmitting,
                        onClick = {
                            showRejectDialog = false
                        }
                    ) {
                        Text("Batal")
                    }
                }
            )
        }

        // ========================================================
        // DIALOG KONFIRMASI HAPUS
        // ========================================================
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!state.isSubmitting) {
                        showDeleteDialog = false
                    }
                },
                title = {
                    Text(
                        "Hapus Tagihan",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        "Apakah kamu yakin ingin menghapus tagihan ini? Data yang sudah dihapus tidak dapat dikembalikan."
                    )
                },
                confirmButton = {
                    Button(
                        enabled = !state.isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626)
                        ),
                        onClick = {
                            val id = selectedPaymentId

                            if (id != null) {
                                viewModel.deletePembayaran(id)
                                showDeleteDialog = false
                            }
                        }
                    ) {
                        Text("Ya, Hapus")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                        }
                    ) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}