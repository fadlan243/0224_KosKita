
package com.example.koskita.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.RegisterRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val registerSuccess: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state

    fun onNamaChange(value: String) {
        _state.value = _state.value.copy(
            nama = value,
            error = null
        )
    }

    fun onEmailChange(value: String) {
        _state.value = _state.value.copy(
            email = value,
            error = null
        )
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(
            password = value,
            error = null
        )
    }

    fun onKonfirmasiChange(value: String) {
        _state.value = _state.value.copy(
            konfirmasiPassword = value,
            error = null
        )
    }

    fun register() {
        val currentState = _state.value

        // Mencegah request ganda.
        if (currentState.isLoading) return

        // Validasi nama.
        if (currentState.nama.isBlank()) {
            _state.value = currentState.copy(
                error = "Nama wajib diisi"
            )
            return
        }

        // Validasi email.
        if (currentState.email.isBlank() ||
            !currentState.email.contains("@")
        ) {
            _state.value = currentState.copy(
                error = "Format email tidak valid"
            )
            return
        }

        // Validasi password.
        if (currentState.password.length < 8) {
            _state.value = currentState.copy(
                error = "Password minimal 8 karakter"
            )
            return
        }

        // Validasi konfirmasi password.
        if (currentState.password != currentState.konfirmasiPassword) {
            _state.value = currentState.copy(
                error = "Konfirmasi password tidak cocok"
            )
            return
        }

        _state.value = currentState.copy(
            isLoading = true,
            error = null
        )

        viewModelScope.launch {
            try {
                val response = apiService.register(
                    RegisterRequest(
                        nama = currentState.nama.trim(),
                        email = currentState.email.trim().lowercase(),
                        password = currentState.password,
                        role = "Penghuni"
                    )
                )

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    tokenManager.saveSession(
                        access = data.accessToken,
                        refresh = data.refreshToken,
                        role = data.role,
                        userId = data.userId,
                        nama = data.nama
                    )

                    _state.value = _state.value.copy(
                        isLoading = false,
                        registerSuccess = true,
                        error = null
                    )
                } else {
                    val errorMessage = try {
                        val errorBody = response.errorBody()?.string()
                        val errorJson = JSONObject(errorBody ?: "{}")

                        errorJson.optString(
                            "message",
                            "Registrasi gagal. Silakan coba kembali."
                        )
                    } catch (e: Exception) {
                        "Registrasi gagal. Silakan coba kembali."
                    }

                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Tidak dapat terhubung ke server. Periksa koneksi internet."
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(
            error = null
        )
    }
}
