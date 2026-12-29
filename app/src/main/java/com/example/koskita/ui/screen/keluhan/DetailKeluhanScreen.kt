package com.example.koskita.ui.screen.keluhan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.KeluhanResponse

private val DkNavy = Color(0xFF0D2C54)
private val DkBlue = Color(0xFF2563EB)
private val DkBg = Color(0xFFF4F7FC)
private val DkRed = Color(0xFFDC2626)
private val DkBorder = Color(0xFFD8E0EC)

@Composable
fun DetailKeluhanScreen(
    keluhan: KeluhanResponse,
    isPemilik: Boolean,
    isSubmitting: Boolean = false,
    onBack: () -> Unit,
    onEditKeluhan: (KeluhanResponse) -> Unit = {},
    onSubmitTanggapan: (tanggapan: String, status: String) -> Unit,
    onDelete: () -> Unit
) {
    BackHandler { if (!isSubmitting) onBack() }

    var tanggapanInput by remember(keluhan.id) { mutableStateOf("") }
    var selectedStatus by remember(keluhan.id) {
        mutableStateOf(if (keluhan.status.equals("Selesai", true)) "Selesai" else "Diproses")
    }
    var expandedStatus by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember(keluhan.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DkBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = !isSubmitting) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = DkNavy)
            }
            Text(
                text = "Detail Keluhan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DkNavy
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(DkNavy, DkBlue)))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Keluhan #${keluhan.id} · Penghuni #${keluhan.userId}",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Surface(color = Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(30.dp)) {
                        Text(
                            text = keluhan.status,
                            color = DkNavy,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
                Text(
                    text = keluhan.judul,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Dikirim: ${formatTanggalKeluhan(keluhan.createdAt)}",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Text(
            text = "Deskripsi Masalah",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DkNavy
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Text(
                text = keluhan.isi,
                modifier = Modifier.padding(16.dp),
                color = DkNavy,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = "Tanggapan Pemilik",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DkNavy
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = keluhan.tanggapan?.takeIf { it.isNotBlank() } ?: "Belum ada tanggapan dari pemilik.",
                    color = DkNavy,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (isPemilik) {
                    HorizontalDivider(color = DkBg)

                    Text(
                        text = "Perbarui Tanggapan",
                        fontWeight = FontWeight.SemiBold,
                        color = DkNavy,
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedTextField(
                        value = tanggapanInput,
                        onValueChange = { tanggapanInput = it; errorMsg = null },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Tulis tanggapan untuk penghuni...") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Text(
                        text = "Ubah Status Penanganan",
                        fontWeight = FontWeight.SemiBold,
                        color = DkNavy,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { expandedStatus = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DkBorder),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedStatus, modifier = Modifier.weight(1f), color = DkNavy)
                                Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = DkNavy)
                            }
                        }
                        DropdownMenu(expanded = expandedStatus, onDismissRequest = { expandedStatus = false }) {
                            listOf("Diproses", "Selesai").forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        selectedStatus = opt
                                        expandedStatus = false
                                        errorMsg = null
                                    }
                                )
                            }
                        }
                    }

                    if (errorMsg != null) {
                        Text(errorMsg!!, color = DkRed, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        enabled = !isSubmitting,
                        onClick = {
                            val trimmed = tanggapanInput.trim()
                            if (trimmed.isBlank() && selectedStatus.equals(keluhan.status, true)) {
                                errorMsg = "Tulis tanggapan atau ubah status penanganan."
                            } else {
                                onSubmitTanggapan(
                                    trimmed.ifBlank { keluhan.tanggapan.orEmpty() },
                                    selectedStatus
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DkBlue)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Tanggapan & Status", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (!isPemilik) {
            val canEdit = keluhan.status.equals("Baru", ignoreCase = true)
            OutlinedButton(
                enabled = !isSubmitting && canEdit,
                onClick = { onEditKeluhan(keluhan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (canEdit) DkBlue else DkBorder)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = if (canEdit) DkBlue else Color.Gray)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (canEdit) "Edit Keluhan" else "Edit Keluhan (Hanya Status Baru)",
                    fontWeight = FontWeight.Bold,
                    color = if (canEdit) DkBlue else Color.Gray
                )
            }
        }

        Button(
            enabled = !isSubmitting,
            onClick = { showDeleteDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFEE2E2),
                contentColor = DkRed
            )
        ) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Hapus Keluhan", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))
    }
}