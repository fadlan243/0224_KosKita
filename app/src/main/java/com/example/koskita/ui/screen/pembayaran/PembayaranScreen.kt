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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembayaranScreen(
    viewModel: PembayaranViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Logika Dialog Generate Tagihan
    var showGenerateDialog by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bytes = context.contentResolver.openInputStream(it)?.use { input -> input.readBytes() }
            if (bytes != null) {
                // Panggil fungsi upload (kita tentukan ID-nya nanti lewat tombol)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Pembayaran") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    // Hanya Pemilik yang bisa generate tagihan
                    if (state.userRole == "Pemilik") {
                        IconButton(onClick = { showGenerateDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Buat Tagihan")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                state.error != null -> {
                    Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                state.data.isEmpty() -> {
                    Text("Belum ada tagihan.", modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.data) { item ->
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
                                        Text("Status: ${item.status}", color = when(item.status) {
                                            "Lunas" -> MaterialTheme.colorScheme.primary
                                            "Menunggu" -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.error
                                        })
                                        if (item.buktiPath != null) {
                                            Text("Bukti: Ada", color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }

                                    // Aksi berdasarkan role dan status
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (state.userRole == "Penghuni" && item.status == "Belum") {
                                            IconButton(onClick = {
                                                // Pilih gambar via launcher (implementasi lengkap nanti)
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
        }

        // Dialog Generate Tagihan
        if (showGenerateDialog) {
            var bulan by remember { mutableStateOf("12") }
            var tahun by remember { mutableStateOf("2026") }
            AlertDialog(
                onDismissRequest = { showGenerateDialog = false },
                title = { Text("Buat Tagihan Bulanan") },
                text = {
                    Column {
                        OutlinedTextField(value = bulan, onValueChange = { bulan = it }, label = { Text("Bulan (1-12)") })
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = tahun, onValueChange = { tahun = it }, label = { Text("Tahun") })
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.generateTagihan(bulan.toIntOrNull() ?: 12, tahun.toIntOrNull() ?: 2026)
                        showGenerateDialog = false
                    }) { Text("Buat") }
                },
                dismissButton = {
                    TextButton(onClick = { showGenerateDialog = false }) { Text("Batal") }
                }
            )
        }
    }
}