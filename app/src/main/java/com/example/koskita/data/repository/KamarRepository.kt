package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.parseErrorMessage
import com.example.koskita.data.remote.dto.KamarRequest
import com.example.koskita.data.remote.dto.KamarResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KamarRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getKamar(search: String? = null): Result<List<KamarResponse>> = runCatching {
        val response = apiService.getKamar(search)
        if (response.isSuccessful) response.body() ?: emptyList()
        else throw Exception("Gagal mengambil data kamar")
    }

    suspend fun createKamar(request: KamarRequest): Result<KamarResponse> = runCatching {
        val response = apiService.createKamar(request)
        if (response.isSuccessful) {
            response.body() ?: throw Exception("Response kosong")
        } else {
            throw Exception(parseErrorMessage(response.errorBody()?.string(), "Gagal menambah kamar (${response.code()})"))
        }
    }

    suspend fun updateKamar(id: Int, request: KamarRequest): Result<KamarResponse> = runCatching {
        val response = apiService.updateKamar(id, request)
        if (response.isSuccessful) {
            response.body() ?: throw Exception("Response kosong")
        } else {
            throw Exception(parseErrorMessage(response.errorBody()?.string(), "Gagal mengupdate kamar (${response.code()})"))
        }
    }

    suspend fun deleteKamar(id: Int): Result<Unit> = runCatching {
        val response = apiService.deleteKamar(id)
        if (!response.isSuccessful) {
            throw Exception(parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus kamar (${response.code()})"))
        }
    }
}