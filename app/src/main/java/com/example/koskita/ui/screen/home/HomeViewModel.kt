package com.example.koskita.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.dto.DashboardOwnerResponse
import com.example.koskita.data.remote.dto.DashboardPenghuniResponse
import com.example.koskita.data.remote.dto.PengumumanResponse
import com.example.koskita.data.repository.DashboardRepository
import com.example.koskita.data.repository.PembayaranRepository
import com.example.koskita.data.repository.PengumumanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val ownerDashboard: DashboardOwnerResponse? = null,
    val penghuniDashboard: DashboardPenghuniResponse? = null,
    val pengumuman: List<PengumumanResponse> = emptyList(),
    val pembayaranLunas: Int = 0
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val dashboardRepo: DashboardRepository,
    private val pengumumanRepo: PengumumanRepository,
    private val pembayaranRepo: PembayaranRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val role = tokenManager.roleFlow.first() ?: ""

                // Pengumuman digunakan oleh kedua role.
                val pengumumanResult = pengumumanRepo.getPengumuman()
                val pengumumanList = pengumumanResult.getOrNull() ?: emptyList()

                if (role.equals("Pemilik", ignoreCase = true)) {
                    val dashboardResult = dashboardRepo.getDashboardOwner()
                    val jumlahLunas = pembayaranRepo.getPembayaran()
                        .getOrNull()
                        ?.count { it.status.equals("Lunas", ignoreCase = true) }
                        ?: 0

                    dashboardResult
                        .onSuccess { dashboard ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = null,
                                ownerDashboard = dashboard,
                                penghuniDashboard = null,
                                pengumuman = pengumumanList,
                                pembayaranLunas = jumlahLunas
                            )
                        }
                        .onFailure { exception ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = exception.message ?: "Gagal memuat dashboard Pemilik",
                                pengumuman = pengumumanList,
                                pembayaranLunas = jumlahLunas
                            )
                        }
                } else {
                    val dashboardResult = dashboardRepo.getDashboardPenghuni()

                    dashboardResult
                        .onSuccess { dashboard ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = null,
                                ownerDashboard = null,
                                penghuniDashboard = dashboard,
                                pengumuman = pengumumanList,
                                pembayaranLunas = 0
                            )
                        }
                        .onFailure { exception ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = exception.message ?: "Gagal memuat dashboard Penghuni",
                                pengumuman = pengumumanList,
                                pembayaranLunas = 0
                            )
                        }
                }
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Terjadi kesalahan saat memuat data"
                )
            }
        }
    }
}