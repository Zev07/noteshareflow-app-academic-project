package com.example.noteshare.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CategoryRequestDto(
    val name: String,
    val color: String?
)
