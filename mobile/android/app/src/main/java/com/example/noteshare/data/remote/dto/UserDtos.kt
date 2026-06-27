package com.example.noteshare.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserResponseDto(
    val id: Long,
    val email: String,
    val username: String,
    val name: String?,
    val createdAt: String?,
    val avatarUrl: String?
)

@JsonClass(generateAdapter = true)
data class UpdateProfileRequestDto(
    val name: String
)

@JsonClass(generateAdapter = true)
data class ChangePasswordRequestDto(
    val oldPassword: String,
    val newPassword: String
)
