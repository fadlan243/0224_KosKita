package com.example.koskita.ui.screen.pembayaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.dto.PembayaranResponse
import com.example.koskita.data.repository.PembayaranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PembayaranUiState(
    val isLoading: Boolean = false,
    val data: List<PembayaranResponse> = emptyList(),
    val error: String? = null,
    val userRole: String = ""
)

@HiltViewModel
class PembayaranViewModel @Inject constructor(
    private val repository: PembayaranRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(PembayaranUiState())
    val state: StateFlow<PembayaranUiState> = _state

    init {
        viewModelScope.launch {
            val role = tokenManager.roleFlow.first() ?: ""
            _state.value = _state.value.copy(userRole = role)
            loadPembayaran()
        }
    }

    fun loadPembayaran() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getPembayaran()
                .onSuccess { list ->
                    _state.value = _state.value.copy(isLoading = false, data = list)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun generateTagihan(bulan: Int, tahun: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.generateTagihan(bulan, tahun)
                .onSuccess {
                    loadPembayaran()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun verifyPembayaran(id: Int, approve: Boolean) {
        viewModelScope.launch {
            repository.verifyPembayaran(id, approve)
                .onSuccess { loadPembayaran() }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}