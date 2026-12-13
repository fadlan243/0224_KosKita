package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.GenerateTagihanRequest
import com.example.koskita.data.remote.dto.PembayaranResponse
import com.example.koskita.data.remote.dto.VerifyRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PembayaranRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getPembayaran(): Result<List<PembayaranResponse>> = runCatching {
        val response = apiService.getPembayaran()
        if (response.isSuccessful) response.body() ?: emptyList()
        else throw Exception("Gagal mengambil data pembayaran")
    }

    suspend fun generateTagihan(bulan: Int, tahun: Int): Result<Unit> = runCatching {
        val response = apiService.generateTagihan(GenerateTagihanRequest(bulan, tahun))
        if (!response.isSuccessful) throw Exception("Gagal generate tagihan")
    }

    suspend fun uploadBukti(id: Int, fileBytes: ByteArray): Result<Unit> = runCatching {
        val requestFile = fileBytes.toRequestBody("image/jpeg".toMediaType())
        val body = MultipartBody.Part.createFormData("file", "bukti.jpg", requestFile)
        val response = apiService.uploadBukti(id, body)
        if (!response.isSuccessful) throw Exception("Gagal upload bukti")
    }

    suspend fun verifyPembayaran(id: Int, approve: Boolean): Result<Unit> = runCatching {
        val response = apiService.verifyPembayaran(id, VerifyRequest(approve))
        if (!response.isSuccessful) throw Exception("Gagal verifikasi")
    }
}