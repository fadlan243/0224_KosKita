package com.example.koskita.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "koskita_prefs")

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ROLE = stringPreferencesKey("role")
        val USER_ID = stringPreferencesKey("user_id")
        val NAMA = stringPreferencesKey("nama")
    }

    val accessTokenFlow: Flow<String?> =
        context.dataStore.data.map { it[Keys.ACCESS_TOKEN] }

    val roleFlow: Flow<String?> =
        context.dataStore.data.map { it[Keys.ROLE] }

    val namaFlow: Flow<String?> =
        context.dataStore.data.map { it[Keys.NAMA] }

    // Tambahan: membaca ID akun yang sedang login
    val userIdFlow: Flow<String?> =
        context.dataStore.data.map { it[Keys.USER_ID] }

    suspend fun saveSession(
        access: String,
        refresh: String,
        role: String,
        userId: Int,
        nama: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = access
            prefs[Keys.REFRESH_TOKEN] = refresh
            prefs[Keys.ROLE] = role
            prefs[Keys.USER_ID] = userId.toString()
            prefs[Keys.NAMA] = nama
        }
    }

    suspend fun getAccessToken(): String? =
        context.dataStore.data.map { it[Keys.ACCESS_TOKEN] }.first()

    suspend fun getRefreshToken(): String? =
        context.dataStore.data.map { it[Keys.REFRESH_TOKEN] }.first()

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}