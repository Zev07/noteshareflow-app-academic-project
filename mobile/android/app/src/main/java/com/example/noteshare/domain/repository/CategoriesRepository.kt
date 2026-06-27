package com.example.noteshare.domain.repository

import com.example.noteshare.domain.model.Category

interface CategoriesRepository {
    suspend fun list(): List<Category>
    suspend fun create(name: String, color: String?): Category
    suspend fun update(id: Long, name: String, color: String?): Category
    suspend fun delete(id: Long)
}
