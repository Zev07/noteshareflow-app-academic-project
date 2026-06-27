package com.example.noteshare.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Espelho do RFC 7807 que o backend devolve em erros (application/problem+json).
 */
@JsonClass(generateAdapter = true)
data class ProblemDetailDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val instance: String? = null,
    val timestamp: String? = null,
    /** Mapa { campo → mensagem } quando o backend devolve erros de Bean Validation. */
    val errors: Map<String, String>? = null
)
