package com.example.koskita.data.remote

import com.example.koskita.data.remote.dto.AuthResponse
import com.example.koskita.data.remote.dto.GenerateTagihanRequest
import com.example.koskita.data.remote.dto.KamarRequest
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.data.remote.dto.LoginRequest
import com.example.koskita.data.remote.dto.PembayaranResponse
import com.example.koskita.data.remote.dto.PenghuniRequest
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.RegisterRequest
import com.example.koskita.data.remote.dto.VerifyRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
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

    // Pembayaran
    @GET("api/pembayaran")
    suspend fun getPembayaran(
        @Query("bulan") bulan: Int? = null,
        @Query("tahun") tahun: Int? = null
    ): Response<List<PembayaranResponse>>

    @POST("api/pembayaran/generate")
    suspend fun generateTagihan(
        @Body request: GenerateTagihanRequest
    ): Response<Unit>

    @Multipart
    @POST("api/pembayaran/{id}/bukti")
    suspend fun uploadBukti(
        @Path("id") id: Int,
        @Part file: MultipartBody.Part
    ): Response<Unit>

    @PATCH("api/pembayaran/{id}/verify")
    suspend fun verifyPembayaran(
        @Path("id") id: Int,
        @Body request: VerifyRequest
    ): Response<Unit>

    // Kamar
    @GET("api/kamar")
    suspend fun getKamar(
        @Query("search") search: String? = null
    ): Response<List<KamarResponse>>

    @POST("api/kamar")
    suspend fun createKamar(
        @Body request: KamarRequest
    ): Response<KamarResponse>

    @PUT("api/kamar/{id}")
    suspend fun updateKamar(
        @Path("id") id: Int,
        @Body request: KamarRequest
    ): Response<KamarResponse>

    @DELETE("api/kamar/{id}")
    suspend fun deleteKamar(
        @Path("id") id: Int
    ): Response<Unit>
}