package com.gamaangana.models

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val createdAt: String,
    val updatedAt: String
)

data class RegisterRequest(
    val name: String
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)
