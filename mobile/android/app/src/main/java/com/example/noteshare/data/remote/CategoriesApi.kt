package com.example.noteshare.data.remote

import com.example.noteshare.data.remote.dto.CategoryRequestDto
import com.example.noteshare.data.remote.dto.CategoryResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CategoriesApi {

    @GET("categories")
    suspend fun list(): List<CategoryResponseDto>

    @POST("categories")
    suspend fun create(@Body body: CategoryRequestDto): CategoryResponseDto

    @PUT("categories/{id}")
    suspend fun update(@Path("id") id: Long, @Body body: CategoryRequestDto): CategoryResponseDto

    @DELETE("categories/{id}")
    suspend fun delete(@Path("id") id: Long)
}
