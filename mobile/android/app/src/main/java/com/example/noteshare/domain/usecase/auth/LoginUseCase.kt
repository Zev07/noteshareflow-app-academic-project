package com.example.noteshare.domain.usecase.auth

import com.example.noteshare.domain.model.AuthToken
import com.example.noteshare.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthToken> = runCatching {
        require(email.isNotBlank()) { "Email obrigatório" }
        require(password.length >= 6) { "Senha deve ter pelo menos 6 caracteres" }
        repository.login(email.trim(), password)
    }
}
