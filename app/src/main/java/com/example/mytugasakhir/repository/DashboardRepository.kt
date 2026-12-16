
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient
import com.example.mytugasakhir.network.dto.DashboardDto
import com.example.mytugasakhir.network.service.DashboardApiService
import com.example.mytugasakhir.session.SessionApiManager

class DashboardRepository(

    private val sessionApiManager: SessionApiManager,

    private val dashboardApiService: DashboardApiService =
        RetrofitClient.dashboardApiService

) {

    // ============================================
    // AMBIL RINGKASAN DASHBOARD
    // ============================================

    suspend fun getDashboard(
        month: Int? = null,
        year: Int? = null
    ): ApiResult<DashboardDto> {

        // Bulan dan tahun harus dikirim bersamaan.
        // Jika keduanya null, gunakan periode berjalan.

        if (
            (month == null && year != null) ||
            (month != null && year == null)
        ) {

            return ApiResult.Error(
                message = "Bulan dan tahun harus diisi secara bersamaan.",
                code = "INVALID_DASHBOARD_PERIOD"
            )
        }

        if (
            (month != null && month !in 1..12) ||
            (year != null && year !in 1900..9999)
        ) {

            return ApiResult.Error(
                message = "Periode dashboard tidak valid.",
                code = "INVALID_DASHBOARD_PERIOD"
            )
        }

        return sessionApiManager.authenticatedCall { authorization ->

            dashboardApiService.getDashboard(

                authorization = authorization,

                month = month,

                year = year
            )
        }
    }
}
