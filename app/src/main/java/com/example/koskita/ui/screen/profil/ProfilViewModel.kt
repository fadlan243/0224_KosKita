package com.example.koskita.ui.screen.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.repository.ProfilRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfilUiState(
    val isLoading: Boolean = true,
    val nama: String = "",
    val role: String = "",
    val email: String = "",
    val noHp: String = "",
    val tanggalMasuk: String = "",
    val nomorKamar: String = "",
    val status: String = "",
    val daftarPenghuni: List<PenghuniResponse> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ProfilViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val profilRepository: ProfilRepository,
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    fun loadProfil(roleParameter: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val nama = tokenManager.namaFlow.first().orEmpty()
                val role = tokenManager.roleFlow.first()
                    ?.takeIf { it.isNotBlank() }
                    ?: roleParameter

                val userId = tokenManager.userIdFlow.first()
                    ?.toIntOrNull()
                    ?: throw Exception("ID akun tidak ditemukan. Silakan login kembali.")

                val profil = profilRepository.getProfil(
                    role = role,
                    nama = nama,
                    userId = userId
                )

                val tanggalMasuk = profil.daftarPenghuni
                    .firstOrNull {
                        it.namaLengkap.equals(profil.nama, ignoreCase = true) ||
                                it.email.equals(profil.email, ignoreCase = true)
                    }
                    ?.let { "" } // ganti dengan nama field DTO jika sudah ada
                    .orEmpty()

                _uiState.value = ProfilUiState(
                    isLoading = false,
                    nama = profil.nama,
                    role = profil.role,
                    email = profil.email,
                    noHp = profil.noHp,
                    tanggalMasuk = tanggalMasuk,
                    nomorKamar = profil.nomorKamar,
                    status = profil.status,
                    daftarPenghuni = profil.daftarPenghuni
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Terjadi kesalahan saat mengambil data profil."
                )
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                // REQ-AUTH-12: Cabut Refresh Token di backend sebelum menghapus sesi lokal
                apiService.logout()
            } catch (_: Exception) {
                // Tetap lanjut hapus token lokal meskipun koneksi terputus
            } finally {
                // REQ-AUTH-13: Hapus token autentikasi yang tersimpan secara lokal
                tokenManager.clear()
                onDone()
            }
        }
    }
}