
package com.example.koskita.ui.screen.pengumuman

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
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
import com.example.koskita.data.remote.dto.PengumumanResponse

private val Navy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val PageBackground = Color(0xFFF4F7FC)
private val CardWhite = Color.White
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val BorderColor = Color(0xFFE2E8F0)
private val DangerRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengumumanScreen(
    role: String,
    viewModel: PengumumanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val isPemilik = role.trim().equals(
        "Pemilik",
        ignoreCase = true
    )

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PengumumanResponse?>(null) }
    var deleting by remember { mutableStateOf<PengumumanResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    // NOTIFIKASI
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

            // HEADER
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
                        horizontal = 20.dp,
                        vertical = 22.dp
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(13.dp))

                    Column {
                        Text(
                            text = "Pengumuman",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = if (isPemilik) {
                                "Sampaikan informasi kepada penghuni kos."
                            } else {
                                "Informasi terbaru dari pemilik kos."
                            },
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(25.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Total Pengumuman",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )

                            Text(
                                text = "${state.data.size} Pengumuman",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // PENCARIAN
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.loadPengumuman(
                        it.ifBlank { null }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 18.dp
                    ),
                placeholder = {
                    Text(
                        text = "Cari judul atau isi pengumuman...",
                        fontSize = 13.sp
                    )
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

            // JUDUL DAFTAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 2.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Daftar Pengumuman",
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

            Spacer(modifier = Modifier.height(8.dp))

            // KONTEN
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
                    EmptyPengumumanState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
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
                            top = 8.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.data,
                            key = { it.id }
                        ) { pengumuman ->
                            PengumumanCard(
                                pengumuman = pengumuman,
                                isPemilik = isPemilik,
                                onEdit = {
                                    editing = pengumuman
                                    showForm = true
                                },
                                onDelete = {
                                    deleting = pengumuman
                                }
                            )
                        }
                    }
                }
            }
        }

        // FLOATING ACTION BUTTON KHUSUS PEMILIK
        if (isPemilik) {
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
                    contentDescription = "Tambah Pengumuman",
                    modifier = Modifier.size(27.dp)
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        )
    }

    // DIALOG TAMBAH / EDIT
    if (showForm) {
        PengumumanFormDialog(
            initial = editing,
            onDismiss = {
                showForm = false
                editing = null
            },
            onSubmit = { judul, isi ->
                if (editing != null) {
                    viewModel.updatePengumuman(
                        editing!!.id,
                        judul,
                        isi
                    )
                } else {
                    viewModel.createPengumuman(
                        judul,
                        isi
                    )
                }

                showForm = false
                editing = null
            }
        )
    }

    // DIALOG KONFIRMASI HAPUS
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
                    text = "Hapus Pengumuman?",
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            },
            text = {
                Text(
                    text = "Pengumuman \"${target.judul}\" akan dihapus permanen. Apakah kamu yakin?",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePengumuman(target.id)
                        deleting = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ya, Hapus")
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

// ======================================================
// KARTU PENGUMUMAN
// ======================================================

@Composable
private fun PengumumanCard(
    pengumuman: PengumumanResponse,
    isPemilik: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            // IKON DAN JUDUL
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEFF6FF),
                    modifier = Modifier.size(43.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = pengumuman.judul,
                        fontSize = 15.sp,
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
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = pengumuman.namaPembuat,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Divider(
                color = BorderColor,
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ISI PENGUMUMAN
            Text(
                text = pengumuman.isi,
                fontSize = 13.sp,
                color = TextDark,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // TANGGAL
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = pengumuman.createdAt.take(10),
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }

            // AKSI PEMILIK
            if (isPemilik) {
                Spacer(modifier = Modifier.height(12.dp))

                Divider(
                    color = BorderColor,
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onEdit
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text("Edit")
                    }

                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = DangerRed
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text("Hapus")
                    }
                }
            }
        }
    }
}

// ======================================================
// EMPTY STATE
// ======================================================

@Composable
private fun EmptyPengumumanState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(86.dp),
            shape = CircleShape,
            color = Color(0xFFEAF1FC)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Belum Ada Pengumuman",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Pengumuman yang dibuat akan muncul di halaman ini.",
            fontSize = 12.sp,
            color = TextMuted
        )
    }
}

// ======================================================
// FORM TAMBAH / EDIT
// ======================================================

@Composable
private fun PengumumanFormDialog(
    initial: PengumumanResponse?,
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
                text = if (initial == null) {
                    "Buat Pengumuman"
                } else {
                    "Edit Pengumuman"
                },
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )
        },
        text = {
            Column {
                Text(
                    text = "Bagikan informasi kepada seluruh penghuni kos.",
                    fontSize = 12.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = judul,
                    onValueChange = {
                        judul = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Judul Pengumuman")
                    },
                    placeholder = {
                        Text("Masukkan judul...")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue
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
                    label = {
                        Text("Isi Pengumuman")
                    },
                    placeholder = {
                        Text("Tuliskan informasi pengumuman...")
                    },
                    minLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue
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
                            error = "Judul pengumuman wajib diisi."
                        }

                        isi.isBlank() -> {
                            error = "Isi pengumuman wajib diisi."
                        }

                        else -> {
                            onSubmit(
                                judul.trim(),
                                isi.trim()
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (initial == null) {
                        "Terbitkan"
                    } else {
                        "Simpan"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Batal",
                    color = TextMuted
                )
            }
        }
    )
}
