
package com.example.mytugasakhir.network.service

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.TransactionDto
import com.example.mytugasakhir.network.dto.CreateTransactionRequest
import com.example.mytugasakhir.network.dto.UpdateTransactionRequest
import com.example.mytugasakhir.network.dto.DeleteTransactionResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApiService {

    // ============================================
    // TAMBAH TRANSAKSI
    // ============================================

    @POST("api/transactions")
    suspend fun createTransaction(
        @Header("Authorization") authorization: String,
        @Body request: CreateTransactionRequest
    ): Response<ApiResponse<TransactionDto>>

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER TRANSAKSI
    // ============================================

    @GET("api/transactions")
    suspend fun getTransactions(
        @Header("Authorization") authorization: String,
        @Query("q") query: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("type") type: String? = null,
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<List<TransactionDto>>>

    // ============================================
    // DETAIL TRANSAKSI
    // ============================================

    @GET("api/transactions/{id}")
    suspend fun getTransactionById(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<TransactionDto>>

    // ============================================
    // EDIT TRANSAKSI
    // ============================================

    @PATCH("api/transactions/{id}")
    suspend fun updateTransaction(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateTransactionRequest
    ): Response<ApiResponse<TransactionDto>>

    // ============================================
    // HAPUS TRANSAKSI
    // ============================================

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): Response<ApiResponse<DeleteTransactionResponse>>
}
