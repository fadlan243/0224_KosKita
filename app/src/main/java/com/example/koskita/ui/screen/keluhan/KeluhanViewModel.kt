package com.example.koskita.ui.screen.keluhan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.remote.dto.KeluhanRequest
import com.example.koskita.data.remote.dto.KeluhanResponse
import com.example.koskita.data.remote.dto.TanggapanRequest
import com.example.koskita.data.repository.KeluhanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class KeluhanUiState(
    val isLoading: Boolean = false,
    val data: List<KeluhanResponse> = emptyList(),
    val error: String? = null,
    val actionSuccess: String? = null
)

@HiltViewModel
class KeluhanViewModel @Inject constructor(
    private val repository: KeluhanRepository
) : ViewModel() {

    private val _state = MutableStateFlow(KeluhanUiState())
    val state: StateFlow<KeluhanUiState> = _state

    private var currentSearch: String? = null
    private var currentStatus: String? = null

    init {
        loadKeluhan()
    }

    fun loadKeluhan(search: String? = null, status: String? = null) {
        currentSearch = search
        currentStatus = status
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getKeluhan(search, status)
                .onSuccess { list ->
                    _state.value = _state.value.copy(isLoading = false, data = list)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun refresh() { loadKeluhan(currentSearch, currentStatus) }

    fun createKeluhan(judul: String, isi: String) {
        viewModelScope.launch {
            repository.createKeluhan(KeluhanRequest(judul, isi))
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Keluhan berhasil dikirim")
                    loadKeluhan(currentSearch, currentStatus)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun updateKeluhan(id: Int, judul: String, isi: String) {
        viewModelScope.launch {
            repository.updateKeluhan(id, KeluhanRequest(judul, isi))
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Keluhan diperbarui")
                    loadKeluhan(currentSearch, currentStatus)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun tanggapiKeluhan(id: Int, tanggapan: String, status: String) {
        viewModelScope.launch {
            repository.tanggapiKeluhan(id, TanggapanRequest(tanggapan, status))
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Tanggapan tersimpan")
                    loadKeluhan(currentSearch, currentStatus)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }

    fun deleteKeluhan(id: Int) {
        viewModelScope.launch {
            repository.deleteKeluhan(id)
                .onSuccess {
                    _state.value = _state.value.copy(actionSuccess = "Keluhan dihapus")
                    loadKeluhan(currentSearch, currentStatus)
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