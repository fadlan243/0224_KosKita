
package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.parseErrorMessage
import com.example.koskita.data.remote.dto.PenghuniRequest
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.PindahKamarRequest
import com.example.koskita.data.remote.dto.TandaiKeluarRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PenghuniRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getPenghuni(
        search: String? = null
    ): Result<List<PenghuniResponse>> = runCatching {
        val response = apiService.getPenghuni(search)

        if (response.isSuccessful) {
            response.body() ?: emptyList()
        } else {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal mengambil data penghuni (${response.code()})"
                )
            )
        }
    }

    suspend fun createPenghuni(
        request: PenghuniRequest
    ): Result<Unit> = runCatching {
        val response = apiService.createPenghuni(request)

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menambahkan penghuni (${response.code()})"
                )
            )
        }
    }

    suspend fun deletePenghuni(
        id: Int
    ): Result<Unit> = runCatching {
        val response = apiService.deletePenghuni(id)

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menghapus data penghuni (${response.code()})"
                )
            )
        }
    }

    suspend fun tandaiKeluar(
        id: Int,
        request: TandaiKeluarRequest
    ): Result<Unit> = runCatching {
        val response = apiService.tandaiKeluar(id, request)

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menandai penghuni keluar"
                )
            )
        }
    }

    suspend fun pindahKamar(
        id: Int,
        request: PindahKamarRequest
    ): Result<Unit> = runCatching {
        val response = apiService.pindahKamar(id, request)

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal memindahkan penghuni (${response.code()})"
                )
            )
        }
    }
}
