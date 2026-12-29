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
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

data class KeluhanUiState(
    val isLoading: Boolean = false,
    val data: List<KeluhanResponse> = emptyList(),
    val summaryData: List<KeluhanResponse> = emptyList(),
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
    private var summaryLoaded = false

    init {
        loadKeluhan()
    }

    fun loadKeluhan(
        search: String? = currentSearch,
        status: String? = currentStatus
    ) {
        currentSearch = search
        currentStatus = status

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            // Ambil ringkasan dari seluruh data, tanpa filter.
            if (!summaryLoaded) {
                repository.getKeluhan()
                    .onSuccess { list ->
                        _state.value = _state.value.copy(
                            summaryData = list
                        )
                        summaryLoaded = true
                    }
                    .onFailure { e ->
                        _state.value = _state.value.copy(
                            error = e.toUserMessage()
                        )
                    }
            }

            // Ambil daftar sesuai pencarian dan filter.
            repository.getKeluhan(search, status)
                .onSuccess { list ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        data = list
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.toUserMessage()
                    )
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            repository.getKeluhan()
                .onSuccess { list ->
                    _state.value = _state.value.copy(
                        summaryData = list
                    )
                    summaryLoaded = true
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        error = e.toUserMessage()
                    )
                }

            repository.getKeluhan(currentSearch, currentStatus)
                .onSuccess { list ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        data = list
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.toUserMessage()
                    )
                }
        }
    }

    fun createKeluhan(judul: String, isi: String) {
        viewModelScope.launch {
            repository.createKeluhan(
                KeluhanRequest(judul, isi)
            ).onSuccess {
                _state.value = _state.value.copy(
                    actionSuccess = "Keluhan berhasil dikirim"
                )
                refresh()
            }.onFailure { e ->
                _state.value = _state.value.copy(
                    error = e.toUserMessage()
                )
            }
        }
    }

    fun updateKeluhan(id: Int, judul: String, isi: String) {
        viewModelScope.launch {
            repository.updateKeluhan(
                id,
                KeluhanRequest(judul, isi)
            ).onSuccess {
                _state.value = _state.value.copy(
                    actionSuccess = "Keluhan berhasil diperbarui"
                )
                refresh()
            }.onFailure { e ->
                _state.value = _state.value.copy(
                    error = e.toUserMessage()
                )
            }
        }
    }

    fun tanggapiKeluhan(
        id: Int,
        tanggapan: String,
        status: String
    ) {
        viewModelScope.launch {
            repository.tanggapiKeluhan(
                id,
                TanggapanRequest(tanggapan, status)
            ).onSuccess {
                _state.value = _state.value.copy(
                    actionSuccess = "Perubahan keluhan berhasil disimpan"
                )
                refresh()
            }.onFailure { e ->
                _state.value = _state.value.copy(
                    error = e.toUserMessage()
                )
            }
        }
    }

    fun deleteKeluhan(id: Int) {
        viewModelScope.launch {
            repository.deleteKeluhan(id)
                .onSuccess {
                    _state.value = _state.value.copy(
                        actionSuccess = "Keluhan berhasil dihapus"
                    )
                    refresh()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        error = e.toUserMessage()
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

    private fun Throwable.toUserMessage(): String {
        return when (this) {
            is IOException ->
                "Tidak dapat terhubung ke jaringan. Periksa koneksi internet."

            is HttpException -> when (code()) {
                401 -> "Sesi login berakhir. Silakan login kembali."
                403 -> "Kamu tidak memiliki izin untuk melakukan tindakan ini."
                404 -> "Data keluhan tidak ditemukan."
                500 -> "Server sedang mengalami gangguan. Coba lagi nanti."
                else -> "Terjadi kesalahan pada server. Silakan coba lagi."
            }

            else -> {
                val message = localizedMessage.orEmpty()

                when {
                    message.contains("timeout", ignoreCase = true) ->
                        "Koneksi ke server terlalu lama. Silakan coba lagi."

                    message.contains("Unable to resolve host", ignoreCase = true) ->
                        "Server tidak dapat dijangkau. Periksa koneksi internet."

                    else ->
                        "Terjadi kesalahan. Silakan coba lagi."
                }
            }
        }
    }
}
