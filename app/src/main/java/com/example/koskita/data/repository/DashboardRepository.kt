package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.DashboardOwnerResponse
import com.example.koskita.data.remote.dto.DashboardPenghuniResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getDashboardOwner(): Result<DashboardOwnerResponse> = runCatching {
        val response = apiService.getDashboardOwner()
        if (response.isSuccessful) response.body() ?: throw Exception("Response kosong")
        else throw Exception("Gagal mengambil dashboard owner")
    }

    suspend fun getDashboardPenghuni(): Result<DashboardPenghuniResponse> = runCatching {
        val response = apiService.getDashboardPenghuni()
        if (response.isSuccessful) response.body() ?: throw Exception("Response kosong")
        else throw Exception("Gagal mengambil dashboard penghuni")
    }
}