package com.example.koskita.data.repository

import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.PenghuniResponse
import javax.inject.Inject
import javax.inject.Singleton

data class ProfilData(
    val nama: String,
    val role: String,
    val email: String = "",
    val noHp: String = "",
    val nomorKamar: String = "",
    val status: String = "",
    val daftarPenghuni: List<PenghuniResponse> = emptyList()
)

@Singleton
class ProfilRepository @Inject constructor(
    private val apiService: ApiService
) {

    suspend fun getProfil(
        role: String,
        nama: String,
        userId: Int
    ): ProfilData {

        return if (role.equals("Pemilik", ignoreCase = true)) {
            getProfilPemilik(nama, userId)
        } else {
            getProfilPenghuni(nama, userId)
        }
    }

    private suspend fun getProfilPemilik(
        nama: String,
        userId: Int
    ): ProfilData {

        // Mengambil seluruh data Penghuni
        val penghuniResponse = apiService.getPenghuni()

        if (!penghuniResponse.isSuccessful) {
            throw Exception(
                penghuniResponse.errorBody()?.string()
                    ?: "Gagal mengambil daftar Penghuni"
            )
        }

        val daftarPenghuni = penghuniResponse.body()
            ?: emptyList()

        // Mengambil email akun Pemilik
        // Jika endpoint Users gagal, profil tetap dapat ditampilkan.
        val email = try {
            val userResponse = apiService.getUsers(role = "Pemilik")

            if (userResponse.isSuccessful) {
                userResponse.body()
                    ?.firstOrNull { it.id == userId }
                    ?.email
                    .orEmpty()
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }

        return ProfilData(
            nama = nama,
            role = "Pemilik",
            email = email,
            daftarPenghuni = daftarPenghuni
        )
    }

    private suspend fun getProfilPenghuni(
        nama: String,
        userId: Int
    ): ProfilData {

        val response = apiService.getPenghuni()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Gagal mengambil data profil Penghuni"
            )
        }

        val daftarPenghuni = response.body()
            ?: emptyList()

        // Cocokkan data Penghuni dengan user yang sedang login.
        val penghuni = daftarPenghuni.firstOrNull {
            it.userId == userId
        } ?: throw Exception(
            "Data Penghuni untuk akun ini tidak ditemukan."
        )

        val kamar = if (
            penghuni.status.equals("Keluar", ignoreCase = true) ||
            penghuni.tanggalKeluar != null
        ) {
            "-"
        } else {
            penghuni.nomorKamar
        }

        return ProfilData(
            nama = penghuni.namaLengkap.ifBlank { nama },
            role = "Penghuni",
            email = penghuni.email,
            noHp = penghuni.noHp,
            nomorKamar = kamar,
            status = penghuni.status
        )
    }
}