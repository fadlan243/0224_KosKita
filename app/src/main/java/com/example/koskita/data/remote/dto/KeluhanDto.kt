package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class KeluhanResponse(
    val id: Int,
    val userId: String = "",
    val penghuniId: Int = 0,
    val namaPenghuni: String = "",
    val judul: String,
    val isi: String,
    val status: String = "Baru", // "Baru", "Diproses", "Selesai"
    val tanggapan: String? = null,
    val createdAt: String = ""
)

@Serializable
data class KeluhanRequest(
    val judul: String,
    val isi: String
)

@Serializable
data class TanggapanRequest(
    val tanggapan: String,
    val status: String // "Diproses" / "Selesai"
)