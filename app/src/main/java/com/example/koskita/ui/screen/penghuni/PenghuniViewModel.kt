
package com.example.koskita.ui.screen.penghuni

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.parseErrorMessage
import com.example.koskita.data.remote.dto.EditPenghuniRequest
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.data.remote.dto.PenghuniRequest
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.TandaiKeluarRequest
import com.example.koskita.data.remote.dto.UserResponse
import com.example.koskita.data.repository.PenghuniRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PenghuniUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val data: List<PenghuniResponse> = emptyList(),
    val error: String? = null,
    val actionSuccess: String? = null,
    val availableUsers: List<UserResponse> = emptyList(),
    val availableKamar: List<KamarResponse> = emptyList()
)

@HiltViewModel
class PenghuniViewModel @Inject constructor(
    private val repository: PenghuniRepository,
    private val apiService: ApiService
) : ViewModel() {

    private val _state = MutableStateFlow(PenghuniUiState())
    val state: StateFlow<PenghuniUiState> = _state

    init {
        loadPenghuni()
    }

    fun loadPenghuni(search: String? = null) {
        viewModelScope.launch {
            val refreshing = _state.value.data.isNotEmpty()

            _state.value = _state.value.copy(
                isLoading = !refreshing,
                isRefreshing = refreshing,
                error = null
            )

            repository.getPenghuni(search)
                .onSuccess { list ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        data = list,
                        error = null
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = e.message ?: "Gagal mengambil data penghuni"
                    )
                }
        }
    }

    fun refresh() {
        loadPenghuni()
    }

    fun loadFormOptions() {
        loadAvailableUsers()
        loadAvailableKamar()
    }

    private fun loadAvailableKamar() {
        viewModelScope.launch {
            try {
                val response = apiService.getKamar(status = "Kosong")

                _state.value = _state.value.copy(
                    availableKamar = if (response.isSuccessful) {
                        response.body() ?: emptyList()
                    } else {
                        emptyList()
                    }
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    availableKamar = emptyList()
                )
            }
        }
    }

    private fun loadAvailableUsers() {
        viewModelScope.launch {
            try {
                val response = apiService.getUsers(
                    role = "Penghuni",
                    belumMenempati = true
                )

                _state.value = _state.value.copy(
                    availableUsers = if (response.isSuccessful) {
                        response.body() ?: emptyList()
                    } else {
                        emptyList()
                    }
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    availableUsers = emptyList()
                )
            }
        }
    }

    fun createPenghuni(
        userId: Int,
        kamarId: Int,
        noHp: String,
        tanggalMasuk: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                error = null,
                actionSuccess = null
            )

            repository.createPenghuni(
                PenghuniRequest(
                    userId = userId,
                    kamarId = kamarId,
                    noHp = noHp.trim(),
                    tanggalMasuk = tanggalMasuk
                )
            ).onSuccess {
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    actionSuccess = "Penghuni berhasil ditambahkan"
                )
                loadPenghuni()
                loadFormOptions()
            }.onFailure { e ->
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    error = e.message ?: "Gagal menambahkan penghuni"
                )
            }
        }
    }

    fun updatePenghuni(
        id: Int,
        namaLengkap: String,
        noHp: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                error = null,
                actionSuccess = null
            )

            try {
                val response = apiService.updatePenghuni(
                    id,
                    EditPenghuniRequest(
                        namaLengkap = namaLengkap.trim().ifBlank { null },
                        noHp = noHp.trim().ifBlank { null }
                    )
                )

                if (response.isSuccessful) {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        actionSuccess = "Data penghuni berhasil diperbarui"
                    )
                    loadPenghuni()
                } else {
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        error = parseErrorMessage(
                            response.errorBody()?.string(),
                            "Gagal memperbarui penghuni (${response.code()})"
                        )
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    error = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun tandaiKeluar(
        id: Int,
        tanggalKeluar: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSubmitting = true,
                error = null,
                actionSuccess = null
            )

            repository.tandaiKeluar(
                id = id,
                request = TandaiKeluarRequest(
                    tanggalKeluar = tanggalKeluar
                )
            ).onSuccess {
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    actionSuccess = "Penghuni berhasil ditandai keluar"
                )
                loadPenghuni()
                loadFormOptions()
            }.onFailure { e ->
                _state.value = _state.value.copy(
                    isSubmitting = false,
                    error = e.message ?: "Gagal menandai penghuni keluar"
                )
            }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(
            error = null,
            actionSuccess = null
        )
    }
}
