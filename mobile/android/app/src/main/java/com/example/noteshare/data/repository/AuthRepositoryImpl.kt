package com.example.noteshare.data.repository

import com.example.noteshare.core.storage.TokenStorage
import com.example.noteshare.data.remote.AuthApi
import com.example.noteshare.data.remote.dto.ForgotPasswordRequestDto
import com.example.noteshare.data.remote.dto.LoginRequestDto
import com.example.noteshare.data.remote.dto.RegisterRequestDto
import com.example.noteshare.data.remote.dto.ResetPasswordRequestDto
import com.example.noteshare.domain.model.AuthToken
import com.example.noteshare.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthToken {
        val res = api.login(LoginRequestDto(email, password))
        tokenStorage.save(res.token)
        return AuthToken(res.token)
    }

    override suspend fun register(email: String, username: String, password: String) {
        api.register(RegisterRequestDto(email = email, username = username, password = password))
        // Backend retorna 201 sem body — fazemos auto-login para já jogar o usuário no AppGraph.
        login(email, password)
    }

    override suspend fun logout() {
        // Best-effort: tenta revogar no servidor. Se falhar, ainda limpamos local.
        runCatching { api.logout() }
        tokenStorage.clear()
    }

    override suspend fun forgotPassword(email: String) {
        api.forgotPassword(ForgotPasswordRequestDto(email))
    }

    override suspend fun resetPassword(token: String, newPassword: String) {
        api.resetPassword(ResetPasswordRequestDto(token, newPassword))
    }
}
