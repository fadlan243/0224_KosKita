
package com.example.koskita.ui.screen.kamar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.ui.screen.auth.MorphingLoadingButton
import com.example.koskita.ui.screen.penghuni.PenghuniViewModel
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect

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
    var showTandaiKeluarDialog by remember {
        mutableStateOf(false)
    }

    val kamar = kamarState.data.firstOrNull {
        it.id == kamarId
    }

    val penghuniAktif = penghuniState.data.firstOrNull {
        it.kamarId == kamarId && it.status == "Aktif"
    }

    LaunchedEffect(penghuniState.actionSuccess) {
        if (penghuniState.actionSuccess != null) {
            kamarViewModel.loadKamar()
            penghuniViewModel.clearMessages()
        }
    }

    when {
        (kamarState.isLoading && kamarState.data.isEmpty()) ||
                (penghuniState.isLoading && penghuniState.data.isEmpty()) -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }

        kamarState.error != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = kamarState.error ?: "Gagal mengambil data kamar.",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        kamar == null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Data kamar tidak ditemukan.")
            }
        }

        else -> {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                androidx.compose.material3.TextButton(
                    onClick = onBack,
                    modifier = Modifier.padding(
                        start = 8.dp,
                        top = 4.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Kembali"
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Kembali ke Daftar Kamar")
                }

                DetailKamarContent(
                    kamar = kamar,
                    namaPenghuni = penghuniAktif?.namaLengkap,
                    role = kamarState.userRole,
                    isTandaiKeluarLoading = penghuniState.isLoading,
                    actionError = penghuniState.error,
                    onEdit = {
                        showEditDialog = true
                    },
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
            onDismiss = {
                showEditDialog = false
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
            title = {
                Text("Konfirmasi Tandai Keluar")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menandai " +
                            "${penghuniAktif.namaLengkap} sebagai penghuni keluar?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        penghuniViewModel.tandaiKeluar(
                            penghuniAktif.id
                        )
                        showTandaiKeluarDialog = false
                    }
                ) {
                    Text("Ya, Tandai Keluar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTandaiKeluarDialog = false
                    }
                ) {
                    Text("Batal")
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Placeholder foto kamar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Foto Kamar",
                    modifier = Modifier.height(72.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Informasi kamar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Informasi Kamar",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                DetailItem(
                    label = "Nomor Kamar",
                    value = kamar.nomorKamar
                )

                DetailItem(
                    label = "Tipe Kamar",
                    value = kamar.tipe
                )

                DetailItem(
                    label = "Harga per Bulan",
                    value = "Rp ${
                        NumberFormat.getNumberInstance(
                            Locale("id", "ID")
                        ).format(kamar.hargaPerBulan)
                    }"
                )

                DetailItem(
                    label = "Status",
                    value = kamar.status
                )

                DetailItem(
                    label = "Fasilitas",
                    value = kamar.fasilitas
                        ?.takeIf { it.isNotBlank() }
                        ?: "Belum ada informasi fasilitas"
                )
            }
        }

        // Informasi penghuni aktif
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Informasi Penghuni",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                if (namaPenghuni != null) {
                    DetailItem(
                        label = "Nama Penghuni",
                        value = namaPenghuni
                    )
                } else {
                    Text(
                        text = "Belum ada penghuni aktif di kamar ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Tombol khusus Pemilik
        if (role == "Pemilik") {

            MorphingLoadingButton(
                text = "Edit Kamar",
                isLoading = false,
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth()
            )

            // Tombol hanya muncul jika terdapat penghuni aktif
            if (namaPenghuni != null) {
                MorphingLoadingButton(
                    text = "Tandai Keluar",
                    isLoading = isTandaiKeluarLoading,
                    onClick = onTandaiKeluar,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (actionError != null) {
            Text(
                text = actionError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun DetailItem(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
