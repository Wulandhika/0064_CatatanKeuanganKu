
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.DashboardDto

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface DashboardApiService {

    // ============================================
    // RINGKASAN DASHBOARD PENGGUNA
    // ============================================

    @GET("api/dashboard")
    suspend fun getDashboard(
        @Header("Authorization") authorization: String,
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): Response<ApiResponse<DashboardDto>>
}
