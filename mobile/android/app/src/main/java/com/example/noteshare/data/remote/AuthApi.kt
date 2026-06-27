package com.example.noteshare.data.remote

import com.example.noteshare.data.remote.dto.ForgotPasswordRequestDto
import com.example.noteshare.data.remote.dto.LoginRequestDto
import com.example.noteshare.data.remote.dto.LoginResponseDto
import com.example.noteshare.data.remote.dto.RegisterRequestDto
import com.example.noteshare.data.remote.dto.ResetPasswordRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto)

    @POST("auth/logout")
    suspend fun logout()

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequestDto)

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequestDto)
}
