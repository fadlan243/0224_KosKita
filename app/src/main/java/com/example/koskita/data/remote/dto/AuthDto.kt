package com.example.koskita.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val role: String = "Penghuni"
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val role: String,
    val userId: Int,
    val nama: String
)