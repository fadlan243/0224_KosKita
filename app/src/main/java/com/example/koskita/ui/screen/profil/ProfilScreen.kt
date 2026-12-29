package com.example.koskita.ui.screen.profil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val Navy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val PageBg = Color(0xFFF4F7FC)
private val CardWhite = Color.White
private val BorderSoft = Color(0xFFE2E8F0)
private val TextMuted = Color(0xFF64748B)
private val StatusGreenBg = Color(0xFFDCFCE7)
private val StatusGreenText = Color(0xFF166534)
private val LogoutBg = Color(0xFFFFF1F2)
private val LogoutRed = Color(0xFFDC2626)

@Composable
fun ProfilScreen(
    role: String,
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isLoggingOut by remember { mutableStateOf(false) }

    LaunchedEffect(role) {
        viewModel.loadProfil(role)
    }

    val activeRole = state.role.ifBlank { role }
    val isPenghuni = activeRole.equals("Penghuni", ignoreCase = true)
    val badgeStatus = state.status.ifBlank { "Aktif" }
    val isAktif = badgeStatus.equals("Aktif", ignoreCase = true)

    val initials = state.nama
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { if (isPenghuni) "PN" else "PK" }

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = RoyalBlue)
            }
        }

        state.error != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBg)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = state.error ?: "Terjadi kesalahan",
                    color = LogoutRed,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.loadProfil(role) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Coba Lagi")
                }
            }
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBg)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(listOf(Navy, RoyalBlue)),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.20f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.nama.ifBlank { "-" },
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.email.ifBlank { "-" },
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = StatusGreenBg
                        ) {
                            Text(
                                text = badgeStatus,
                                color = StatusGreenText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Data Pribadi",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        ProfilDetailRow("Nama Lengkap", state.nama.ifBlank { "-" }, Navy)
                        HorizontalDivider(color = BorderSoft)
                        ProfilDetailRow("Email", state.email.ifBlank { "-" }, Navy)
                        HorizontalDivider(color = BorderSoft)
                        ProfilDetailRow("Role", activeRole.ifBlank { "-" }, RoyalBlue)

                        if (isPenghuni) {
                            HorizontalDivider(color = BorderSoft)
                            ProfilDetailRow("Nomor HP", state.noHp.ifBlank { "-" }, Navy)

                            if (isAktif) {
                                HorizontalDivider(color = BorderSoft)
                                ProfilDetailRow(
                                    label = "Tanggal Masuk",
                                    value = state.tanggalMasuk.take(10).ifBlank { "-" },
                                    valueColor = Navy
                                )
                            }
                        }
                    }
                }

                if (isPenghuni) {
                    Text(
                        text = "Kamar Ditempati",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, BorderSoft)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.nomorKamar.ifBlank { "-" },
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Informasi kamar aktif penghuni",
                                    fontSize = 13.sp,
                                    color = TextMuted
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = Color(0xFFEFF6FF)
                            ) {
                                Text(
                                    text = "Terisi",
                                    color = RoyalBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Anda hanya dapat melihat informasi pribadi Anda sendiri. Hubungi Pemilik apabila perlu memperbarui nomor HP atau pindah kamar.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        lineHeight = 19.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (!isLoggingOut) {
                            isLoggingOut = true
                            viewModel.logout {
                                isLoggingOut = false
                                onLogout()
                            }
                        }
                    },
                    enabled = !isLoggingOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LogoutBg,
                        contentColor = LogoutRed
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = LogoutRed
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isLoggingOut) "Keluar..." else "Logout",
                        color = LogoutRed,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilDetailRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 14.sp, color = TextMuted)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}