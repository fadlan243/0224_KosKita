package com.example.koskita.ui.screen.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koskita.data.local.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfilViewModel @Inject constructor(
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _nama = MutableStateFlow("")
    val nama: StateFlow<String> = _nama

    init {
        viewModelScope.launch { _nama.value = tokenManager.namaFlow.first() ?: "" }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            tokenManager.clear()
            onDone()
        }
    }
}