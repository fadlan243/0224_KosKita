package com.example.koskita.ui.screen.kamar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.dto.FasilitasResponse
import com.example.koskita.data.remote.dto.KamarRequest
import com.example.koskita.data.remote.dto.KamarResponse
import com.example.koskita.data.repository.KamarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class KamarUiState(
    val isLoading: Boolean = false,
    val data: List<KamarResponse> = emptyList(),
    val error: String? = null,
    val actionError: String? = null,
    val userRole: String = "",

    val fasilitas: List<FasilitasResponse> = emptyList(),
    val isLoadingFasilitas: Boolean = false,
    val isAddingFasilitas: Boolean = false,
    val fasilitasError: String? = null
)

@HiltViewModel
class KamarViewModel @Inject constructor(
    private val repository: KamarRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(KamarUiState())
    val state: StateFlow<KamarUiState> = _state

    init {
        viewModelScope.launch {
            val role = tokenManager.roleFlow.first() ?: ""

            _state.value = _state.value.copy(userRole = role)

            loadKamar()
            loadFasilitas()
        }
    }

    fun loadKamar(search: String? = null) {
        viewModelScope.launch {
            val previousData = _state.value.data

            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            repository.getKamar(search)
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
                        data = previousData,
                        error = e.message ?: "Gagal memuat data kamar."
                    )
                }
        }
    }

    fun loadFasilitas() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoadingFasilitas = true,
                fasilitasError = null
            )

            repository.getFasilitas()
                .onSuccess { list ->
                    _state.value = _state.value.copy(
                        fasilitas = list,
                        isLoadingFasilitas = false,
                        fasilitasError = null
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoadingFasilitas = false,
                        fasilitasError = e.message
                            ?: "Gagal memuat fasilitas."
                    )
                }
        }
    }

    fun createFasilitas(nama: String) {
        if (_state.value.isAddingFasilitas) return

        if (nama.isBlank()) {
            _state.value = _state.value.copy(
                fasilitasError = "Nama fasilitas wajib diisi."
            )
            return
        }

        if (nama.trim().length > 50) {
            _state.value = _state.value.copy(
                fasilitasError = "Nama fasilitas maksimal 50 karakter."
            )
            return
        }

        val duplicate = _state.value.fasilitas.any {
            it.namaFasilitas.equals(nama.trim(), ignoreCase = true)
        }

        if (duplicate) {
            _state.value = _state.value.copy(
                fasilitasError = "Fasilitas tersebut sudah tersedia."
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isAddingFasilitas = true,
                fasilitasError = null
            )

            repository.createFasilitas(nama)
                .onSuccess { fasilitasBaru ->
                    val updated = (
                            _state.value.fasilitas + fasilitasBaru
                            ).distinctBy { it.id }
                        .sortedBy { it.namaFasilitas.lowercase() }

                    _state.value = _state.value.copy(
                        fasilitas = updated,
                        isAddingFasilitas = false,
                        fasilitasError = null
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isAddingFasilitas = false,
                        fasilitasError = e.message
                            ?: "Gagal menambahkan fasilitas."
                    )
                }
        }
    }

    fun clearFasilitasError() {
        _state.value = _state.value.copy(
            fasilitasError = null
        )
    }

    fun createKamar(request: KamarRequest) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                actionError = null
            )

            repository.createKamar(request)
                .onSuccess {
                    loadKamar()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = e.message
                            ?: "Gagal menambahkan kamar."
                    )
                }
        }
    }

    fun updateKamar(id: Int, request: KamarRequest) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                actionError = null
            )

            repository.updateKamar(id, request)
                .onSuccess {
                    loadKamar()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = e.message
                            ?: "Gagal mengubah kamar."
                    )
                }
        }
    }

    fun deleteKamar(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                actionError = null
            )

            repository.deleteKamar(id)
                .onSuccess {
                    loadKamar()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = e.message
                            ?: "Gagal menghapus kamar."
                    )
                }
        }
    }

    fun clearActionError() {
        _state.value = _state.value.copy(
            actionError = null
        )
    }
}