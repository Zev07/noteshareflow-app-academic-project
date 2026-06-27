package com.example.noteshare.domain.repository

import com.example.noteshare.domain.model.AuthToken

interface AuthRepository {
    suspend fun login(email: String, password: String): AuthToken
    suspend fun register(email: String, username: String, password: String)
    suspend fun logout()
    suspend fun forgotPassword(email: String)
    suspend fun resetPassword(token: String, newPassword: String)
}
