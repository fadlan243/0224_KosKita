package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class KamarResponse(
    val id: Int,
    val nomorKamar: String,
    val tipe: String,
    val hargaPerBulan: Double,
    val fasilitas: String? = null,
    val status: String, // "Kosong", "Terisi", "Nonaktif"
    val fotoPath: String? = null
)

@Serializable
data class KamarRequest(
    val nomorKamar: String,
    val tipe: String,
    val hargaPerBulan: Double,
    val fasilitas: String? = null,
    val status: String = "Kosong",
    val fotoPath: String? = null
)