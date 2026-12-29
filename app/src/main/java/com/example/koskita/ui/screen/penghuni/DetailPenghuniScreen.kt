
package com.example.koskita.ui.screen.penghuni

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.PenghuniResponse

private val DetailNavy = Color(0xFF0D2C54)
private val DetailBackground = Color(0xFFF4F7FC)
private val DetailBlue = Color(0xFF2563EB)
private val DetailGreen = Color(0xFF10B981)
private val DetailOrange = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPenghuniScreen(
    penghuni: PenghuniResponse,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    Scaffold(
        containerColor = DetailBackground,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(8.dp),
                title = {
                    Text(
                        text = "Detail Penghuni",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DetailNavy
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Identitas penghuni
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = RoundedCornerShape(50),
                        color = DetailBlue.copy(alpha = 0.10f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.padding(18.dp),
                            tint = DetailBlue
                        )
                    }

                    Text(
                        text = penghuni.namaLengkap,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = DetailNavy
                    )

                    Text(
                        text = penghuni.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    val statusColor = when (penghuni.status.lowercase()) {
                        "aktif" -> DetailGreen
                        "keluar" -> DetailOrange
                        else -> DetailBlue
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = penghuni.status,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 7.dp
                            )
                        )
                    }
                }
            }

            Text(
                text = "Informasi Penghuni",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DetailNavy
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    DetailInfoRow(
                        icon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = DetailBlue
                            )
                        },
                        label = "Nama Lengkap",
                        value = penghuni.namaLengkap
                    )

                    DetailInfoRow(
                        icon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = DetailBlue
                            )
                        },
                        label = "Email",
                        value = penghuni.email
                    )

                    DetailInfoRow(
                        icon = {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = null,
                                tint = DetailBlue
                            )
                        },
                        label = "Nomor HP",
                        value = penghuni.noHp
                    )

                    DetailInfoRow(
                        icon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = null,
                                tint = DetailBlue
                            )
                        },
                        label = "Nomor Kamar",
                        value = penghuni.nomorKamar
                    )

                    DetailInfoRow(
                        icon = {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = DetailBlue
                            )
                        },
                        label = "Tanggal Masuk",
                        value = penghuni.tanggalMasuk
                    )

                    DetailInfoRow(
                        icon = {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = DetailBlue
                            )
                        },
                        label = "Tanggal Keluar",
                        value = penghuni.tanggalKeluar ?: "Belum keluar"
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DetailNavy
                )
            ) {
                Text(
                    text = "Edit Data Penghuni",
                    modifier = Modifier.padding(vertical = 5.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DetailBlue.copy(alpha = 0.08f)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(11.dp)
            ) {
                icon()
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = DetailNavy
            )
        }
    }
}
