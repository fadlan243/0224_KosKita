package com.example.koskita.ui.screen.penghuni

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.UserResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PFormNavy = Color(0xFF0D2C54)
private val PFormBlue = Color(0xFF2563EB)
private val PFormGreen = Color(0xFF10B981)
private val PFormRed = Color(0xFFDC2626)
private val PFormBg = Color(0xFFF4F7FC)
private val PFormMuted = Color(0xFF64748B)
private val PFormBorder = Color(0xFFD8E0EC)

@Composable
fun PenghuniFormScreen(
    editing: PenghuniResponse? = null,
    availableUsers: List<UserResponse>,
    availableKamar: List<KamarResponse>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onCreate: (userId: Int, kamarId: Int, noHp: String, tanggalMasuk: String) -> Unit,
    onUpdate: (namaLengkap: String, noHp: String, kamarId: Int?) -> Unit
) {
    val isEdit = editing != null

    // State Tambah
    var selectedUserId by remember { mutableStateOf<Int?>(null) }
    var selectedKamarId by remember(editing) { mutableStateOf<Int?>(null) }
    var tanggalMasuk by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    }

    // State Edit / Bersama
    var nama by remember(editing) { mutableStateOf(editing?.namaLengkap ?: "") }
    var noHp by remember(editing) { mutableStateOf(editing?.noHp ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PFormBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bar Kembali + Judul
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, enabled = !isSubmitting) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = PFormNavy
                )
            }
            Text(
                text = if (isEdit) "Edit Penghuni" else "Tambah Penghuni Baru",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PFormNavy
            )
        }

        // Segmented Indicator: Tambah Baru | Edit Penghuni
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFE8EDF5)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (!isEdit) PFormBlue else Color.Transparent
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Tambah Baru",
                            color = if (!isEdit) Color.White else Color(0xFF475569),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isEdit) PFormBlue else Color.Transparent
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Edit Penghuni",
                            color = if (isEdit) Color.White else Color(0xFF475569),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isEdit) {
                    // MODE TAMBAH
                    Text(
                        text = "Akun Penghuni *",
                        color = PFormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (availableUsers.isEmpty()) {
                        NoticeBox("Tidak ada akun Penghuni yang tersedia.")
                    } else {
                        availableUsers.forEach { user ->
                            OptionCard(
                                selected = selectedUserId == user.id,
                                onClick = { selectedUserId = user.id; error = null }
                            ) {
                                RadioButton(
                                    selected = selectedUserId == user.id,
                                    onClick = { selectedUserId = user.id; error = null }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(user.nama, fontWeight = FontWeight.SemiBold, color = PFormNavy)
                                    Text(user.email, style = MaterialTheme.typography.bodySmall, color = PFormMuted)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = noHp,
                        onValueChange = { noHp = it.filter(Char::isDigit); error = null },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nomor HP *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = penghuniFieldColors()
                    )

                    OutlinedTextField(
                        value = tanggalMasuk,
                        onValueChange = { tanggalMasuk = it; error = null },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Tanggal Masuk *") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = penghuniFieldColors()
                    )

                    Text(
                        text = "Pilih Kamar Kosong *",
                        color = PFormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (availableKamar.isEmpty()) {
                        NoticeBox("Tidak ada kamar Kosong yang tersedia.")
                    } else {
                        availableKamar.forEach { kamar ->
                            OptionCard(
                                selected = selectedKamarId == kamar.id,
                                onClick = { selectedKamarId = kamar.id; error = null }
                            ) {
                                RadioButton(
                                    selected = selectedKamarId == kamar.id,
                                    onClick = { selectedKamarId = kamar.id; error = null }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text("Kamar ${kamar.nomorKamar}", fontWeight = FontWeight.SemiBold, color = PFormNavy)
                                    Text(kamar.tipe, style = MaterialTheme.typography.bodySmall, color = PFormMuted)
                                }
                                Text("Kosong", color = PFormGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // MODE EDIT
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it; error = null },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama Lengkap *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = penghuniFieldColors()
                    )

                    OutlinedTextField(
                        value = noHp,
                        onValueChange = { noHp = it.filter(Char::isDigit); error = null },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nomor HP *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = penghuniFieldColors()
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFDBEAFE).copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "Jika pindah ke kamar kosong baru, kamar asal (${editing!!.nomorKamar}) menjadi Kosong dan kamar tujuan menjadi Terisi.",
                            modifier = Modifier.padding(12.dp),
                            color = PFormNavy,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = "Pindah ke Kamar (Opsional)",
                        color = PFormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (availableKamar.isEmpty()) {
                        NoticeBox("Belum ada kamar kosong yang tersedia.")
                    } else {
                        availableKamar.forEach { kamar ->
                            OptionCard(
                                selected = selectedKamarId == kamar.id,
                                onClick = {
                                    selectedKamarId = if (selectedKamarId == kamar.id) null else kamar.id
                                    error = null
                                }
                            ) {
                                RadioButton(
                                    selected = selectedKamarId == kamar.id,
                                    onClick = {
                                        selectedKamarId = if (selectedKamarId == kamar.id) null else kamar.id
                                        error = null
                                    }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text("Kamar ${kamar.nomorKamar}", fontWeight = FontWeight.SemiBold, color = PFormNavy)
                                    Text(kamar.tipe, style = MaterialTheme.typography.bodySmall, color = PFormMuted)
                                }
                                Text("Kosong", color = PFormGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                AnimatedVisibility(error != null) {
                    Text(error.orEmpty(), color = PFormRed, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PFormBorder)
                    ) {
                        Text("Batal", color = PFormNavy, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        enabled = !isSubmitting && (isEdit || (availableUsers.isNotEmpty() && availableKamar.isNotEmpty())),
                        onClick = {
                            if (!isEdit) {
                                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                when {
                                    selectedUserId == null -> error = "Pilih akun penghuni terlebih dahulu."
                                    selectedKamarId == null -> error = "Pilih kamar terlebih dahulu."
                                    noHp.isBlank() -> error = "Nomor HP wajib diisi."
                                    tanggalMasuk.isBlank() -> error = "Tanggal masuk wajib diisi."
                                    !isValidDateFormat(tanggalMasuk) -> error = "Format tanggal harus YYYY-MM-DD."
                                    tanggalMasuk > today -> error = "Tanggal masuk tidak boleh di masa depan."
                                    else -> onCreate(selectedUserId!!, selectedKamarId!!, noHp, tanggalMasuk)
                                }
                            } else {
                                when {
                                    nama.isBlank() -> error = "Nama lengkap wajib diisi."
                                    noHp.isBlank() -> error = "Nomor HP wajib diisi."
                                    else -> onUpdate(nama.trim(), noHp.trim(), selectedKamarId)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PFormBlue)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEdit) "Simpan Perubahan" else "Simpan Penghuni", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun NoticeBox(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = PFormRed.copy(alpha = 0.08f)
    ) {
        Text(text, modifier = Modifier.padding(12.dp), color = PFormRed, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun OptionCard(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) PFormBlue.copy(alpha = 0.07f) else Color.White,
        border = BorderStroke(1.dp, if (selected) PFormBlue else PFormBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
private fun penghuniFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PFormBlue,
    unfocusedBorderColor = PFormBorder,
    focusedLabelColor = PFormBlue,
    cursorColor = PFormBlue,
    focusedTextColor = PFormNavy,
    unfocusedTextColor = PFormNavy,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

private fun isValidDateFormat(value: String): Boolean = try {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply { isLenient = false }
    format.parse(value) != null
} catch (_: Exception) {
    false
}