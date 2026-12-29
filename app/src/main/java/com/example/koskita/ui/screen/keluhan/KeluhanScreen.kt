package com.example.koskita.ui.screen.keluhan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KeluhanResponse
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
private val Green = Color(0xFF10B981)
private val BackgroundColor = Color(0xFFF4F7FC)
private val DangerRed = Color(0xFFDC2626)

internal fun formatTanggalKeluhan(raw: String?): String {
    if (raw.isNullOrBlank()) return "Belum tercatat"
    val outFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    return runCatching {
        OffsetDateTime.parse(raw).toLocalDateTime().format(outFormatter)
    }.recoverCatching {
        LocalDateTime.parse(raw).format(outFormatter)
    }.getOrElse { raw }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeluhanScreen(
    role: String,
    viewModel: KeluhanViewModel = hiltViewModel(),
    onOpenDrawer: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isPemilik = role.equals("Pemilik", ignoreCase = true)

    var showFormDialog by remember { mutableStateOf(false) }
    var selectedEdit by remember { mutableStateOf<KeluhanResponse?>(null) }
    var selectedDetail by remember { mutableStateOf<KeluhanResponse?>(null) }
    var selectedTanggapan by remember { mutableStateOf<KeluhanResponse?>(null) }
    var selectedDelete by remember { mutableStateOf<KeluhanResponse?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("Semua") }
    var firstFilterEffect by remember { mutableStateOf(true) }
    var showInitialSkeleton by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(700)
        showInitialSkeleton = false
    }

    LaunchedEffect(searchQuery, statusFilter) {
        if (firstFilterEffect) {
            firstFilterEffect = false
        } else {
            viewModel.loadKeluhan(
                search = searchQuery.trim().ifBlank { null },
                status = statusFilter.takeIf { it != "Semua" }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        when {
            state.isLoading &&
                    state.data.isEmpty() &&
                    showInitialSkeleton -> {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(5) {
                        KeluhanSkeletonCard()
                    }
                }
            }

            state.error != null &&
                    state.data.isEmpty() &&
                    state.summaryData.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.ReportProblem,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Gagal memuat data keluhan",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy
                    )

                    Text(
                        state.error ?: "Terjadi kesalahan.",
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.refresh() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue
                        )
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Coba Lagi")
                    }
                }
            }

            else -> {
                PullToRefreshBox(
                    isRefreshing = state.isLoading,
                    onRefresh = { viewModel.refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // HEADER MENGIKUTI KAMARSCREEN
                        item {
                            Column {
                                Text(
                                    "Daftar Keluhan",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )

                                Text(
                                    if (isPemilik) {
                                        "Kelola dan tanggapi keluhan dari penghuni."
                                    } else {
                                        "Lihat informasi dan perkembangan keluhan."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }

                        // RINGKASAN TEPAT DI BAWAH HEADER
                        item {
                            Column {
                                Text(
                                    "Ringkasan Keluhan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    SummaryKeluhanCard(
                                        modifier = Modifier.weight(1f),
                                        title = "Total",
                                        count = state.summaryData.size,
                                        icon = Icons.Default.ReceiptLong,
                                        color = RoyalBlue
                                    )

                                    SummaryKeluhanCard(
                                        modifier = Modifier.weight(1f),
                                        title = "Baru",
                                        count = state.summaryData.count {
                                            it.status.equals("Baru", true)
                                        },
                                        icon = Icons.Default.FiberNew,
                                        color = RoyalGold
                                    )

                                    SummaryKeluhanCard(
                                        modifier = Modifier.weight(1f),
                                        title = "Diproses",
                                        count = state.summaryData.count {
                                            it.status.equals("Diproses", true)
                                        },
                                        icon = Icons.Default.PendingActions,
                                        color = Green
                                    )
                                }
                            }
                        }

                        // SEARCH (REQ-KLH-11: Judul atau Status)
                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text("Cari judul keluhan...")
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Cari"
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { searchQuery = "" }
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Hapus pencarian"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalBlue,
                                    unfocusedBorderColor = Color(0xFFD8E0EC),
                                    focusedLabelColor = RoyalBlue,
                                    cursorColor = RoyalBlue,
                                    focusedTextColor = DeepNavy,
                                    unfocusedTextColor = DeepNavy,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )
                        }

                        // FILTER
                        item {
                            Column {
                                Text(
                                    "Filter Status",
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepNavy,
                                    style = MaterialTheme.typography.titleSmall
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    listOf(
                                        "Semua",
                                        "Baru",
                                        "Diproses",
                                        "Selesai"
                                    ).forEach { status ->
                                        FilterChip(
                                            selected = statusFilter == status,
                                            onClick = {
                                                statusFilter = status
                                            },
                                            label = {
                                                Text(status, fontSize = 11.sp)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = DeepNavy,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // PESAN
                        if (state.error != null) {
                            item {
                                KeluhanMessage(
                                    message = state.error.orEmpty(),
                                    isError = true,
                                    onClose = { viewModel.clearMessages() }
                                )
                            }
                        }

                        if (state.actionSuccess != null) {
                            item {
                                KeluhanMessage(
                                    message = state.actionSuccess.orEmpty(),
                                    isError = false,
                                    onClose = { viewModel.clearMessages() }
                                )
                            }
                        }

                        // JUDUL DAFTAR
                        item {
                            Text(
                                "Daftar Keluhan",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                        }

                        if (state.data.isEmpty()) {
                            item {
                                EmptyKeluhanState(
                                    isPemilik = isPemilik,
                                    isSearching = searchQuery.isNotBlank() ||
                                            statusFilter != "Semua"
                                )
                            }
                        } else {
                            items(
                                items = state.data,
                                key = { it.id }
                            ) { keluhan ->
                                KeluhanAnimatedItem {
                                    KeluhanCard(
                                        keluhan = keluhan,
                                        isPemilik = isPemilik,
                                        onDetail = {
                                            selectedDetail = keluhan
                                        },
                                        onEdit = {
                                            selectedEdit = keluhan
                                            showFormDialog = true
                                        },
                                        onTanggapi = {
                                            selectedTanggapan = keluhan
                                        },
                                        onDelete = {
                                            selectedDelete = keluhan
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAB PENGHUNI
        if (!isPemilik) {
            FloatingActionButton(
                onClick = {
                    selectedEdit = null
                    showFormDialog = true
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                containerColor = RoyalBlue,
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah Keluhan"
                )
            }
        }
    }

    // DIALOG DETAIL
    selectedDetail?.let { keluhan ->
        AlertDialog(
            onDismissRequest = { selectedDetail = null },
            icon = {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = RoyalBlue
                )
            },
            title = {
                Text(
                    "Detail Keluhan",
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        keluhan.judul,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )

                    Text(
                        formatTanggalKeluhan(keluhan.createdAt),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    StatusKeluhanChip(keluhan.status)

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Text(
                        "Deskripsi Keluhan",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )

                    Text(
                        keluhan.isi,
                        color = Color.DarkGray
                    )

                    if (!keluhan.tanggapan.isNullOrBlank()) {
                        HorizontalDivider(color = Color(0xFFE2E8F0))

                        Text(
                            "Tanggapan Pemilik",
                            fontWeight = FontWeight.Bold,
                            color = Green
                        )

                        Text(
                            keluhan.tanggapan.orEmpty(),
                            color = Color.DarkGray
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { selectedDetail = null }
                ) {
                    Text("Tutup", color = RoyalBlue)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // DIALOG TAMBAH DAN EDIT
    if (showFormDialog) {
        KeluhanFormDialog(
            keluhan = selectedEdit,
            onDismiss = {
                showFormDialog = false
                selectedEdit = null
            },
            onSubmit = { judul, isi ->
                if (selectedEdit == null) {
                    viewModel.createKeluhan(judul, isi)
                } else {
                    viewModel.updateKeluhan(
                        selectedEdit!!.id,
                        judul,
                        isi
                    )
                }

                showFormDialog = false
                selectedEdit = null
            }
        )
    }

    // DIALOG TANGGAPAN PEMILIK
    selectedTanggapan?.let { keluhan ->
        TanggapanKeluhanDialog(
            keluhan = keluhan,
            onDismiss = { selectedTanggapan = null },
            onSubmit = { tanggapan, status ->
                viewModel.tanggapiKeluhan(
                    keluhan.id,
                    tanggapan,
                    status
                )
                selectedTanggapan = null
            }
        )
    }

    // DIALOG HAPUS
    selectedDelete?.let { keluhan ->
        AlertDialog(
            onDismissRequest = { selectedDelete = null },
            title = {
                Text("Hapus Keluhan", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus keluhan \"${keluhan.judul}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteKeluhan(keluhan.id)
                        selectedDelete = null
                    }
                ) {
                    Text("Hapus", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedDelete = null }
                ) {
                    Text("Batal", color = DeepNavy)
                }
            }
        )
    }
}

// ANIMASI ITEM SEPERTI KAMARSCREEN
@Composable
private fun KeluhanAnimatedItem(
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            450,
            easing = FastOutSlowInEasing
        ),
        label = "keluhanAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 35f,
        animationSpec = tween(
            450,
            easing = FastOutSlowInEasing
        ),
        label = "keluhanTranslation"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha
                this.translationY = translationY
            }
    ) {
        content()
    }
}

// RINGKASAN
@Composable
private fun SummaryKeluhanCard(
    modifier: Modifier = Modifier,
    title: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = modifier.height(108.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(21.dp)
            )

            Text(
                count.toString(),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )

            Text(
                title,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1
            )
        }
    }
}

// KARTU KELUHAN MENGIKUTI KAMARCARD
@Composable
private fun KeluhanCard(
    keluhan: KeluhanResponse,
    isPemilik: Boolean,
    onDetail: () -> Unit,
    onEdit: () -> Unit,
    onTanggapi: () -> Unit,
    onDelete: () -> Unit
) {
    var revealed by remember(keluhan.id) {
        mutableStateOf(false)
    }

    val isBaru = keluhan.status.equals("Baru", ignoreCase = true)
    val canEdit = !isPemilik && isBaru

    val statusColor = when (keluhan.status.lowercase()) {
        "baru" -> RoyalGold
        "diproses" -> RoyalBlue
        "selesai" -> Green
        else -> Color.Gray
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(keluhan.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            if (dragAmount < -8f) {
                                revealed = true
                            } else if (dragAmount > 8f) {
                                revealed = false
                            }
                        }
                    )
                }
                .clickable {
                    if (revealed) {
                        revealed = false
                    } else {
                        onDetail()
                    }
                },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column {
                // HEADER GRADIENT SEPERTI KAMAR
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(DeepNavy, RoyalBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ReportProblem,
                        contentDescription = "Keluhan",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        color = statusColor.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text(
                            keluhan.status,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        keluhan.judul,
                        color = DeepNavy,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        formatTanggalKeluhan(keluhan.createdAt),
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        keluhan.isi,
                        color = Color.DarkGray,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!keluhan.tanggapan.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 5.dp),
                            color = Green.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = Green,
                                        modifier = Modifier.size(17.dp)
                                    )

                                    Spacer(Modifier.width(6.dp))

                                    Text(
                                        "Tanggapan Pemilik",
                                        color = Green,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                Text(
                                    keluhan.tanggapan.orEmpty(),
                                    color = Color.DarkGray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    Text(
                        if (revealed) {
                            "Geser kembali atau pilih tindakan"
                        } else {
                            if (isPemilik) {
                                "Geser ke kiri untuk tindakan"
                            } else {
                                "Ketuk untuk melihat detail keluhan"
                            }
                        },
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // ACTION ROW MUNCUL DI BAWAH KARTU
        AnimatedVisibility(
            visible = revealed,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeluhanActionButton(
                    text = "Detail",
                    color = RoyalBlue,
                    icon = Icons.Default.Visibility,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        revealed = false
                        onDetail()
                    }
                )

                if (isPemilik) {
                    KeluhanActionButton(
                        text = "Tanggapi",
                        color = Green,
                        icon = Icons.Default.ChatBubbleOutline,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            revealed = false
                            onTanggapi()
                        }
                    )
                } else if (canEdit) {
                    KeluhanActionButton(
                        text = "Edit",
                        color = RoyalGold,
                        icon = Icons.Default.Edit,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            revealed = false
                            onEdit()
                        }
                    )
                }

                KeluhanActionButton(
                    text = "Hapus",
                    color = DangerRed,
                    icon = Icons.Default.Delete,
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

@Composable
private fun KeluhanActionButton(
    text: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = text,
                tint = color
            )

            Text(
                text,
                color = color,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun StatusKeluhanChip(status: String) {
    val color = when (status.lowercase()) {
        "baru" -> RoyalGold
        "diproses" -> RoyalBlue
        "selesai" -> Green
        else -> Color.Gray
    }

    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            status,
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 5.dp
            ),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

// EMPTY STATE
@Composable
private fun EmptyKeluhanState(
    isPemilik: Boolean,
    isSearching: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 35.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(RoyalBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isSearching) {
                    Icons.Default.SearchOff
                } else {
                    Icons.Default.ReportProblem
                },
                contentDescription = null,
                tint = RoyalBlue,
                modifier = Modifier.size(55.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            if (isSearching) {
                "Keluhan Tidak Ditemukan"
            } else {
                "Belum Ada Keluhan"
            },
            color = DeepNavy,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            when {
                isSearching ->
                    "Coba gunakan kata kunci atau filter lain."

                isPemilik ->
                    "Keluhan dari penghuni akan muncul di halaman ini."

                else ->
                    "Belum ada keluhan. Tekan tombol tambah untuk membuat keluhan."
            },
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// SKELETON MENGIKUTI KAMARSCREEN
@Composable
private fun KeluhanSkeletonCard() {
    val transition =
        androidx.compose.animation.core.rememberInfiniteTransition(
            label = "keluhanShimmer"
        )

    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
            androidx.compose.animation.core.infiniteRepeatable(
                animation = tween(1100)
            ),
        label = "keluhanShimmerValue"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE8ECF2),
            Color(0xFFF7F8FA),
            Color(0xFFE8ECF2)
        ),
        start = Offset(shimmer * 700f, 0f),
        end = Offset(shimmer * 1000f, 0f)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
                    .background(shimmerBrush)
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.65f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )

                Box(
                    Modifier
                        .fillMaxWidth(0.35f)
                        .height(13.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(13.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )

                Box(
                    Modifier
                        .fillMaxWidth(0.75f)
                        .height(13.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )
            }
        }
    }
}

// PESAN ERROR DAN SUKSES
@Composable
private fun KeluhanMessage(
    message: String,
    isError: Boolean,
    onClose: () -> Unit
) {
    val color = if (isError) DangerRed else Green

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = color.copy(alpha = 0.09f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (isError) {
                    Icons.Default.ErrorOutline
                } else {
                    Icons.Default.CheckCircleOutline
                },
                contentDescription = null,
                tint = color
            )

            Spacer(Modifier.width(9.dp))

            Text(
                message,
                modifier = Modifier.weight(1f),
                fontSize = 12.sp,
                color = DeepNavy
            )

            IconButton(
                onClick = onClose,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Tutup",
                    tint = Color.Gray,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

// FORM TAMBAH / EDIT
@Composable
private fun KeluhanFormDialog(
    keluhan: KeluhanResponse?,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var judul by remember(keluhan) {
        mutableStateOf(keluhan?.judul.orEmpty())
    }

    var isi by remember(keluhan) {
        mutableStateOf(keluhan?.isi.orEmpty())
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = BackgroundColor,
        title = {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    if (keluhan == null) "Buat Keluhan" else "Edit Keluhan",
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    "Lengkapi informasi keluhan.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = {
                        judul = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Judul Keluhan") },
                    placeholder = { Text("Masukkan judul keluhan") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = keluhanFieldColors(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                OutlinedTextField(
                    value = isi,
                    onValueChange = {
                        isi = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Deskripsi Keluhan") },
                    placeholder = { Text("Jelaskan keluhan kamu...") },
                    minLines = 4,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = keluhanFieldColors(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                if (error != null) {
                    Text(
                        error.orEmpty(),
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
                        judul.isBlank() ->
                            error = "Judul keluhan wajib diisi."

                        isi.isBlank() ->
                            error = "Deskripsi keluhan wajib diisi."

                        else ->
                            onSubmit(judul.trim(), isi.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (keluhan == null) "Kirim" else "Simpan",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = DeepNavy)
            }
        }
    )
}

// FORM TANGGAPAN
@Composable
private fun TanggapanKeluhanDialog(
    keluhan: KeluhanResponse,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var tanggapan by remember(keluhan.id) {
        mutableStateOf(keluhan.tanggapan.orEmpty())
    }

    var status by remember(keluhan.id) {
        mutableStateOf(
            if (keluhan.status.equals("Selesai", true)) "Selesai" else "Diproses"
        )
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = BackgroundColor,
        title = {
            Text(
                "Tanggapi Keluhan",
                color = DeepNavy,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    keluhan.judul,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepNavy
                )

                Text(
                    keluhan.isi,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                HorizontalDivider(color = Color(0xFFE2E8F0))

                Text(
                    "Status Keluhan",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepNavy
                )

                listOf("Diproses", "Selesai").forEach { pilihan ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                status = pilihan
                                error = null
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = status.equals(pilihan, true),
                            onClick = {
                                status = pilihan
                                error = null
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = RoyalBlue
                            )
                        )

                        Text(
                            pilihan,
                            fontSize = 13.sp,
                            color = DeepNavy
                        )
                    }
                }

                OutlinedTextField(
                    value = tanggapan,
                    onValueChange = {
                        tanggapan = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tanggapan") },
                    placeholder = {
                        Text("Tulis tanggapan untuk penghuni...")
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = keluhanFieldColors(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )

                if (error != null) {
                    Text(
                        error.orEmpty(),
                        color = DangerRed,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val isiTanggapan = tanggapan.trim()

                    if (
                        isiTanggapan.isBlank() &&
                        status.equals(keluhan.status, true)
                    ) {
                        error = "Tulis tanggapan atau ubah status."
                    } else {
                        onSubmit(isiTanggapan, status)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = DeepNavy)
            }
        }
    )
}

@Composable
private fun keluhanFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RoyalBlue,
        unfocusedBorderColor = Color(0xFFD8E0EC),
        focusedLabelColor = RoyalBlue,
        cursorColor = RoyalBlue,
        focusedTextColor = DeepNavy,
        unfocusedTextColor = DeepNavy,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )