package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PembayaranResponse(
    val id: Int,
    val penghuniId: Int,
    val namaPenghuni: String,
    val nomorKamar: String,
    val bulan: Int,
    val tahun: Int,
    val jumlah: Double,
    val tanggalBayar: String? = null,
    val status: String,
    val buktiPath: String? = null,
    val alasanPenolakan: String? = null
)

@Serializable
data class GenerateTagihanRequest(
    val bulan: Int,
    val tahun: Int
)

@Serializable
data class VerifyRequest(
    val approve: Boolean,
    val alasanPenolakan: String? = null
)

@Serializable
data class UpdatePembayaranRequest(
    val bulan: Int,
    val tahun: Int,
    val jumlah: Double
)

@Serializable
data class CreatePembayaranRequest(
    val penghuniId: Int,
    val bulan: Int,
    val tahun: Int,
    val jumlah: Double
)