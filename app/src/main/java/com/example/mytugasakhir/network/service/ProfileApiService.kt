
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.ProfileDto
import com.example.mytugasakhir.network.dto.UpdateProfileRequest

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH

interface ProfileApiService {

    // ============================================
    // LIHAT PROFIL PENGGUNA
    // ============================================

    @GET("api/me")
    suspend fun getProfile(
        @Header("Authorization") authorization: String
    ): Response<ApiResponse<ProfileDto>>

    // ============================================
    // EDIT PROFIL PENGGUNA
    // ============================================

    @PATCH("api/me")
    suspend fun updateProfile(
        @Header("Authorization") authorization: String,
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<ProfileDto>>
}
