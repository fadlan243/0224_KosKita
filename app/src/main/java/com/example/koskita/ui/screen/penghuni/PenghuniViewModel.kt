package com.example.koskita.ui.screen.penghuni

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.remote.dto.PenghuniResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.koskita.data.repository.PenghuniRepository
import javax.inject.Inject

data class PenghuniUiState(
    val isLoading: Boolean = false,
    val data: List<PenghuniResponse> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class PenghuniViewModel @Inject constructor(
    private val repository: PenghuniRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PenghuniUiState())
    val state: StateFlow<PenghuniUiState> = _state

    init {
        loadPenghuni()
    }

    fun loadPenghuni() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getPenghuni()
                .onSuccess { list ->
                    _state.value = _state.value.copy(isLoading = false, data = list)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun deletePenghuni(id: Int) {
        viewModelScope.launch {
            repository.deletePenghuni(id)
                .onSuccess {
                    loadPenghuni() // Refresh list setelah hapus
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
        }
    }
}