package com.example.koskita.ui.screen.penghuni

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.ui.components.KosKitaSnackbarHost
import com.example.koskita.ui.components.showKosKitaSnackbar
import com.example.koskita.ui.screen.kamar.KamarViewModel
import com.example.koskita.ui.screen.keluhan.KeluhanViewModel
import com.example.koskita.ui.screen.pembayaran.PembayaranViewModel
import kotlinx.coroutines.delay

private val KosNavy = Color(0xFF0D2C54)
private val KosBlue = Color(0xFF2563EB)
private val KosRed = Color(0xFFDC2626)
private val KosBackground = Color(0xFFF4F7FC)
private val KosMuted = Color(0xFF64748B)
private val KosBorder = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenghuniScreen(
    viewModel: PenghuniViewModel = hiltViewModel(),
    kamarViewModel: KamarViewModel = hiltViewModel(),
    pembayaranViewModel: PembayaranViewModel = hiltViewModel(),
    keluhanViewModel: KeluhanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val kamarState by kamarViewModel.state.collectAsStateWithLifecycle()
    val pembayaranState by pembayaranViewModel.state.collectAsStateWithLifecycle()
    val keluhanState by keluhanViewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showFormScreen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PenghuniResponse?>(null) }
    var selectedForExit by remember { mutableStateOf<PenghuniResponse?>(null) }
    var selectedForDetail by remember { mutableStateOf<PenghuniResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("Semua") }
    var showInitialSkeleton by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(600)
        showInitialSkeleton = false
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            scope.showKosKitaSnackbar(snackbarHostState, it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(state.actionSuccess) {
        state.actionSuccess?.let {
            scope.showKosKitaSnackbar(snackbarHostState, it)
            viewModel.clearMessages()
        }
    }

    // Halaman penuh Tambah / Edit Penghuni
    if (showFormScreen || editing != null) {
        PenghuniFormScreen(
            editing = editing,
            availableUsers = state.availableUsers,
            availableKamar = state.availableKamar,
            isSubmitting = state.isSubmitting,
            onBack = {
                showFormScreen = false
                editing = null
            },
            onCreate = { userId, kamarId, noHp, tanggalMasuk ->
                viewModel.createPenghuni(userId, kamarId, noHp, tanggalMasuk)
                showFormScreen = false
            },
            onUpdate = { nama, noHp, kamarId ->
                editing?.let { target ->
                    viewModel.updatePenghuni(target.id, nama, noHp, kamarId)
                }
                editing = null
            }
        )
        return
    }

    // Halaman Detail Penghuni (dengan lookup harga kamar + hitung riwayat)
    selectedForDetail?.let { penghuni ->
        val hargaKamar = kamarState.data.firstOrNull {
            it.id == penghuni.kamarId || it.nomorKamar.equals(penghuni.nomorKamar, true)
        }?.hargaPerBulan

        val jumlahPembayaran = pembayaranState.data.count {
            it.penghuniId == penghuni.id || it.namaPenghuni.equals(penghuni.namaLengkap, true)
        }

        val jumlahKeluhan = keluhanState.data.count {
            it.penghuniId == penghuni.id || it.namaPenghuni.equals(penghuni.namaLengkap, true)
        }

        DetailPenghuniScreen(
            penghuni = penghuni,
            hargaPerBulan = hargaKamar,
            jumlahPembayaran = jumlahPembayaran,
            jumlahKeluhan = jumlahKeluhan,
            onBack = { selectedForDetail = null },
            onEdit = {
                viewModel.loadFormOptions()
                editing = penghuni
                selectedForDetail = null
            },
            onTandaiKeluar = {
                selectedForExit = penghuni
                selectedForDetail = null
            }
        )
        return
    }

    val aktifCount = remember(state.data) { state.data.count { it.status.equals("Aktif", true) } }
    val keluarCount = remember(state.data) { state.data.count { !it.status.equals("Aktif", true) } }

    val filteredList = remember(state.data, statusFilter) {
        when (statusFilter) {
            "Aktif" -> state.data.filter { it.status.equals("Aktif", true) }
            "Keluar" -> state.data.filter { !it.status.equals("Aktif", true) }
            else -> state.data
        }
    }

    Scaffold(
        containerColor = KosBackground,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { KosKitaSnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.loadFormOptions()
                    editing = null
                    showFormScreen = true
                },
                containerColor = KosBlue,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Tambah Penghuni")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(KosBackground)
        ) {
            when {
                state.isLoading && state.data.isEmpty() && showInitialSkeleton -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) { PenghuniSkeletonCard() }
                    }
                }

                state.error != null && state.data.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Gagal memuat data penghuni",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = KosNavy
                        )
                        Text(state.error ?: "Terjadi kesalahan.", color = Color.Gray)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.refresh() },
                            colors = ButtonDefaults.buttonColors(containerColor = KosBlue)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Coba Lagi")
                        }
                    }
                }

                else -> {
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.refresh() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 100.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Search Bar
                            item {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = {
                                        searchQuery = it
                                        viewModel.loadPenghuni(it.ifBlank { null })
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text("Cari nama, nomor HP, atau kamar...", color = KosMuted)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Search,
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
                                                Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(999.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = KosBlue,
                                        unfocusedBorderColor = KosBorder,
                                        cursorColor = KosBlue,
                                        focusedTextColor = KosNavy,
                                        unfocusedTextColor = KosNavy
                                    )
                                )
                            }

                            // Filter Chips: Semua | Aktif | Keluar
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatusFilterPill(
                                            label = "Semua (${state.data.size})",
                                            selected = statusFilter == "Semua",
                                            onClick = { statusFilter = "Semua" }
                                        )
                                        StatusFilterPill(
                                            label = "Aktif ($aktifCount)",
                                            selected = statusFilter == "Aktif",
                                            onClick = { statusFilter = "Aktif" }
                                        )
                                        StatusFilterPill(
                                            label = "Keluar ($keluarCount)",
                                            selected = statusFilter == "Keluar",
                                            onClick = { statusFilter = "Keluar" }
                                        )
                                    }
                                    Text(
                                        "${filteredList.size} data",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = KosNavy
                                    )
                                }
                            }

                            if (filteredList.isEmpty()) {
                                item {
                                    PenghuniEmptyState(isSearching = searchQuery.isNotBlank())
                                }
                            } else {
                                items(items = filteredList, key = { it.id }) { penghuni ->
                                    PenghuniAnimatedItem {
                                        PenghuniCard(
                                            penghuni = penghuni,
                                            onDetail = { selectedForDetail = penghuni }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedForExit?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) selectedForExit = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Surface(shape = CircleShape, color = KosRed.copy(alpha = 0.10f)) {
                    Icon(
                        Icons.Default.ExitToApp,
                        contentDescription = null,
                        tint = KosRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            },
            title = {
                Text("Tandai Penghuni Keluar?", color = KosNavy, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Penghuni ${target.namaLengkap} akan ditandai keluar dari kamar ${target.nomorKamar}. Riwayat penghuni tetap disimpan.",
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
                    colors = ButtonDefaults.buttonColors(containerColor = KosRed),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Tandai Keluar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedForExit = null },
                    enabled = !state.isSubmitting
                ) { Text("Batal", color = KosMuted) }
            }
        )
    }
}

