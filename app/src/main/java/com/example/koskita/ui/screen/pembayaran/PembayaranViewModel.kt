
package com.example.koskita.ui.screen.pembayaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.dto.PembayaranResponse
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.repository.PembayaranRepository
import com.example.koskita.data.repository.PenghuniRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    val userRole: String = "",
    val searchNama: String = "",
    val filterBulan: Int? = null,
    val filterTahun: Int? = null,
    val filterStatus: String = "Semua",
    // Tambah di PembayaranUiState:
    val penghuniAktif: List<PenghuniResponse> = emptyList()
)

@HiltViewModel
class PembayaranViewModel @Inject constructor(
    private val repository: PembayaranRepository,
    private val tokenManager: TokenManager,
    // Tambah di constructor @HiltViewModel:
    private val penghuniRepository: PenghuniRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PembayaranUiState())
    val state: StateFlow<PembayaranUiState> = _state

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val role = tokenManager.roleFlow.first()

            _state.value = _state.value.copy(
                userRole = role ?: ""
            )

            loadPembayaran()
        }
    }

    fun loadPembayaran() {
        searchPembayaran()
    }

    init {
        viewModelScope.launch {
            val role = tokenManager.roleFlow.first()

            _state.value = _state.value.copy(
                userRole = role ?: ""
            )

            loadPembayaran()

            if (role.equals("Pemilik", ignoreCase = true)) {
                loadPenghuniAktif()
            }
        }
    }

    fun updateSearchNama(value: String) {
        _state.value = _state.value.copy(searchNama = value)
        scheduleSearch()
    }

    fun updateFilterBulan(value: Int?) {
        _state.value = _state.value.copy(filterBulan = value)
        searchPembayaran()
    }

    fun updateFilterTahun(value: Int?) {
        _state.value = _state.value.copy(filterTahun = value)
        searchPembayaran()
    }

    fun updateFilterStatus(value: String) {
        _state.value = _state.value.copy(filterStatus = value)
        searchPembayaran()
    }

    fun resetFilter() {
        _state.value = _state.value.copy(
            searchNama = "",
            filterBulan = null,
            filterTahun = null,
            filterStatus = "Semua"
        )
        searchPembayaran()
    }

    private fun scheduleSearch() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            performSearch()
        }
    }

    fun searchPembayaran() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            performSearch()
        }
    }

    private suspend fun performSearch() {
        val current = _state.value

        _state.value = _state.value.copy(
            isLoading = true,
            error = null
        )

        repository.searchPembayaran(
            nama = current.searchNama,
            bulan = current.filterBulan,
            tahun = current.filterTahun,
            status = current.filterStatus
        ).onSuccess { result ->
            _state.value = _state.value.copy(
                isLoading = false,
                data = result,
                error = null
            )
        }.onFailure { exception ->
            _state.value = _state.value.copy(
                isLoading = false,
                error = exception.message
                    ?: "Gagal mengambil data pembayaran"
            )
        }
    }

    fun generateTagihan(bulan: Int, tahun: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                actionError = null,
                actionSuccess = null
            )

            repository.generateTagihan(bulan, tahun)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Tagihan berhasil dibuat"
                    )
                    searchPembayaran()
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = exception.message
                            ?: "Gagal membuat tagihan"
                    )
                }
        }
    }

    fun loadPenghuniAktif() {
        viewModelScope.launch {
            penghuniRepository.getPenghuni()
                .onSuccess { list ->
                    _state.value = _state.value.copy(
                        penghuniAktif = list.filter {
                            it.status.equals("Aktif", ignoreCase = true)
                        }
                    )
                }
        }
    }

    fun createPembayaran(
        penghuniId: Int,
        bulan: Int,
        tahun: Int,
        jumlah: Double
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                actionError = null,
                actionSuccess = null
            )

            repository.createPembayaran(penghuniId, bulan, tahun, jumlah)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Tagihan berhasil dibuat"
                    )
                    searchPembayaran()
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = exception.message
                            ?: "Gagal membuat tagihan"
                    )
                }
        }
    }

    fun uploadBukti(
        id: Int,
        fileBytes: ByteArray,
        mimeType: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                actionError = null,
                actionSuccess = null
            )

            repository.uploadBukti(id, fileBytes, mimeType)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Bukti pembayaran berhasil diupload"
                    )
                    searchPembayaran()
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = exception.message
                            ?: "Gagal upload bukti pembayaran"
                    )
                }
        }
    }

    fun verifyPembayaran(
        id: Int,
        approve: Boolean,
        alasanPenolakan: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                actionError = null,
                actionSuccess = null
            )

            repository.verifyPembayaran(
                id,
                approve,
                alasanPenolakan
            ).onSuccess {
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    actionSuccess = if (approve) {
                        "Pembayaran berhasil disetujui"
                    } else {
                        "Pembayaran berhasil ditolak"
                    }
                )
                searchPembayaran()
            }.onFailure { exception ->
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    actionError = exception.message
                        ?: "Gagal memproses pembayaran"
                )
            }
        }
    }

    fun deletePembayaran(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                actionError = null,
                actionSuccess = null
            )

            repository.deletePembayaran(id)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Tagihan berhasil dihapus"
                    )
                    searchPembayaran()
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = exception.message
                            ?: "Gagal menghapus tagihan"
                    )
                }
        }
    }

    fun updatePembayaran(
        id: Int,
        bulan: Int,
        tahun: Int,
        jumlah: Double
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                actionError = null,
                actionSuccess = null
            )

            repository.updatePembayaran(id, bulan, tahun, jumlah)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Tagihan berhasil diperbarui"
                    )
                    searchPembayaran()
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionError = exception.message
                            ?: "Gagal mengubah tagihan"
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
