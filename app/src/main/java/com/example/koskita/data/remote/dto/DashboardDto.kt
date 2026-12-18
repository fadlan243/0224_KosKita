package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class DashboardOwnerResponse(
    val totalKamar: Int,
    val terisi: Int,
    val kosong: Int,
    val belum: Int,
    val menunggu: Int,
    val keluhanBaru: Int,
    val penghuniAktif: Int
)

@Serializable
data class DashboardPenghuniResponse(
    val adaKamar: Boolean,
    val kamar: KamarInfo? = null,
    val tagihanBulanIni: TagihanInfo? = null
)

@Serializable
data class KamarInfo(
    val id: Int,
    val nomorKamar: String,
    val tipe: String,
    val hargaPerBulan: Double,
    val fasilitas: String? = null
)

@Serializable
data class TagihanInfo(
    val id: Int,
    val bulan: Int,
    val tahun: Int,
    val jumlah: Double,
    val status: String
)