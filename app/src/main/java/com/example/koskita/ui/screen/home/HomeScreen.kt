package com.example.koskita.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.DashboardOwnerResponse
import com.example.koskita.data.remote.dto.DashboardPenghuniResponse
import com.example.koskita.data.remote.dto.PengumumanResponse
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.min

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
private val SuccessGreen = Color(0xFF10B981)
private val BackgroundColor = Color(0xFFF4F7FC)
private val CardWhite = Color.White

@Composable
@Suppress("UNUSED_PARAMETER")
fun HomeScreen(
    role: String,
    onLogout: () -> Unit,
    onShowAllPengumuman: () -> Unit = {},
    onShowKamar: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    var pullDistance by remember {
        mutableFloatStateOf(0f)
    }

    val refreshThreshold = 110f

    val nestedScrollConnection = remember(
        scrollState,
        state.isLoading
    ) {
        object : NestedScrollConnection {

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {

                if (
                    scrollState.value == 0 &&
                    available.y > 0 &&
                    !state.isLoading
                ) {
                    pullDistance = min(
                        pullDistance + available.y,
                        refreshThreshold
                    )
                }

                if (available.y < 0) {
                    pullDistance = 0f
                }

                return Offset.Zero
            }

            override suspend fun onPreFling(
                available: Velocity
            ): Velocity {

                if (
                    pullDistance >= refreshThreshold &&
                    !state.isLoading
                ) {
                    viewModel.load()
                }

                pullDistance = 0f

                return Velocity.Zero
            }
        }
    }

    LaunchedEffect(state.isLoading) {
        if (state.isLoading) {
            pullDistance = 0f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .nestedScroll(nestedScrollConnection)
    ) {

        // Indikator Pull-to-Refresh.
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
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {

            // Header halaman.
            Text(
                text = if (role == "Pemilik") {
                    "Dashboard Pemilik"
                } else {
                    "Beranda Penghuni"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )

            Text(
                text = if (role == "Pemilik") {
                    "Pantau dan kelola kos Anda."
                } else {
                    "Informasi kamar dan tagihan Anda."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(Modifier.height(20.dp))

            when {
                state.isLoading -> {
                    HomeSkeletonLoading()
                }

                state.error != null -> {
                    ErrorState(
                        message = state.error ?: "Terjadi kesalahan",
                        onRetry = {
                            viewModel.load()
                        }
                    )
                }

                else -> {

                    if (
                        role == "Pemilik" &&
                        state.ownerDashboard != null
                    ) {
                        OwnerDashboardSection(
                            dashboard = state.ownerDashboard!!
                        )
                    }

                    if (
                        role == "Penghuni" &&
                        state.penghuniDashboard != null
                    ) {
                        PenghuniDashboardSection(
                            dashboard = state.penghuniDashboard!!,
                            onShowKamar = onShowKamar
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    PengumumanSection(
                        pengumuman = state.pengumuman,
                        onShowAll = onShowAllPengumuman
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// =====================================================
// DASHBOARD PEMILIK
// =====================================================

@Composable
private fun OwnerDashboardSection(
    dashboard: DashboardOwnerResponse
) {
    Text(
        text = "Ringkasan Kos",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = DeepNavy
    )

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
                modifier = Modifier.weight(1f)
            )

            InfoCard(
                label = "Terisi",
                value = dashboard.terisi.toString(),
                accent = SuccessGreen,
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
                modifier = Modifier.weight(1f)
            )

            InfoCard(
                label = "Penghuni Aktif",
                value = dashboard.penghuniAktif.toString(),
                accent = RoyalBlue,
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
                accent = Color(0xFFDC2626),
                modifier = Modifier.weight(1f)
            )

            InfoCard(
                label = "Menunggu Verifikasi",
                value = dashboard.menunggu.toString(),
                accent = RoyalGold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        InfoCard(
            label = "Keluhan Baru",
            value = dashboard.keluhanBaru.toString(),
            accent = Color(0xFFDC2626),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        BarChartCard(
            title = "Status Kamar",
            bars = listOf(
                Triple(
                    "Terisi",
                    dashboard.terisi,
                    SuccessGreen
                ),
                Triple(
                    "Kosong",
                    dashboard.kosong,
                    RoyalBlue
                ),
                Triple(
                    "Nonaktif",
                    (
                            dashboard.totalKamar -
                                    dashboard.terisi -
                                    dashboard.kosong
                            ).coerceAtLeast(0),
                    Color.Gray
                )
            )
        )

        Spacer(Modifier.height(12.dp))

        BarChartCard(
            title = "Status Pembayaran",
            bars = listOf(
                Triple(
                    "Belum",
                    dashboard.belum,
                    Color(0xFFDC2626)
                ),
                Triple(
                    "Menunggu",
                    dashboard.menunggu,
                    RoyalGold
                )
            )
        )
    }
}

// =====================================================
// DASHBOARD PENGHUNI
// =====================================================

@Composable
private fun PenghuniDashboardSection(
    dashboard: DashboardPenghuniResponse,
    onShowKamar: () -> Unit
) {

    AnimatedDashboardContent {

        Text(
            text = "Kamar Saya",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DeepNavy
        )

        Spacer(Modifier.height(12.dp))

        if (!dashboard.adaKamar || dashboard.kamar == null) {

            EmptyStateCard(
                title = "Belum Menempati Kamar",
                description = "Informasi kamar Anda belum tersedia."
            )

        } else {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardWhite
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "Kamar ${dashboard.kamar.nomorKamar}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = dashboard.kamar.tipe,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalBlue
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Rp ${
                            formatRp(dashboard.kamar.hargaPerBulan)
                        } / bulan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )

                    if (!dashboard.kamar.fasilitas.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Fasilitas",
                            fontWeight = FontWeight.SemiBold,
                            color = DeepNavy
                        )

                        Text(
                            text = dashboard.kamar.fasilitas,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Pintasan daftar kamar.
        OutlinedButton(
            onClick = onShowKamar,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Lihat Daftar Kamar")
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Tagihan Bulan Ini",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DeepNavy
        )

        Spacer(Modifier.height(12.dp))

        if (dashboard.tagihanBulanIni == null) {

            EmptyStateCard(
                title = "Belum Ada Tagihan",
                description = "Belum terdapat informasi tagihan bulan ini."
            )

        } else {

            val tagihan = dashboard.tagihanBulanIni

            val statusColor = when (tagihan.status) {
                "Lunas" -> SuccessGreen
                "Menunggu" -> RoyalGold
                else -> Color(0xFFDC2626)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardWhite
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "Total Tagihan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Rp ${formatRp(tagihan.jumlah)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Status: ${tagihan.status}",
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
            colors = CardDefaults.cardColors(
                containerColor = CardWhite
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = latest.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = latest.isi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    maxLines = 3
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "${latest.createdAt.take(10)} · ${latest.namaPembuat}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onShowAll,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Lihat Semua Pengumuman")
        }
    }
}

// =====================================================
// KARTU STATISTIK
// =====================================================

@Composable
private fun InfoCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(width = 32.dp, height = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
        }
    }
}

// =====================================================
// BAR CHART
// =====================================================

@Composable
private fun BarChartCard(
    title: String,
    bars: List<Triple<String, Int, Color>>
) {

    val maxValue = (bars.maxOfOrNull { it.second } ?: 0)
        .coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )

            Spacer(Modifier.height(18.dp))

            bars.forEach { (label, value, color) ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = label,
                        modifier = Modifier.width(82.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFE8EDF5))
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    (value.toFloat() / maxValue)
                                        .coerceIn(0f, 1f)
                                )
                                .height(12.dp)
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

                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

// =====================================================
// EMPTY STATE
// =====================================================

@Composable
private fun EmptyStateCard(
    title: String,
    description: String
) {

    val transition = rememberInfiniteTransition(
        label = "empty_state_transition"
    )

    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "empty_state_scale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "📭",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier
                    .padding(bottom = 12.dp)
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

// =====================================================
// SKELETON + SHIMMER
// =====================================================

@Composable
private fun HomeSkeletonLoading() {

    Column {

        SkeletonBlock(
            modifier = Modifier
                .fillMaxWidth(0.45f)
                .height(22.dp)
        )

        Spacer(Modifier.height(16.dp))

        repeat(4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SkeletonCard(
                    modifier = Modifier.weight(1f)
                )

                SkeletonCard(
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(12.dp))

        SkeletonCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        )

        Spacer(Modifier.height(12.dp))

        SkeletonCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        )
    }
}

@Composable
private fun SkeletonCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(12.dp)
            )

            Spacer(Modifier.height(12.dp))

            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(22.dp)
            )
        }
    }
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier
) {

    val transition = rememberInfiniteTransition(
        label = "shimmer_transition"
    )

    val translate by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1100,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE7EBF1),
            Color(0xFFF8FAFC),
            Color(0xFFE7EBF1)
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 300f, 300f)
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(brush)
    )
}

// =====================================================
// CARD ENTRANCE ANIMATION
// =====================================================

@Composable
private fun AnimatedDashboardContent(
    content: @Composable () -> Unit
) {

    var visible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(500)
        ) + slideInVertically(
            initialOffsetY = { it / 8 },
            animationSpec = tween(500)
        )
    ) {
        Column {
            content()
        }
    }
}

// =====================================================
// ERROR STATE
// =====================================================

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Data Gagal Dimuat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDC2626)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue
                )
            ) {
                Text("Coba Lagi")
            }
        }
    }
}

// =====================================================
// FORMAT RUPIAH
// =====================================================

private fun formatRp(amount: Double): String {
    return NumberFormat
        .getNumberInstance(Locale("id", "ID"))
        .format(amount)
}