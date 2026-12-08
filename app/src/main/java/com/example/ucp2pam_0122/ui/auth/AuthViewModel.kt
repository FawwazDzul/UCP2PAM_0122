package com.example.ucp2pam_0122.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0122.data.local.UserSession
import com.example.ucp2pam_0122.data.repository.AuthRepository
import com.example.ucp2pam_0122.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isLoading: Boolean = false,
    val session: UserSession = UserSession(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val registerSuccess: Boolean = false
) {
    val isLoggedIn: Boolean
        get() = session.isLoggedIn
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            var verifiedOnce = false
            authRepository.sessionFlow.collect { session ->
                _uiState.update {
                    it.copy(
                        session = session,
                        isCheckingSession = false
                    )
                }
                if (session.isLoggedIn && !verifiedOnce) {
                    verifiedOnce = true
                    verifyExistingSession()
                }
            }
        }
    }

    private fun verifyExistingSession() {
        viewModelScope.launch {
            when (val result = authRepository.verifySession()) {
                is ApiResult.Error -> {
                    if (result.isUnauthorized) {
                        _uiState.update {
                            it.copy(
                                errorMessage = "Sesi Anda telah kadaluarsa. Silakan login kembali."
                            )
                        }
                    }
                }
                is ApiResult.Success -> Unit
            }
        }
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        val validationError = validateLoginInput(cleanEmail, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = authRepository.login(cleanEmail, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            session = result.data,
                            successMessage = result.message,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        val validationError = validateRegisterInput(username, email, password, confirmPassword)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    registerSuccess = false
                )
            }
            when (val result = authRepository.register(username, email, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "${result.data}. Silakan login menggunakan akun Anda.",
                            registerSuccess = true,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            registerSuccess = false
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update {
                it.copy(
                    session = UserSession(),
                    errorMessage = null,
                    successMessage = "Anda telah keluar dari akun."
                )
            }
        }
    }

    fun handleUnauthorized(message: String = "Sesi tidak valid atau kadaluarsa. Silakan login kembali.") {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update {
                it.copy(
                    session = UserSession(),
                    errorMessage = message,
                    successMessage = null
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                registerSuccess = false
            )
        }
    }

    fun consumeRegisterSuccess() {
        _uiState.update { it.copy(registerSuccess = false) }
    }

    companion object {
        fun validateLoginInput(email: String, password: String): String? {
            if (email.isBlank()) return "Email wajib diisi."
            if (!isValidEmailFormat(email)) return "Format email tidak valid."
            if (password.isBlank()) return "Password wajib diisi."
            return null
        }

        fun validateRegisterInput(
            username: String,
            email: String,
            password: String,
            confirmPassword: String
        ): String? {
            val cleanUser = username.trim()
            if (cleanUser.isBlank()) return "Username wajib diisi."
            if (cleanUser.length < 3) return "Username minimal 3 karakter."
            if (cleanUser.any { it.isWhitespace() }) return "Username tidak boleh mengandung spasi."
            if (email.isBlank()) return "Email wajib diisi."
            if (!isValidEmailFormat(email.trim())) return "Format email tidak valid."
            if (password.length < 8) return "Password minimal 8 karakter."
            if (password != confirmPassword) return "Konfirmasi password tidak cocok."
            return null
        }

        private fun isValidEmailFormat(email: String): Boolean {
            return try {
                Patterns.EMAIL_ADDRESS?.matcher(email)?.matches()
                    ?: Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email)
            } catch (_: Exception) {
                Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email)
            }
        }

        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
