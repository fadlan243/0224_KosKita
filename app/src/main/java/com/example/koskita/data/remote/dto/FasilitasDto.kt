package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class FasilitasResponse(
    val id: Int,
    val namaFasilitas: String
)

@Serializable
data class FasilitasRequest(
    val namaFasilitas: String
)