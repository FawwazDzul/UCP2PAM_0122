package com.example.ucp2pam_0122.util

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>
    data class Error(
        val message: String,
        val code: Int? = null,
        val isUnauthorized: Boolean = false
    ) : ApiResult<Nothing>
}
