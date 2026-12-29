package com.example.koskita.ui.screen.keluhan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
    val outFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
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
    var selectedDetailId by remember { mutableStateOf<Int?>(null) }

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

    LaunchedEffect(state.actionSuccess) {
        if (state.actionSuccess == "Keluhan berhasil dihapus") {
            selectedDetailId = null
        }
    }

    val activeDetail = selectedDetailId?.let { id ->
        state.data.firstOrNull { it.id == id } ?: state.summaryData.firstOrNull { it.id == id }
    }

    if (activeDetail != null) {
        DetailKeluhanScreen(
            keluhan = activeDetail,
            isPemilik = isPemilik,
            isSubmitting = state.isLoading,
            onBack = { selectedDetailId = null },
            onEditKeluhan = { target ->
                selectedDetailId = null
                selectedEdit = target
                showFormDialog = true
            },
            onSubmitTanggapan = { tanggapan, status ->
                viewModel.tanggapiKeluhan(activeDetail.id, tanggapan, status)
            },
            onDelete = {
                viewModel.deleteKeluhan(activeDetail.id)
            }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundColor)) {
        when {
            state.isLoading && state.data.isEmpty() && showInitialSkeleton -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) { items(5) { KeluhanSkeletonCard() } }
            }

            state.error != null && state.data.isEmpty() && state.summaryData.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.ReportProblem, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Gagal memuat data keluhan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                    Text(state.error ?: "Terjadi kesalahan.", color = Color.Gray)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.refresh() }, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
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
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Column {
                                Text("Ringkasan Keluhan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepNavy)
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    SummaryKeluhanCard(Modifier.weight(1f), "Total", state.summaryData.size, Icons.Default.ReceiptLong, RoyalBlue)
                                    SummaryKeluhanCard(Modifier.weight(1f), "Baru", state.summaryData.count { it.status.equals("Baru", true) }, Icons.Default.FiberNew, RoyalGold)
                                    SummaryKeluhanCard(Modifier.weight(1f), "Diproses", state.summaryData.count { it.status.equals("Diproses", true) }, Icons.Default.PendingActions, Green)
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Cari judul keluhan...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = keluhanFieldColors()
                            )
                        }

                        item {
                            Column {
                                Text("Filter Status", fontWeight = FontWeight.SemiBold, color = DeepNavy, style = MaterialTheme.typography.titleSmall)
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    listOf("Semua", "Baru", "Diproses", "Selesai").forEach { status ->
                                        FilterChip(
                                            selected = statusFilter == status,
                                            onClick = { statusFilter = status },
                                            label = { Text(status, fontSize = 11.sp) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = Color.White)
                                        )
                                    }
                                }
                            }
                        }

                        if (state.error != null) {
                            item { KeluhanMessage(state.error.orEmpty(), true) { viewModel.clearMessages() } }
                        }
                        if (state.actionSuccess != null) {
                            item { KeluhanMessage(state.actionSuccess.orEmpty(), false) { viewModel.clearMessages() } }
                        }

                        item {
                            Text("Daftar Keluhan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DeepNavy)
                        }

                        if (state.data.isEmpty()) {
                            item { EmptyKeluhanState(isPemilik, searchQuery.isNotBlank() || statusFilter != "Semua") }
                        } else {
                            items(items = state.data, key = { it.id }) { keluhan ->
                                KeluhanAnimatedItem {
                                    KeluhanCard(
                                        keluhan = keluhan,
                                        onDetail = { selectedDetailId = keluhan.id }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isPemilik) {
            FloatingActionButton(
                onClick = { selectedEdit = null; showFormDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
                containerColor = RoyalBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Keluhan")
            }
        }
    }

    if (showFormDialog) {
        KeluhanFormDialog(
            keluhan = selectedEdit,
            onDismiss = { showFormDialog = false; selectedEdit = null },
            onSubmit = { judul, isi ->
                if (selectedEdit == null) viewModel.createKeluhan(judul, isi)
                else viewModel.updateKeluhan(selectedEdit!!.id, judul, isi)
                showFormDialog = false
                selectedEdit = null
            }
        )
    }
}

@Composable
private fun KeluhanAnimatedItem(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(450, easing = FastOutSlowInEasing), label = "keluhanAlpha")
    val translationY by animateFloatAsState(if (visible) 0f else 35f, tween(450, easing = FastOutSlowInEasing), label = "keluhanTranslation")
    Box(modifier = Modifier.fillMaxWidth().graphicsLayer { this.alpha = alpha; this.translationY = translationY }) { content() }
}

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
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(21.dp))
            Text(count.toString(), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
            Text(title, fontSize = 11.sp, color = Color.Gray, maxLines = 1)
        }
    }
}

