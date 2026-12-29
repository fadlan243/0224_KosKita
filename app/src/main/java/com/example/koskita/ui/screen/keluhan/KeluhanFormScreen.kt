package com.example.koskita.ui.screen.keluhan

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.KeluhanResponse

private val FormNavy = Color(0xFF0D2C54)
private val FormBlue = Color(0xFF2563EB)
private val FormBg = Color(0xFFF4F7FC)
private val FormRed = Color(0xFFDC2626)
private val FormBorder = Color(0xFFD8E0EC)

@Composable
fun KeluhanFormScreen(
    initialKeluhan: KeluhanResponse? = null,
    isEditMode: Boolean = initialKeluhan != null,
    isSubmitting: Boolean = false,
    onBack: () -> Unit,
    onCreateKeluhan: (judul: String, isi: String) -> Unit,
    onUpdateKeluhan: (id: Int, judul: String, isi: String) -> Unit
) {
    BackHandler { if (!isSubmitting) onBack() }

    var selectedTab by remember(initialKeluhan?.id, isEditMode) {
        mutableIntStateOf(if (isEditMode && initialKeluhan != null) 1 else 0)
    }

    var createJudul by remember { mutableStateOf("") }
    var createIsi by remember { mutableStateOf("") }

    var editJudul by remember(initialKeluhan?.id) { mutableStateOf(initialKeluhan?.judul.orEmpty()) }
    var editIsi by remember(initialKeluhan?.id) { mutableStateOf(initialKeluhan?.isi.orEmpty()) }

    var errorMsg by remember { mutableStateOf<String?>(null) }

    val canEditExisting = initialKeluhan != null &&
            initialKeluhan.status.equals("Baru", ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FormBg)
    ) {
        // Header Navy ala referensi
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(FormNavy)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, enabled = !isSubmitting) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = "KosKita · Keluhan",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = if (selectedTab == 1) "Edit Keluhan" else "Kirim Keluhan",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Segmented Control: Buat Keluhan | Edit Keluhan
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFE2E8F0)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    SegmentedFormTab(
                        text = "Buat Keluhan",
                        selected = selectedTab == 0,
                        enabled = !isSubmitting,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedTab = 0
                            errorMsg = null
                        }
                    )
                    SegmentedFormTab(
                        text = "Edit Keluhan",
                        selected = selectedTab == 1,
                        enabled = !isSubmitting && initialKeluhan != null,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedTab = 1
                            errorMsg = null
                        }
                    )
                }
            }

            val activeJudul = if (selectedTab == 1) editJudul else createJudul
            val activeIsi = if (selectedTab == 1) editIsi else createIsi

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (selectedTab == 1 && initialKeluhan != null && !canEditExisting) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFEF3C7)
                        ) {
                            Text(
                                text = "Keluhan berstatus \"${initialKeluhan.status}\" tidak dapat diubah lagi.",
                                color = Color(0xFF92400E),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Judul Keluhan *",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = FormNavy
                        )
                        OutlinedTextField(
                            value = activeJudul,
                            onValueChange = { value ->
                                if (selectedTab == 1) editJudul = value else createJudul = value
                                errorMsg = null
                            },
                            enabled = !isSubmitting && (selectedTab == 0 || canEditExisting),
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Contoh: AC Kamar Tidak Dingin") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FormBlue,
                                unfocusedBorderColor = FormBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = FormNavy,
                                unfocusedTextColor = FormNavy
                            )
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Isi Keluhan *",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = FormNavy
                        )
                        OutlinedTextField(
                            value = activeIsi,
                            onValueChange = { value ->
                                if (selectedTab == 1) editIsi = value else createIsi = value
                                errorMsg = null
                            },
                            enabled = !isSubmitting && (selectedTab == 0 || canEditExisting),
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Jelaskan kendala atau kerusakan fasilitas yang dialami...") },
                            minLines = 5,
                            maxLines = 7,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FormBlue,
                                unfocusedBorderColor = FormBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = FormNavy,
                                unfocusedTextColor = FormNavy
                            )
                        )
                    }

                    // Info box ala referensi
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFE0E7FF)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = FormBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (selectedTab == 1) {
                                    "Perubahan hanya berlaku untuk keluhan berstatus Baru sebelum diproses Pemilik."
                                } else {
                                    "Keluhan baru otomatis berstatus Baru dan dapat diubah oleh penghuni selama belum diproses Pemilik."
                                },
                                color = FormNavy,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg!!,
                            color = FormRed,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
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
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, FormBorder)
                        ) {
                            Text("Batal", color = FormNavy, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val judulTrim = activeJudul.trim()
                                val isiTrim = activeIsi.trim()
                                when {
                                    judulTrim.isBlank() -> errorMsg = "Judul keluhan wajib diisi."
                                    isiTrim.isBlank() -> errorMsg = "Isi keluhan wajib diisi."
                                    selectedTab == 1 && initialKeluhan != null -> {
                                        if (!canEditExisting) {
                                            errorMsg = "Keluhan sudah diproses dan tidak bisa diedit."
                                        } else {
                                            onUpdateKeluhan(initialKeluhan.id, judulTrim, isiTrim)
                                        }
                                    }
                                    else -> onCreateKeluhan(judulTrim, isiTrim)
                                }
                            },
                            enabled = !isSubmitting && (selectedTab == 0 || canEditExisting),
                            modifier = Modifier
                                .weight(1.35f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FormBlue)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = if (selectedTab == 1) Icons.Rounded.Save else Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (selectedTab == 1) "Simpan Perubahan" else "Kirim Keluhan",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedFormTab(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) FormBlue else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (text == "Edit Keluhan") {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = when {
                        selected -> Color.White
                        enabled -> FormNavy
                        else -> Color(0xFF94A3B8)
                    },
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = when {
                    selected -> Color.White
                    enabled -> FormNavy
                    else -> Color(0xFF94A3B8)
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}