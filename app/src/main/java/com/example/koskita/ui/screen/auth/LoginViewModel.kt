package com.example.koskita.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.remote.ApiService
import com.example.koskita.data.remote.dto.LoginRequest
import com.example.koskita.data.local.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loginSuccess: Boolean = false,
    val role: String = ""
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state

    fun onEmailChange(email: String) { _state.value = _state.value.copy(email = email, error = null) }
    fun onPasswordChange(password: String) { _state.value = _state.value.copy(password = password, error = null) }

    fun login() {
        val currentState = _state.value
        if (currentState.email.isBlank() || currentState.password.isBlank()) {
            _state.value = currentState.copy(error = "Email dan password tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _state.value = currentState.copy(isLoading = true, error = null)
            try {
                val response = apiService.login(LoginRequest(currentState.email, currentState.password))
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    tokenManager.saveSession(
                        access = data.accessToken,
                        refresh = data.refreshToken,
                        role = data.role,
                        userId = data.userId,
                        nama = data.nama
                    )
                    _state.value = _state.value.copy(isLoading = false, loginSuccess = true, role = data.role)
                } else {
                    _state.value = _state.value.copy(isLoading = false, error = "Email atau password salah")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = "Gagal terhubung ke server: ${e.message}")
            }
        }
    }
}