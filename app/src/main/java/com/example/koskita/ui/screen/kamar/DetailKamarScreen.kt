package com.example.koskita.ui.screen.kamar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.ui.screen.auth.MorphingLoadingButton
import com.example.koskita.ui.screen.penghuni.PenghuniViewModel
import java.text.NumberFormat
import java.util.Locale

private val DetailNavy = Color(0xFF0D2C54)
private val DetailBlue = Color(0xFF2563EB)
private val DetailGold = Color(0xFFF59E0B)
private val DetailGreen = Color(0xFF10B981)
private val DetailBackground = Color(0xFFF4F7FC)
private val DetailRed = Color(0xFFDC2626)

@Composable
fun DetailKamarScreen(
    kamarId: Int,
    onBack: () -> Unit,
    kamarViewModel: KamarViewModel = hiltViewModel(),
    penghuniViewModel: PenghuniViewModel = hiltViewModel()
) {
    val kamarState by kamarViewModel.state.collectAsStateWithLifecycle()
    val penghuniState by penghuniViewModel.state.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }
    var showTandaiKeluarDialog by remember { mutableStateOf(false) }

    val kamar = kamarState.data.firstOrNull { it.id == kamarId }

    val penghuniAktif = penghuniState.data.firstOrNull {
        it.kamarId == kamarId && it.status == "Aktif"
    }

    LaunchedEffect(penghuniState.actionSuccess) {
        if (penghuniState.actionSuccess != null) {
            kamarViewModel.loadKamar()
            penghuniViewModel.clearMessages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = DetailNavy
                )
            }

            Column {
                Text(
                    "Detail Kamar",
                    color = DetailNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    "Informasi lengkap kamar kos",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        when {
            kamarState.isLoading && kamarState.data.isEmpty() -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DetailBlue)
                }
            }

            kamarState.error != null && kamar == null -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            kamarState.error ?: "Gagal memuat kamar.",
                            color = DetailRed
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { kamarViewModel.loadKamar() }
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            kamar == null -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Data kamar tidak ditemukan.",
                        color = Color.Gray
                    )
                }
            }

            else -> {
                DetailKamarContent(
                    kamar = kamar,
                    namaPenghuni = penghuniAktif?.namaLengkap,
                    role = kamarState.userRole,
                    isTandaiKeluarLoading = penghuniState.isLoading,
                    actionError = penghuniState.error,
                    onEdit = { showEditDialog = true },
                    onTandaiKeluar = {
                        showTandaiKeluarDialog = true
                    }
                )
            }
        }
    }

    if (showEditDialog && kamar != null) {
        KamarFormDialog(
            initial = kamar,
            fasilitasList = kamarState.fasilitas,
            isLoadingFasilitas = kamarState.isLoadingFasilitas,
            isAddingFasilitas = kamarState.isAddingFasilitas,
            fasilitasError = kamarState.fasilitasError,
            onAddFasilitas = kamarViewModel::createFasilitas,
            onClearFasilitasError = kamarViewModel::clearFasilitasError,
            onDismiss = {
                showEditDialog = false
                kamarViewModel.clearFasilitasError()
            },
            onSubmit = { request ->
                kamarViewModel.updateKamar(kamar.id, request)
                showEditDialog = false
            }
        )
    }

    if (showTandaiKeluarDialog && penghuniAktif != null) {
        AlertDialog(
            onDismissRequest = {
                showTandaiKeluarDialog = false
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = Color.White,
            title = {
                Text(
                    "Konfirmasi Penghuni Keluar",
                    color = DetailNavy,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menandai " +
                            "${penghuniAktif.namaLengkap} sebagai penghuni keluar?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        penghuniViewModel.tandaiKeluar(penghuniAktif.id)
                        showTandaiKeluarDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DetailRed
                    )
                ) {
                    Text("Ya, Tandai Keluar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTandaiKeluarDialog = false }
                ) {
                    Text("Batal", color = DetailNavy)
                }
            }
        )
    }
}

@Composable
private fun DetailKamarContent(
    kamar: KamarResponse,
    namaPenghuni: String?,
    role: String,
    isTandaiKeluarLoading: Boolean,
    actionError: String?,
    onEdit: () -> Unit,
    onTandaiKeluar: () -> Unit
) {
    val currency = NumberFormat.getNumberInstance(Locale("id", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header kamar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = DetailNavy
            ),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = null,
                        tint = DetailGold,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "Kamar ${kamar.nomorKamar}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    kamar.tipe,
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(14.dp))

                val statusColor = when (kamar.status) {
                    "Kosong" -> DetailGreen
                    "Terisi" -> DetailBlue
                    else -> DetailGold
                }

                Surface(
                    color = statusColor,
                    shape = RoundedCornerShape(30.dp)
                ) {
                    Text(
                        kamar.status,
                        modifier = Modifier.padding(
                            horizontal = 18.dp,
                            vertical = 7.dp
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Harga kamar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    "Harga Sewa per Bulan",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "Rp ${currency.format(kamar.hargaPerBulan)}",
                    color = DetailBlue,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        // Informasi kamar
        DetailSectionCard(title = "Informasi Kamar") {
            DetailInfoRow("Nomor Kamar", kamar.nomorKamar)
            HorizontalDivider(color = DetailBackground)
            DetailInfoRow("Tipe Kamar", kamar.tipe)
            HorizontalDivider(color = DetailBackground)
            DetailInfoRow("Status Kamar", kamar.status)
        }

        // Fasilitas
        DetailSectionCard(title = "Fasilitas Kamar") {
            val facilities = kamar.fasilitas
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?: emptyList()

            if (facilities.isEmpty()) {
                Text(
                    "Belum ada fasilitas yang ditambahkan.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                facilities.forEach { facility ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = null,
                            tint = DetailBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            facility,
                            color = DetailNavy,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Informasi penghuni
        DetailSectionCard(title = "Informasi Penghuni") {
            if (namaPenghuni != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = DetailBlue
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        namaPenghuni,
                        color = DetailNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Text(
                    "Belum ada penghuni aktif di kamar ini.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (role == "Pemilik") {
            MorphingLoadingButton(
                text = "Edit Kamar",
                isLoading = false,
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth()
            )

            if (namaPenghuni != null) {
                Button(
                    onClick = onTandaiKeluar,
                    enabled = !isTandaiKeluarLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DetailRed
                    )
                ) {
                    if (isTandaiKeluarLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Icon(
                            Icons.Default.Logout,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("Tandai Keluar")
                }
            }
        }

        if (actionError != null) {
            Text(
                actionError,
                color = DetailRed,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                title,
                color = DetailNavy,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            content()
        }
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label,
            color = Color.Gray,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            value,
            color = DetailNavy,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}