package com.example.noteshare.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Representação mínima do Page<T> do Spring Data.
 * Só capturamos os campos que de fato usamos; o resto do JSON é ignorado pelo Moshi.
 */
@JsonClass(generateAdapter = true)
data class PageDto<T>(
    val content: List<T>,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val number: Int = 0,
    val size: Int = 0,
    val first: Boolean = true,
    val last: Boolean = true,
    val empty: Boolean = false
)
