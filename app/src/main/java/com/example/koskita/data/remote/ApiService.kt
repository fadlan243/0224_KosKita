package com.example.koskita.data.remote

import com.example.koskita.data.remote.dto.AuthResponse
import com.example.koskita.data.remote.dto.LoginRequest
import com.example.koskita.data.remote.dto.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
}