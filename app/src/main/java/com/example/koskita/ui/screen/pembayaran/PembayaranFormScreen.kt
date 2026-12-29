package com.example.koskita.ui.screen.pembayaran

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.PembayaranResponse
import com.example.koskita.data.remote.dto.PenghuniResponse
import java.time.LocalDate

private val PbyFormNavy = Color(0xFF0D2C54)
private val PbyFormBlue = Color(0xFF2563EB)
private val PbyFormRed = Color(0xFFDC2626)
private val PbyFormBg = Color(0xFFF4F7FC)
private val PbyFormMuted = Color(0xFF64748B)
private val PbyFormBorder = Color(0xFFD8E0EC)

@Composable
fun PembayaranFormScreen(
    editing: PembayaranResponse? = null,
    penghuniAktif: List<PenghuniResponse>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onCreate: (penghuniId: Int, bulan: Int, tahun: Int, jumlah: Double) -> Unit,
    onUpdate: (id: Int, bulan: Int, tahun: Int, jumlah: Double) -> Unit
) {
    BackHandler { if (!isSubmitting) onBack() }

    val isEdit = editing != null
    val now = remember { LocalDate.now() }

    var selectedPenghuniId by remember(editing, penghuniAktif) {
        mutableStateOf(if (isEdit) null else penghuniAktif.firstOrNull()?.id)
    }
    var expandedPenghuni by remember { mutableStateOf(false) }
    var bulan by remember(editing) { mutableStateOf((editing?.bulan ?: now.monthValue).toString()) }
    var tahun by remember(editing) { mutableStateOf((editing?.tahun ?: now.year).toString()) }
    var jumlah by remember(editing) { mutableStateOf(editing?.jumlah?.toLong()?.toString() ?: "") }
    var validationMsg by remember { mutableStateOf<String?>(null) }

    val selectedPenghuni = penghuniAktif.find { it.id == selectedPenghuniId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PbyFormBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = !isSubmitting) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = PbyFormNavy)
            }
            Text(
                text = if (isEdit) "Edit Tagihan Sewa" else "Buat Tagihan Sewa",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PbyFormNavy
            )
        }

        // Segmented Indicator: Tambah Baru | Edit Tagihan
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFE8EDF5)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (!isEdit) PbyFormBlue else Color.Transparent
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
                    color = if (isEdit) PbyFormBlue else Color.Transparent
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Edit Tagihan",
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
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (!isEdit) {
                    Text("Penghuni Aktif *", color = PbyFormNavy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expandedPenghuni = true },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PbyFormBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PbyFormNavy)
                        ) {
                            Text(
                                text = selectedPenghuni?.let { "${it.namaLengkap} (Kamar ${it.nomorKamar})" } ?: "— Pilih penghuni —",
                                modifier = Modifier.weight(1f),
                                color = if (selectedPenghuni != null) PbyFormNavy else PbyFormMuted
                            )
                            Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = PbyFormMuted)
                        }

                        DropdownMenu(expanded = expandedPenghuni, onDismissRequest = { expandedPenghuni = false }, modifier = Modifier.background(Color.White)) {
                            if (penghuniAktif.isEmpty()) {
                                DropdownMenuItem(text = { Text("Tidak ada penghuni aktif") }, onClick = { expandedPenghuni = false })
                            } else {
                                penghuniAktif.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text("${p.namaLengkap} - Kamar ${p.nomorKamar}") },
                                        onClick = { selectedPenghuniId = p.id; expandedPenghuni = false; validationMsg = null }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = PbyFormBg) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Penghuni", style = MaterialTheme.typography.labelSmall, color = PbyFormMuted)
                            Text("${editing!!.namaPenghuni} (Kamar ${editing.nomorKamar})", fontWeight = FontWeight.Bold, color = PbyFormNavy)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bulan,
                        onValueChange = { bulan = it.filter(Char::isDigit).take(2); validationMsg = null },
                        modifier = Modifier.weight(1f),
                        label = { Text("Bulan (1–12) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = pbyFieldColors()
                    )
                    OutlinedTextField(
                        value = tahun,
                        onValueChange = { tahun = it.filter(Char::isDigit).take(4); validationMsg = null },
                        modifier = Modifier.weight(1f),
                        label = { Text("Tahun *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = pbyFieldColors()
                    )
                }

                OutlinedTextField(
                    value = jumlah,
                    onValueChange = { jumlah = it.filter(Char::isDigit); validationMsg = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Jumlah Tagihan (Rp) *") },
                    placeholder = { Text("Contoh: 1250000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = pbyFieldColors()
                )

                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = Color(0xFFDBEAFE).copy(alpha = 0.7f)) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = PbyFormBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isEdit) {
                                "Perubahan tagihan hanya dapat dilakukan selama status masih Belum."
                            } else {
                                "Tagihan baru otomatis berstatus Belum. Sistem mencegah duplikasi tagihan untuk penghuni yang sama pada bulan & tahun yang sama."
                            },
                            color = PbyFormNavy,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                AnimatedVisibility(validationMsg != null) {
                    Text(validationMsg.orEmpty(), color = PbyFormRed, style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onBack,
                        enabled = !isSubmitting,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PbyFormBorder)
                    ) {
                        Text("Batal", color = PbyFormNavy, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        enabled = !isSubmitting,
                        onClick = {
                            val b = bulan.toIntOrNull()
                            val t = tahun.toIntOrNull()
                            val j = jumlah.toDoubleOrNull()
                            when {
                                !isEdit && selectedPenghuniId == null -> validationMsg = "Silakan pilih penghuni terlebih dahulu."
                                b == null || b !in 1..12 -> validationMsg = "Bulan harus antara 1 sampai 12."
                                t == null || t !in 2000..9999 -> validationMsg = "Tahun tidak valid."
                                j == null || j <= 0.0 -> validationMsg = "Jumlah tagihan harus lebih dari 0."
                                isEdit -> onUpdate(editing!!.id, b, t, j)
                                else -> onCreate(selectedPenghuniId!!, b, t, j)
                            }
                        },
                        modifier = Modifier.weight(1.3f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PbyFormBlue)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEdit) "Simpan Perubahan" else "Simpan Tagihan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun pbyFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PbyFormBlue,
    unfocusedBorderColor = PbyFormBorder,
    focusedLabelColor = PbyFormBlue,
    cursorColor = PbyFormBlue,
    focusedTextColor = PbyFormNavy,
    unfocusedTextColor = PbyFormNavy,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)