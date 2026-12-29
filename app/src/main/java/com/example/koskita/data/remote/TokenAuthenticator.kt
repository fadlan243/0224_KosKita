package com.example.koskita.data.remote

import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.dto.AuthResponse
import com.example.koskita.data.remote.dto.RefreshTokenRequest
import com.example.koskita.di.AppModule
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val json: Json
) : Authenticator {

    private val refreshClient = OkHttpClient.Builder()
        .build()

    private val jsonMediaType =
        "application/json".toMediaType()

    @Synchronized
    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {

        // Batasi percobaan agar tidak terjadi loop.
        if (responseCount(response) >= 2) {
            return null
        }

        val failedToken = response.request
            .header("Authorization")
            ?.removePrefix("Bearer ")
            ?: return null

        val currentToken = runBlocking {
            tokenManager.getAccessToken()
        }

        // Jika request lain sudah memperbarui token,
        // gunakan token terbaru tanpa refresh ulang.
        if (
            currentToken != null &&
            currentToken != failedToken
        ) {
            return response.request.newBuilder()
                .header(
                    "Authorization",
                    "Bearer $currentToken"
                )
                .build()
        }

        val refreshToken = runBlocking {
            tokenManager.getRefreshToken()
        }

        if (refreshToken.isNullOrBlank()) {
            runBlocking {
                tokenManager.clear()
            }
            return null
        }

        return try {

            val requestJson = json.encodeToString(
                RefreshTokenRequest(refreshToken)
            )

            val requestBody = requestJson.toRequestBody(
                jsonMediaType
            )

            val refreshRequest = Request.Builder()
                .url(
                    "${AppModule.BASE_URL}api/auth/refresh"
                )
                .post(requestBody)
                .build()

            refreshClient.newCall(refreshRequest)
                .execute()
                .use { refreshResponse ->

                    if (!refreshResponse.isSuccessful) {
                        runBlocking {
                            tokenManager.clear()
                        }
                        return null
                    }

                    val responseBody =
                        refreshResponse.body?.string()
                            ?: throw Exception(
                                "Response refresh kosong"
                            )

                    val authResponse =
                        json.decodeFromString<AuthResponse>(
                            responseBody
                        )

                    // Simpan pasangan token terbaru.
                    runBlocking {
                        tokenManager.saveSession(
                            access = authResponse.accessToken,
                            refresh = authResponse.refreshToken,
                            role = authResponse.role,
                            userId = authResponse.userId,
                            nama = authResponse.nama
                        )
                    }

                    // Ulangi request menggunakan access token baru.
                    response.request.newBuilder()
                        .header(
                            "Authorization",
                            "Bearer ${authResponse.accessToken}"
                        )
                        .build()
                }

        } catch (e: Exception) {

            runBlocking {
                tokenManager.clear()
            }

            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse

        while (prior != null) {
            count++
            prior = prior.priorResponse
        }

        return count
    }
}