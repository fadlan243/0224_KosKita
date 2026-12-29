package com.example.koskita.ui.screen.pengumuman

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.PengumumanResponse

private val Navy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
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

    val isPemilik = role.trim().equals("Pemilik", ignoreCase = true)

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PengumumanResponse?>(null) }
    var deleting by remember { mutableStateOf<PengumumanResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }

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
                        horizontal = 20.dp,
                        vertical = 20.dp
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.size(46.dp)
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

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Pengumuman",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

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
            }

            // PENCARIAN (REQ-PGM-08: judul atau isi + tombol X hapus teks)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.loadPengumuman(it.ifBlank { null })
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 14.dp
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
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                viewModel.loadPengumuman(null)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus pencarian",
                                tint = TextMuted
                            )
                        }
                    }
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
                Column {
                    Text(
                        text = "Daftar Pengumuman",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Text(
                        text = if (isPemilik) {
                            "Kelola informasi kos"
                        } else {
                            "Informasi untuk penghuni"
                        },
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEFF6FF)
                ) {
                    Text(
                        text = "${state.data.size} data",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RoyalBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // DAFTAR PENGUMUMAN
            when {
                state.isLoading && state.data.isEmpty() -> {
                    PengumumanLoadingState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }

                state.data.isEmpty() -> {
                    EmptyPengumumanState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        isSearching = searchQuery.isNotBlank(),
                        onResetSearch = {
                            searchQuery = ""
                            viewModel.loadPengumuman(null)
                        }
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
                            top = 4.dp,
                            bottom = 110.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = state.data,
                            key = { it.id }
                        ) { pengumuman ->
                            PengumumanAnimatedItem {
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
        }

        // FLOATING ACTION BUTTON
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
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // SNACKBAR (digeser ke atas/kiri agar tidak menutupi tombol +)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = 16.dp,
                    end = if (isPemilik) 92.dp else 16.dp,
                    bottom = 24.dp
                )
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
// ANIMASI ITEM
// ======================================================

@Composable
private fun PengumumanAnimatedItem(
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 350,
            easing = FastOutSlowInEasing
        ),
        label = "pengumumanAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 24f,
        animationSpec = tween(
            durationMillis = 350,
            easing = FastOutSlowInEasing
        ),
        label = "pengumumanTranslation"
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = translationY
        }
    ) {
        content()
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
    var revealed by remember(pengumuman.id) {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(pengumuman.id, isPemilik) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            if (isPemilik) {
                                if (dragAmount < -8f) {
                                    revealed = true
                                } else if (dragAmount > 8f) {
                                    revealed = false
                                }
                            }
                        }
                    )
                }
                .animateContentSize(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardWhite
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column {
                // BAGIAN ATAS KARTU
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Navy,
                                    RoyalBlue
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "PENGUMUMAN",
                            modifier = Modifier.padding(
                                horizontal = 11.dp,
                                vertical = 6.dp
                            ),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(50),
                        color = RoyalGold
                    ) {
                        Text(
                            text = "Informasi Kos",
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 5.dp
                            ),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy
                        )
                    }
                }

                // ISI KARTU
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = pengumuman.judul,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(15.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = pengumuman.namaPembuat,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(13.dp))

                    HorizontalDivider(
                        color = BorderColor,
                        thickness = 1.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = pengumuman.isi,
                        fontSize = 13.sp,
                        color = TextDark,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(15.dp)
                        )

                        Spacer(modifier = Modifier.width(7.dp))

                        Text(
                            text = pengumuman.createdAt.take(10),
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    if (isPemilik) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (revealed) {
                                "Pilih tindakan di bawah kartu"
                            } else {
                                "Geser ke kiri untuk mengelola pengumuman"
                            },
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // TOMBOL AKSI SETELAH SWIPE
        AnimatedVisibility(
            visible = revealed && isPemilik,
            enter = fadeIn(
                animationSpec = tween(180)
            ),
            exit = fadeOut(
                animationSpec = tween(150)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PengumumanActionButton(
                    label = "Edit",
                    icon = Icons.Default.Edit,
                    color = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        revealed = false
                        onEdit()
                    }
                )

                PengumumanActionButton(
                    label = "Hapus",
                    icon = Icons.Default.Delete,
                    color = DangerRed,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        revealed = false
                        onDelete()
                    }
                )
            }
        }
    }
}

// ======================================================
// TOMBOL AKSI
// ======================================================

@Composable
private fun PengumumanActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(62.dp),
        shape = RoundedCornerShape(13.dp),
        color = color.copy(alpha = 0.09f),
        onClick = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}

// ======================================================
// LOADING STATE
// ======================================================

@Composable
private fun PengumumanLoadingState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(3) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(Color(0xFFE2E8F0))
                    )

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2E8F0))
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF1F5F9))
                        )

                        Spacer(modifier = Modifier.height(7.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(9.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF1F5F9))
                        )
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
    modifier: Modifier = Modifier,
    isSearching: Boolean = false,
    onResetSearch: () -> Unit = {}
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
                    imageVector = if (isSearching) {
                        Icons.Default.SearchOff
                    } else {
                        Icons.Default.Notifications
                    },
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isSearching) {
                "Pengumuman tidak ditemukan"
            } else {
                "Belum Ada Pengumuman"
            },
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isSearching) {
                "Coba gunakan kata kunci pencarian yang lain."
            } else {
                "Pengumuman yang dibuat akan muncul di halaman ini."
            },
            fontSize = 12.sp,
            color = TextMuted
        )

        if (isSearching) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onResetSearch) {
                Text(
                    text = "Reset Pencarian",
                    color = RoyalBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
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