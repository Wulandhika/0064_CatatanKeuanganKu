
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.SavingsGoalDto
import com.example.mytugasakhir.network.dto.CreateSavingsGoalRequest
import com.example.mytugasakhir.network.dto.UpdateSavingsGoalRequest
import com.example.mytugasakhir.network.dto.DeleteSavingsGoalResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SavingsGoalApiService {

    // ============================================
    // TAMBAH TARGET TABUNGAN
    // ============================================

    @POST("api/savings-goals")
    suspend fun createSavingsGoal(
        @Header("Authorization") authorization: String,
        @Body request: CreateSavingsGoalRequest
    ): Response<ApiResponse<SavingsGoalDto>>

    // ============================================
    // DAFTAR DAN PENCARIAN TARGET TABUNGAN
    // ============================================

    @GET("api/savings-goals")
    suspend fun getSavingsGoals(
        @Header("Authorization") authorization: String,
        @Query("q") query: String? = null
    ): Response<ApiResponse<List<SavingsGoalDto>>>

    // ============================================
    // DETAIL TARGET TABUNGAN
    // ============================================

    @GET("api/savings-goals/{id}")
    suspend fun getSavingsGoalById(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<SavingsGoalDto>>

    // ============================================
    // EDIT TARGET DAN PROGRES TABUNGAN
    // ============================================

    @PATCH("api/savings-goals/{id}")
    suspend fun updateSavingsGoal(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateSavingsGoalRequest
    ): Response<ApiResponse<SavingsGoalDto>>

    // ============================================
    // HAPUS TARGET TABUNGAN
    // ============================================

    @DELETE("api/savings-goals/{id}")
    suspend fun deleteSavingsGoal(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<DeleteSavingsGoalResponse>>
}
