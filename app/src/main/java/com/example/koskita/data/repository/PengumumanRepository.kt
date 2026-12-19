package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.PengumumanRequest
import com.example.koskita.data.remote.dto.PengumumanResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PengumumanRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getPengumuman(search: String? = null): Result<List<PengumumanResponse>> = runCatching {
        val response = apiService.getPengumuman(search)
        if (response.isSuccessful) response.body() ?: emptyList()
        else throw Exception("Gagal mengambil data pengumuman")
    }

    suspend fun createPengumuman(request: PengumumanRequest): Result<Unit> = runCatching {
        val response = apiService.createPengumuman(request)
        if (!response.isSuccessful) throw Exception("Gagal membuat pengumuman")
    }

    suspend fun updatePengumuman(id: Int, request: PengumumanRequest): Result<Unit> = runCatching {
        val response = apiService.updatePengumuman(id, request)
        if (!response.isSuccessful) throw Exception("Gagal memperbarui pengumuman")
    }

    suspend fun deletePengumuman(id: Int): Result<Unit> = runCatching {
        val response = apiService.deletePengumuman(id)
        if (!response.isSuccessful) throw Exception("Gagal menghapus pengumuman")
    }
}