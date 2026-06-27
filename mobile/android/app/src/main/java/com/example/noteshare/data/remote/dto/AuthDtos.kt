package com.example.noteshare.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequestDto(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class RegisterRequestDto(
    val email: String,
    val username: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class LoginResponseDto(
    val token: String,
    val type: String
)

@JsonClass(generateAdapter = true)
data class ForgotPasswordRequestDto(val email: String)

@JsonClass(generateAdapter = true)
data class ResetPasswordRequestDto(val token: String, val newPassword: String)
