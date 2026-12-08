package com.example.ucp2pam_0122.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class LoginResponse(
    val success: Boolean = true,
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class RegisterResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: UserDto? = null
)

data class ProfileResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: UserDto? = null
)

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

data class ApiErrorResponse(
    val success: Boolean = false,
    val message: String? = null,
    @SerializedName("errors")
    val errors: List<ValidationErrorItem>? = null
)
