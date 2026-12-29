package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.KeluhanRequest
import com.example.koskita.data.remote.dto.KeluhanResponse
import com.example.koskita.data.remote.dto.TanggapanRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KeluhanRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getKeluhan(
        search: String? = null,
        status: String? = null
    ): Result<List<KeluhanResponse>> = runCatching {
        val response = apiService.getKeluhan(search, status)

        if (response.isSuccessful) {
            response.body() ?: emptyList()
        } else {
            throw Exception("Gagal mengambil data keluhan")
        }
    }

    suspend fun createKeluhan(
        request: KeluhanRequest
    ): Result<Unit> = runCatching {
        val response = apiService.createKeluhan(request)

        if (!response.isSuccessful) {
            throw Exception("Gagal mengirim keluhan")
        }
    }

    suspend fun updateKeluhan(
        id: Int,
        request: KeluhanRequest
    ): Result<Unit> = runCatching {
        val response = apiService.updateKeluhan(id, request)

        if (!response.isSuccessful) {
            throw Exception("Gagal memperbarui keluhan")
        }
    }

    suspend fun tanggapiKeluhan(
        id: Int,
        request: TanggapanRequest
    ): Result<Unit> = runCatching {
        val response = apiService.tanggapiKeluhan(id, request)

        if (!response.isSuccessful) {
            throw Exception("Gagal menyimpan tanggapan")
        }
    }

    suspend fun deleteKeluhan(
        id: Int
    ): Result<Unit> = runCatching {
        val response = apiService.deleteKeluhan(id)

        if (!response.isSuccessful) {
            throw Exception("Gagal menghapus keluhan")
        }
    }
}