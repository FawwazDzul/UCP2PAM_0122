package com.example.ucp2pam_0122

import android.content.Context
import com.example.ucp2pam_0122.data.local.SessionManager
import com.example.ucp2pam_0122.data.remote.ApiService
import com.example.ucp2pam_0122.data.remote.RetrofitClient
import com.example.ucp2pam_0122.data.repository.AuthRepository
import com.example.ucp2pam_0122.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AppContainer(context: Context) {

    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    val sessionManager: SessionManager = SessionManager(context.applicationContext)

    val apiService: ApiService = RetrofitClient.createApiService(
        sessionManager = sessionManager,
        onUnauthorized = {
            _unauthorizedEvents.tryEmit(Unit)
        }
    )

    val authRepository: AuthRepository = AuthRepository(
        apiService = apiService,
        sessionManager = sessionManager
    )

    val hewanRepository: HewanRepository = HewanRepository(
        apiService = apiService
    )
}
