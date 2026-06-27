package com.example.noteshare.data.repository

import com.example.noteshare.data.remote.UsersApi
import com.example.noteshare.data.remote.dto.ChangePasswordRequestDto
import com.example.noteshare.data.remote.dto.UpdateProfileRequestDto
import com.example.noteshare.data.remote.dto.UserResponseDto
import com.example.noteshare.domain.model.User
import com.example.noteshare.domain.repository.UsersRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class UsersRepositoryImpl @Inject constructor(
    private val api: UsersApi
) : UsersRepository {

    override suspend fun getMe(): User =
        api.getMe().toDomain()

    override suspend fun updateName(name: String): User =
        api.updateProfile(UpdateProfileRequestDto(name = name)).toDomain()

    override suspend fun uploadAvatar(file: File): User {
        val contentType = when (file.extension.lowercase()) {
            "png" -> "image/png"
            else -> "image/jpeg"
        }
        val requestBody = file.asRequestBody(contentType.toMediaType())
        val part = MultipartBody.Part.createFormData("file", file.name, requestBody)
        return api.uploadAvatar(part).toDomain()
    }

    override suspend fun changePassword(oldPassword: String, newPassword: String) {
        api.changePassword(ChangePasswordRequestDto(oldPassword, newPassword))
    }

    private fun UserResponseDto.toDomain(): User = User(
        id = id,
        email = email,
        username = username,
        name = name,
        avatarUrl = avatarUrl
    )
}
