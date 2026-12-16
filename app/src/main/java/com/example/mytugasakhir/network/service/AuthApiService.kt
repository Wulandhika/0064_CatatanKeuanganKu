
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.AuthResponse
import com.example.mytugasakhir.network.dto.LoginRequest
import com.example.mytugasakhir.network.dto.RefreshTokenRequest
import com.example.mytugasakhir.network.dto.RegisterRequest
import com.example.mytugasakhir.network.dto.RegisterResponse

import com.google.gson.JsonElement

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {

    // ============================================
    // REGISTER
    // ============================================

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<RegisterResponse>>

    // ============================================
    // LOGIN
    // ============================================

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthResponse>>

    // ============================================
    // REFRESH TOKEN
    // ============================================

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<AuthResponse>>

    // ============================================
    // LOGOUT
    // ============================================

    @POST("api/auth/logout")
    suspend fun logout(
        @Header("Authorization") authorization: String
    ): Response<ApiResponse<JsonElement>>
}
