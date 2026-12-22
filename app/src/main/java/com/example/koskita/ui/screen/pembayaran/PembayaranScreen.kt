package com.example.koskita.ui.screen.pembayaran

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembayaranScreen(
    viewModel: PembayaranViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showGenerateDialog by remember { mutableStateOf(false) }
    // id tagihan yang sedang dipilih untuk diupload buktinya
    var pendingUploadId by remember { mutableStateOf<Int?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val id = pendingUploadId
        pendingUploadId = null
        if (uri != null && id != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) viewModel.uploadBukti(id, bytes, mime)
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Daftar Pembayaran") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (state.userRole == "Pemilik") {
                        IconButton(onClick = { showGenerateDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Buat Tagihan Bulanan")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                state.error != null -> Text(
                    text = state.error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
                state.data.isEmpty() -> Text("Belum ada tagihan.", modifier = Modifier.align(Alignment.Center))
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.data, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.namaPenghuni, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Kamar: ${item.nomorKamar}")
                                    Text("Periode: ${item.bulan}/${item.tahun}")
                                    Text("Jumlah: Rp ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.jumlah)}")
                                    Text("Status: ${item.status}", color = when (item.status) {
                                        "Lunas" -> MaterialTheme.colorScheme.primary
                                        "Menunggu" -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.error
                                    })
                                    if (item.buktiPath != null) {
                                        Text("Bukti: Ada", color = MaterialTheme.colorScheme.secondary)
                                    }
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (state.userRole == "Penghuni" && item.status == "Belum") {
                                        IconButton(onClick = {
                                            pendingUploadId = item.id
                                            launcher.launch("image/*")
                                        }) {
                                            Icon(Icons.Default.CloudUpload, contentDescription = "Upload Bukti", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    if (state.userRole == "Pemilik" && item.status == "Menunggu") {
                                        Row {
                                            IconButton(onClick = { viewModel.verifyPembayaran(item.id, true) }) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Approve", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { viewModel.verifyPembayaran(item.id, false) }) {
                                                Icon(Icons.Default.Close, contentDescription = "Reject", tint = MaterialTheme.colorScheme.error)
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

        if (showGenerateDialog) {
            val now = LocalDate.now()
            var bulan by remember { mutableStateOf(now.monthValue.toString()) }
            var tahun by remember { mutableStateOf(now.year.toString()) }
            AlertDialog(
                onDismissRequest = { showGenerateDialog = false },
                title = { Text("Buat Tagihan Bulanan") },
                text = {
                    Column {
                        Text(
                            "Membuat tagihan untuk semua penghuni aktif di bulan ini.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = bulan, onValueChange = { bulan = it.filter(Char::isDigit) }, label = { Text("Bulan (1-12)") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = tahun, onValueChange = { tahun = it.filter(Char::isDigit) }, label = { Text("Tahun") }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val b = bulan.toIntOrNull()
                        val t = tahun.toIntOrNull()
                        if (b != null && t != null && b in 1..12) {
                            viewModel.generateTagihan(b, t)
                            showGenerateDialog = false
                        }
                    }) { Text("Buat") }
                },
                dismissButton = { TextButton(onClick = { showGenerateDialog = false }) { Text("Batal") } }
            )
        }
    }
}