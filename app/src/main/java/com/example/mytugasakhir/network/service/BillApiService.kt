
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.BillDto
import com.example.mytugasakhir.network.dto.CreateBillRequest
import com.example.mytugasakhir.network.dto.UpdateBillRequest
import com.example.mytugasakhir.network.dto.DeleteBillResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BillApiService {

    // ============================================
    // TAMBAH TAGIHAN
    // ============================================

    @POST("api/bills")
    suspend fun createBill(
        @Header("Authorization") authorization: String,
        @Body request: CreateBillRequest
    ): Response<ApiResponse<BillDto>>

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER TAGIHAN
    // ============================================

    @GET("api/bills")
    suspend fun getBills(
        @Header("Authorization") authorization: String,
        @Query("q") query: String? = null,
        @Query("status") status: String? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<List<BillDto>>>

    // ============================================
    // DETAIL TAGIHAN
    // ============================================

    @GET("api/bills/{id}")
    suspend fun getBillById(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<BillDto>>

    // ============================================
    // EDIT TAGIHAN DAN STATUS PEMBAYARAN
    // ============================================

    @PATCH("api/bills/{id}")
    suspend fun updateBill(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateBillRequest
    ): Response<ApiResponse<BillDto>>

    // ============================================
    // HAPUS TAGIHAN
    // ============================================

    @DELETE("api/bills/{id}")
    suspend fun deleteBill(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<DeleteBillResponse>>
}
