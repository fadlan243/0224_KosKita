package com.example.koskita.ui.screen.pengumuman

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.remote.dto.PengumumanRequest
import com.example.koskita.data.remote.dto.PengumumanResponse
import com.example.koskita.data.repository.PengumumanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PengumumanUiState(
    val isLoading: Boolean = false,
    val data: List<PengumumanResponse> = emptyList(),
    val error: String? = null,
    val actionSuccess: String? = null
)

@HiltViewModel
class PengumumanViewModel @Inject constructor(
    private val repository: PengumumanRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PengumumanUiState())
    val state: StateFlow<PengumumanUiState> = _state

    private var currentSearch: String? = null

    init {
        loadPengumuman()
    }

    fun loadPengumuman(search: String? = null) {
        currentSearch = search
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getPengumuman(search)
                .onSuccess { list ->
                    _state.value = _state.value.copy(isLoading = false, data = list)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun refresh() { loadPengumuman(currentSearch) }

    fun createPengumuman(judul: String, isi: String) {
        viewModelScope.launch {
            repository.createPengumuman(PengumumanRequest(judul, isi))
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Pengumuman dibuat")
                    loadPengumuman(currentSearch)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun updatePengumuman(id: Int, judul: String, isi: String) {
        viewModelScope.launch {
            repository.updatePengumuman(id, PengumumanRequest(judul, isi))
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Pengumuman diperbarui")
                    loadPengumuman(currentSearch)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun deletePengumuman(id: Int) {
        viewModelScope.launch {
            repository.deletePengumuman(id)
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Pengumuman dihapus")
                    loadPengumuman(currentSearch)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, actionSuccess = null)
    }
}