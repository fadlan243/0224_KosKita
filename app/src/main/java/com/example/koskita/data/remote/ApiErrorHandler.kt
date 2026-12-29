
package com.example.koskita.data.remote

import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ApiException(
    message: String,
    val statusCode: Int? = null
) : Exception(message)

object ApiErrorHandler {

    fun <T> handleResponse(
        response: Response<T>,
        fallbackMessage: String
    ): T {
        if (response.isSuccessful) {
            return response.body()
                ?: throw ApiException(
                    "Respons dari server kosong.",
                    response.code()
                )
        }

        val errorBody = response.errorBody()?.string()

        val message = errorBody
            ?.takeIf { it.isNotBlank() }
            ?.let { parseErrorMessage(it, fallbackMessage) }
            ?: getStatusMessage(response.code(), fallbackMessage)

        throw ApiException(message, response.code())
    }

    fun handleUnitResponse(
        response: Response<*>,
        fallbackMessage: String
    ) {
        if (response.isSuccessful) return

        val errorBody = response.errorBody()?.string()

        val message = errorBody
            ?.takeIf { it.isNotBlank() }
            ?.let { parseErrorMessage(it, fallbackMessage) }
            ?: getStatusMessage(response.code(), fallbackMessage)

        throw ApiException(message, response.code())
    }

    private fun getStatusMessage(
        code: Int,
        fallbackMessage: String
    ): String {
        return when (code) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang dimasukkan."
            401 -> "Sesi login tidak valid atau telah berakhir."
            403 -> "Kamu tidak memiliki izin untuk melakukan tindakan ini."
            404 -> "Data atau halaman yang diminta tidak ditemukan."
            409 -> "Data bertentangan dengan data yang sudah ada."
            422 -> "Data tidak dapat diproses oleh server."
            in 500..599 -> "Terjadi kesalahan pada server. Silakan coba lagi."
            else -> fallbackMessage
        }
    }

    fun mapException(exception: Exception): Exception {
        if (exception is CancellationException) {
            throw exception
        }

        return when (exception) {
            is ApiException -> exception

            is SocketTimeoutException ->
                ApiException(
                    "Koneksi ke server terlalu lama. Silakan coba lagi."
                )

            is UnknownHostException ->
                ApiException(
                    "Tidak dapat terhubung ke server. Periksa koneksi internet."
                )

            is IOException ->
                ApiException(
                    "Terjadi gangguan koneksi. Periksa jaringan internet kamu."
                )

            else -> exception
        }
    }
}

suspend fun <T> safeApiCall(
    apiCall: suspend () -> T
): Result<T> {
    return try {
        Result.success(apiCall())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(
            ApiErrorHandler.mapException(exception)
        )
    }
}
