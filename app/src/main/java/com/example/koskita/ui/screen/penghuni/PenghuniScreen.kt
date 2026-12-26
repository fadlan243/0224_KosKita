package com.example.koskita.ui.screen.penghuni

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.UserResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox

private val KosNavy = Color(0xFF0D2C54)
private val KosBlue = Color(0xFF2563EB)
private val KosGold = Color(0xFFF59E0B)
private val KosGreen = Color(0xFF10B981)
private val KosRed = Color(0xFFDC2626)
private val KosBackground = Color(0xFFF4F7FC)
private val KosText = Color(0xFF1E293B)
private val KosMuted = Color(0xFF64748B)
private val KosBorder = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenghuniScreen(
    viewModel: PenghuniViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PenghuniResponse?>(null) }
    var selectedForExit by remember { mutableStateOf<PenghuniResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(state.actionSuccess) {
        state.actionSuccess?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearMessages()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KosBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp)
        ) {
// Search
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { value ->
                    searchQuery = value
                    viewModel.loadPenghuni(value.ifBlank { null })
                },
                modifier = Modifier
                    .fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Cari nama, No HP, atau nomor kamar...",
                        color = KosMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari penghuni",
                        tint = KosNavy
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                viewModel.loadPenghuni()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus pencarian"
                            )
                        }
                    }
                },
                singleLine = false,
                maxLines = 2,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

