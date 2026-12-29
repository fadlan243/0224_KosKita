package com.example.koskita.data.remote

import com.example.koskita.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*
import com.example.koskita.data.remote.dto.RefreshTokenRequest
import kotlinx.serialization.json.JsonElement

interface ApiService {
    // ===== AUTH =====
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<AuthResponse>

    // ===== KAMAR =====
    @GET("api/kamar")
    suspend fun getKamar(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<List<KamarResponse>>

    @POST("api/kamar")
    suspend fun createKamar(@Body request: KamarRequest): Response<KamarResponse>

    @PUT("api/kamar/{id}")
    suspend fun updateKamar(@Path("id") id: Int, @Body request: KamarRequest): Response<KamarResponse>

    @DELETE("api/kamar/{id}")
    suspend fun deleteKamar(@Path("id") id: Int): Response<Unit>

    @Multipart
    @POST("api/kamar/{id}/foto")
    suspend fun uploadFotoKamar(
        @Path("id") id: Int,
        @Part file: MultipartBody.Part
    ): Response<JsonElement>

    // ===== PENGHUNI =====
    @GET("api/penghuni")
    suspend fun getPenghuni(@Query("search") search: String? = null): Response<List<PenghuniResponse>>

    @POST("api/penghuni")
    suspend fun createPenghuni(@Body request: PenghuniRequest): Response<Unit>

    @PUT("api/penghuni/{id}")
    suspend fun updatePenghuni(@Path("id") id: Int, @Body request: EditPenghuniRequest): Response<Unit>

    @PATCH("api/penghuni/{id}/pindah")
    suspend fun pindahKamar(@Path("id") id: Int, @Body request: PindahKamarRequest): Response<Unit>

    @PATCH("api/penghuni/{id}/keluar")
    suspend fun tandaiKeluar(@Path("id") id: Int, @Body request: TandaiKeluarRequest): Response<Unit>

    @DELETE("api/penghuni/{id}")
    suspend fun deletePenghuni(@Path("id") id: Int): Response<Unit>

    // ===== PEMBAYARAN =====
    @GET("api/pembayaran")
    suspend fun getPembayaran(
        @Query("bulan") bulan: Int? = null,
        @Query("tahun") tahun: Int? = null
    ): Response<List<PembayaranResponse>>

    @GET("api/pembayaran/search")
    suspend fun searchPembayaran(
        @Query("nama") nama: String? = null,
        @Query("bulan") bulan: Int? = null,
        @Query("tahun") tahun: Int? = null,
        @Query("status") status: String? = null
    ): Response<List<PembayaranResponse>>

    @POST("api/pembayaran/generate")
    suspend fun generateTagihan(@Body request: GenerateTagihanRequest): Response<Unit>

    @PUT("api/pembayaran/{id}")
    suspend fun updatePembayaran(@Path("id") id: Int, @Body request: UpdatePembayaranRequest): Response<Unit>

    @DELETE("api/pembayaran/{id}")
    suspend fun deletePembayaran(
        @Path("id") id: Int
    ): Response<Unit>

    @Multipart
    @POST("api/pembayaran/{id}/bukti")
    suspend fun uploadBukti(@Path("id") id: Int, @Part file: MultipartBody.Part): Response<Unit>

    @PATCH("api/pembayaran/{id}/verify")
    suspend fun verifyPembayaran(@Path("id") id: Int, @Body request: VerifyRequest): Response<Unit>

    @POST("api/pembayaran")
    suspend fun createPembayaran(
        @Body request: CreatePembayaranRequest
    ): Response<Unit>

    // ===== KELUHAN =====
    @GET("api/keluhan")
    suspend fun getKeluhan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<List<KeluhanResponse>>

    @POST("api/keluhan")
    suspend fun createKeluhan(@Body request: KeluhanRequest): Response<Unit>

    @PUT("api/keluhan/{id}")
    suspend fun updateKeluhan(@Path("id") id: Int, @Body request: KeluhanRequest): Response<Unit>

    @PATCH("api/keluhan/{id}/tanggapi")
    suspend fun tanggapiKeluhan(@Path("id") id: Int, @Body request: TanggapanRequest): Response<Unit>

    @DELETE("api/keluhan/{id}")
    suspend fun deleteKeluhan(@Path("id") id: Int): Response<Unit>

    // ===== PENGUMUMAN =====
    @GET("api/pengumuman")
    suspend fun getPengumuman(@Query("search") search: String? = null): Response<List<PengumumanResponse>>

    @POST("api/pengumuman")
    suspend fun createPengumuman(@Body request: PengumumanRequest): Response<Unit>

    @PUT("api/pengumuman/{id}")
    suspend fun updatePengumuman(@Path("id") id: Int, @Body request: PengumumanRequest): Response<Unit>

    @DELETE("api/pengumuman/{id}")
    suspend fun deletePengumuman(@Path("id") id: Int): Response<Unit>

    // ===== DASHBOARD =====
    @GET("api/dashboard/owner")
    suspend fun getDashboardOwner(): Response<DashboardOwnerResponse>

    @GET("api/dashboard/penghuni")
    suspend fun getDashboardPenghuni(): Response<DashboardPenghuniResponse>

    // ===== USERS =====
    @GET("api/users")
    suspend fun getUsers(
        @Query("role") role: String? = null,
        @Query("belumMenempati") belumMenempati: Boolean? = null
    ): Response<List<UserResponse>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<Unit>

}