package com.example.ucp2pam_0122.data.repository

import com.example.ucp2pam_0122.data.local.SessionManager
import com.example.ucp2pam_0122.data.local.UserSession
import com.example.ucp2pam_0122.data.model.LoginRequest
import com.example.ucp2pam_0122.data.model.RegisterRequest
import com.example.ucp2pam_0122.data.model.UserDto
import com.example.ucp2pam_0122.data.remote.ApiService
import com.example.ucp2pam_0122.util.ApiResult
import com.example.ucp2pam_0122.util.FormatUtils
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    val sessionFlow: Flow<UserSession> = sessionManager.sessionFlow

    suspend fun login(email: String, password: String): ApiResult<UserSession> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val response = apiService.login(LoginRequest(email = cleanEmail, password = password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.token.orEmpty()
                val user = body?.user
                if (token.isNotBlank() && user != null) {
                    val resolvedEmail = user.email?.ifBlank { cleanEmail } ?: cleanEmail
                    sessionManager.saveSession(
                        token = token,
                        userId = user.id,
                        username = user.username,
                        email = resolvedEmail
                    )
                    ApiResult.Success(
                        data = UserSession(
                            token = token,
                            userId = user.id,
                            username = user.username,
                            email = resolvedEmail
                        ),
                        message = body?.message ?: "Login berhasil"
                    )
                } else {
                    ApiResult.Error(
                        message = "Respon login tidak lengkap dari server.",
                        code = response.code()
                    )
                }
            } else {
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Email atau password salah"),
                    code = response.code(),
                    isUnauthorized = response.code() == 401 || response.code() == 403
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): ApiResult<String> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim().lowercase(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Registrasi berhasil! Silakan login."
                ApiResult.Success(data = msg, message = msg)
            } else {
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Registrasi gagal"),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }

    suspend fun verifySession(): ApiResult<UserDto> {
        return try {
            val token = sessionManager.getToken()
            if (token.isNullOrBlank()) {
                return ApiResult.Error(
                    message = "Belum login",
                    code = 401,
                    isUnauthorized = true
                )
            }
            val response = apiService.getProfile()
            if (response.isSuccessful) {
                val user = response.body()?.data
                if (user != null) {
                    sessionManager.saveSession(
                        token = token,
                        userId = user.id,
                        username = user.username,
                        email = user.email.orEmpty()
                    )
                    ApiResult.Success(data = user)
                } else {
                    ApiResult.Error(message = "Data profil kosong", code = response.code())
                }
            } else {
                val isUnauth = response.code() == 401 || response.code() == 403
                if (isUnauth) {
                    sessionManager.clearSession()
                }
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Sesi tidak valid"),
                    code = response.code(),
                    isUnauthorized = isUnauth
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}