// Header daftar penghuni
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Daftar Penghuni",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = KosNavy
                    )

                    Text(
                        text = "${state.data.size} data penghuni",
                        style = MaterialTheme.typography.bodySmall,
                        color = KosMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = KosBlue.copy(alpha = 0.10f)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = KosBlue,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "${state.data.size}",
                            color = KosBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

// Daftar penghuni dengan pull-to-refresh
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = {
                    viewModel.refresh()
                },
                modifier = Modifier.weight(1f)
            ) {
                when {
                    state.isLoading -> {
                        PenghuniLoadingState()
                    }

                    state.data.isEmpty() -> {
                        PenghuniEmptyState(
                            isSearching = searchQuery.isNotBlank()
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = 4.dp,
                                bottom = 100.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(
                                items = state.data,
                                key = { it.id }
                            ) { penghuni ->
                                PenghuniCard(
                                    penghuni = penghuni,
                                    onEdit = {
                                        editing = penghuni
                                    },
                                    onMarkExit = {
                                        selectedForExit = penghuni
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

// Tombol tambah penghuni
        FloatingActionButton(
            onClick = {
                viewModel.loadFormOptions()
                showForm = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 24.dp),
            containerColor = KosNavy,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Tambah Penghuni",
                modifier = Modifier.size(27.dp)
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }

// Dialog tambah penghuni
    if (showForm) {
        PenghuniFormDialog(
            availableUsers = state.availableUsers,
            availableKamar = state.availableKamar,
            isSubmitting = state.isSubmitting,
            onDismiss = {
                showForm = false
            },
            onSubmit = { userId, kamarId, noHp, tanggalMasuk ->
                viewModel.createPenghuni(
                    userId = userId,
                    kamarId = kamarId,
                    noHp = noHp,
                    tanggalMasuk = tanggalMasuk
                )
                showForm = false
            }
        )
    }

// Dialog edit penghuni
    editing?.let { target ->
        PenghuniEditDialog(
            penghuni = target,
            isSubmitting = state.isSubmitting,
            onDismiss = {
                editing = null
            },
            onSubmit = { nama, noHp ->
                viewModel.updatePenghuni(
                    id = target.id,
                    namaLengkap = nama,
                    noHp = noHp
                )
                editing = null
            }
        )
    }

// Konfirmasi tandai keluar
    selectedForExit?.let { target ->
        AlertDialog(
            onDismissRequest = {
                if (!state.isSubmitting) {
                    selectedForExit = null
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Surface(
                    shape = CircleShape,
                    color = KosRed.copy(alpha = 0.10f)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = null,
                        tint = KosRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Tandai Penghuni Keluar?",
                    color = KosNavy,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Penghuni ${target.namaLengkap} akan ditandai keluar dari kamar ${target.nomorKamar}. Riwayat penghuni tetap disimpan.",
                    color = KosMuted
                )
            },
            confirmButton = {
                Button(
                    enabled = !state.isSubmitting,
                    onClick = {
                        viewModel.tandaiKeluar(target.id)
                        selectedForExit = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KosRed
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tandai Keluar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedForExit = null
                    },
                    enabled = !state.isSubmitting
                ) {
                    Text(
                        text = "Batal",
                        color = KosMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun PenghuniCard(
    penghuni: PenghuniResponse,
    onEdit: () -> Unit,
    onMarkExit: () -> Unit
) {
    val isActive = penghuni.status.equals(
        "Aktif",
        ignoreCase = true
    )

    val statusColor = if (isActive) KosGreen else KosRed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
// Identitas penghuni
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFE8EEFF)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = KosBlue,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = penghuni.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = KosNavy
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Kamar ${penghuni.nomorKamar}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KosMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 6.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(
                                    color = statusColor,
                                    shape = CircleShape
                                )
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = penghuni.status,
                            color = statusColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

// Garis pemisah
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(KosBorder)
            )

            Spacer(modifier = Modifier.height(14.dp))

            PenghuniInfoRow(
                label = "Nomor HP",
                value = penghuni.noHp
            )

            Spacer(modifier = Modifier.height(9.dp))

            PenghuniInfoRow(
                label = "Tanggal Masuk",
                value = penghuni.tanggalMasuk
            )

            penghuni.tanggalKeluar?.let { tanggal ->
                Spacer(modifier = Modifier.height(9.dp))

                PenghuniInfoRow(
                    label = "Tanggal Keluar",
                    value = tanggal
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

// Tombol tindakan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onEdit
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = KosBlue,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(modifier = Modifier.width(5.dp))

                    Text(
                        text = "Edit",
                        color = KosBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isActive) {
                    Spacer(modifier = Modifier.width(4.dp))

                    TextButton(
                        onClick = onMarkExit
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = null,
                            tint = KosRed,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = "Keluar",
                            color = KosRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PenghuniInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = KosMuted
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = KosText
        )
    }
}

@Composable
private fun PenghuniLoadingState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(4) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = KosBlue,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun PenghuniEmptyState(
    isSearching: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFE8EEFF)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(20.dp)
                        .size(42.dp),
                    tint = KosBlue
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isSearching) {
                    "Penghuni tidak ditemukan"
                } else {
                    "Belum Ada Penghuni"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = KosNavy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isSearching) {
                    "Coba gunakan kata kunci pencarian lain."
                } else {
                    "Data penghuni yang ditambahkan akan muncul di sini."
                },
                style = MaterialTheme.typography.bodySmall,
                color = KosMuted
            )
        }
    }
}

@Composable
private fun PenghuniFormDialog(
    availableUsers: List<UserResponse>,
    availableKamar: List<KamarResponse>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        userId: Int,
        kamarId: Int,
        noHp: String,
        tanggalMasuk: String
    ) -> Unit
) {
    var selectedUserId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedKamarId by remember {
        mutableStateOf<Int?>(null)
    }

    var noHp by remember {
        mutableStateOf("")
    }

    var tanggalMasuk by remember {
        mutableStateOf(
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(Date())
        )
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "Tambah Penghuni",
                    color = KosNavy,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Lengkapi informasi penghuni baru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KosMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                FormSectionTitle("Akun Penghuni")

                if (availableUsers.isEmpty()) {
                    FormNotice(
                        text = "Tidak ada akun Penghuni yang tersedia."
                    )
                } else {
                    availableUsers.forEach { user ->
                        SelectableOptionCard(
                            selected = selectedUserId == user.id,
                            onClick = {
                                selectedUserId = user.id
                                error = null
                            }
                        ) {
                            RadioButton(
                                selected = selectedUserId == user.id,
                                onClick = {
                                    selectedUserId = user.id
                                    error = null
                                }
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = user.nama,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KosText
                                )

                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KosMuted
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                FormSectionTitle("Informasi Kontak")

                OutlinedTextField(
                    value = noHp,
                    onValueChange = {
                        noHp = it.filter(Char::isDigit)
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nomor HP") },
                    placeholder = { Text("Masukkan nomor HP") },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = tanggalMasuk,
                    onValueChange = {
                        tanggalMasuk = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tanggal Masuk") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                FormSectionTitle("Pilih Kamar Kosong")

                if (availableKamar.isEmpty()) {
                    FormNotice(
                        text = "Tidak ada kamar Kosong yang tersedia."
                    )
                } else {
                    availableKamar.forEach { kamar ->
                        SelectableOptionCard(
                            selected = selectedKamarId == kamar.id,
                            onClick = {
                                selectedKamarId = kamar.id
                                error = null
                            }
                        ) {
                            RadioButton(
                                selected = selectedKamarId == kamar.id,
                                onClick = {
                                    selectedKamarId = kamar.id
                                    error = null
                                }
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Kamar ${kamar.nomorKamar}",
                                    fontWeight = FontWeight.SemiBold,
                                    color = KosText
                                )

                                Text(
                                    text = kamar.tipe,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KosMuted
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = KosGreen.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Kosong",
                                    modifier = Modifier.padding(
                                        horizontal = 9.dp,
                                        vertical = 5.dp
                                    ),
                                    color = KosGreen,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = error != null) {
                    error?.let { message ->
                        Text(
                            text = message,
                            modifier = Modifier.padding(top = 12.dp),
                            color = KosRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting &&
                        availableUsers.isNotEmpty() &&
                        availableKamar.isNotEmpty(),
                onClick = {
                    when {
                        selectedUserId == null -> {
                            error = "Pilih akun penghuni terlebih dahulu."
                        }

                        selectedKamarId == null -> {
                            error = "Pilih kamar terlebih dahulu."
                        }

                        noHp.isBlank() -> {
                            error = "Nomor HP wajib diisi."
                        }

                        tanggalMasuk.isBlank() -> {
                            error = "Tanggal masuk wajib diisi."
                        }

                        !isValidDate(tanggalMasuk) -> {
                            error = "Format tanggal harus YYYY-MM-DD."
                        }

                        tanggalMasuk > SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                        ).format(Date()) -> {
                            error = "Tanggal masuk tidak boleh di masa depan."
                        }

                        else -> {
                            onSubmit(
                                selectedUserId!!,
                                selectedKamarId!!,
                                noHp,
                                tanggalMasuk
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KosNavy
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Simpan Penghuni")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text(
                    text = "Batal",
                    color = KosMuted
                )
            }
        }
    )
}

@Composable
private fun PenghuniEditDialog(
    penghuni: PenghuniResponse,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (nama: String, noHp: String) -> Unit
) {
    var nama by remember(penghuni.id) {
        mutableStateOf(penghuni.namaLengkap)
    }

    var noHp by remember(penghuni.id) {
        mutableStateOf(penghuni.noHp)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "Edit Penghuni",
                    color = KosNavy,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Perbarui informasi penghuni.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KosMuted
                )
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = noHp,
                    onValueChange = {
                        noHp = it.filter(Char::isDigit)
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nomor HP") },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                AnimatedVisibility(visible = error != null) {
                    error?.let { message ->
                        Text(
                            text = message,
                            modifier = Modifier.padding(top = 10.dp),
                            color = KosRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    when {
                        nama.isBlank() -> {
                            error = "Nama lengkap wajib diisi."
                        }

                        noHp.isBlank() -> {
                            error = "Nomor HP wajib diisi."
                        }

                        else -> {
                            onSubmit(nama.trim(), noHp)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KosNavy
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Simpan Perubahan")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text(
                    text = "Batal",
                    color = KosMuted
                )
            }
        }
    )
}

@Composable
private fun FormSectionTitle(
    title: String
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = KosNavy,
        modifier = Modifier.padding(bottom = 9.dp)
    )
}

@Composable
private fun FormNotice(
    text: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = KosRed.copy(alpha = 0.08f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            color = KosRed,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SelectableOptionCard(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 7.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) {
            KosBlue.copy(alpha = 0.07f)
        } else {
            Color.White
        },
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (selected) KosBlue else KosBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

private fun isValidDate(value: String): Boolean {
    return try {
        val format = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).apply {
            isLenient = false
        }

        format.parse(value) != null
    } catch (e: Exception) {
        false
    }
}