package com.example.noteshare.core.network

import com.example.noteshare.data.remote.dto.ProblemDetailDto
import com.squareup.moshi.Moshi
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Converte exceções de rede/HTTP em mensagens prontas pra UI.
 *
 * - HttpException com body RFC 7807 → "Título — Detalhe" + primeiro erro de campo se houver.
 * - HttpException sem body útil → mensagem genérica por código.
 * - IOException (sem rede / DNS / timeout) → "Sem conexão com o servidor".
 * - Qualquer outra → fallback pra Throwable.message ou texto genérico.
 */
@Singleton
class ApiErrorMapper @Inject constructor(moshi: Moshi) {

    private val adapter = moshi.adapter(ProblemDetailDto::class.java)

    fun toMessage(t: Throwable): String = when (t) {
        is HttpException -> humanize(t)
        is IOException -> "Sem conexão com o servidor"
        else -> t.message ?: "Erro inesperado"
    }

    private fun humanize(ex: HttpException): String {
        val body = runCatching { ex.response()?.errorBody()?.string() }.getOrNull()
        val problem = body?.let { runCatching { adapter.fromJson(it) }.getOrNull() }

        if (problem != null) {
            val base = problem.detail ?: problem.title
            val firstFieldError = problem.errors?.entries?.firstOrNull()?.let { "${it.key}: ${it.value}" }
            return when {
                base != null && firstFieldError != null -> "$base ($firstFieldError)"
                base != null -> base
                firstFieldError != null -> firstFieldError
                else -> defaultForCode(ex.code())
            }
        }
        return defaultForCode(ex.code())
    }

    private fun defaultForCode(code: Int): String = when (code) {
        400 -> "Requisição inválida"
        401 -> "Sessão expirada — faça login novamente"
        403 -> "Você não tem permissão"
        404 -> "Recurso não encontrado"
        409 -> "Conflito de dados"
        429 -> "Muitas tentativas — tente novamente em instantes"
        in 500..599 -> "Falha no servidor — tente novamente"
        else -> "Erro de rede (HTTP $code)"
    }
}
