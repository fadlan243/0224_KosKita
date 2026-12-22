package com.example.koskita.ui.screen.penghuni

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.UserResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.koskita.data.remote.dto.KamarResponse
import androidx.compose.material.icons.filled.Edit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenghuniScreen(
    viewModel: PenghuniViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PenghuniResponse?>(null) }
    var deleting by remember { mutableStateOf<PenghuniResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
    }
    LaunchedEffect(state.actionSuccess) {
        state.actionSuccess?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Penghuni") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.loadFormOptions()
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Penghuni")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.loadPenghuni(it.ifBlank { null })
                },
                label = { Text("Cari nama, No HP, nomor kamar...") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true
            )

            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.data.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada penghuni.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.data, key = { it.id }) { p ->
                        PenghuniCard(
                            penghuni = p,
                            onEdit = { editing = p },
                            onDelete = { deleting = p }
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        PenghuniFormDialog(
            availableUsers = state.availableUsers,
            availableKamar = state.availableKamar,
            onDismiss = { showForm = false },
            onSubmit = { userId, kamarId, noHp, tanggalMasuk ->
                viewModel.createPenghuni(userId, kamarId, noHp, tanggalMasuk)
                showForm = false
            }
        )
    }

    deleting?.let { target ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Keluarkan Penghuni?") },
            text = { Text("Penghuni ${target.namaLengkap} akan dikeluarkan dari kamar ${target.nomorKamar}.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePenghuni(target.id)
                    deleting = null
                }) { Text("Ya, Keluarkan", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Batal") }
            }
        )
    }

    editing?.let { target ->
        PenghuniEditDialog(
            penghuni = target,
            onDismiss = { editing = null },
            onSubmit = { nama, noHp ->
                viewModel.updatePenghuni(target.id, nama, noHp)
                editing = null
            }
        )
    }
}

@Composable
private fun PenghuniCard(
    penghuni: PenghuniResponse,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(penghuni.namaLengkap, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Kamar ${penghuni.nomorKamar} · ${penghuni.noHp}",
                    style = MaterialTheme.typography.bodySmall)
                Text("Masuk: ${penghuni.tanggalMasuk}" +
                        (penghuni.tanggalKeluar?.let { " · Keluar: $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                val statusColor = if (penghuni.status == "Aktif") MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(penghuni.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold)
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
            }
            if (penghuni.status == "Aktif") {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Keluarkan", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun PenghuniFormDialog(
    availableUsers: List<UserResponse>,
    availableKamar: List<KamarResponse>,
    onDismiss: () -> Unit,
    onSubmit: (userId: Int, kamarId: Int, noHp: String, tanggalMasuk: String) -> Unit
) {
    var selectedUserId by remember { mutableStateOf<Int?>(null) }
    var selectedKamarId by remember { mutableStateOf<Int?>(null) }
    var noHp by remember { mutableStateOf("") }
    var tanggalMasuk by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Penghuni") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Pilih Akun Penghuni:", style = MaterialTheme.typography.labelMedium)
                if (availableUsers.isEmpty()) {
                    Text("Tidak ada akun Penghuni tersedia", color = MaterialTheme.colorScheme.error)
                } else {
                    availableUsers.forEach { user ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedUserId == user.id,
                                onClick = { selectedUserId = user.id }
                            )
                            Text("${user.nama} (${user.email})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noHp,
                    onValueChange = { noHp = it.filter { c -> c.isDigit() }; error = null },
                    label = { Text("No HP (angka)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = tanggalMasuk,
                    onValueChange = { tanggalMasuk = it },
                    label = { Text("Tanggal Masuk (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))
                Text("Pilih Kamar (yang Kosong):", style = MaterialTheme.typography.labelMedium)
                if (availableKamar.isEmpty()) {
                    Text("Tidak ada kamar Kosong tersedia", color = MaterialTheme.colorScheme.error)
                } else {
                    availableKamar.forEach { kamar ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        ) {
                            RadioButton(
                                selected = selectedKamarId == kamar.id,
                                onClick = { selectedKamarId = kamar.id }
                            )
                            Text("Kamar ${kamar.nomorKamar} · ${kamar.tipe}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                error?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (selectedUserId == null) { error = "Pilih akun penghuni"; return@TextButton }
                if (selectedKamarId == null) { error = "Pilih kamar"; return@TextButton }
                if (noHp.isBlank()) { error = "No HP wajib diisi"; return@TextButton }
                if (tanggalMasuk.isBlank()) { error = "Tanggal masuk wajib diisi"; return@TextButton }
                val hariIni = java.time.LocalDate.now().toString()
                if (tanggalMasuk > hariIni) { error = "Tanggal masuk tidak boleh di masa depan"; return@TextButton }
                onSubmit(selectedUserId!!, selectedKamarId!!, noHp, tanggalMasuk)
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun PenghuniEditDialog(
    penghuni: PenghuniResponse,
    onDismiss: () -> Unit,
    onSubmit: (nama: String, noHp: String) -> Unit
) {
    var nama by remember { mutableStateOf(penghuni.namaLengkap) }
    var noHp by remember { mutableStateOf(penghuni.noHp) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Penghuni") },
        text = {
            Column {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; error = null },
                    label = { Text("Nama Lengkap") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noHp,
                    onValueChange = { noHp = it.filter { c -> c.isDigit() }; error = null },
                    label = { Text("No HP (angka)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                error?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (nama.isBlank()) { error = "Nama wajib diisi"; return@TextButton }
                if (noHp.isBlank()) { error = "No HP wajib diisi"; return@TextButton }
                onSubmit(nama, noHp)
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}