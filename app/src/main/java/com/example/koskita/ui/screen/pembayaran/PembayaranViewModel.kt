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
    val isSubmitting: Boolean = false,
    val data: List<PembayaranResponse> = emptyList(),
    val error: String? = null,
    val actionError: String? = null,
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

            _state.value = _state.value.copy(
                userRole = role
            )

            loadPembayaran()
        }
    }

    fun loadPembayaran() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            repository.getPembayaran()
                .onSuccess { list ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        data = list,
                        error = null
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal mengambil pembayaran"
                    )
                }
        }
    }

    fun generateTagihan(
        bulan: Int,
        tahun: Int
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true
            )

            repository.generateTagihan(bulan, tahun)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Tagihan berhasil dibuat"
                    )
                    loadPembayaran()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = e.message ?: "Gagal membuat tagihan"
                    )
                }
        }
    }

    fun uploadBukti(
        id: Int,
        bytes: ByteArray,
        mimeType: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true
            )

            repository.uploadBukti(id, bytes, mimeType)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Bukti berhasil diunggah"
                    )
                    loadPembayaran()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = e.message ?: "Gagal mengunggah bukti"
                    )
                }
        }
    }

    fun verifyPembayaran(
        id: Int,
        approve: Boolean,
        alasanPenolakan: String? = null
    ) {
        if (!approve && alasanPenolakan.isNullOrBlank()) {
            _state.value = _state.value.copy(
                actionError = "Alasan penolakan wajib diisi"
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true
            )

            repository.verifyPembayaran(
                id = id,
                approve = approve,
                alasanPenolakan = alasanPenolakan
            )
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = if (approve) {
                            "Pembayaran berhasil disetujui"
                        } else {
                            "Pembayaran berhasil ditolak"
                        }
                    )
                    loadPembayaran()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = e.message ?: "Gagal memproses pembayaran"
                    )
                }
        }
    }

    fun deletePembayaran(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true
            )

            repository.deletePembayaran(id)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Tagihan berhasil dihapus"
                    )
                    loadPembayaran()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = e.message ?: "Gagal menghapus tagihan"
                    )
                }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(
            actionError = null,
            actionSuccess = null
        )
    }
}