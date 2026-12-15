package com.example.koskita.ui.screen.kamar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KamarScreen(
    viewModel: KamarViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showFormDialog by remember { mutableStateOf(false) }
    var editingKamar by remember { mutableStateOf<com.example.koskita.data.remote.dto.KamarResponse?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Kamar") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (state.userRole == "Pemilik") {
                        IconButton(onClick = {
                            editingKamar = null
                            showFormDialog = true
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah Kamar")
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
                state.data.isEmpty() -> Text("Belum ada data kamar.", modifier = Modifier.align(Alignment.Center))
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.data) { kamar ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Kamar ${kamar.nomorKamar}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("Tipe: ${kamar.tipe}")
                                        Text("Harga: Rp ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(kamar.hargaPerBulan)}/bulan")
                                        Text("Status: ${kamar.status}", color = when(kamar.status) {
                                            "Kosong" -> MaterialTheme.colorScheme.primary
                                            "Terisi" -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.error
                                        })
                                        if (!kamar.fasilitas.isNullOrBlank()) {
                                            Text("Fasilitas: ${kamar.fasilitas}")
                                        }
                                    }
                                    if (state.userRole == "Pemilik") {
                                        Column {
                                            IconButton(onClick = {
                                                editingKamar = kamar
                                                showFormDialog = true
                                            }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            if (kamar.status != "Terisi") {
                                                IconButton(onClick = { viewModel.deleteKamar(kamar.id) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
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

        if (showFormDialog) {
            KamarFormDialog(
                initial = editingKamar,
                onDismiss = { showFormDialog = false },
                onSubmit = { request ->
                    if (editingKamar != null) {
                        viewModel.updateKamar(editingKamar!!.id, request)
                    } else {
                        viewModel.createKamar(request)
                    }
                    showFormDialog = false
                }
            )
        }
    }
}

@Composable
fun KamarFormDialog(
    initial: com.example.koskita.data.remote.dto.KamarResponse?,
    onDismiss: () -> Unit,
    onSubmit: (com.example.koskita.data.remote.dto.KamarRequest) -> Unit
) {
    var nomor by remember { mutableStateOf(initial?.nomorKamar ?: "") }
    var tipe by remember { mutableStateOf(initial?.tipe ?: "") }
    var harga by remember { mutableStateOf(initial?.hargaPerBulan?.toLong()?.toString() ?: "") }
    var fasilitas by remember { mutableStateOf(initial?.fasilitas ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: "Kosong") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kamar" else "Edit Kamar") },
        text = {
            Column {
                OutlinedTextField(value = nomor, onValueChange = { nomor = it }, label = { Text("Nomor Kamar") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = tipe, onValueChange = { tipe = it }, label = { Text("Tipe") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = harga, onValueChange = { harga = it }, label = { Text("Harga per Bulan") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = fasilitas, onValueChange = { fasilitas = it }, label = { Text("Fasilitas") })
                Spacer(modifier = Modifier.height(8.dp))
                Text("Status:", style = MaterialTheme.typography.labelMedium)
                Row {
                    listOf("Kosong", "Nonaktif").forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val hargaValue = harga.toDoubleOrNull() ?: 0.0
                onSubmit(
                    com.example.koskita.data.remote.dto.KamarRequest(
                        nomorKamar = nomor.trim(),
                        tipe = tipe.trim(),
                        hargaPerBulan = hargaValue,
                        fasilitas = fasilitas.trim().ifBlank { null },
                        status = status
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}