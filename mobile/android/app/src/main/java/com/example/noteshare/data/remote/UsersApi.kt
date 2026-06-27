package com.example.noteshare.data.remote

import com.example.noteshare.data.remote.dto.ChangePasswordRequestDto
import com.example.noteshare.data.remote.dto.UpdateProfileRequestDto
import com.example.noteshare.data.remote.dto.UserResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part

interface UsersApi {

    @GET("users/me")
    suspend fun getMe(): UserResponseDto

    @PUT("users/me")
    suspend fun updateProfile(@Body body: UpdateProfileRequestDto): UserResponseDto

    @Multipart
    @POST("users/me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): UserResponseDto

    @PATCH("users/me/password")
    suspend fun changePassword(@Body body: ChangePasswordRequestDto)
}
