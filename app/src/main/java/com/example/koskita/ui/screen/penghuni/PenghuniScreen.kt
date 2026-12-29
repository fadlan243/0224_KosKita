
package com.example.koskita.ui.screen.penghuni

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.UserResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val KosNavy = Color(0xFF0D2C54)
private val KosBlue = Color(0xFF2563EB)
private val KosGold = Color(0xFFF59E0B)
private val KosGreen = Color(0xFF10B981)
private val KosRed = Color(0xFFDC2626)
private val KosBackground = Color(0xFFF4F7FC)
private val KosText = Color(0xFF1E293B)
private val KosMuted = Color(0xFF64748B)
private val KosBorder = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenghuniScreen(
    viewModel: PenghuniViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PenghuniResponse?>(null) }
    var selectedForExit by remember { mutableStateOf<PenghuniResponse?>(null) }
    var selectedForDetail by remember { mutableStateOf<PenghuniResponse?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showInitialSkeleton by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(700)
        showInitialSkeleton = false
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(state.actionSuccess) {
        state.actionSuccess?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    selectedForDetail?.let { penghuni ->
        DetailPenghuniScreen(
            penghuni = penghuni,
            onBack = {
                selectedForDetail = null
            },
            onEdit = {
                viewModel.loadFormOptions()
                editing = penghuni
                selectedForDetail = null
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KosBackground)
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
                        PenghuniSkeletonCard()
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

                    Text(
                        state.error ?: "Terjadi kesalahan.",
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.refresh() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KosBlue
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
                    isRefreshing = state.isRefreshing,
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
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    "Daftar Penghuni",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = KosNavy
                                )

                                Text(
                                    "Kelola informasi dan data penghuni kos.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    viewModel.loadPenghuni(
                                        it.ifBlank { null }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        "Cari nama, No HP, atau nomor kamar...",
                                        color = KosMuted
                                    )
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
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Hapus pencarian"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = KosBlue,
                                    unfocusedBorderColor = KosBorder,
                                    focusedLabelColor = KosBlue,
                                    cursorColor = KosBlue,
                                    focusedTextColor = KosNavy,
                                    unfocusedTextColor = KosNavy
                                )
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${state.data.size} data penghuni",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KosMuted
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = KosBlue.copy(alpha = 0.10f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 8.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = KosBlue,
                                            modifier = Modifier.size(17.dp)
                                        )

                                        Spacer(Modifier.width(6.dp))

                                        Text(
                                            "${state.data.size}",
                                            color = KosBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        when {
                            state.isLoading && state.data.isEmpty() -> {
                                items(4) {
                                    PenghuniSkeletonCard()
                                }
                            }

                            state.data.isEmpty() -> {
                                item {
                                    PenghuniEmptyState(
                                        isSearching = searchQuery.isNotBlank()
                                    )
                                }
                            }

                            else -> {
                                items(
                                    items = state.data,
                                    key = { it.id }
                                ) { penghuni ->
                                    PenghuniAnimatedItem {
                                        PenghuniCard(
                                            penghuni = penghuni,
                                            onDetail = {
                                                selectedForDetail = penghuni
                                            },
                                            onEdit = {
                                                viewModel.loadFormOptions()
                                                editing = penghuni
                                            },
                                            onMarkExit = {
                                                selectedForExit = penghuni
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                viewModel.loadFormOptions()
                showForm = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = KosBlue,
            contentColor = Color.White
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Tambah Penghuni",
                modifier = Modifier.size(27.dp)
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }

    if (showForm) {
        PenghuniFormDialog(
            availableUsers = state.availableUsers,
            availableKamar = state.availableKamar,
            isSubmitting = state.isSubmitting,
            onDismiss = { showForm = false },
            onSubmit = { userId, kamarId, noHp, tanggalMasuk ->
                viewModel.createPenghuni(
                    userId = userId,
                    kamarId = kamarId,
                    noHp = noHp,
                    tanggalMasuk = tanggalMasuk
                )
                showForm = false
            }
        )
    }

    editing?.let { target ->
        PenghuniEditDialog(
            penghuni = target,
            availableKamar = state.availableKamar,
            isSubmitting = state.isSubmitting,
            onDismiss = { editing = null },
            onSubmit = { nama, noHp, kamarId ->
                viewModel.updatePenghuni(
                    id = target.id,
                    namaLengkap = nama,
                    noHp = noHp,
                    kamarId = kamarId
                )
                editing = null
            }
        )
    }

    selectedForExit?.let { target ->
        AlertDialog(
            onDismissRequest = {
                if (!state.isSubmitting) selectedForExit = null
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Surface(
                    shape = CircleShape,
                    color = KosRed.copy(alpha = 0.10f)
                ) {
                    Icon(
                        Icons.Default.ExitToApp,
                        contentDescription = null,
                        tint = KosRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            },
            title = {
                Text(
                    "Tandai Penghuni Keluar?",
                    color = KosNavy,
                    fontWeight = FontWeight.Bold
                )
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KosRed
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tandai Keluar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedForExit = null },
                    enabled = !state.isSubmitting
                ) {
                    Text("Batal", color = KosMuted)
                }
            }
        )
    }
}

@Composable
private fun PenghuniAnimatedItem(
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 450,
            easing = FastOutSlowInEasing
        ),
        label = "penghuniAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 35f,
        animationSpec = tween(
            durationMillis = 450,
            easing = FastOutSlowInEasing
        ),
        label = "penghuniTranslation"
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
private fun PenghuniCard(
    penghuni: PenghuniResponse,
    onDetail: () -> Unit,
    onEdit: () -> Unit,
    onMarkExit: () -> Unit
) {
    var revealed by remember(penghuni.id) {
        mutableStateOf(false)
    }

    val isActive = penghuni.status.equals("Aktif", true)
    val statusColor = if (isActive) KosGreen else KosRed

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .pointerInput(penghuni.id) {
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(KosNavy, KosBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Penghuni",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        color = statusColor.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text(
                            penghuni.status,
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
                        penghuni.namaLengkap,
                        color = KosNavy,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Kamar ${penghuni.nomorKamar}",
                        color = Color.DarkGray,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    HorizontalDivider(
                        color = KosBorder,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )

                    PenghuniInfoRow(
                        "Nomor HP",
                        penghuni.noHp
                    )

                    PenghuniInfoRow(
                        "Tanggal Masuk",
                        penghuni.tanggalMasuk
                    )

                    penghuni.tanggalKeluar?.let {
                        PenghuniInfoRow(
                            "Tanggal Keluar",
                            it
                        )
                    }

                    Text(
                        if (revealed) {
                            "Geser kembali atau pilih tindakan"
                        } else {
                            "Geser ke kiri untuk tindakan"
                        },
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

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
                PenghuniActionButton(
                    text = "Detail",
                    color = KosBlue,
                    icon = Icons.Default.Visibility,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        revealed = false
                        onDetail()
                    }
                )

                PenghuniActionButton(
                    text = "Edit",
                    color = KosGold,
                    icon = Icons.Default.Edit,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        revealed = false
                        onEdit()
                    }
                )

                if (isActive) {
                    PenghuniActionButton(
                        text = "Keluar",
                        color = KosRed,
                        icon = Icons.Default.ExitToApp,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            revealed = false
                            onMarkExit()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PenghuniActionButton(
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
private fun PenghuniInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = KosMuted
        )

        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = KosText
        )
    }
}

@Composable
private fun PenghuniSkeletonCard() {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(
        label = "penghuniShimmer"
    )

    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(1100)
        ),
        label = "penghuniShimmerValue"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE8ECF2),
            Color(0xFFF7F8FA),
            Color(0xFFE8ECF2)
        ),
        start = androidx.compose.ui.geometry.Offset(
            shimmer * 700f,
            0f
        ),
        end = androidx.compose.ui.geometry.Offset(
            shimmer * 1000f,
            0f
        )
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
private fun PenghuniEmptyState(
    isSearching: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 280.dp)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(KosBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = KosBlue,
                    modifier = Modifier.size(58.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                if (isSearching) {
                    "Penghuni tidak ditemukan"
                } else {
                    "Belum Ada Penghuni"
                },
                color = KosNavy,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                if (isSearching) {
                    "Coba gunakan kata kunci pencarian lain."
                } else {
                    "Data penghuni yang ditambahkan akan muncul di sini."
                },
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun PenghuniFormDialog(
    availableUsers: List<UserResponse>,
    availableKamar: List<KamarResponse>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, String, String) -> Unit
) {
    var selectedUserId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedKamarId by remember {
        mutableStateOf<Int?>(null)
    }

    var noHp by remember {
        mutableStateOf("")
    }

    var tanggalMasuk by remember {
        mutableStateOf(
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(Date())
        )
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    "Tambah Penghuni",
                    color = KosNavy,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Lengkapi informasi penghuni baru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KosMuted
                )
            }
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState())
            ) {
                FormSectionTitle("Akun Penghuni")

                if (availableUsers.isEmpty()) {
                    FormNotice(
                        "Tidak ada akun Penghuni yang tersedia."
                    )
                } else {
                    availableUsers.forEach { user ->
                        SelectableOptionCard(
                            selected = selectedUserId == user.id,
                            onClick = {
                                selectedUserId = user.id
                                error = null
                            }
                        ) {
                            RadioButton(
                                selected = selectedUserId == user.id,
                                onClick = {
                                    selectedUserId = user.id
                                    error = null
                                }
                            )

                            Column(Modifier.weight(1f)) {
                                Text(
                                    user.nama,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KosText
                                )

                                Text(
                                    user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KosMuted
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                FormSectionTitle("Informasi Kontak")

                OutlinedTextField(
                    value = noHp,
                    onValueChange = {
                        noHp = it.filter(Char::isDigit)
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nomor HP") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = tanggalMasuk,
                    onValueChange = {
                        tanggalMasuk = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tanggal Masuk") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                Spacer(Modifier.height(16.dp))

                FormSectionTitle("Pilih Kamar Kosong")

                if (availableKamar.isEmpty()) {
                    FormNotice(
                        "Tidak ada kamar Kosong yang tersedia."
                    )
                } else {
                    availableKamar.forEach { kamar ->
                        SelectableOptionCard(
                            selected = selectedKamarId == kamar.id,
                            onClick = {
                                selectedKamarId = kamar.id
                                error = null
                            }
                        ) {
                            RadioButton(
                                selected = selectedKamarId == kamar.id,
                                onClick = {
                                    selectedKamarId = kamar.id
                                    error = null
                                }
                            )

                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Kamar ${kamar.nomorKamar}",
                                    fontWeight = FontWeight.SemiBold,
                                    color = KosText
                                )

                                Text(
                                    kamar.tipe,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KosMuted
                                )
                            }

                            Text(
                                "Kosong",
                                color = KosGreen,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                AnimatedVisibility(error != null) {
                    error?.let {
                        Text(
                            it,
                            modifier = Modifier.padding(top = 12.dp),
                            color = KosRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting &&
                        availableUsers.isNotEmpty() &&
                        availableKamar.isNotEmpty(),
                onClick = {
                    when {
                        selectedUserId == null ->
                            error = "Pilih akun penghuni terlebih dahulu."

                        selectedKamarId == null ->
                            error = "Pilih kamar terlebih dahulu."

                        noHp.isBlank() ->
                            error = "Nomor HP wajib diisi."

                        tanggalMasuk.isBlank() ->
                            error = "Tanggal masuk wajib diisi."

                        !isValidDate(tanggalMasuk) ->
                            error = "Format tanggal harus YYYY-MM-DD."

                        tanggalMasuk > SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                        ).format(Date()) ->
                            error = "Tanggal masuk tidak boleh di masa depan."

                        else -> onSubmit(
                            selectedUserId!!,
                            selectedKamarId!!,
                            noHp,
                            tanggalMasuk
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KosNavy
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Simpan Penghuni")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Batal", color = KosMuted)
            }
        }
    )
}

@Composable
private fun PenghuniEditDialog(
    penghuni: PenghuniResponse,
    availableKamar: List<KamarResponse>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int?) -> Unit
) {
    var nama by remember(penghuni.id) {
        mutableStateOf(penghuni.namaLengkap)
    }

    var noHp by remember(penghuni.id) {
        mutableStateOf(penghuni.noHp)
    }

    var selectedKamarId by remember(penghuni.id) {
        mutableStateOf<Int?>(null)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    "Edit Penghuni",
                    color = KosNavy,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Perbarui informasi penghuni.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KosMuted
                )
            }
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState())
            ) {
                FormSectionTitle("Informasi Penghuni")

                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = noHp,
                    onValueChange = {
                        noHp = it.filter(Char::isDigit)
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nomor HP") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp)
                )

                Spacer(Modifier.height(18.dp))

                FormSectionTitle("Kamar Saat Ini")

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(13.dp),
                    color = KosBlue.copy(alpha = 0.07f),
                    border = BorderStroke(
                        1.dp,
                        KosBlue.copy(alpha = 0.25f)
                    )
                ) {
                    Column(Modifier.padding(13.dp)) {
                        Text(
                            "Kamar ${penghuni.nomorKamar}",
                            fontWeight = FontWeight.Bold,
                            color = KosNavy
                        )

                        Text(
                            "Kamar yang sedang ditempati",
                            style = MaterialTheme.typography.bodySmall,
                            color = KosMuted
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                FormSectionTitle("Pindah ke Kamar")

                Text(
                    "Pilih kamar kosong jika ingin memindahkan penghuni. Jika tidak ingin pindah, biarkan pilihan kosong.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KosMuted
                )

                Spacer(Modifier.height(10.dp))

                if (availableKamar.isEmpty()) {
                    FormNotice(
                        "Belum ada kamar kosong yang tersedia."
                    )
                } else {
                    availableKamar.forEach { kamar ->
                        SelectableOptionCard(
                            selected = selectedKamarId == kamar.id,
                            onClick = {
                                selectedKamarId =
                                    if (selectedKamarId == kamar.id) {
                                        null
                                    } else {
                                        kamar.id
                                    }

                                error = null
                            }
                        ) {
                            RadioButton(
                                selected = selectedKamarId == kamar.id,
                                onClick = {
                                    selectedKamarId =
                                        if (selectedKamarId == kamar.id) {
                                            null
                                        } else {
                                            kamar.id
                                        }

                                    error = null
                                }
                            )

                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Kamar ${kamar.nomorKamar}",
                                    fontWeight = FontWeight.SemiBold,
                                    color = KosText
                                )

                                Text(
                                    kamar.tipe,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KosMuted
                                )
                            }

                            Text(
                                "Kosong",
                                color = KosGreen,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                AnimatedVisibility(error != null) {
                    error?.let {
                        Text(
                            it,
                            modifier = Modifier.padding(top = 10.dp),
                            color = KosRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    when {
                        nama.isBlank() ->
                            error = "Nama lengkap wajib diisi."

                        noHp.isBlank() ->
                            error = "Nomor HP wajib diisi."

                        else -> onSubmit(
                            nama.trim(),
                            noHp.trim(),
                            selectedKamarId
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KosNavy
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Simpan Perubahan")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Batal", color = KosMuted)
            }
        }
    )
}

@Composable
private fun FormSectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = KosNavy,
        modifier = Modifier.padding(bottom = 9.dp)
    )
}

@Composable
private fun FormNotice(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = KosRed.copy(alpha = 0.08f)
    ) {
        Text(
            text,
            modifier = Modifier.padding(12.dp),
            color = KosRed,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SelectableOptionCard(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 7.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) {
            KosBlue.copy(alpha = 0.07f)
        } else {
            Color.White
        },
        border = BorderStroke(
            1.dp,
            if (selected) KosBlue else KosBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

private fun isValidDate(value: String): Boolean {
    return try {
        val format = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).apply {
            isLenient = false
        }

        format.parse(value) != null
    } catch (_: Exception) {
        false
    }
}
