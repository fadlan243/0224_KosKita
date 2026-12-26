
package com.example.koskita.ui.screen.keluhan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KeluhanResponse
import kotlinx.coroutines.Job

private val Navy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val PageBackground = Color(0xFFF4F7FC)
private val CardWhite = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val BorderColor = Color(0xFFE2E8F0)
private val DangerRed = Color(0xFFDC2626)
private val SuccessGreen = Color(0xFF059669)
private val WarningOrange = Color(0xFFD97706)

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UNUSED_PARAMETER")
@Composable
fun KeluhanScreen(
    role: String,
    viewModel: KeluhanViewModel = hiltViewModel(),
    onOpenDrawer: () -> Job
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Normalisasi role agar tidak sensitif huruf besar/kecil.
    val isPemilik = role.trim().equals("Pemilik", ignoreCase = true)
    val isPenghuni = role.trim().equals("Penghuni", ignoreCase = true)

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<KeluhanResponse?>(null) }
    var deleting by remember { mutableStateOf<KeluhanResponse?>(null) }
    var tanggapanTarget by remember { mutableStateOf<KeluhanResponse?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("") }

    // Pesan sukses dan error.
    LaunchedEffect(state.error, state.actionSuccess) {
        val message = state.error ?: state.actionSuccess

        if (!message.isNullOrBlank()) {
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
            .background(PageBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // HEADER HALAMAN
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Navy,
                        shape = RoundedCornerShape(
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp
                        )
                    )
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 20.dp,
                        bottom = 24.dp
                    )
            ) {
                Text(
                    text = if (isPemilik) "Kelola Keluhan" else "Keluhan Saya",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isPemilik) {
                        "Kelola dan tanggapi keluhan dari penghuni kos."
                    } else {
                        "Sampaikan kendala selama tinggal di kos."
                    },
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        title = "Total",
                        value = state.data.size.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        title = "Baru",
                        value = state.data.count {
                            it.status.equals("Baru", ignoreCase = true)
                        }.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        title = "Diproses",
                        value = state.data.count {
                            it.status.equals("Diproses", ignoreCase = true)
                        }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // SEARCH
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.loadKeluhan(
                        it.ifBlank { null },
                        statusFilter.ifBlank { null }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 18.dp),
                placeholder = {
                    Text("Cari judul keluhan...")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = TextMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlue,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite
                )
            )

            // FILTER STATUS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
            ) {
                Text(
                    text = "Filter Status",
                    modifier = Modifier.padding(horizontal = 18.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf(
                        "" to "Semua",
                        "Baru" to "Baru",
                        "Diproses" to "Diproses",
                        "Selesai" to "Selesai"
                    )

                    filters.forEach { (value, label) ->
                        FilterChip(
                            selected = statusFilter == value,
                            onClick = {
                                statusFilter = value
                                viewModel.loadKeluhan(
                                    searchQuery.ifBlank { null },
                                    value.ifBlank { null }
                                )
                            },
                            label = {
                                Text(label)
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = TextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = statusFilter == value,
                                borderColor = BorderColor,
                                selectedBorderColor = Navy
                            )
                        )
                    }
                }
            }

            // JUDUL DAFTAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Daftar Keluhan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Text(
                    text = "${state.data.size} data",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            // LIST KELUHAN
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = RoyalBlue,
                            strokeWidth = 3.dp
                        )
                    }
                }

                state.data.isEmpty() -> {
                    EmptyKeluhanState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 10.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.data,
                            key = { it.id }
                        ) { keluhan ->
                            KeluhanCard(
                                keluhan = keluhan,
                                role = role,
                                onEdit = {
                                    editing = keluhan
                                    showForm = true
                                },
                                onDelete = {
                                    deleting = keluhan
                                },
                                onTanggapi = {
                                    tanggapanTarget = keluhan
                                }
                            )
                        }
                    }
                }
            }
        }

        // SNACKBAR
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        )

        // TOMBOL TAMBAH KELUHAN KHUSUS PENGHUNI
        if (isPenghuni) {
            FloatingActionButton(
                onClick = {
                    editing = null
                    showForm = true
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 20.dp,
                        bottom = 24.dp
                    ),
                containerColor = RoyalBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Keluhan",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    // FORM BUAT / EDIT KELUHAN
    if (showForm) {
        KeluhanFormDialog(
            initial = editing,
            onDismiss = {
                showForm = false
                editing = null
            },
            onSubmit = { judul, isi ->
                if (editing != null) {
                    viewModel.updateKeluhan(
                        editing!!.id,
                        judul,
                        isi
                    )
                } else {
                    viewModel.createKeluhan(
                        judul,
                        isi
                    )
                }

                showForm = false
                editing = null
            }
        )
    }

    // DIALOG TANGGAPAN
    tanggapanTarget?.let { target ->
        TanggapanDialog(
            keluhan = target,
            onDismiss = {
                tanggapanTarget = null
            },
            onSubmit = { tanggapan, status ->
                viewModel.tanggapiKeluhan(
                    target.id,
                    tanggapan,
                    status
                )
                tanggapanTarget = null
            }
        )
    }

    // KONFIRMASI HAPUS PERMANEN
    deleting?.let { target ->
        AlertDialog(
            onDismissRequest = {
                deleting = null
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = Color.White,
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = "Hapus Keluhan?",
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin menghapus keluhan \"${target.judul}\"? Data yang dihapus tidak dapat dikembalikan.",
                    color = TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteKeluhan(target.id)
                        deleting = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deleting = null
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = TextMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 12.dp
            )
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.78f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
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
    val isPemilik = role.trim().equals("Pemilik", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // JUDUL DAN STATUS
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = keluhan.judul,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = TextMuted
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = keluhan.namaPenghuni,
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                StatusChip(status = keluhan.status)
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                color = BorderColor,
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Isi Keluhan",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = keluhan.isi,
                fontSize = 13.sp,
                color = TextDark,
                lineHeight = 20.sp
            )

            // TANGGAPAN SEBELUMNYA
            AnimatedVisibility(
                visible = !keluhan.tanggapan.isNullOrBlank(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEFF6FF)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Chat,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(16.dp)
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Text(
                                    text = "Tanggapan Pemilik",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = keluhan.tanggapan.orEmpty(),
                                fontSize = 13.sp,
                                color = TextDark,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // AKSI
            HorizontalDivider(
                color = BorderColor,
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPemilik) {
                    Button(
                        onClick = onTanggapi,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Navy
                        ),
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 10.dp
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = if (keluhan.status == "Selesai") {
                                "Lihat / Edit Tanggapan"
                            } else {
                                "Tanggapi"
                            },
                            fontSize = 12.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DangerRed
                        ),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 10.dp
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            modifier = Modifier.size(17.dp)
                        )
                    }
                } else {
                    if (keluhan.status.equals("Baru", ignoreCase = true)) {
                        TextButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text("Edit")
                        }
                    }

                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = DangerRed
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text("Hapus")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val (backgroundColor, textColor) = when (status.lowercase()) {
        "baru" -> Color(0xFFFFE4E6) to Color(0xFFBE123C)
        "diproses" -> Color(0xFFFFF7ED) to WarningOrange
        "selesai" -> Color(0xFFDCFCE7) to SuccessGreen
        else -> Color(0xFFEFF6FF) to RoyalBlue
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = backgroundColor
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(
                horizontal = 11.dp,
                vertical = 6.dp
            ),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
private fun EmptyKeluhanState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFEAF1FC),
            modifier = Modifier.size(86.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Belum Ada Keluhan",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Keluhan dari penghuni akan muncul di halaman ini.",
            fontSize = 12.sp,
            color = TextMuted
        )
    }
}

@Composable
private fun KeluhanFormDialog(
    initial: KeluhanResponse?,
    onDismiss: () -> Unit,
    onSubmit: (judul: String, isi: String) -> Unit
) {
    var judul by remember(initial?.id) {
        mutableStateOf(initial?.judul ?: "")
    }

    var isi by remember(initial?.id) {
        mutableStateOf(initial?.isi ?: "")
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = if (initial == null) "Buat Keluhan" else "Edit Keluhan",
                fontWeight = FontWeight.Bold,
                color = Navy
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = judul,
                    onValueChange = {
                        judul = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Judul Keluhan") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = isi,
                    onValueChange = {
                        isi = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Isi Keluhan") },
                    minLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                error?.let {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = it,
                        color = DangerRed,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        judul.isBlank() -> {
                            error = "Judul keluhan wajib diisi."
                        }

                        isi.isBlank() -> {
                            error = "Isi keluhan wajib diisi."
                        }

                        else -> {
                            onSubmit(judul.trim(), isi.trim())
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (initial == null) "Kirim Keluhan" else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = TextMuted
                )
            }
        }
    )
}

@Composable
private fun TanggapanDialog(
    keluhan: KeluhanResponse,
    onDismiss: () -> Unit,
    onSubmit: (tanggapan: String, status: String) -> Unit
) {
    var tanggapan by remember(keluhan.id) {
        mutableStateOf(keluhan.tanggapan ?: "")
    }

    var status by remember(keluhan.id) {
        mutableStateOf(
            if (keluhan.status == "Baru") {
                "Diproses"
            } else {
                keluhan.status
            }
        )
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Tanggapi Keluhan",
                fontWeight = FontWeight.Bold,
                color = Navy
            )
        },
        text = {
            Column {
                Text(
                    text = keluhan.judul,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = keluhan.isi,
                    fontSize = 12.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = tanggapan,
                    onValueChange = {
                        tanggapan = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Tulis Tanggapan")
                    },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Status Keluhan",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Diproses", "Selesai").forEach { item ->
                        FilterChip(
                            selected = status == item,
                            onClick = {
                                status = item
                            },
                            label = {
                                Text(item)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                error?.let {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = it,
                        color = DangerRed,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tanggapan.isBlank()) {
                        error = "Tanggapan wajib diisi."
                    } else {
                        onSubmit(tanggapan.trim(), status)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Simpan Tanggapan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = TextMuted
                )
            }
        }
    )
}
