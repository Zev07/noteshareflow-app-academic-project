package com.example.noteshare.domain.model

data class User(
    val id: Long,
    val email: String,
    val username: String,
    val name: String?,
    val avatarUrl: String?
)
