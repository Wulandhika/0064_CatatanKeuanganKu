
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.BudgetDto
import com.example.mytugasakhir.network.dto.CreateBudgetRequest
import com.example.mytugasakhir.network.dto.UpdateBudgetRequest
import com.example.mytugasakhir.network.dto.DeleteBudgetResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BudgetApiService {

    // ============================================
    // TAMBAH ANGGARAN
    // ============================================

    @POST("api/budgets")
    suspend fun createBudget(
        @Header("Authorization") authorization: String,
        @Body request: CreateBudgetRequest
    ): Response<ApiResponse<BudgetDto>>

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER ANGGARAN
    // ============================================

    @GET("api/budgets")
    suspend fun getBudgets(
        @Header("Authorization") authorization: String,
        @Query("q") query: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): Response<ApiResponse<List<BudgetDto>>>

    // ============================================
    // DETAIL ANGGARAN
    // ============================================

    @GET("api/budgets/{id}")
    suspend fun getBudgetById(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<BudgetDto>>

    // ============================================
    // EDIT ANGGARAN
    // ============================================

    @PATCH("api/budgets/{id}")
    suspend fun updateBudget(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateBudgetRequest
    ): Response<ApiResponse<BudgetDto>>

    // ============================================
    // HAPUS ANGGARAN
    // ============================================

    @DELETE("api/budgets/{id}")
    suspend fun deleteBudget(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<DeleteBudgetResponse>>
}
