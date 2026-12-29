package com.example.koskita.ui.screen.pengumuman

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.PengumumanResponse
import kotlinx.coroutines.launch

private val Navy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
private val PageBackground = Color(0xFFF4F7FC)
private val CardWhite = Color.White
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val BorderColor = Color(0xFFE2E8F0)
private val DangerRed = Color(0xFFDC2626)

private sealed interface PengumumanDestination {
    data object List : PengumumanDestination
    data class Detail(val pengumumanId: Int) : PengumumanDestination
    data class Form(val initial: PengumumanResponse?) : PengumumanDestination
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengumumanScreen(
    role: String,
    viewModel: PengumumanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val isPemilik = role.trim().equals("Pemilik", ignoreCase = true)

    var destination by remember { mutableStateOf<PengumumanDestination>(PengumumanDestination.List) }
    var deletingTarget by remember { mutableStateOf<PengumumanResponse?>(null) }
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

    when (val dest = destination) {
        PengumumanDestination.List -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Navy,
                                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                            )
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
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

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            viewModel.loadPengumuman(it.ifBlank { null })
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        placeholder = {
                            Text("Cari judul atau isi pengumuman...", fontSize = 13.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Cari", tint = TextMuted)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        viewModel.loadPengumuman(null)
                                    }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus pencarian", tint = TextMuted)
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 2.dp),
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
                                    "Geser ke kiri untuk membuka detail & kelola"
                                } else {
                                    "Geser ke kiri untuk membaca detail"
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
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RoyalBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                                items(items = state.data, key = { it.id }) { pengumuman ->
                                    PengumumanAnimatedItem {
                                        PengumumanSlideLeftCard(
                                            pengumuman = pengumuman,
                                            onOpenDetail = {
                                                destination = PengumumanDestination.Detail(pengumuman.id)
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
                        onClick = { destination = PengumumanDestination.Form(initial = null) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 24.dp),
                        containerColor = RoyalBlue,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Buat Pengumuman",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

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
        }

        is PengumumanDestination.Detail -> {
            val item = state.data.firstOrNull { it.id == dest.pengumumanId }
            if (item == null) {
                LaunchedEffect(dest.pengumumanId) {
                    destination = PengumumanDestination.List
                }
            } else {
                PengumumanDetailScreen(
                    pengumuman = item,
                    role = role,
                    isPemilik = isPemilik,
                    snackbarHostState = snackbarHostState,
                    onBack = { destination = PengumumanDestination.List },
                    onEdit = {
                        if (isPemilik) {
                            destination = PengumumanDestination.Form(initial = item)
                        }
                    },
                    onDeleteRequest = {
                        if (isPemilik) {
                            deletingTarget = item
                        }
                    }
                )
            }
        }

        is PengumumanDestination.Form -> {
            if (!isPemilik) {
                LaunchedEffect(Unit) { destination = PengumumanDestination.List }
            } else {
                PengumumanFormScreen(
                    initial = dest.initial,
                    isSubmitting = state.isLoading,
                    snackbarHostState = snackbarHostState,
                    onBack = { destination = PengumumanDestination.List },
                    onSubmit = { judul, isi ->
                        if (dest.initial != null) {
                            viewModel.updatePengumuman(dest.initial.id, judul, isi)
                        } else {
                            viewModel.createPengumuman(judul, isi)
                        }
                        destination = PengumumanDestination.List
                    }
                )
            }
        }
    }

    deletingTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingTarget = null },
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
                Text("Hapus Pengumuman?", fontWeight = FontWeight.Bold, color = TextDark)
            },
            text = {
                Text(
                    text = "Pengumuman \"${target.judul}\" akan dihapus. Apakah kamu yakin?",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePengumuman(target.id)
                        deletingTarget = null
                        destination = PengumumanDestination.List
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTarget = null }) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun PengumumanSlideLeftCard(
    pengumuman: PengumumanResponse,
    onOpenDetail: () -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val revealWidthDp = 112.dp
    val revealWidthPx = with(density) { revealWidthDp.toPx() }
    val snapThresholdPx = revealWidthPx * 0.45f

    val offsetX = remember(pengumuman.id) { Animatable(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFDBEAFE))
    ) {
        // Panel aksi di sisi kanan yang terbuka saat card berhenti di posisi slide
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(revealWidthDp)
                .fillMaxHeight()
                .clickable {
                    scope.launch {
                        offsetX.animateTo(0f, tween(180))
                        onOpenDetail()
                    }
                }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Buka Detail",
                    tint = RoyalBlue,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Detail",
                    color = RoyalBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = offsetX.value
                }
                .pointerInput(pengumuman.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            val current = offsetX.value
                            val next = (current + dragAmount).coerceIn(-revealWidthPx, 0f)
                            if (next != current) {
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(next)
                                }
                            }
                        },
                        onDragEnd = {
                            val target = if (offsetX.value <= -snapThresholdPx) {
                                -revealWidthPx
                            } else {
                                0f
                            }
                            scope.launch {
                                offsetX.animateTo(target, tween(200, easing = FastOutSlowInEasing))
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .background(Brush.linearGradient(listOf(Navy, RoyalBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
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
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy
                        )
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = pengumuman.judul,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = TextMuted, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(pengumuman.namaPembuat, fontSize = 11.sp, color = TextMuted)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = BorderColor, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = pengumuman.isi,
                        fontSize = 13.sp,
                        color = TextDark,
                        lineHeight = 20.sp,
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(pengumuman.createdAt.take(10), fontSize = 11.sp, color = TextMuted)
                        }

                        Text(
                            text = "Geser ← detail",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PengumumanDetailScreen(
    pengumuman: PengumumanResponse,
    role: String,
    isPemilik: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    Scaffold(
        containerColor = PageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(onClick = onBack)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("KosKita · Pengumuman", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                    Text("Detail Pengumuman", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalBlue
                ) {
                    Text(
                        text = "Mode: ${if (isPemilik) "Pemilik" else role.ifBlank { "Penghuni" }}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Navy, RoyalBlue)))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = RoyalGold) {
                            Text(
                                text = "Informasi Kos",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy
                            )
                        }
                        Text(
                            text = pengumuman.createdAt.take(10),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = pengumuman.judul,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Dipublikasikan oleh ${pengumuman.namaPembuat}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Text("Isi Informasi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Navy)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Text(
                    text = pengumuman.isi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    fontSize = 14.sp,
                    color = TextDark,
                    lineHeight = 22.sp
                )
            }

            if (isPemilik) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, RoyalBlue)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit", color = RoyalBlue, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onDeleteRequest,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hapus", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PengumumanFormScreen(
    initial: PengumumanResponse?,
    isSubmitting: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSubmit: (judul: String, isi: String) -> Unit
) {
    val isEdit = initial != null
    var judul by remember(initial?.id) { mutableStateOf(initial?.judul ?: "") }
    var isi by remember(initial?.id) { mutableStateOf(initial?.isi ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = PageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(onClick = onBack)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("KosKita · Pengumuman", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                    Text(
                        text = if (isEdit) "Edit Pengumuman" else "Buat Pengumuman",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Judul Pengumuman *",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = judul,
                        onValueChange = {
                            judul = it
                            error = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Contoh: Jadwal Pembersihan Tandon Air", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Isi Pengumuman *",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = isi,
                        onValueChange = {
                            isi = it
                            error = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Tulis informasi lengkap untuk seluruh penghuni kos...", fontSize = 13.sp) },
                        minLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalBlue)
                    )

                    error?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = DangerRed, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Text("Batal", color = TextDark, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                when {
                                    judul.isBlank() -> error = "Judul pengumuman wajib diisi."
                                    isi.isBlank() -> error = "Isi pengumuman wajib diisi."
                                    else -> onSubmit(judul.trim(), isi.trim())
                                }
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                        ) {
                            Text(
                                text = if (isEdit) "Simpan Perubahan" else "Publikasikan Pengumuman",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PengumumanAnimatedItem(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "pengumumanAlpha"
    )
    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 24f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "pengumumanTranslation"
    )
    LaunchedEffect(Unit) { visible = true }
    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = translationY
        }
    ) { content() }
}

@Composable
private fun PengumumanLoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(3) {
            Card(
                modifier = Modifier.fillMaxWidth().height(210.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp).background(Color(0xFFE2E8F0)))
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(modifier = Modifier.fillMaxWidth(0.65f).height(14.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE2E8F0)))
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF1F5F9)))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPengumumanState(
    modifier: Modifier = Modifier,
    isSearching: Boolean = false,
    onResetSearch: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(modifier = Modifier.size(86.dp), shape = CircleShape, color = Color(0xFFEAF1FC)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isSearching) Icons.Default.SearchOff else Icons.Default.Notifications,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isSearching) "Pengumuman tidak ditemukan" else "Belum Ada Pengumuman",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isSearching) "Coba gunakan kata kunci pencarian yang lain." else "Pengumuman yang dibuat akan muncul di halaman ini.",
            fontSize = 12.sp,
            color = TextMuted
        )
        if (isSearching) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onResetSearch) {
                Text("Reset Pencarian", color = RoyalBlue, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}