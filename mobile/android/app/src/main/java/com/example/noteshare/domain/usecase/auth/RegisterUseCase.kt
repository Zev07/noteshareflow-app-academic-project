package com.example.noteshare.domain.usecase.auth

import com.example.noteshare.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        username: String,
        password: String
    ): Result<Unit> = runCatching {
        require(username.isNotBlank()) { "Username obrigatório" }
        require(email.contains("@")) { "Email inválido" }
        require(password.length >= 6) { "Senha deve ter pelo menos 6 caracteres" }
        repository.register(email.trim(), username.trim(), password)
    }
}
