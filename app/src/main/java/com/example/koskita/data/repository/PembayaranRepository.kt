package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.parseErrorMessage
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

    suspend fun getPembayaran(): Result<List<PembayaranResponse>> =
        runCatching {
            val response = apiService.getPembayaran()

            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                throw Exception(
                    parseErrorMessage(
                        response.errorBody()?.string(),
                        "Gagal mengambil data pembayaran (${response.code()})"
                    )
                )
            }
        }

    suspend fun generateTagihan(
        bulan: Int,
        tahun: Int
    ): Result<Unit> = runCatching {
        val response = apiService.generateTagihan(
            GenerateTagihanRequest(bulan, tahun)
        )

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal membuat tagihan (${response.code()})"
                )
            )
        }
    }

    suspend fun uploadBukti(
        id: Int,
        fileBytes: ByteArray,
        mimeType: String
    ): Result<Unit> = runCatching {
        val mime = if (mimeType.startsWith("image/")) {
            mimeType
        } else {
            "image/jpeg"
        }

        val ext = if (mime.contains("png")) "png" else "jpg"

        val requestFile = fileBytes.toRequestBody(
            mime.toMediaType()
        )

        val body = MultipartBody.Part.createFormData(
            "file",
            "bukti.$ext",
            requestFile
        )

        val response = apiService.uploadBukti(id, body)

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal upload bukti (${response.code()})"
                )
            )
        }
    }

    suspend fun verifyPembayaran(
        id: Int,
        approve: Boolean,
        alasanPenolakan: String? = null
    ): Result<Unit> = runCatching {
        val response = apiService.verifyPembayaran(
            id,
            VerifyRequest(
                approve = approve,
                alasanPenolakan = alasanPenolakan
            )
        )

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal memproses pembayaran (${response.code()})"
                )
            )
        }
    }

    suspend fun deletePembayaran(
        id: Int
    ): Result<Unit> = runCatching {
        val response = apiService.deletePembayaran(id)

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menghapus tagihan (${response.code()})"
                )
            )
        }
    }
}