package com.example.koskita.ui.screen.keluhan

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
import com.example.koskita.data.remote.dto.KeluhanResponse
import kotlinx.coroutines.Job

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeluhanScreen(
    role: String,
    viewModel: KeluhanViewModel = hiltViewModel(),
    onOpenDrawer: () -> Job
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<KeluhanResponse?>(null) }
    var deleting by remember { mutableStateOf<KeluhanResponse?>(null) }
    var tanggapanTarget by remember { mutableStateOf<KeluhanResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("") }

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
                title = { Text("Keluhan") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (role == "Penghuni") {
                FloatingActionButton(onClick = { editing = null; showForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Buat Keluhan")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.loadKeluhan(it.ifBlank { null }, statusFilter.ifBlank { null })
                },
                label = { Text("Cari judul keluhan...") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true
            )

            // Status filter
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("" to "Semua", "Baru" to "Baru", "Diproses" to "Diproses", "Selesai" to "Selesai").forEach { (value, label) ->
                    FilterChip(
                        selected = statusFilter == value,
                        onClick = {
                            statusFilter = value
                            viewModel.loadKeluhan(searchQuery.ifBlank { null }, value.ifBlank { null })
                        },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.data.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada keluhan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.data, key = { it.id }) { k ->
                        KeluhanCard(
                            keluhan = k,
                            role = role,
                            onEdit = { editing = k; showForm = true },
                            onDelete = { deleting = k },
                            onTanggapi = { tanggapanTarget = k }
                        )
                    }
                }
            }
        }
    }

    // Dialog Form (Buat/Edit)
    if (showForm) {
        KeluhanFormDialog(
            initial = editing,
            onDismiss = { showForm = false },
            onSubmit = { judul, isi ->
                if (editing != null) viewModel.updateKeluhan(editing!!.id, judul, isi)
                else viewModel.createKeluhan(judul, isi)
                showForm = false
            }
        )
    }

    // Dialog Tanggapi (Pemilik)
    tanggapanTarget?.let { target ->
        TanggapanDialog(
            keluhan = target,
            onDismiss = { tanggapanTarget = null },
            onSubmit = { tanggapan, status ->
                viewModel.tanggapiKeluhan(target.id, tanggapan, status)
                tanggapanTarget = null
            }
        )
    }

    // Confirm Delete
    deleting?.let { target ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Hapus Keluhan?") },
            text = { Text("Keluhan \"${target.judul}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteKeluhan(target.id)
                    deleting = null
                }) { Text("Ya, Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun KeluhanCard(
    keluhan: KeluhanResponse,
    role: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTanggapi: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    keluhan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(keluhan.status)
            }
            Spacer(Modifier.height(4.dp))
            Text("${keluhan.namaPenghuni}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(keluhan.isi, style = MaterialTheme.typography.bodyMedium)
            if (!keluhan.tanggapan.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Tanggapan: ${keluhan.tanggapan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (role == "Pemilik") {
                    TextButton(onClick = onTanggapi) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tanggapi")
                    }
                }
                if (role == "Penghuni" && keluhan.status == "Baru") {
                    TextButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
                TextButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val color = when (status) {
        "Baru" -> MaterialTheme.colorScheme.error
        "Diproses" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            status,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun KeluhanFormDialog(
    initial: KeluhanResponse?,
    onDismiss: () -> Unit,
    onSubmit: (judul: String, isi: String) -> Unit
) {
    var judul by remember { mutableStateOf(initial?.judul ?: "") }
    var isi by remember { mutableStateOf(initial?.isi ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Buat Keluhan" else "Edit Keluhan") },
        text = {
            Column {
                OutlinedTextField(value = judul, onValueChange = { judul = it; error = null },
                    label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = isi, onValueChange = { isi = it; error = null },
                    label = { Text("Isi Keluhan") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                error?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (judul.isBlank()) { error = "Judul wajib diisi"; return@TextButton }
                if (isi.isBlank()) { error = "Isi wajib diisi"; return@TextButton }
                onSubmit(judul.trim(), isi.trim())
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun TanggapanDialog(
    keluhan: KeluhanResponse,
    onDismiss: () -> Unit,
    onSubmit: (tanggapan: String, status: String) -> Unit
) {
    var tanggapan by remember { mutableStateOf(keluhan.tanggapan ?: "") }
    var status by remember { mutableStateOf(if (keluhan.status == "Baru") "Diproses" else keluhan.status) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tanggapi Keluhan") },
        text = {
            Column {
                Text(keluhan.judul, fontWeight = FontWeight.Bold)
                Text(keluhan.isi, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = tanggapan, onValueChange = { tanggapan = it; error = null },
                    label = { Text("Tanggapan") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Spacer(Modifier.height(8.dp))
                Text("Status:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Diproses", "Selesai").forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) })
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
                if (tanggapan.isBlank()) { error = "Tanggapan wajib diisi"; return@TextButton }
                onSubmit(tanggapan.trim(), status)
            }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}