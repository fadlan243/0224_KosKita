package com.example.koskita.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.DashboardOwnerResponse
import com.example.koskita.data.remote.dto.DashboardPenghuniResponse
import com.example.koskita.data.remote.dto.PengumumanResponse
import com.example.koskita.ui.components.KosKitaSnackbarHost
import com.example.koskita.ui.components.showKosKitaSnackbar
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.min

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
private val SuccessGreen = Color(0xFF10B981)
private val DangerRed = Color(0xFFDC2626)
private val BackgroundColor = Color(0xFFF4F7FC)
private val CardWhite = Color.White

private data class QuickActionItem(
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
@Suppress("UNUSED_PARAMETER")
fun HomeScreen(
    role: String,
    onLogout: () -> Unit,
    onShowAllPengumuman: () -> Unit = {},
    onShowKamar: () -> Unit = {},
    onShowPembayaran: () -> Unit = onShowKamar,
    onNavigateToKeluhan: () -> Unit = {},
    onNavigateToTambahKamar: () -> Unit = onShowKamar,
    onNavigateToTambahPenghuni: () -> Unit = {},
    onNavigateToTambahPembayaran: () -> Unit = {},
    onNavigateToTambahPengumuman: () -> Unit = onShowAllPengumuman,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val isPemilik = role.equals("Pemilik", ignoreCase = true)
    var showQuickActions by remember { mutableStateOf(false) }

    var pullDistance by remember { mutableFloatStateOf(0f) }
    val refreshThreshold = 110f

    val nestedScrollConnection = remember(scrollState, state.isLoading) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (scrollState.value == 0 && available.y > 0 && !state.isLoading) {
                    pullDistance = min(pullDistance + available.y, refreshThreshold)
                }
                if (available.y < 0) pullDistance = 0f
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullDistance >= refreshThreshold && !state.isLoading) {
                    viewModel.load()
                }
                pullDistance = 0f
                return Velocity.Zero
            }
        }
    }

    LaunchedEffect(state.isLoading) {
        if (state.isLoading) pullDistance = 0f
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            scope.showKosKitaSnackbar(snackbarHostState, it)
        }
    }

    val quickActions = remember(isPemilik) {
        listOf(
            QuickActionItem(
                label = "Tambah Kamar",
                icon = Icons.Rounded.MeetingRoom,
                accent = RoyalBlue,
                onClick = {
                    showQuickActions = false
                    onNavigateToTambahKamar()
                }
            ),
            QuickActionItem(
                label = "Tambah Penghuni",
                icon = Icons.Rounded.PersonAdd,
                accent = SuccessGreen,
                onClick = {
                    showQuickActions = false
                    onNavigateToTambahPenghuni()
                }
            ),
            QuickActionItem(
                label = "Tambah Pembayaran",
                icon = Icons.Rounded.Payments,
                accent = RoyalGold,
                onClick = {
                    showQuickActions = false
                    onNavigateToTambahPembayaran()
                }
            ),
            QuickActionItem(
                label = "Tambah Pengumuman",
                icon = Icons.Rounded.Campaign,
                accent = DeepNavy,
                onClick = {
                    showQuickActions = false
                    onNavigateToTambahPengumuman()
                }
            )
        )
    }

    val fabRotation by animateFloatAsState(
        targetValue = if (showQuickActions) 45f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "fabRotation"
    )

    Scaffold(
        containerColor = BackgroundColor,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { KosKitaSnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (isPemilik) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedVisibility(
                        visible = showQuickActions,
                        enter = fadeIn(tween(180)) + scaleIn(tween(180), transformOrigin = TransformOrigin(1f, 1f)),
                        exit = fadeOut(tween(140)) + scaleOut(tween(140), transformOrigin = TransformOrigin(1f, 1f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            quickActions.forEach { item ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.clickable(onClick = item.onClick)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CardWhite,
                                        shadowElevation = 4.dp
                                    ) {
                                        Text(
                                            text = item.label,
                                            color = DeepNavy,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                    SmallFloatingActionButton(
                                        onClick = item.onClick,
                                        containerColor = item.accent,
                                        contentColor = Color.White,
                                        shape = CircleShape
                                    ) {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                }
                            }
                        }
                    }

                    FloatingActionButton(
                        onClick = { showQuickActions = !showQuickActions },
                        containerColor = if (showQuickActions) DeepNavy else RoyalBlue,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = if (showQuickActions) Icons.Rounded.Close else Icons.Rounded.Add,
                            contentDescription = if (showQuickActions) "Tutup Menu Aksi" else "Menu Aksi Cepat",
                            modifier = Modifier.rotate(fabRotation)
                        )
                    }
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection)
            ) {
                if (pullDistance > 0f && !state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = RoyalBlue,
                            strokeWidth = 2.dp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                ) {
                    Text(
                        text = if (isPemilik) {
                            "Halo, Pemilik KosKita"
                        } else {
                            "Halo, Penghuni KosKita"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                    Text(
                        text = if (isPemilik) {
                            "Selamat datang kembali — pantau dan kelola kos Anda."
                        } else {
                            "Pantau info kamar dan status tagihan kos Anda bulan ini."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF64748B)
                    )

                    Spacer(Modifier.height(16.dp))

                    when {
                        state.isLoading -> HomeSkeletonLoading()
                        state.error != null -> {
                            ErrorState(
                                message = state.error ?: "Terjadi kesalahan",
                                onRetry = { viewModel.load() }
                            )
                        }
                        else -> {
                            if (isPemilik && state.ownerDashboard != null) {
                                OwnerDashboardSection(
                                    dashboard = state.ownerDashboard!!,
                                    pembayaranLunas = state.pembayaranLunas
                                )
                            }
                            if (!isPemilik && state.penghuniDashboard != null) {
                                PenghuniDashboardSection(
                                    dashboard = state.penghuniDashboard!!,
                                    onShowKamar = onShowKamar,
                                    onShowPembayaran = onShowPembayaran,
                                    onNavigateToKeluhan = onNavigateToKeluhan
                                )
                            }

                            Spacer(Modifier.height(24.dp))

                            PengumumanSection(
                                pengumuman = state.pengumuman,
                                onShowAll = onShowAllPengumuman
                            )
                        }
                    }

                    Spacer(Modifier.height(96.dp))
                }
            }

            AnimatedVisibility(
                visible = showQuickActions,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepNavy.copy(alpha = 0.35f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showQuickActions = false }
                )
            }
        }
    }
}

