package com.example.ucp2pam_0122.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ternakku_session"
)

data class UserSession(
    val token: String = "",
    val userId: String = "",
    val username: String = "",
    val email: String = ""
) {
    val isLoggedIn: Boolean
        get() = token.isNotBlank()
}

class SessionManager(private val context: Context) {

    @Volatile
    private var cachedToken: String? = null

    val sessionFlow: Flow<UserSession> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[KEY_TOKEN].orEmpty()
        cachedToken = token.ifBlank { null }
        UserSession(
            token = token,
            userId = prefs[KEY_USER_ID].orEmpty(),
            username = prefs[KEY_USERNAME].orEmpty(),
            email = prefs[KEY_EMAIL].orEmpty()
        )
    }

    suspend fun getToken(): String? {
        cachedToken?.let { if (it.isNotBlank()) return it }
        val token = context.sessionDataStore.data.first()[KEY_TOKEN].orEmpty()
        cachedToken = token.ifBlank { null }
        return cachedToken
    }

    fun getCachedToken(): String? = cachedToken

    suspend fun saveSession(
        token: String,
        userId: String,
        username: String,
        email: String
    ) {
        cachedToken = token
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USERNAME] = username
            prefs[KEY_EMAIL] = email
        }
    }

    suspend fun clearSession() {
        cachedToken = null
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_EMAIL = stringPreferencesKey("email")
    }
}
