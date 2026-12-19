package com.example.koskita.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.dto.DashboardOwnerResponse
import com.example.koskita.data.remote.dto.DashboardPenghuniResponse
import com.example.koskita.data.remote.dto.PengumumanResponse
import com.example.koskita.data.repository.DashboardRepository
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
    val pengumuman: List<PengumumanResponse> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val dashboardRepo: DashboardRepository,
    private val pengumumanRepo: PengumumanRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            val role = tokenManager.roleFlow.first() ?: ""
            // Fetch pengumuman (semua role)
            val pengumumanResult = pengumumanRepo.getPengumuman()
            val pengumumanList = pengumumanResult.getOrNull() ?: emptyList()

            if (role == "Pemilik") {
                val dashResult = dashboardRepo.getDashboardOwner()
                dashResult
                    .onSuccess {
                        _state.value = _state.value.copy(
                            isLoading = false, error = null,
                            ownerDashboard = it, pengumuman = pengumumanList
                        )
                    }
                    .onFailure {
                        _state.value = _state.value.copy(
                            isLoading = false, error = it.message,
                            pengumuman = pengumumanList
                        )
                    }
            } else {
                val dashResult = dashboardRepo.getDashboardPenghuni()
                dashResult
                    .onSuccess {
                        _state.value = _state.value.copy(
                            isLoading = false, error = null,
                            penghuniDashboard = it, pengumuman = pengumumanList
                        )
                    }
                    .onFailure {
                        _state.value = _state.value.copy(
                            isLoading = false, error = it.message,
                            pengumuman = pengumumanList
                        )
                    }
            }
        }
    }
}