// =====================================================
// DASHBOARD PEMILIK
// =====================================================

@Composable
private fun OwnerDashboardSection(
    dashboard: DashboardOwnerResponse,
    pembayaranLunas: Int
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Status Kamar, 1 = Pembayaran

    val occupancyPct = if (dashboard.totalKamar > 0) {
        ((dashboard.terisi.toFloat() / dashboard.totalKamar) * 100).toInt()
    } else 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Ringkasan Kos",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DeepNavy
        )
        Text(
            text = "Okupansi $occupancyPct%",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = RoyalBlue
        )
    }

    Spacer(Modifier.height(12.dp))

    AnimatedDashboardContent {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCard(
                label = "Total Kamar",
                value = dashboard.totalKamar.toString(),
                accent = RoyalBlue,
                icon = Icons.Rounded.MeetingRoom,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = "Terisi",
                value = dashboard.terisi.toString(),
                accent = SuccessGreen,
                icon = Icons.Rounded.CheckCircleOutline,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCard(
                label = "Kosong",
                value = dashboard.kosong.toString(),
                accent = RoyalGold,
                icon = Icons.Rounded.Bed,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = "Penghuni Aktif",
                value = dashboard.penghuniAktif.toString(),
                accent = RoyalBlue,
                icon = Icons.Rounded.Groups,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCard(
                label = "Tagihan Belum",
                value = dashboard.belum.toString(),
                accent = DangerRed,
                icon = Icons.Rounded.ReceiptLong,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = "Menunggu Verifikasi",
                value = dashboard.menunggu.toString(),
                accent = RoyalGold,
                icon = Icons.Rounded.HourglassEmpty,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Ringkasan berdampingan: Pembayaran Lunas & Keluhan Baru (non-navigasi)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCard(
                label = "Pembayaran Lunas",
                value = pembayaranLunas.toString(),
                accent = SuccessGreen,
                icon = Icons.Rounded.Verified,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = "Keluhan Baru",
                value = dashboard.keluhanBaru.toString(),
                accent = DangerRed,
                icon = Icons.Rounded.WarningAmber,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Segmented Card: Status Kamar | Pembayaran
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = BackgroundColor
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        SegmentedChartTab(
                            title = "Status Kamar",
                            icon = Icons.Rounded.Apartment,
                            selected = selectedTab == 0,
                            badgeCount = null,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 0 }
                        )
                        SegmentedChartTab(
                            title = "Pembayaran",
                            icon = Icons.Rounded.Payments,
                            selected = selectedTab == 1,
                            badgeCount = dashboard.belum + dashboard.menunggu,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 1 }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                val bars = if (selectedTab == 0) {
                    listOf(
                        Triple("Terisi", dashboard.terisi, SuccessGreen),
                        Triple("Kosong", dashboard.kosong, RoyalBlue),
                        Triple(
                            "Nonaktif",
                            (dashboard.totalKamar - dashboard.terisi - dashboard.kosong).coerceAtLeast(0),
                            Color(0xFF64748B)
                        )
                    )
                } else {
                    listOf(
                        Triple("Lunas", pembayaranLunas, SuccessGreen),
                        Triple("Belum", dashboard.belum, DangerRed),
                        Triple("Menunggu", dashboard.menunggu, RoyalGold)
                    )
                }

                val maxValue = (bars.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)

                bars.forEach { (label, value, color) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = label,
                            modifier = Modifier.width(84.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepNavy
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFE8EDF5))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((value.toFloat() / maxValue).coerceIn(0f, 1f))
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(color)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = value.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun SegmentedChartTab(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) CardWhite else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) RoyalBlue else Color(0xFF475569),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                color = if (selected) DeepNavy else Color(0xFF475569),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            if (badgeCount != null && badgeCount > 0) {
                Spacer(Modifier.width(6.dp))
                Surface(shape = CircleShape, color = Color(0xFFFEE2E2)) {
                    Text(
                        text = badgeCount.toString(),
                        color = DangerRed,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

// =====================================================
// BERANDA PENGHUNI
// =====================================================

@Composable
private fun PenghuniDashboardSection(
    dashboard: DashboardPenghuniResponse,
    onShowKamar: () -> Unit,
    onShowPembayaran: () -> Unit,
    onNavigateToKeluhan: () -> Unit
) {
    AnimatedDashboardContent {
        if (!dashboard.adaKamar || dashboard.kamar == null) {
            EmptyStateCard(
                title = "Belum Menempati Kamar",
                description = "Informasi kamar Anda belum tersedia."
            )
        } else {
            val kamar = dashboard.kamar
            val fasilitasChips = kamar.fasilitas
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.take(3)
                .orEmpty()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(colors = listOf(DeepNavy, RoyalBlue)))
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kamar Saya",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Surface(shape = RoundedCornerShape(30.dp), color = Color(0xFFD1FAE5)) {
                            Text(
                                text = "Aktif",
                                color = Color(0xFF065F46),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Kamar ${kamar.nomorKamar}",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "Tipe ${kamar.tipe}",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (fasilitasChips.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            fasilitasChips.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = item,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Sewa per bulan",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = "Rp ${formatRp(kamar.hargaPerBulan)}",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onShowKamar),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daftar Kamar",
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = DeepNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tagihan Bulan Ini",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
            dashboard.tagihanBulanIni?.let {
                Text(
                    text = "${it.bulan}/${it.tahun}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF64748B)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (dashboard.tagihanBulanIni == null) {
            EmptyStateCard(
                title = "Belum Ada Tagihan",
                description = "Belum terdapat informasi tagihan bulan ini."
            )
        } else {
            val tagihan = dashboard.tagihanBulanIni
            val isLunas = tagihan.status.equals("Lunas", ignoreCase = true)
            val statusBg = when {
                isLunas -> Color(0xFFD1FAE5)
                tagihan.status.equals("Menunggu", true) -> Color(0xFFFEF3C7)
                else -> Color(0xFFFEE2E2)
            }
            val statusColor = when {
                isLunas -> Color(0xFF065F46)
                tagihan.status.equals("Menunggu", true) -> Color(0xFF92400E)
                else -> DangerRed
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Tagihan",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                        Surface(shape = RoundedCornerShape(30.dp), color = statusBg) {
                            Text(
                                text = tagihan.status,
                                color = statusColor,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Rp ${formatRp(tagihan.jumlah)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepNavy
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = onShowPembayaran,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Lihat Rincian", color = RoyalBlue, fontWeight = FontWeight.Bold)
                        }
                        if (!isLunas) {
                            Button(
                                onClick = onShowPembayaran,
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Unggah Bukti", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = "Pintasan Cepat",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DeepNavy
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f).clickable(onClick = onNavigateToKeluhan),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = Color(0xFFFEF3C7), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.padding(10.dp))
                    }
                    Text("Kirim Keluhan", fontWeight = FontWeight.Bold, color = DeepNavy)
                    Text("Laporkan kendala kamar", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                }
            }
            Card(
                modifier = Modifier.weight(1f).clickable(onClick = onShowKamar),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = Color(0xFFE0E7FF), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.MeetingRoom, contentDescription = null, tint = RoyalBlue, modifier = Modifier.padding(10.dp))
                    }
                    Text("Info Kamar", fontWeight = FontWeight.Bold, color = DeepNavy)
                    Text("Cek kamar & fasilitas", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                }
            }
        }
    }
}

// =====================================================
// PENGUMUMAN
// =====================================================

@Composable
private fun PengumumanSection(
    pengumuman: List<PengumumanResponse>,
    onShowAll: () -> Unit
) {
    Text(
        text = "Pengumuman Terbaru",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = DeepNavy
    )

    Spacer(Modifier.height(12.dp))

    val latest = pengumuman.firstOrNull()

    if (latest == null) {
        EmptyStateCard(
            title = "Belum Ada Pengumuman",
            description = "Pengumuman terbaru akan muncul di sini."
        )
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onShowAll,
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE0E7FF)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = RoyalBlue)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = latest.judul,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Text(
                            text = "${latest.createdAt.take(10)} · ${latest.namaPembuat}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = latest.isi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF334155),
                    maxLines = 3
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onShowAll,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Lihat Semua Pengumuman", color = RoyalBlue, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoCard(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "infoCardScale"
    )

    Card(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(width = 32.dp, height = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    modifier = Modifier.weight(1f)
                )
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = DeepNavy
            )
        }
    }
}

@Composable
private fun EmptyStateCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("📭", style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(bottom = 12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepNavy)
            Spacer(Modifier.height(6.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
private fun HomeSkeletonLoading() {
    Column {
        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.45f).height(22.dp))
        Spacer(Modifier.height(16.dp))
        repeat(3) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SkeletonCard(modifier = Modifier.weight(1f))
                SkeletonCard(modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(12.dp))
        SkeletonCard(modifier = Modifier.fillMaxWidth().height(130.dp))
    }
}

@Composable
private fun SkeletonCard(modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
        Column(modifier = Modifier.padding(14.dp)) {
            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f).height(12.dp))
            Spacer(Modifier.height(12.dp))
            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.75f).height(22.dp))
        }
    }
}

@Composable
private fun SkeletonBlock(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translate by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )
    val brush = Brush.linearGradient(
        colors = listOf(Color(0xFFE7EBF1), Color(0xFFF8FAFC), Color(0xFFE7EBF1)),
        start = Offset(translate, 0f),
        end = Offset(translate + 300f, 300f)
    )
    Box(modifier = modifier.clip(RoundedCornerShape(8.dp)).background(brush))
}

@Composable
private fun AnimatedDashboardContent(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically(initialOffsetY = { it / 8 }, animationSpec = tween(500))
    ) {
        Column { content() }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Data Gagal Dimuat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DangerRed)
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)) { Text("Coba Lagi") }
        }
    }
}

private fun formatRp(amount: Double): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(amount)