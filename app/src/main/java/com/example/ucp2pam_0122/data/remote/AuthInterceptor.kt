package com.example.ucp2pam_0122.data.remote

import com.example.ucp2pam_0122.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager,
    private val onUnauthorized: (() -> Unit)? = null
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isPublicAuthEndpoint = path.endsWith("/auth/login") || path.endsWith("/auth/register")

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!isPublicAuthEndpoint) {
            val token = sessionManager.getCachedToken()
                ?: runBlocking { sessionManager.getToken() }
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(requestBuilder.build())

        // Layer Authorization: jika backend menolak token (401/403) pada endpoint terproteksi,
        // otomatis bersihkan sesi agar pengguna diarahkan kembali ke halaman Login.
        if (!isPublicAuthEndpoint && (response.code == 401 || response.code == 403)) {
            runBlocking { sessionManager.clearSession() }
            onUnauthorized?.invoke()
        }

        return response
    }
}
