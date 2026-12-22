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
    val error: String? = null,          // gagal load list (menutupi layar)
    val actionError: String? = null,    // gagal aksi (snackbar)
    val actionSuccess: String? = null,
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
                .onSuccess { list -> _state.value = _state.value.copy(isLoading = false, data = list) }
                .onFailure { e -> _state.value = _state.value.copy(isLoading = false, error = e.message) }
        }
    }

    fun generateTagihan(bulan: Int, tahun: Int) {
        viewModelScope.launch {
            repository.generateTagihan(bulan, tahun)
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Tagihan dibuat")
                    loadPembayaran()
                }
                .onFailure { e -> _state.value = _state.value.copy(actionError = e.message) }
        }
    }

    fun uploadBukti(id: Int, bytes: ByteArray, mimeType: String) {
        viewModelScope.launch {
            repository.uploadBukti(id, bytes, mimeType)
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Bukti berhasil diunggah")
                    loadPembayaran()
                }
                .onFailure { e -> _state.value = _state.value.copy(actionError = e.message) }
        }
    }

    fun verifyPembayaran(id: Int, approve: Boolean) {
        viewModelScope.launch {
            repository.verifyPembayaran(id, approve)
                .onSuccess {
                    _state.value = _state.value.copy(
                        actionSuccess = if (approve) "Pembayaran disetujui" else "Pembayaran ditolak"
                    )
                    loadPembayaran()
                }
                .onFailure { e -> _state.value = _state.value.copy(actionError = e.message) }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(actionError = null, actionSuccess = null)
    }
}