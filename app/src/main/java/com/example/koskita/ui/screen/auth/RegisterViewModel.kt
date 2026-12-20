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
import javax.inject.Inject
import org.json.JSONObject
import android.util.Log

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

    fun onNamaChange(v: String) { _state.value = _state.value.copy(nama = v, error = null) }
    fun onEmailChange(v: String) { _state.value = _state.value.copy(email = v, error = null) }
    fun onPasswordChange(v: String) { _state.value = _state.value.copy(password = v, error = null) }
    fun onKonfirmasiChange(v: String) { _state.value = _state.value.copy(konfirmasiPassword = v, error = null) }

    fun register() {
        val s = _state.value

        // Validasi nama
        if (s.nama.isBlank()) {
            _state.value = s.copy(error = "Nama wajib diisi")
            return
        }

        // Validasi email
        if (s.email.isBlank() || !s.email.contains("@")) {
            _state.value = s.copy(error = "Format email tidak valid")
            return
        }

        // Validasi password
        if (s.password.length < 8) {
            _state.value = s.copy(error = "Password minimal 8 karakter")
            return
        }

        // Validasi konfirmasi password
        if (s.password != s.konfirmasiPassword) {
            _state.value = s.copy(error = "Konfirmasi password tidak cocok")
            return
        }

        _state.value = _state.value.copy(
            isLoading = true,
            error = null
        )

        Log.d("REGISTER_DEBUG", "Memulai request registrasi")

        viewModelScope.launch {
            try {
                val response = apiService.register(
                    RegisterRequest(
                        nama = s.nama.trim(),
                        email = s.email.trim().lowercase(),
                        password = s.password,
                        role = "Penghuni"
                    )
                )

                Log.d("REGISTER_DEBUG", "Respons API diterima: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    Log.d("REGISTER_DEBUG", "Registrasi berhasil, menyimpan sesi")

                    tokenManager.saveSession(
                        access = data.accessToken,
                        refresh = data.refreshToken,
                        role = data.role,
                        userId = data.userId, nama = data.nama
                    )

                    Log.d("REGISTER_DEBUG", "Penyimpanan sesi selesai")

                    _state.value = _state.value.copy(
                        isLoading = false,
                        registerSuccess = true
                    )
                } else {
                    Log.e("REGISTER_DEBUG", "Registrasi gagal: ${response.code()}")
                    Log.e(
                        "REGISTER_DEBUG",
                        "Response error body: ${response.errorBody()?.string()}"
                    )

                    // Pertahankan penanganan error milikmu di sini.
                }
            } catch (e: Exception) {
                Log.e("REGISTER_DEBUG", "Exception saat registrasi", e)

                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Tidak dapat terhubung ke server. Periksa koneksi internet."
                )
            }
        }

        viewModelScope.launch {
            try {
                val response = apiService.register(
                    RegisterRequest(
                        nama = s.nama.trim(),
                        email = s.email.trim().lowercase(),
                        password = s.password,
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
                        registerSuccess = true
                    )

                } else {
                    val errorMessage = try {
                        val errorJson = JSONObject(
                            response.errorBody()?.string() ?: "{}"
                        )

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

    fun clearError() { _state.value = _state.value.copy(error = null) }
}