package com.example.koskita.ui.screen.kamar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.ui.components.KosKitaSnackbarHost
import com.example.koskita.ui.components.showKosKitaSnackbar
import kotlinx.coroutines.delay

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val BackgroundColor = Color(0xFFF4F7FC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KamarScreen(
    onKamarClick: (Int) -> Unit = {},
    viewModel: KamarViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showFormScreen by remember { mutableStateOf(false) }
    var awaitingCreateResult by remember { mutableStateOf(false) }
    var showInitialSkeleton by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Semua") }

    val isPemilik = state.userRole.equals("Pemilik", ignoreCase = true)

    LaunchedEffect(Unit) {
        delay(600)
        showInitialSkeleton = false
    }

    LaunchedEffect(state.actionSuccess, awaitingCreateResult) {
        if (awaitingCreateResult && state.actionSuccess != null) {
            val msg = state.actionSuccess ?: "Kamar ditambahkan"
            awaitingCreateResult = false
            showFormScreen = false
            viewModel.loadKamar()
            scope.showKosKitaSnackbar(snackbarHostState, msg)
        }
    }

    LaunchedEffect(state.actionError, awaitingCreateResult) {
        if (state.actionError != null) {
            awaitingCreateResult = false
            if (!showFormScreen) {
                scope.showKosKitaSnackbar(snackbarHostState, state.actionError!!)
            }
        }
    }

    // Halaman penuh Tambah Kamar (tetap terbuka jika gagal / duplikat)
    if (showFormScreen) {
        KamarFormScreen(
            initial = null,
            onBack = {
                awaitingCreateResult = false
                viewModel.clearActionError()
                showFormScreen = false
            },
            onSubmit = { request, foto ->
                viewModel.clearActionError()
                awaitingCreateResult = true
                viewModel.createKamarWithFoto(request, foto)
            }
        )

        // TAMBAHAN: Peringatan nomor kamar duplikat / gagal simpan saat form masih terbuka
        if (state.actionError != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearActionError() },
                shape = RoundedCornerShape(22.dp),
                containerColor = Color.White,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Peringatan",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                },
                text = {
                    Text(
                        text = state.actionError ?: "Nomor kamar sudah terdaftar atau terjadi kesalahan.",
                        color = Color.DarkGray
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.clearActionError() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text("Mengerti", color = Color.White)
                    }
                }
            )
        }
        return
    }

    val totalCount = state.data.size
    val kosongCount = state.data.count { it.status.equals("Kosong", ignoreCase = true) }
    val terisiCount = state.data.count { it.status.equals("Terisi", ignoreCase = true) }
    val nonaktifCount = state.data.count { it.status.equals("Nonaktif", ignoreCase = true) }

    val filteredKamar = remember(state.data, searchQuery, selectedStatus) {
        val q = searchQuery.trim()
        state.data.filter { kamar ->
            val matchStatus = selectedStatus == "Semua" ||
                    kamar.status.equals(selectedStatus, ignoreCase = true)
            val matchSearch = q.isEmpty() ||
                    kamar.nomorKamar.contains(q, ignoreCase = true) ||
                    kamar.tipe.contains(q, ignoreCase = true) ||
                    kamar.status.contains(q, ignoreCase = true)
            matchStatus && matchSearch
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { KosKitaSnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (isPemilik) {
                val fabInteraction = remember { MutableInteractionSource() }
                val isFabPressed by fabInteraction.collectIsPressedAsState()
                val fabScale by animateFloatAsState(
                    targetValue = if (isFabPressed) 0.94f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "fabScale"
                )
                FloatingActionButton(
                    onClick = {
                        viewModel.clearActionError()
                        awaitingCreateResult = false
                        showFormScreen = true
                    },
                    interactionSource = fabInteraction,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(4.dp)
                        .graphicsLayer {
                            scaleX = fabScale
                            scaleY = fabScale
                        },
                    containerColor = RoyalBlue,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kamar")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundColor)
        ) {
            when {
                state.isLoading && state.data.isEmpty() && showInitialSkeleton -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(5) { KamarSkeletonCard() }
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
                        Icon(Icons.Default.Home, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(56.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Gagal memuat data kamar", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                        Text(state.error ?: "Terjadi kesalahan.", color = Color.Gray)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.loadKamar() },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Coba Lagi")
                        }
                    }
                }

                state.data.isEmpty() && !state.isLoading -> {
                    EmptyKamarState(
                        isPemilik = isPemilik,
                        onAddClick = {
                            viewModel.clearActionError()
                            awaitingCreateResult = false
                            showFormScreen = true
                        }
                    )
                }

                else -> {
                    PullToRefreshBox(
                        isRefreshing = state.isLoading,
                        onRefresh = { viewModel.loadKamar() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text("Cari nomor, tipe, atau status...") },
                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = Color(0xFF475569)) },
                                        trailingIcon = {
                                            if (searchQuery.isNotEmpty()) {
                                                IconButton(onClick = { searchQuery = "" }) {
                                                    Icon(Icons.Default.Close, contentDescription = "Hapus pencarian", tint = Color.Gray)
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(999.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = RoyalBlue,
                                            unfocusedBorderColor = Color(0xFFD8E0EC),
                                            focusedTextColor = DeepNavy,
                                            unfocusedTextColor = DeepNavy,
                                            cursorColor = RoyalBlue
                                        )
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StatusFilterChip("Semua", totalCount, selectedStatus == "Semua") { selectedStatus = "Semua" }
                                        StatusFilterChip("Kosong", kosongCount, selectedStatus == "Kosong") { selectedStatus = "Kosong" }
                                        StatusFilterChip("Terisi", terisiCount, selectedStatus == "Terisi") { selectedStatus = "Terisi" }
                                        StatusFilterChip("Nonaktif", nonaktifCount, selectedStatus == "Nonaktif") { selectedStatus = "Nonaktif" }
                                    }
                                }
                            }

                            if (filteredKamar.isEmpty()) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 48.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(48.dp))
                                        Text("Kamar Tidak Ditemukan", color = DeepNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Coba gunakan kata kunci atau filter status lain.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            } else {
                                items(items = filteredKamar, key = { it.id }) { kamar ->
                                    KamarAnimatedItem {
                                        KamarHorizontalCard(
                                            kamar = kamar,
                                            onDetail = { onKamarClick(kamar.id) }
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

    if (!showFormScreen && state.actionError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearActionError() },
            shape = RoundedCornerShape(22.dp),
            containerColor = Color.White,
            title = { Text("Operasi Gagal", fontWeight = FontWeight.Bold, color = DeepNavy) },
            text = { Text(state.actionError ?: "Terjadi kesalahan.", color = Color.DarkGray) },
            confirmButton = {
                Button(
                    onClick = { viewModel.clearActionError() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) { Text("Mengerti", color = Color.White) }
            }
        )
    }
}

@Composable
private fun StatusFilterChip(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) RoyalBlue else Color.White,
        border = if (selected) null else BorderStroke(1.dp, Color(0xFFD8E0EC))
    ) {
        Text(
            text = "$label ($count)",
            color = if (selected) Color.White else DeepNavy,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun KamarAnimatedItem(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(260, easing = FastOutSlowInEasing), label = "kamarAlpha")
    val translationY by animateFloatAsState(if (visible) 0f else 24f, tween(260, easing = FastOutSlowInEasing), label = "kamarTranslation")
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
private fun KamarHorizontalCard(kamar: KamarResponse, onDetail: () -> Unit) {
    var revealed by remember(kamar.id) { mutableStateOf(false) }
    val (badgeBg, badgeText) = when {
        kamar.status.equals("Kosong", ignoreCase = true) -> Color(0xFFD1FAE5) to Color(0xFF065F46)
        kamar.status.equals("Terisi", ignoreCase = true) -> Color(0xFFDBEAFE) to RoyalBlue
        else -> Color(0xFFE2E8F0) to Color(0xFF475569)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .pointerInput(kamar.id) {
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
                .clickable { if (revealed) revealed = false else onDetail() },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 86.dp, height = 68.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    KamarFoto(fotoPath = kamar.fotoPath, modifier = Modifier.fillMaxSize())
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kamar ${kamar.nomorKamar}", color = DeepNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(color = badgeBg, shape = RoundedCornerShape(999.dp)) {
                            Text(kamar.status, color = badgeText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Text(
                        text = if (revealed) "Geser kanan untuk tutup" else "Geser kiri untuk Detail",
                        color = Color(0xFF64748B),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        AnimatedVisibility(visible = revealed) {
            Surface(
                modifier = Modifier
                    .width(84.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        revealed = false
                        onDetail()
                    },
                shape = RoundedCornerShape(18.dp),
                color = RoyalBlue
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = "Detail", tint = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("Detail", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun KamarSkeletonCard() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmer by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1100)), label = "shimmerValue")
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFE8ECF2), Color(0xFFF7F8FA), Color(0xFFE8ECF2)),
        start = Offset(shimmer * 700f, 0f),
        end = Offset(shimmer * 1000f, 0f)
    )
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 86.dp, height = 68.dp).clip(RoundedCornerShape(12.dp)).background(shimmerBrush))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth(0.6f).height(18.dp).clip(RoundedCornerShape(8.dp)).background(shimmerBrush))
                Box(Modifier.fillMaxWidth(0.45f).height(14.dp).clip(RoundedCornerShape(8.dp)).background(shimmerBrush))
            }
        }
    }
}

@Composable
private fun EmptyKamarState(isPemilik: Boolean, onAddClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(modifier = Modifier.size(110.dp).clip(CircleShape).background(RoyalBlue.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Home, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(58.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Belum Ada Data Kamar", color = DeepNavy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            if (isPemilik) "Tambahkan kamar untuk mulai mengelola kos." else "Saat ini belum ada informasi kamar yang tersedia.",
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )
        if (isPemilik) {
            Spacer(Modifier.height(18.dp))
            Button(onClick = onAddClick, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tambah Kamar")
            }
        }
    }
}