package com.example.koskita.ui.screen.kamar

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KamarRequest
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.utils.ImageUtils
import kotlinx.coroutines.delay
import okhttp3.MultipartBody
import java.text.NumberFormat
import java.util.Locale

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
    var searchQuery by remember { mutableStateOf("") }

    val isPemilik = state.userRole.equals("Pemilik", ignoreCase = true)

    val filteredKamar = remember(state.data, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            state.data
        } else {
            state.data.filter { kamar ->
                kamar.nomorKamar.contains(q, ignoreCase = true) ||
                        kamar.tipe.contains(q, ignoreCase = true) ||
                        kamar.status.contains(q, ignoreCase = true)
            }
        }
    }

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
                    items(4) {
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
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy
                    )

                    Text(
                        state.error ?: "Terjadi kesalahan.",
                        color = Color.Gray
                    )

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
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

                                // Kolom Search sesuai REQ-KMR-09 & UI-06
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text("Cari nomor, tipe, atau status kamar...")
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Search,
                                            contentDescription = "Cari",
                                            tint = RoyalBlue
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Hapus pencarian",
                                                    tint = Color.Gray
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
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
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        "Kamar Tidak Ditemukan",
                                        color = DeepNavy,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Coba gunakan kata kunci nomor, tipe, atau status lain.",
                                        color = Color.Gray,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        } else {
                            items(
                                items = filteredKamar,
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
            onDismiss = {
                showFormDialog = false
            },
            onSubmit = { request, foto ->
                if (editingKamar != null) {
                    viewModel.updateKamarWithFoto(
                        id = editingKamar!!.id,
                        request = request,
                        foto = foto
                    )
                } else {
                    viewModel.createKamarWithFoto(
                        request = request,
                        foto = foto
                    )
                }

                showFormDialog = false
            }
        )
    }

    if (deletingKamar != null) {
        AlertDialog(
            onDismissRequest = { deletingKamar = null },
            shape = RoundedCornerShape(22.dp),
            containerColor = Color.White,
            title = {
                Text(
                    "Hapus Kamar",
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus kamar " +
                            "${deletingKamar?.nomorKamar}?",
                    color = Color.DarkGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deletingKamar?.let {
                            viewModel.deleteKamar(it.id)
                        }
                        deletingKamar = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Hapus", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingKamar = null }) {
                    Text("Batal", color = DeepNavy)
                }
            }
        )
    }

    if (state.actionError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearActionError() },
            shape = RoundedCornerShape(22.dp),
            containerColor = Color.White,
            title = {
                Text(
                    "Operasi Gagal",
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            },
            text = {
                Text(
                    state.actionError ?: "Terjadi kesalahan.",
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
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "kamarAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 28f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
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
                            if (dragAmount < -8f) revealed = true
                            else if (dragAmount > 8f) revealed = false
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
                // FOTO KAMAR PADA DAFTAR KAMAR
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(DeepNavy, RoyalBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    KamarFoto(
                        fotoPath = kamar.fotoPath,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Lapisan tipis agar label status tetap terlihat.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.08f))
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        color = statusColor.copy(alpha = 0.90f),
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
                        if (revealed) {
                            "Geser kembali atau pilih tindakan"
                        } else {
                            "Geser ke kiri untuk tindakan atau ketuk untuk detail"
                        },
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        AnimatedVisibility(visible = revealed) {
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
                    onClick = {
                        revealed = false
                        onDetail()
                    }
                )

                if (isPemilik) {
                    ActionButton(
                        "Edit",
                        RoyalGold,
                        Icons.Default.Edit,
                        Modifier.weight(1f),
                        onClick = {
                            revealed = false
                            onEdit()
                        }
                    )

                    ActionButton(
                        "Hapus",
                        DangerRed,
                        Icons.Default.Delete,
                        Modifier.weight(1f),
                        onClick = {
                            revealed = false
                            onDelete()
                        }
                    )
                }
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

            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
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
    onDismiss: () -> Unit,
    onSubmit: (KamarRequest, MultipartBody.Part?) -> Unit
) {
    val tipeOptions = listOf("Standard", "Deluxe", "VIP")
    val context = LocalContext.current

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

    // Daftar fasilitas lokal, bukan data dari endpoint atau tabel database.
    val facilityOptions = remember {
        mutableStateListOf(
            "WiFi",
            "AC",
            "Kamar Mandi Dalam",
            "Lemari",
            "Kasur",
            "Meja Belajar",
            "Balkon"
        )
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

    // Pertahankan fasilitas khusus yang sebelumnya tersimpan pada kamar.
    LaunchedEffect(initial) {
        selectedFacilities.forEach { selected ->
            if (facilityOptions.none {
                    it.equals(selected, ignoreCase = true)
                }
            ) {
                facilityOptions.add(selected)
            }
        }
    }

    var selectedFotoUri by remember(initial) {
        mutableStateOf<Uri?>(null)
    }

    var fotoError by remember {
        mutableStateOf<String?>(null)
    }

    val fotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedFotoUri = uri
        fotoError = null
    }

    val previewBitmap = remember(selectedFotoUri) {
        selectedFotoUri?.let { uri ->
            runCatching {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            }.getOrNull()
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

    var facilityError by remember {
        mutableStateOf<String?>(null)
    }

    var validationError by remember {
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
                    text = if (initial == null) "Tambah Kamar" else "Edit Kamar",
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
                FormSectionCard(title = "Informasi Kamar") {
                    OutlinedTextField(
                        value = nomor,
                        onValueChange = {
                            nomor = it.uppercase().take(20)
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nomor Kamar") },
                        placeholder = { Text("Contoh: A01") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = kosKitaFieldColors()
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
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
                                color = if (expandedTipe) RoyalBlue
                                else Color(0xFFD8E0EC)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 13.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Tipe Kamar",
                                        color = if (expandedTipe) RoyalBlue
                                        else Color.Gray,
                                        style = MaterialTheme.typography.labelSmall
                                    )

                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        tipe.ifBlank { "Pilih tipe kamar" },
                                        color = if (tipe.isBlank()) Color.Gray
                                        else DeepNavy,
                                        fontWeight = FontWeight.Medium,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Pilih tipe kamar",
                                    tint = RoyalBlue
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = expandedTipe,
                            onDismissRequest = { expandedTipe = false },
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .background(Color.White)
                        ) {
                            tipeOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            option,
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
                                                Icons.Default.CheckCircle,
                                                contentDescription = "Terpilih",
                                                tint = RoyalBlue
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = harga,
                        onValueChange = {
                            if (it.all { char -> char.isDigit() }) {
                                harga = it
                                validationError = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Harga per Bulan") },
                        placeholder = { Text("Contoh: 750000") },
                        leadingIcon = {
                            Text(
                                "Rp",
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

                // FOTO KAMAR
                FormSectionCard(title = "Foto Kamar") {
                    Text(
                        text = "Pilih foto kamar dengan format JPG atau PNG. Maksimal 2 MB per foto.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "Preview foto kamar",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BackgroundColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    "Belum ada foto dipilih",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            fotoPicker.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepNavy
                        )
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (selectedFotoUri == null) {
                                "Pilih Foto dari Galeri"
                            } else {
                                "Ganti Foto"
                            }
                        )
                    }

                    if (selectedFotoUri != null) {
                        TextButton(
                            onClick = {
                                selectedFotoUri = null
                                fotoError = null
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                tint = DangerRed
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Hapus pilihan foto",
                                color = DangerRed
                            )
                        }
                    }

                    if (fotoError != null) {
                        Text(
                            text = fotoError.orEmpty(),
                            color = DangerRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (initial?.fotoPath != null && selectedFotoUri == null) {
                        Text(
                            text = "Kamar ini sudah memiliki data foto. Pilih foto baru jika ingin menggantinya.",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // FASILITAS KAMAR - LOKAL
                FormSectionCard(title = "Fasilitas Kamar") {
                    Text(
                        text = "Pilih fasilitas yang tersedia di kamar.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(BackgroundColor)
                            .padding(8.dp)
                    ) {
                        facilityOptions.forEach { facility ->
                            val checked = selectedFacilities.any {
                                it.equals(facility, ignoreCase = true)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (checked) {
                                            selectedFacilities.removeAll {
                                                it.equals(
                                                    facility,
                                                    ignoreCase = true
                                                )
                                            }
                                        } else {
                                            selectedFacilities.add(facility)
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
                                            selectedFacilities.add(facility)
                                        } else if (!selected) {
                                            selectedFacilities.removeAll {
                                                it.equals(
                                                    facility,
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
                                    text = facility,
                                    color = DeepNavy,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            showAddFacilityInput = !showAddFacilityInput
                            newFacilityName = ""
                            facilityError = null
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
                            if (showAddFacilityInput) {
                                "Tutup Input Fasilitas"
                            } else {
                                "Tambah Fasilitas Baru"
                            }
                        )
                    }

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
                                "Input Fasilitas Baru",
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = newFacilityName,
                                onValueChange = {
                                    newFacilityName = it.take(50)
                                    facilityError = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Nama Fasilitas") },
                                placeholder = { Text("Contoh: Balkon") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = kosKitaFieldColors(),
                                isError = facilityError != null
                            )

                            if (facilityError != null) {
                                Text(
                                    text = facilityError.orEmpty(),
                                    color = DangerRed,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Button(
                                onClick = {
                                    val name = newFacilityName.trim()

                                    when {
                                        name.isBlank() -> {
                                            facilityError =
                                                "Nama fasilitas wajib diisi."
                                        }

                                        facilityOptions.any {
                                            it.equals(
                                                name,
                                                ignoreCase = true
                                            )
                                        } -> {
                                            facilityError =
                                                "Fasilitas tersebut sudah tersedia."
                                        }

                                        else -> {
                                            facilityOptions.add(name)
                                            selectedFacilities.add(name)
                                            newFacilityName = ""
                                            facilityError = null
                                            showAddFacilityInput = false
                                        }
                                    }
                                },
                                enabled = newFacilityName.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBlue
                                )
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null
                                )

                                Spacer(Modifier.width(8.dp))
                                Text("Simpan Fasilitas")
                            }
                        }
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

                // STATUS KAMAR
                FormSectionCard(title = "Status Kamar") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Kosong", "Nonaktif").forEach { item ->
                            FilterChip(
                                selected = status == item,
                                onClick = { status = item },
                                label = { Text(item) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        color = DangerRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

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

                        hargaValue <= 0.0 ->
                            "Harga kamar harus lebih dari Rp0."

                        else -> null
                    }

                    if (validationError == null) {
                        val fotoPart: MultipartBody.Part? = try {
                            selectedFotoUri?.let { uri ->
                                ImageUtils.createImagePart(
                                    context = context,
                                    uri = uri,
                                    partName = "file"
                                )
                            }
                        } catch (e: Exception) {
                            fotoError = e.message
                                ?: "Gagal memproses foto."
                            null
                        }

                        if (selectedFotoUri != null && fotoPart == null) {
                            return@Button
                        }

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
                            ),
                            fotoPart
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue
                )
            ) {
                Text(
                    "Simpan Kamar",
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