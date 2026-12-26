package com.example.koskita.ui.screen.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.data.remote.dto.PenghuniResponse

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val PageBackground = Color(0xFFF4F7FC)
private val Gold = Color(0xFFF59E0B)

@Composable
fun ProfilScreen(
    role: String,
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(role) {
        viewModel.loadProfil(role)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .padding(horizontal = 20.dp)
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Profil",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = DeepNavy
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Informasi akun KosKita",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            }

            state.error != null -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.error ?: "Terjadi kesalahan",
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.loadProfil(role) }
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // Kartu profil akun yang sedang login
                    item {
                        ProfilUtamaCard(state = state)
                    }

                    // Bagian khusus Pemilik
                    if (state.role.equals("Pemilik", ignoreCase = true)) {

                        item {
                            Text(
                                text = "Data Penghuni",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )

                            Text(
                                text = "${state.daftarPenghuni.size} data Penghuni terdaftar",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        if (state.daftarPenghuni.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Belum ada data Penghuni.",
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        } else {
                            items(
                                items = state.daftarPenghuni,
                                key = { it.id }
                            ) { penghuni ->
                                PenghuniProfilCard(penghuni = penghuni)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.logout(onLogout)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Logout",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProfilUtamaCard(state: ProfilUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AvatarProfil(nama = state.nama, size = 88)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = state.nama.ifBlank { "-" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = RoyalBlue.copy(alpha = 0.10f),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    text = state.role,
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 6.dp
                    ),
                    color = RoyalBlue,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            HorizontalDivider(color = Color(0xFFE9EDF3))

            Spacer(modifier = Modifier.height(16.dp))

            InfoProfilRow(
                icon = Icons.Default.Person,
                label = "Nama",
                value = state.nama
            )

            Spacer(modifier = Modifier.height(14.dp))

            InfoProfilRow(
                icon = Icons.Default.Email,
                label = "Email",
                value = state.email.ifBlank { "-" }
            )

            // Informasi tambahan khusus Penghuni
            if (state.role.equals("Penghuni", ignoreCase = true)) {

                Spacer(modifier = Modifier.height(14.dp))

                InfoProfilRow(
                    icon = Icons.Default.Phone,
                    label = "Nomor HP",
                    value = state.noHp.ifBlank { "-" }
                )

                Spacer(modifier = Modifier.height(14.dp))

                InfoProfilRow(
                    icon = Icons.Default.Home,
                    label = "Kamar",
                    value = state.nomorKamar.ifBlank { "-" }
                )
            }
        }
    }
}

@Composable
private fun PenghuniProfilCard(
    penghuni: PenghuniResponse
) {
    val sudahKeluar =
        penghuni.status.equals("Keluar", ignoreCase = true) ||
                penghuni.tanggalKeluar != null

    val kamar = if (sudahKeluar) {
        "-"
    } else {
        penghuni.nomorKamar
    }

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
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarProfil(
                    nama = penghuni.namaLengkap,
                    size = 52
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = penghuni.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )

                    Text(
                        text = "Penghuni",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoyalBlue
                    )
                }

                Surface(
                    color = if (sudahKeluar) {
                        Color(0xFFFFF3E0)
                    } else {
                        Color(0xFFE6F7EF)
                    },
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = penghuni.status,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),
                        color = if (sudahKeluar) {
                            Color(0xFFB76E00)
                        } else {
                            Color(0xFF07834F)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color(0xFFE9EDF3))

            Spacer(modifier = Modifier.height(14.dp))

            InfoProfilRow(
                icon = Icons.Default.Email,
                label = "Email",
                value = penghuni.email.ifBlank { "-" }
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoProfilRow(
                icon = Icons.Default.Phone,
                label = "Nomor HP",
                value = penghuni.noHp.ifBlank { "-" }
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoProfilRow(
                icon = Icons.Default.Home,
                label = "Kamar",
                value = kamar.ifBlank { "-" }
            )
        }
    }
}

@Composable
private fun AvatarProfil(
    nama: String,
    size: Int
) {
    val inisial = nama
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(DeepNavy),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = inisial,
            color = Gold,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun InfoProfilRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(RoyalBlue.copy(alpha = 0.09f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RoyalBlue,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Text(
                text = value.ifBlank { "-" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = DeepNavy
            )
        }
    }
}