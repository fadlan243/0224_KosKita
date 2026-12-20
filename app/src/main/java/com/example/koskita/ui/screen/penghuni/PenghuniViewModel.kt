package com.example.koskita.ui.screen.penghuni

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.parseErrorMessage
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.data.remote.dto.PenghuniRequest
import com.example.koskita.data.remote.dto.PenghuniResponse
import com.example.koskita.data.remote.dto.UserResponse
import com.example.koskita.data.repository.PenghuniRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.koskita.data.remote.dto.EditPenghuniRequest
import com.example.koskita.data.remote.dto.TandaiKeluarRequest

data class PenghuniUiState(
    val isLoading: Boolean = false,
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
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getPenghuni(search)
                .onSuccess { list ->
                    _state.value = _state.value.copy(isLoading = false, data = list)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    /** Dipanggil saat form tambah dibuka: akun yang belum punya kamar + kamar berstatus Kosong. */
    fun loadFormOptions() {
        loadAvailableUsers()
        loadAvailableKamar()
    }

    private fun loadAvailableKamar() {
        viewModelScope.launch {
            try {
                val response = apiService.getKamar(status = "Kosong")
                _state.value = _state.value.copy(
                    availableKamar = if (response.isSuccessful) response.body() ?: emptyList() else emptyList()
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(availableKamar = emptyList())
            }
        }
    }

    private fun loadAvailableUsers() {
        viewModelScope.launch {
            try {
                val response = apiService.getUsers(role = "Penghuni", belumMenempati = true)
                if (response.isSuccessful && response.body() != null) {
                    _state.value = _state.value.copy(availableUsers = response.body()!!)
                } else {
                    _state.value = _state.value.copy(availableUsers = emptyList())
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(availableUsers = emptyList())
            }
        }
    }

    fun createPenghuni(userId: Int, kamarId: Int, noHp: String, tanggalMasuk: String) {
        viewModelScope.launch {
            try {
                val response = apiService.createPenghuni(
                    PenghuniRequest(userId, kamarId, noHp, tanggalMasuk)
                )
                if (response.isSuccessful) {
                    _state.value = _state.value.copy(actionSuccess = "Penghuni berhasil ditambahkan")
                    loadPenghuni()
                } else {
                    val msg = parseErrorMessage(
                        response.errorBody()?.string(),
                        "Gagal menambahkan penghuni (${response.code()})"
                    )
                    _state.value = _state.value.copy(error = msg)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Error: ${e.message}")
            }
        }
    }

    fun updatePenghuni(id: Int, namaLengkap: String, noHp: String) {
        viewModelScope.launch {
            try {
                val response = apiService.updatePenghuni(
                    id,
                    EditPenghuniRequest(
                        namaLengkap = namaLengkap.trim().ifBlank { null },
                        noHp = noHp.trim().ifBlank { null }
                    )
                )
                if (response.isSuccessful) {
                    _state.value = _state.value.copy(actionSuccess = "Data penghuni diperbarui")
                    loadPenghuni()
                } else {
                    val msg = parseErrorMessage(
                        response.errorBody()?.string(),
                        "Gagal memperbarui penghuni (${response.code()})"
                    )
                    _state.value = _state.value.copy(error = msg)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Error: ${e.message}")
            }
        }
    }

    fun deletePenghuni(id: Int) {
        viewModelScope.launch {
            repository.deletePenghuni(id)
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Penghuni dikeluarkan")
                    loadPenghuni()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun tandaiKeluar(
        id: Int,
        tanggalKeluar: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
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
                    isLoading = false,
                    actionSuccess = "Penghuni berhasil ditandai keluar"
                )

                loadPenghuni()
                onSuccess()
            }.onFailure { e ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Gagal menandai penghuni keluar"
                )
            }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, actionSuccess = null)
    }
}