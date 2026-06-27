package com.example.noteshare.domain.model

import java.time.Instant

data class Note(
    val id: Long,
    val title: String,
    val content: String?,
    val authorName: String,
    val createdAt: Instant,
    val updatedAt: Instant?,
    val categories: List<Category> = emptyList(),
    val isPending: Boolean = false,
    val isPublic: Boolean = false
)
