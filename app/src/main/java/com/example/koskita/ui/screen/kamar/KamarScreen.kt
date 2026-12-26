package com.example.koskita.ui.screen.kamar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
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
import com.example.koskita.data.remote.dto.FasilitasResponse
import com.example.koskita.data.remote.dto.KamarRequest
import com.example.koskita.data.remote.dto.KamarResponse
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material.icons.filled.Check
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
private val Green = Color(0xFF10B981)
private val BackgroundColor = Color(0xFFF4F7FC)
private val DangerRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KamarScreen(
    onKamarClick: (Int) -> Unit = {},
    viewModel: KamarViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showFormDialog by remember { mutableStateOf(false) }
    var editingKamar by remember { mutableStateOf<KamarResponse?>(null) }
    var deletingKamar by remember { mutableStateOf<KamarResponse?>(null) }
    var showInitialSkeleton by remember { mutableStateOf(true) }

    val isPemilik = state.userRole.equals("Pemilik", ignoreCase = true)

    LaunchedEffect(Unit) {
        delay(700)
        showInitialSkeleton = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        when {
            state.isLoading && state.data.isEmpty() && showInitialSkeleton -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(5) {
                        KamarSkeletonCard()
                    }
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
                        Icons.Default.Home,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Gagal memuat data kamar",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        state.error ?: "Terjadi kesalahan.",
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(onClick = { viewModel.loadKamar() }) {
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
                        editingKamar = null
                        showFormDialog = true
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
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Column {
                                Text(
                                    "Daftar Kamar",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )

                                Text(
                                    if (isPemilik) {
                                        "Kelola informasi dan status kamar kos."
                                    } else {
                                        "Lihat informasi dan ketersediaan kamar."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }

                        items(
                            items = state.data,
                            key = { it.id }
                        ) { kamar ->
                            KamarAnimatedItem {
                                KamarCard(
                                    kamar = kamar,
                                    isPemilik = isPemilik,
                                    onDetail = { onKamarClick(kamar.id) },
                                    onEdit = {
                                        editingKamar = kamar
                                        showFormDialog = true
                                    },
                                    onDelete = {
                                        deletingKamar = kamar
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isPemilik) {
            FloatingActionButton(
                onClick = {
                    editingKamar = null
                    showFormDialog = true
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                containerColor = RoyalBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kamar")
            }
        }
    }

    if (showFormDialog) {
        KamarFormDialog(
            initial = editingKamar,
            fasilitasList = state.fasilitas,
            isLoadingFasilitas = state.isLoadingFasilitas,
            isAddingFasilitas = state.isAddingFasilitas,
            fasilitasError = state.fasilitasError,
            onAddFasilitas = viewModel::createFasilitas,
            onClearFasilitasError = viewModel::clearFasilitasError,
            onDismiss = {
                showFormDialog = false
                viewModel.clearFasilitasError()
            },
            onSubmit = { request ->
                if (editingKamar != null) {
                    viewModel.updateKamar(editingKamar!!.id, request)
                } else {
                    viewModel.createKamar(request)
                }

                showFormDialog = false
            }
        )
    }

    if (deletingKamar != null) {
        AlertDialog(
            onDismissRequest = { deletingKamar = null },
            title = {
                Text("Hapus Kamar", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus kamar " +
                            "${deletingKamar?.nomorKamar}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingKamar?.let {
                            viewModel.deleteKamar(it.id)
                        }
                        deletingKamar = null
                    }
                ) {
                    Text("Hapus", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingKamar = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (state.actionError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearActionError() },
            title = { Text("Operasi Gagal") },
            text = { Text(state.actionError ?: "Terjadi kesalahan.") },
            confirmButton = {
                TextButton(onClick = { viewModel.clearActionError() }) {
                    Text("Mengerti")
                }
            }
        )
    }
}

@Composable
private fun KamarAnimatedItem(
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "kamarAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 35f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "kamarTranslation"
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

@Composable
private fun KamarCard(
    kamar: KamarResponse,
    isPemilik: Boolean,
    onDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var revealed by remember(kamar.id) { mutableStateOf(false) }

    val statusColor = when (kamar.status) {
        "Kosong" -> Green
        "Terisi" -> RoyalBlue
        else -> Color.Gray
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(kamar.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            if (isPemilik) {
                                if (dragAmount < -8f) revealed = true
                                else if (dragAmount > 8f) revealed = false
                            }
                        }
                    )
                }
                .clickable {
                    if (revealed) revealed = false
                    else onDetail()
                },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .background(
                            Brush.linearGradient(listOf(DeepNavy, RoyalBlue))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = "Kamar",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        color = statusColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text(
                            kamar.status,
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
                        "Kamar ${kamar.nomorKamar}",
                        color = DeepNavy,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Tipe: ${kamar.tipe}",
                        color = Color.DarkGray
                    )

                    Text(
                        "Rp ${
                            NumberFormat.getNumberInstance(
                                Locale("id", "ID")
                            ).format(kamar.hargaPerBulan)
                        } / bulan",
                        color = RoyalBlue,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (!kamar.fasilitas.isNullOrBlank()) {
                        Text(
                            kamar.fasilitas,
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2
                        )
                    }

                    Text(
                        if (isPemilik) {
                            if (revealed) {
                                "Geser kembali atau pilih tindakan"
                            } else {
                                "Geser ke kiri untuk tindakan"
                            }
                        } else {
                            "Ketuk untuk melihat detail kamar"
                        },
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        AnimatedVisibility(visible = revealed && isPemilik) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    "Detail",
                    RoyalBlue,
                    Icons.Default.Visibility,
                    Modifier.weight(1f),
                    onDetail
                )

                ActionButton(
                    "Edit",
                    RoyalGold,
                    Icons.Default.Edit,
                    Modifier.weight(1f),
                    onEdit
                )

                ActionButton(
                    "Hapus",
                    DangerRed,
                    Icons.Default.Delete,
                    Modifier.weight(1f),
                    onDelete
                )
            }
        }
    }
}

@Composable
private fun ActionButton(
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
            Icon(icon, contentDescription = text, tint = color)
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
private fun KamarSkeletonCard() {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(
        label = "shimmer"
    )

    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(1100)
        ),
        label = "shimmerValue"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE8ECF2),
            Color(0xFFF7F8FA),
            Color(0xFFE8ECF2)
        ),
        start = androidx.compose.ui.geometry.Offset(shimmer * 700f, 0f),
        end = androidx.compose.ui.geometry.Offset(shimmer * 1000f, 0f)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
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
                        .fillMaxWidth(0.55f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )

                Box(
                    Modifier
                        .fillMaxWidth(0.35f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )

                Box(
                    Modifier
                        .fillMaxWidth(0.7f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )
            }
        }
    }
}

@Composable
private fun EmptyKamarState(
    isPemilik: Boolean,
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(RoyalBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Home,
                contentDescription = null,
                tint = RoyalBlue,
                modifier = Modifier.size(58.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Belum Ada Data Kamar",
            color = DeepNavy,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            if (isPemilik) {
                "Tambahkan kamar untuk mulai mengelola kos."
            } else {
                "Saat ini belum ada informasi kamar yang tersedia."
            },
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )

        if (isPemilik) {
            Spacer(Modifier.height(18.dp))

            Button(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tambah Kamar")
            }
        }
    }
}

@Composable
fun KamarFormDialog(
    initial: KamarResponse?,
    fasilitasList: List<FasilitasResponse>,
    isLoadingFasilitas: Boolean,
    isAddingFasilitas: Boolean,
    fasilitasError: String?,
    onAddFasilitas: (String) -> Unit,
    onClearFasilitasError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (KamarRequest) -> Unit
) {
    val tipeOptions = listOf("Standard", "Deluxe", "VIP")

    var nomor by remember(initial) {
        mutableStateOf(initial?.nomorKamar ?: "")
    }

    var tipe by remember(initial) {
        mutableStateOf(initial?.tipe ?: "")
    }

    var harga by remember(initial) {
        mutableStateOf(
            initial?.hargaPerBulan?.toLong()?.toString() ?: ""
        )
    }

    var status by remember(initial) {
        mutableStateOf(initial?.status ?: "Kosong")
    }

    val selectedFacilities = remember(initial) {
        mutableStateListOf<String>().apply {
            initial?.fasilitas
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.forEach { add(it) }
        }
    }

    var expandedTipe by remember {
        mutableStateOf(false)
    }

    var showAddFacilityInput by remember {
        mutableStateOf(false)
    }

    var newFacilityName by remember {
        mutableStateOf("")
    }

    var pendingFacilityName by remember {
        mutableStateOf<String?>(null)
    }

    var validationError by remember {
        mutableStateOf<String?>(null)
    }

    // Otomatis memilih fasilitas setelah berhasil disimpan.
    LaunchedEffect(fasilitasList, pendingFacilityName) {
        val pending = pendingFacilityName
            ?: return@LaunchedEffect

        val created = fasilitasList.firstOrNull {
            it.namaFasilitas.equals(
                pending,
                ignoreCase = true
            )
        }

        if (created != null) {
            if (selectedFacilities.none {
                    it.equals(
                        created.namaFasilitas,
                        ignoreCase = true
                    )
                }
            ) {
                selectedFacilities.add(
                    created.namaFasilitas
                )
            }

            pendingFacilityName = null
            newFacilityName = ""
            showAddFacilityInput = false
        }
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
                    text = if (initial == null) {
                        "Tambah Kamar"
                    } else {
                        "Edit Kamar"
                    },
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Lengkapi informasi kamar kos.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // =====================================
                // INFORMASI KAMAR
                // =====================================

                FormSectionCard(
                    title = "Informasi Kamar"
                ) {

                    OutlinedTextField(
                        value = nomor,
                        onValueChange = {
                            nomor = it.uppercase().take(10)
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Nomor Kamar")
                        },
                        placeholder = {
                            Text("Contoh: A01")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = kosKitaFieldColors()
                    )

                    // =================================
                    // DROPDOWN TIPE KAMAR
                    // =================================

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedTipe = !expandedTipe
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (expandedTipe) {
                                    RoyalBlue
                                } else {
                                    Color(0xFFD8E0EC)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 13.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Tipe Kamar",
                                        color = if (expandedTipe) {
                                            RoyalBlue
                                        } else {
                                            Color.Gray
                                        },
                                        style = MaterialTheme.typography.labelSmall
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Text(
                                        text = tipe.ifBlank {
                                            "Pilih tipe kamar"
                                        },
                                        color = if (tipe.isBlank()) {
                                            Color.Gray
                                        } else {
                                            DeepNavy
                                        },
                                        fontWeight = FontWeight.Medium,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Pilih tipe kamar",
                                    tint = RoyalBlue
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = expandedTipe,
                            onDismissRequest = {
                                expandedTipe = false
                            },
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .background(Color.White)
                        ) {
                            tipeOptions.forEach { option ->

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option,
                                            color = DeepNavy,
                                            fontWeight = if (tipe == option) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }
                                        )
                                    },
                                    onClick = {
                                        tipe = option
                                        expandedTipe = false
                                        validationError = null
                                    },
                                    trailingIcon = {
                                        if (tipe == option) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Terpilih",
                                                tint = RoyalBlue
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // =================================
                    // HARGA KAMAR
                    // =================================

                    OutlinedTextField(
                        value = harga,
                        onValueChange = {
                            if (it.all { char -> char.isDigit() }) {
                                harga = it
                                validationError = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Harga per Bulan")
                        },
                        placeholder = {
                            Text("Contoh: 750000")
                        },
                        leadingIcon = {
                            Text(
                                text = "Rp",
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = kosKitaFieldColors()
                    )
                }

                // =====================================
                // FASILITAS KAMAR
                // =====================================

                FormSectionCard(
                    title = "Fasilitas Kamar"
                ) {

                    Text(
                        text = "Pilih fasilitas yang tersedia di kamar.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (isLoadingFasilitas) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = RoyalBlue,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                    } else if (fasilitasList.isEmpty()) {

                        Text(
                            text = "Belum ada fasilitas yang tersedia.",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall
                        )

                    } else {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BackgroundColor)
                                .padding(8.dp)
                        ) {
                            fasilitasList.forEach { fasilitas ->

                                val checked = selectedFacilities.any {
                                    it.equals(
                                        fasilitas.namaFasilitas,
                                        ignoreCase = true
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (checked) {
                                                selectedFacilities.removeAll {
                                                    it.equals(
                                                        fasilitas.namaFasilitas,
                                                        ignoreCase = true
                                                    )
                                                }
                                            } else {
                                                selectedFacilities.add(
                                                    fasilitas.namaFasilitas
                                                )
                                            }
                                        }
                                        .padding(
                                            horizontal = 8.dp,
                                            vertical = 4.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { selected ->
                                            if (selected && !checked) {
                                                selectedFacilities.add(
                                                    fasilitas.namaFasilitas
                                                )
                                            } else if (!selected) {
                                                selectedFacilities.removeAll {
                                                    it.equals(
                                                        fasilitas.namaFasilitas,
                                                        ignoreCase = true
                                                    )
                                                }
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = RoyalBlue
                                        )
                                    )

                                    Text(
                                        text = fasilitas.namaFasilitas,
                                        color = DeepNavy,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    // =================================
                    // TOMBOL TAMBAH FASILITAS
                    // =================================

                    Button(
                        onClick = {
                            showAddFacilityInput =
                                !showAddFacilityInput

                            newFacilityName = ""
                            onClearFasilitasError()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepNavy
                        )
                    ) {
                        Icon(
                            imageVector = if (showAddFacilityInput) {
                                Icons.Default.Close
                            } else {
                                Icons.Default.Add
                            },
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = if (showAddFacilityInput) {
                                "Tutup Input Fasilitas"
                            } else {
                                "Tambah Fasilitas Baru"
                            }
                        )
                    }

                    // =================================
                    // INPUT FASILITAS BARU
                    // =================================

                    AnimatedVisibility(
                        visible = showAddFacilityInput,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF0F5FF))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Input Fasilitas Baru",
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = newFacilityName,
                                onValueChange = {
                                    newFacilityName = it.take(50)
                                    onClearFasilitasError()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Nama Fasilitas")
                                },
                                placeholder = {
                                    Text("Contoh: Balkon")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = kosKitaFieldColors()
                            )

                            Button(
                                onClick = {
                                    val name = newFacilityName.trim()

                                    if (name.isNotBlank()) {
                                        pendingFacilityName = name
                                        onAddFasilitas(name)
                                    }
                                },
                                enabled = !isAddingFasilitas &&
                                        newFacilityName.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBlue
                                )
                            ) {
                                if (isAddingFasilitas) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text("Menyimpan...")
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text("Simpan Fasilitas")
                                }
                            }
                        }
                    }

                    if (fasilitasError != null) {
                        Text(
                            text = fasilitasError,
                            color = DangerRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (selectedFacilities.isNotEmpty()) {
                        Text(
                            text = "Dipilih: " +
                                    selectedFacilities.joinToString(", "),
                            color = RoyalBlue,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // =====================================
                // STATUS KAMAR
                // =====================================

                FormSectionCard(
                    title = "Status Kamar"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Kosong", "Nonaktif").forEach { item ->

                            FilterChip(
                                selected = status == item,
                                onClick = {
                                    status = item
                                },
                                label = {
                                    Text(item)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // =====================================
                // VALIDASI
                // =====================================

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        color = DangerRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        // =========================================
        // TOMBOL SIMPAN
        // =========================================

        confirmButton = {
            Button(
                onClick = {
                    val hargaValue = harga.toDoubleOrNull()

                    validationError = when {
                        nomor.isBlank() ->
                            "Nomor kamar wajib diisi."

                        tipe !in tipeOptions ->
                            "Silakan pilih tipe kamar."

                        hargaValue == null ->
                            "Harga kamar harus berupa angka."

                        hargaValue !in 1.0..3_000_000.0 ->
                            "Harga harus antara Rp1 sampai Rp3.000.000."

                        else -> null
                    }

                    if (validationError == null) {
                        onSubmit(
                            KamarRequest(
                                nomorKamar = nomor.trim().uppercase(),
                                tipe = tipe,
                                hargaPerBulan = hargaValue!!,
                                fasilitas = selectedFacilities
                                    .distinctBy { it.lowercase() }
                                    .joinToString(", ")
                                    .ifBlank { null },
                                status = status,
                                fotoPath = initial?.fotoPath
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue
                )
            ) {
                Text(
                    text = "Simpan Kamar",
                    fontWeight = FontWeight.Bold
                )
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Batal",
                    color = DeepNavy
                )
            }
        }
    )
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    title,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                content()
            }
        )
    }
}

@Composable
private fun kosKitaFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RoyalBlue,
        unfocusedBorderColor = Color(0xFFD8E0EC),
        focusedLabelColor = RoyalBlue,
        cursorColor = RoyalBlue,
        focusedTextColor = DeepNavy,
        unfocusedTextColor = DeepNavy
    )