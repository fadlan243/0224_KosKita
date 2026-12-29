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
    val actionSuccess: String? = null,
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
                actionError = null,
                actionSuccess = null
            )

            repository.createKamar(request)
                .onSuccess {
                    _state.value = _state.value.copy(
                        actionSuccess = "Kamar ditambahkan"
                    )
                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = formatKamarError(error.message, request.nomorKamar, "Gagal menambahkan kamar.")
                    )
                }
        }
    }

    fun updateKamar(id: Int, request: KamarRequest) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                actionError = null,
                actionSuccess = null
            )

            repository.updateKamar(id, request)
                .onSuccess {
                    _state.value = _state.value.copy(
                        actionSuccess = "Informasi kamar diperbarui"
                    )
                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = formatKamarError(error.message, request.nomorKamar, "Gagal mengubah kamar.")
                    )
                }
        }
    }

    fun deleteKamar(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                actionError = null,
                actionSuccess = null
            )

            repository.deleteKamar(id)
                .onSuccess {
                    _state.value = _state.value.copy(
                        actionSuccess = "Kamar dihapus"
                    )
                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = error.message ?: "Gagal menghapus kamar."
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
                actionError = null,
                actionSuccess = null
            )

            repository.createKamar(request)
                .onSuccess { kamar ->
                    var fotoGagalMsg: String? = null

                    if (foto != null) {
                        repository.uploadFotoKamar(kamar.id, foto)
                            .onFailure { error ->
                                fotoGagalMsg = "Kamar berhasil dibuat, tetapi foto gagal diunggah: ${
                                    error.message ?: "Terjadi kesalahan."
                                }"
                            }
                    }

                    _state.value = _state.value.copy(
                        actionError = fotoGagalMsg,
                        actionSuccess = if (fotoGagalMsg == null) "Kamar ditambahkan" else null
                    )

                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = formatKamarError(error.message, request.nomorKamar, "Gagal menambahkan kamar.")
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
                actionError = null,
                actionSuccess = null
            )

            repository.updateKamar(id, request)
                .onSuccess {
                    var fotoGagalMsg: String? = null

                    if (foto != null) {
                        repository.uploadFotoKamar(id, foto)
                            .onFailure { error ->
                                fotoGagalMsg = "Data kamar berhasil diubah, tetapi foto gagal diunggah: ${
                                    error.message ?: "Terjadi kesalahan."
                                }"
                            }
                    }

                    _state.value = _state.value.copy(
                        actionError = fotoGagalMsg,
                        actionSuccess = if (fotoGagalMsg == null) "Informasi kamar diperbarui" else null
                    )

                    loadKamar()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        actionError = formatKamarError(error.message, request.nomorKamar, "Gagal mengubah kamar.")
                    )
                }
        }
    }

    fun clearActionError() {
        _state.value = _state.value.copy(actionError = null)
    }

    fun clearActionSuccess() {
        _state.value = _state.value.copy(actionSuccess = null)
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
                        fotoUploadError = error.message ?: "Gagal mengunggah foto kamar."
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

    private fun formatKamarError(
        rawMessage: String?,
        nomorKamar: String,
        fallback: String
    ): String {
        val msg = rawMessage.orEmpty()
        val isDuplicate = msg.contains("409", ignoreCase = true) ||
                msg.contains("duplikat", ignoreCase = true) ||
                msg.contains("duplicate", ignoreCase = true) ||
                msg.contains("sudah ada", ignoreCase = true) ||
                msg.contains("sudah terdaftar", ignoreCase = true) ||
                msg.contains("already exists", ignoreCase = true)

        return if (isDuplicate) {
            "Nomor kamar \"${nomorKamar.trim()}\" sudah terdaftar. Silakan gunakan nomor kamar yang berbeda."
        } else {
            msg.ifBlank { fallback }
        }
    }
}