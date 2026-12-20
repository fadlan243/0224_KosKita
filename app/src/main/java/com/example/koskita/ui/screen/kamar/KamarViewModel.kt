package com.example.koskita.ui.screen.kamar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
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
    val error: String? = null, // Error untuk load (menutupi layar)
    val actionError: String? = null, // Error untuk aksi (Snackbar)
    val userRole: String = ""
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
        }
    }

    fun loadKamar(search: String? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getKamar(search)
                .onSuccess { list ->
                    _state.value = _state.value.copy(isLoading = false, data = list)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun createKamar(request: KamarRequest) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.createKamar(request)
                .onSuccess { loadKamar() }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, actionError = e.message)
                }
        }
    }

    fun updateKamar(id: Int, request: KamarRequest) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.updateKamar(id, request)
                .onSuccess { loadKamar() }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, actionError = e.message)
                }
        }
    }

    fun deleteKamar(id: Int) {
        viewModelScope.launch {
            repository.deleteKamar(id)
                .onSuccess { loadKamar() }
                .onFailure { e ->
                    _state.value = _state.value.copy(actionError = e.message)
                }
        }
    }

    fun clearActionError() {
        _state.value = _state.value.copy(actionError = null)
    }
}