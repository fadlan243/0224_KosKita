package com.example.koskita.ui.screen.kamar

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.koskita.data.remote.dto.KamarRequest
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.utils.ImageUtils
import okhttp3.MultipartBody

private val FormNavy = Color(0xFF0D2C54)
private val FormBlue = Color(0xFF2563EB)
private val FormBackground = Color(0xFFF4F7FC)
private val FormDanger = Color(0xFFDC2626)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KamarFormScreen(
    initial: KamarResponse?,
    onBack: () -> Unit,
    onSubmit: (KamarRequest, MultipartBody.Part?) -> Unit
) {
    val isEdit = initial != null
    val tipeOptions = listOf("Standard", "Deluxe", "VIP")
    val context = LocalContext.current

    var nomor by remember(initial) { mutableStateOf(initial?.nomorKamar ?: "") }
    var tipe by remember(initial) { mutableStateOf(initial?.tipe ?: "Standard") }
    var harga by remember(initial) { mutableStateOf(initial?.hargaPerBulan?.toLong()?.toString() ?: "") }
    var status by remember(initial) { mutableStateOf(initial?.status ?: "Kosong") }

    val facilityOptions = remember {
        mutableStateListOf("WiFi", "AC", "KM Dalam", "Kasur & Lemari", "Meja Belajar", "Balkon")
    }
    val selectedFacilities = remember(initial) {
        mutableStateListOf<String>().apply {
            initial?.fasilitas?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.forEach { add(it) }
        }
    }
    LaunchedEffect(initial) {
        selectedFacilities.forEach { selected ->
            if (facilityOptions.none { it.equals(selected, ignoreCase = true) }) {
                facilityOptions.add(selected)
            }
        }
    }

    var selectedFotoUri by remember(initial) { mutableStateOf<Uri?>(null) }
    var fotoError by remember { mutableStateOf<String?>(null) }
    val fotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedFotoUri = uri
        fotoError = null
    }
    val previewBitmap = remember(selectedFotoUri) {
        selectedFotoUri?.let { uri ->
            runCatching {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    var expandedTipe by remember { mutableStateOf(false) }
    var showAddFacilityInput by remember { mutableStateOf(false) }
    var newFacilityName by remember { mutableStateOf("") }
    var facilityError by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FormBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bar Kembali + Judul
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = FormNavy
                )
            }
            Text(
                text = if (isEdit) "Edit Kamar ${initial?.nomorKamar}" else "Tambah Kamar Baru",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FormNavy
            )
        }

        // Segmented Indicator: Tambah Baru | Edit Kamar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFE8EDF5)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (!isEdit) FormBlue else Color.Transparent
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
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
                    color = if (isEdit) FormBlue else Color.Transparent
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Edit Kamar",
                            color = if (isEdit) Color.White else Color(0xFF475569),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Card Form Utama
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
                // Nomor Kamar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Nomor Kamar *",
                        color = FormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedTextField(
                        value = nomor,
                        onValueChange = {
                            nomor = it.uppercase().take(20)
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Contoh: A-04") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = kamarFormFieldColors()
                    )
                    Text(
                        text = "Harus unik dan tidak boleh sama dengan kamar lain.",
                        color = Color(0xFF64748B),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                // Tipe Kamar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tipe Kamar *",
                        color = FormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedTipe = !expandedTipe },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (expandedTipe) FormBlue else Color(0xFFD8E0EC)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tipe.ifBlank { "Pilih tipe kamar" },
                                    modifier = Modifier.weight(1f),
                                    color = if (tipe.isBlank()) Color.Gray else FormNavy,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Pilih tipe kamar",
                                    tint = FormBlue
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = expandedTipe,
                            onDismissRequest = { expandedTipe = false },
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .background(Color.White)
                        ) {
                            tipeOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option,
                                            color = FormNavy,
                                            fontWeight = if (tipe == option) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        tipe = option
                                        expandedTipe = false
                                        validationError = null
                                    },
                                    trailingIcon = {
                                        if (tipe == option) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FormBlue)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Harga per Bulan
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Harga per Bulan (Rp) *",
                        color = FormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedTextField(
                        value = harga,
                        onValueChange = {
                            if (it.all { c -> c.isDigit() }) {
                                harga = it
                                validationError = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("1250000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = kamarFormFieldColors()
                    )
                    Text(
                        text = "Masukkan nominal angka lebih dari 0.",
                        color = Color(0xFF64748B),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                // Fasilitas Kamar (Chips)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fasilitas Kamar *",
                            color = FormNavy,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        TextButton(
                            onClick = {
                                showAddFacilityInput = !showAddFacilityInput
                                newFacilityName = ""
                                facilityError = null
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                if (showAddFacilityInput) Icons.Rounded.Close else Icons.Rounded.Add,
                                contentDescription = null,
                                tint = FormBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (showAddFacilityInput) "Tutup" else "Tambah",
                                color = FormBlue,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        facilityOptions.forEach { facility ->
                            val checked = selectedFacilities.any { it.equals(facility, ignoreCase = true) }
                            FilterChip(
                                selected = checked,
                                onClick = {
                                    if (checked) selectedFacilities.removeAll { it.equals(facility, ignoreCase = true) }
                                    else selectedFacilities.add(facility)
                                },
                                label = { Text(facility) },
                                leadingIcon = {
                                    if (checked) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = FormBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFE0E7FF),
                                    selectedLabelColor = FormNavy,
                                    containerColor = FormBackground,
                                    labelColor = FormNavy
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = checked,
                                    borderColor = Color(0xFFD8E0EC),
                                    selectedBorderColor = FormBlue
                                )
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showAddFacilityInput,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newFacilityName,
                                onValueChange = {
                                    newFacilityName = it.take(50)
                                    facilityError = null
                                },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Nama fasilitas baru...") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = kamarFormFieldColors()
                            )
                            Button(
                                onClick = {
                                    val name = newFacilityName.trim()
                                    when {
                                        name.isBlank() -> facilityError = "Wajib diisi."
                                        facilityOptions.any { it.equals(name, ignoreCase = true) } ->
                                            facilityError = "Sudah ada."
                                        else -> {
                                            facilityOptions.add(name)
                                            selectedFacilities.add(name)
                                            newFacilityName = ""
                                            facilityError = null
                                            showAddFacilityInput = false
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FormBlue)
                            ) {
                                Text("Tambah")
                            }
                        }
                    }
                    if (facilityError != null) {
                        Text(facilityError.orEmpty(), color = FormDanger, style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Status Kamar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Status Kamar",
                        color = FormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Kosong", "Nonaktif").forEach { item ->
                            FilterChip(
                                selected = status == item,
                                onClick = { status = item },
                                label = { Text(item) },
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FormBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = FormBackground,
                                    labelColor = FormNavy
                                )
                            )
                        }
                    }
                }

                // Foto Kamar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Foto Kamar (Opsional)",
                        color = FormNavy,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { fotoPicker.launch("image/*") },
                        shape = RoundedCornerShape(16.dp),
                        color = FormBackground,
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                    ) {
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap,
                                contentDescription = "Preview foto kamar",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = FormBlue,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "Pilih Foto Kamar",
                                    color = FormBlue,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "JPG atau PNG, maksimal 2 MB",
                                    color = Color(0xFF64748B),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    if (selectedFotoUri != null) {
                        TextButton(
                            onClick = { selectedFotoUri = null; fotoError = null },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = FormDanger)
                            Spacer(Modifier.width(4.dp))
                            Text("Hapus pilihan foto", color = FormDanger)
                        }
                    }
                    if (fotoError != null) {
                        Text(fotoError.orEmpty(), color = FormDanger, style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (validationError != null) {
                    Text(validationError.orEmpty(), color = FormDanger, style = MaterialTheme.typography.bodySmall)
                }

                // Tombol Batal & Simpan Kamar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFD8E0EC))
                    ) {
                        Text("Batal", color = FormNavy, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val hargaValue = harga.toDoubleOrNull()
                            validationError = when {
                                nomor.isBlank() -> "Nomor kamar wajib diisi."
                                tipe !in tipeOptions -> "Silakan pilih tipe kamar."
                                hargaValue == null -> "Harga kamar harus berupa angka."
                                hargaValue <= 0.0 -> "Harga kamar harus lebih dari Rp0."
                                else -> null
                            }
                            if (validationError == null) {
                                val fotoPart: MultipartBody.Part? = try {
                                    selectedFotoUri?.let { ImageUtils.createImagePart(context, it, "file") }
                                } catch (e: Exception) {
                                    fotoError = e.message ?: "Gagal memproses foto."
                                    null
                                }
                                if (selectedFotoUri != null && fotoPart == null) return@Button
                                onSubmit(
                                    KamarRequest(
                                        nomorKamar = nomor.trim().uppercase(),
                                        tipe = tipe,
                                        hargaPerBulan = hargaValue!!,
                                        fasilitas = selectedFacilities
                                            .distinctBy { it.lowercase() }
                                            .joinToString(", ")
                                            .ifBlank { null },
                                        status = status,
                                        fotoPath = initial?.fotoPath
                                    ),
                                    fotoPart
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FormBlue)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Simpan Kamar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun kamarFormFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FormBlue,
    unfocusedBorderColor = Color(0xFFD8E0EC),
    focusedLabelColor = FormBlue,
    cursorColor = FormBlue,
    focusedTextColor = FormNavy,
    unfocusedTextColor = FormNavy,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)