@Composable
private fun KeluhanCard(keluhan: KeluhanResponse, onDetail: () -> Unit) {
    var revealed by remember(keluhan.id) { mutableStateOf(false) }
    val (badgeBg, badgeText) = when (keluhan.status.lowercase()) {
        "baru" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        "diproses" -> Color(0xFFDBEAFE) to RoyalBlue
        "selesai" -> Color(0xFFD1FAE5) to Color(0xFF065F46)
        else -> Color(0xFFE2E8F0) to Color(0xFF475569)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .pointerInput(keluhan.id) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (dragAmount < -8f) revealed = true
                    else if (dragAmount > 8f) revealed = false
                }
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            modifier = Modifier.weight(1f).clickable { if (revealed) revealed = false else onDetail() },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(DeepNavy, RoyalBlue)))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.ReportProblem, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Keluhan #${keluhan.id} · Penghuni #${keluhan.userId}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(color = badgeBg, shape = RoundedCornerShape(30.dp)) {
                            Text(
                                text = keluhan.status,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = badgeText,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(keluhan.judul, color = DeepNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(formatTanggalKeluhan(keluhan.createdAt), color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    Text(keluhan.isi, color = Color.DarkGray, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(if (revealed) "Geser kanan untuk tutup" else "Geser kiri untuk Detail", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        AnimatedVisibility(visible = revealed) {
            Surface(
                modifier = Modifier.width(84.dp).fillMaxHeight().clip(RoundedCornerShape(18.dp)).clickable { revealed = false; onDetail() },
                shape = RoundedCornerShape(18.dp),
                color = RoyalBlue
            ) {
                Column(modifier = Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.Visibility, contentDescription = "Detail", tint = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("Detail", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun EmptyKeluhanState(isPemilik: Boolean, isSearching: Boolean) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 35.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(110.dp).clip(CircleShape).background(RoyalBlue.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(if (isSearching) Icons.Default.SearchOff else Icons.Default.ReportProblem, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(55.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(if (isSearching) "Keluhan Tidak Ditemukan" else "Belum Ada Keluhan", color = DeepNavy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                isSearching -> "Coba gunakan kata kunci atau filter lain."
                isPemilik -> "Keluhan dari penghuni akan muncul di halaman ini."
                else -> "Belum ada keluhan. Tekan tombol tambah untuk membuat keluhan."
            },
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun KeluhanSkeletonCard() {
    val transition = rememberInfiniteTransition(label = "keluhanShimmer")
    val shimmer by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1100)), label = "keluhanShimmerValue")
    val shimmerBrush = Brush.linearGradient(listOf(Color(0xFFE8ECF2), Color(0xFFF7F8FA), Color(0xFFE8ECF2)), Offset(shimmer * 700f, 0f), Offset(shimmer * 1000f, 0f))
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column {
            Box(Modifier.fillMaxWidth().height(46.dp).background(shimmerBrush))
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.fillMaxWidth(0.65f).height(20.dp).clip(RoundedCornerShape(8.dp)).background(shimmerBrush))
                Box(Modifier.fillMaxWidth(0.35f).height(13.dp).clip(RoundedCornerShape(8.dp)).background(shimmerBrush))
                Box(Modifier.fillMaxWidth().height(13.dp).clip(RoundedCornerShape(8.dp)).background(shimmerBrush))
            }
        }
    }
}

@Composable
private fun KeluhanMessage(message: String, isError: Boolean, onClose: () -> Unit) {
    val color = if (isError) DangerRed else Green
    Surface(modifier = Modifier.fillMaxWidth(), color = color.copy(alpha = 0.09f), shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircleOutline, contentDescription = null, tint = color)
            Spacer(Modifier.width(9.dp))
            Text(message, modifier = Modifier.weight(1f), fontSize = 12.sp, color = DeepNavy)
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.Gray, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun KeluhanFormDialog(keluhan: KeluhanResponse?, onDismiss: () -> Unit, onSubmit: (String, String) -> Unit) {
    var judul by remember(keluhan) { mutableStateOf(keluhan?.judul.orEmpty()) }
    var isi by remember(keluhan) { mutableStateOf(keluhan?.isi.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = BackgroundColor,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(if (keluhan == null) "Buat Keluhan" else "Edit Keluhan", color = DeepNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                Text("Lengkapi informasi keluhan.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Judul Keluhan") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = keluhanFieldColors(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                OutlinedTextField(
                    value = isi,
                    onValueChange = { isi = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Deskripsi Keluhan") },
                    minLines = 4,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = keluhanFieldColors(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                if (error != null) Text(error.orEmpty(), color = DangerRed, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    judul.isBlank() -> error = "Judul keluhan wajib diisi."
                    isi.isBlank() -> error = "Deskripsi keluhan wajib diisi."
                    else -> onSubmit(judul.trim(), isi.trim())
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue), shape = RoundedCornerShape(12.dp)) {
                Text(if (keluhan == null) "Kirim" else "Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = DeepNavy) } }
    )
}

@Composable
private fun keluhanFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RoyalBlue,
    unfocusedBorderColor = Color(0xFFD8E0EC),
    focusedLabelColor = RoyalBlue,
    cursorColor = RoyalBlue,
    focusedTextColor = DeepNavy,
    unfocusedTextColor = DeepNavy,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)