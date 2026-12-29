
package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.CreatePembayaranRequest
import com.example.koskita.data.remote.parseErrorMessage
import com.example.koskita.data.remote.dto.GenerateTagihanRequest
import com.example.koskita.data.remote.dto.PembayaranResponse
import com.example.koskita.data.remote.dto.UpdatePembayaranRequest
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

    suspend fun searchPembayaran(
        nama: String? = null,
        bulan: Int? = null,
        tahun: Int? = null,
        status: String? = null
    ): Result<List<PembayaranResponse>> =
        runCatching {
            val response = apiService.searchPembayaran(
                nama = nama?.takeIf { it.isNotBlank() },
                bulan = bulan,
                tahun = tahun,
                status = status?.takeIf {
                    it.isNotBlank() && it != "Semua"
                }
            )

            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                throw Exception(
                    parseErrorMessage(
                        response.errorBody()?.string(),
                        "Gagal mencari pembayaran (${response.code()})"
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

    suspend fun updatePembayaran(
        id: Int,
        bulan: Int,
        tahun: Int,
        jumlah: Double
    ): Result<Unit> = runCatching {
        val response = apiService.updatePembayaran(
            id = id,
            request = UpdatePembayaranRequest(
                bulan = bulan,
                tahun = tahun,
                jumlah = jumlah
            )
        )

        if (!response.isSuccessful) {
            throw Exception(
                parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal mengubah tagihan (${response.code()})"
                )
            )
        }
    }

    suspend fun createPembayaran(
        penghuniId: Int,
        bulan: Int,
        tahun: Int,
        jumlah: Double
    ): Result<Unit> = runCatching {
        val response = apiService.createPembayaran(
            CreatePembayaranRequest(
                penghuniId = penghuniId,
                bulan = bulan,
                tahun = tahun,
                jumlah = jumlah
            )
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
}
