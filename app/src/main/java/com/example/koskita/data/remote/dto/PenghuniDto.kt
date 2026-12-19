package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PenghuniResponse(
    val id: Int,
    val userId: Int,
    val kamarId: Int,
    val namaLengkap: String,
    val noHp: String,
    val tanggalMasuk: String,
    val tanggalKeluar: String? = null,
    val status: String,
    val nomorKamar: String,
    val email: String
)

@Serializable
data class PenghuniRequest(
    val kamarId: Int,
    val namaLengkap: String,
    val noHp: String,
    val email: String,
    val password: String,
    val tanggalMasuk: String
)

@Serializable
data class EditPenghuniRequest(
    val namaLengkap: String? = null,
    val noHp: String? = null
)

@Serializable
data class PindahKamarRequest(val kamarId: Int)

@Serializable
data class TandaiKeluarRequest(val tanggalKeluar: String? = null)