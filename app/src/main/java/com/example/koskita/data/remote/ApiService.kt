package com.example.koskita.data.remote

import com.example.koskita.data.remote.dto.AuthResponse
import com.example.koskita.data.remote.dto.LoginRequest
import com.example.koskita.data.remote.dto.PenghuniRequest
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    // Penghuni
    @GET("api/penghuni")
    suspend fun getPenghuni(
        @Query("search") search: String? = null
    ): Response<List<PenghuniResponse>>

    @POST("api/penghuni")
    suspend fun createPenghuni(
        @Body request: PenghuniRequest
    ): Response<Unit> // Response backend hanya mengembalikan {message, id}

    @DELETE("api/penghuni/{id}")
    suspend fun deletePenghuni(
        @Path("id") id: Int
    ): Response<Unit>
}