package com.example.noteshare.domain.repository

import com.example.noteshare.domain.model.User
import java.io.File

interface UsersRepository {
    suspend fun getMe(): User
    suspend fun updateName(name: String): User
    suspend fun uploadAvatar(file: File): User
    suspend fun changePassword(oldPassword: String, newPassword: String)
}
