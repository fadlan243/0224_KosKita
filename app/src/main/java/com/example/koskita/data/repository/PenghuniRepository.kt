package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.PenghuniRequest
import com.example.koskita.data.remote.dto.PenghuniResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PenghuniRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getPenghuni(): Result<List<PenghuniResponse>> = runCatching {
        val response = apiService.getPenghuni()
        if (response.isSuccessful) {
            response.body() ?: emptyList()
        } else {
            throw Exception("Gagal mengambil data: ${response.code()}")
        }
    }

    suspend fun createPenghuni(request: PenghuniRequest): Result<Unit> = runCatching {
        val response = apiService.createPenghuni(request)
        if (!response.isSuccessful) {
            // Ambil pesan error dari response body jika ada
            val errorMsg = response.errorBody()?.string() ?: "Gagal menambah penghuni"
            throw Exception(errorMsg)
        }
    }

    suspend fun deletePenghuni(id: Int): Result<Unit> = runCatching {
        val response = apiService.deletePenghuni(id)
        if (!response.isSuccessful) throw Exception("Gagal mengeluarkan penghuni")
    }
}