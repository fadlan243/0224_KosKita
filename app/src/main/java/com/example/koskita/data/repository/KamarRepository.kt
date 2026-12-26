package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.parseErrorMessage
import com.example.koskita.data.remote.dto.FasilitasRequest
import com.example.koskita.data.remote.dto.FasilitasResponse
import com.example.koskita.data.remote.dto.KamarRequest
import com.example.koskita.data.remote.dto.KamarResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KamarRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getKamar(
        search: String? = null
    ): Result<List<KamarResponse>> = runCatching {
        val response = apiService.getKamar(search)

        if (response.isSuccessful) {
            response.body() ?: emptyList()
        } else {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal mengambil data kamar (${response.code()})"
                )
            )
        }
    }

    suspend fun createKamar(
        request: KamarRequest
    ): Result<KamarResponse> = runCatching {
        val response = apiService.createKamar(request)

        if (response.isSuccessful) {
            response.body() ?: throw Exception("Response kamar kosong.")
        } else {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menambah kamar (${response.code()})"
                )
            )
        }
    }

    suspend fun updateKamar(
        id: Int,
        request: KamarRequest
    ): Result<KamarResponse> = runCatching {
        val response = apiService.updateKamar(id, request)

        if (response.isSuccessful) {
            response.body() ?: throw Exception("Response kamar kosong.")
        } else {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal mengubah kamar (${response.code()})"
                )
            )
        }
    }

    suspend fun deleteKamar(id: Int): Result<Unit> = runCatching {
        val response = apiService.deleteKamar(id)

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menghapus kamar (${response.code()})"
                )
            )
        }
    }

    suspend fun getFasilitas(): Result<List<FasilitasResponse>> =
        runCatching {
            val response = apiService.getFasilitas()

            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                throw Exception(
                    parseErrorMessage(
                        response.errorBody()?.string(),
                        "Gagal mengambil daftar fasilitas (${response.code()})"
                    )
                )
            }
        }

    suspend fun createFasilitas(
        namaFasilitas: String
    ): Result<FasilitasResponse> = runCatching {
        val response = apiService.createFasilitas(
            FasilitasRequest(
                namaFasilitas = namaFasilitas.trim()
            )
        )

        if (response.isSuccessful) {
            response.body()
                ?: throw Exception("Response fasilitas kosong.")
        } else {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menambahkan fasilitas (${response.code()})"
                )
            )
        }
    }
}