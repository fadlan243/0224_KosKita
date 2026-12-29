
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
import okhttp3.MultipartBody
import javax.inject.Inject

data class KamarUiState(
    val isLoading: Boolean = false,
    val data: List<KamarResponse> = emptyList(),
    val error: String? = null,
    val actionError: String? = null,
    val userRole: String = "",

    val isUploadingFoto: Boolean = false,
    val fotoUploadError: String? = null,
    val fotoUploadSuccess: String? = null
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
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = error.message ?: "Gagal memuat data kamar"
                    )
                }
        }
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
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = error.message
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
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = error.message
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
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = error.message
                            ?: "Gagal menghapus kamar."
                    )
                }
        }
    }

    fun createKamarWithFoto(
        request: KamarRequest,
        foto: MultipartBody.Part?
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                actionError = null
            )

            repository.createKamar(request)
                .onSuccess { kamar ->

                    if (foto != null) {
                        repository.uploadFotoKamar(kamar.id, foto)
                            .onFailure { error ->
                                _state.value = _state.value.copy(
                                    actionError = "Kamar berhasil dibuat, tetapi foto gagal diunggah: ${
                                        error.message ?: "Terjadi kesalahan."
                                    }"
                                )
                            }
                    }

                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = error.message
                            ?: "Gagal menambahkan kamar."
                    )
                }
        }
    }

    fun updateKamarWithFoto(
        id: Int,
        request: KamarRequest,
        foto: MultipartBody.Part?
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                actionError = null
            )

            repository.updateKamar(id, request)
                .onSuccess {

                    if (foto != null) {
                        repository.uploadFotoKamar(id, foto)
                            .onFailure { error ->
                                _state.value = _state.value.copy(
                                    actionError = "Data kamar berhasil diubah, tetapi foto gagal diunggah: ${
                                        error.message ?: "Terjadi kesalahan."
                                    }"
                                )
                            }
                    }

                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = error.message
                            ?: "Gagal mengubah kamar."
                    )
                }
        }
    }

    fun clearActionError() {
        _state.value = _state.value.copy(
            actionError = null
        )
    }

    fun uploadFotoKamar(
        kamarId: Int,
        file: MultipartBody.Part
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isUploadingFoto = true,
                fotoUploadError = null,
                fotoUploadSuccess = null
            )

            repository.uploadFotoKamar(kamarId, file)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isUploadingFoto = false,
                        fotoUploadSuccess = "Foto kamar berhasil diunggah."
                    )
                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isUploadingFoto = false,
                        fotoUploadError = error.message
                            ?: "Gagal mengunggah foto kamar."
                    )
                }
        }
    }

    fun clearFotoUploadMessage() {
        _state.value = _state.value.copy(
            fotoUploadError = null,
            fotoUploadSuccess = null
        )
    }
}
