package com.example.noteshare.data.repository

import com.example.noteshare.data.remote.CategoriesApi
import com.example.noteshare.data.remote.dto.CategoryRequestDto
import com.example.noteshare.data.remote.dto.CategoryResponseDto
import com.example.noteshare.domain.model.Category
import com.example.noteshare.domain.repository.CategoriesRepository
import javax.inject.Inject

class CategoriesRepositoryImpl @Inject constructor(
    private val api: CategoriesApi
) : CategoriesRepository {

    override suspend fun list(): List<Category> =
        api.list().map { it.toDomain() }

    override suspend fun create(name: String, color: String?): Category =
        api.create(CategoryRequestDto(name = name, color = color)).toDomain()

    override suspend fun update(id: Long, name: String, color: String?): Category =
        api.update(id, CategoryRequestDto(name = name, color = color)).toDomain()

    override suspend fun delete(id: Long) {
        api.delete(id)
    }

    private fun CategoryResponseDto.toDomain(): Category = Category(
        id = id,
        name = name,
        color = color
    )
}