@Composable
private fun StatusFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) KosBlue else Color.White,
        border = if (selected) null else BorderStroke(1.dp, KosBorder)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else KosNavy,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun PenghuniCard(
    penghuni: PenghuniResponse,
    onDetail: () -> Unit
) {
    var revealed by remember(penghuni.id) { mutableStateOf(false) }
    val isActive = penghuni.status.equals("Aktif", true)
    val initials = penghuni.namaLengkap
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "P" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .pointerInput(penghuni.id) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (dragAmount < -8f) revealed = true
                    else if (dragAmount > 8f) revealed = false
                }
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            modifier = Modifier
                .weight(1f)
                .animateContentSize()
                .clickable {
                    if (revealed) revealed = false else onDetail()
                },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) Brush.linearGradient(listOf(KosNavy, KosBlue))
                            else Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = if (isActive) Color.White else KosNavy,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = penghuni.namaLengkap,
                            color = KosNavy,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isActive) Color(0xFFD1FAE5) else Color(0xFFE2E8F0)
                        ) {
                            Text(
                                text = penghuni.status,
                                color = if (isActive) Color(0xFF065F46) else Color(0xFF475569),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = penghuni.email,
                        color = KosMuted,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFE0E7FF)
                        ) {
                            Text(
                                text = if (isActive) "Kamar ${penghuni.nomorKamar}" else "Ex Kamar ${penghuni.nomorKamar}",
                                color = KosBlue,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = KosMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = penghuni.noHp,
                                color = KosNavy,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (revealed) "Geser kanan untuk tutup" else "Geser kiri untuk Detail",
                        color = KosMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // Swipe kiri hanya tombol Detail
        AnimatedVisibility(visible = revealed) {
            Surface(
                modifier = Modifier
                    .width(84.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        revealed = false
                        onDetail()
                    },
                shape = RoundedCornerShape(20.dp),
                color = KosBlue
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = "Detail", tint = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Detail",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun PenghuniAnimatedItem(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "penghuniAlpha"
    )
    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 24f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "penghuniTranslation"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha
                this.translationY = translationY
            }
    ) { content() }
}

@Composable
private fun PenghuniSkeletonCard() {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "penghuniShimmer")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(animation = tween(1100)),
        label = "penghuniShimmerValue"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFE8ECF2), Color(0xFFF7F8FA), Color(0xFFE8ECF2)),
        start = androidx.compose.ui.geometry.Offset(shimmer * 700f, 0f),
        end = androidx.compose.ui.geometry.Offset(shimmer * 1000f, 0f)
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(shimmerBrush))
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth(0.55f).height(16.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                Box(Modifier.fillMaxWidth(0.4f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                Box(Modifier.fillMaxWidth(0.65f).height(14.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
            }
        }
    }
}

@Composable
private fun PenghuniEmptyState(isSearching: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 260.dp)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(KosBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = KosBlue, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                if (isSearching) "Penghuni tidak ditemukan" else "Belum Ada Penghuni",
                color = KosNavy,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (isSearching) "Coba gunakan kata kunci pencarian lain." else "Data penghuni yang ditambahkan akan muncul di sini.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}