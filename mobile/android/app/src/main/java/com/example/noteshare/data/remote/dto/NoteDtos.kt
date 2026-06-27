package com.example.noteshare.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class NoteRequestDto(
    val title: String,
    val content: String?,
    val isPublic: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class CategoryResponseDto(
    val id: Long,
    val name: String,
    val color: String?
)

@JsonClass(generateAdapter = true)
data class NoteResponseDto(
    val id: Long,
    val title: String,
    val content: String?,
    val authorName: String,
    // ISO-8601 LocalDateTime (sem timezone), ex.: "2026-06-23T14:30:00"
    val createdAt: String,
    val updatedAt: String?,
    val categories: Set<CategoryResponseDto> = emptySet(),
    val isPublic: Boolean? = false
)
