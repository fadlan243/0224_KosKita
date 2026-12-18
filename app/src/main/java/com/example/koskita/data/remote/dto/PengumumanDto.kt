package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PengumumanResponse(
    val id: Int,
    val judul: String,
    val isi: String,
    val createdAt: String,
    val createdBy: Int,
    val namaPembuat: String
)

@Serializable
data class PengumumanRequest(
    val judul: String,
    val isi: String
)