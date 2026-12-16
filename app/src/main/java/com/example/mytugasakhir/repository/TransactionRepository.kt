
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient

import com.example.mytugasakhir.network.dto.TransactionDto
import com.example.mytugasakhir.network.dto.CreateTransactionRequest
import com.example.mytugasakhir.network.dto.UpdateTransactionRequest
import com.example.mytugasakhir.network.dto.DeleteTransactionResponse

import com.example.mytugasakhir.network.service.TransactionApiService
import com.example.mytugasakhir.session.SessionApiManager

import java.math.BigDecimal

class TransactionRepository(

    private val sessionApiManager: SessionApiManager,

    private val transactionApiService: TransactionApiService =
        RetrofitClient.transactionApiService

) {

    // ============================================
    // TAMBAH TRANSAKSI
    // ============================================

    suspend fun createTransaction(
        categoryId: Long,
        amount: BigDecimal,
        transactionDate: String,
        description: String? = null
    ): ApiResult<TransactionDto> {

        if (categoryId <= 0L) {
            return invalidCategoryId()
        }

        if (!isValidAmount(amount)) {
            return invalidAmount()
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            transactionApiService.createTransaction(

                authorization = authorization,

                request = CreateTransactionRequest(

                    categoryId = categoryId.toString(),

                    amount = amount
                        .stripTrailingZeros()
                        .toPlainString(),

                    transactionDate = transactionDate.trim(),

                    description = description
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER TRANSAKSI
    // ============================================

    suspend fun getTransactions(
        query: String? = null,
        categoryId: Long? = null,
        type: String? = null,
        month: Int? = null,
        year: Int? = null,
        startDate: String? = null,
        endDate: String? = null
    ): ApiResult<List<TransactionDto>> {

        if (categoryId != null && categoryId <= 0L) {
            return invalidCategoryId()
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            transactionApiService.getTransactions(

                authorization = authorization,

                query = query
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() },

                categoryId = categoryId?.toString(),

                type = type
                    ?.trim()
                    ?.lowercase()
                    ?.takeIf { it.isNotEmpty() },

                month = month,

                year = year,

                startDate = startDate
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() },

                endDate = endDate
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            )
        }
    }

    // ============================================
    // DETAIL TRANSAKSI
    // ============================================

    suspend fun getTransactionById(
        id: Long
    ): ApiResult<TransactionDto> {

        if (id <= 0L) {
            return invalidTransactionId()
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            transactionApiService.getTransactionById(

                authorization = authorization,

                id = id.toString()
            )
        }
    }

    // ============================================
    // EDIT TRANSAKSI
    // ============================================

    suspend fun updateTransaction(
        id: Long,
        categoryId: Long? = null,
        amount: BigDecimal? = null,
        transactionDate: String? = null,
        description: String? = null
    ): ApiResult<TransactionDto> {

        if (id <= 0L) {
            return invalidTransactionId()
        }

        if (categoryId != null && categoryId <= 0L) {
            return invalidCategoryId()
        }

        if (amount != null && !isValidAmount(amount)) {
            return invalidAmount()
        }

        if (
            categoryId == null &&
            amount == null &&
            transactionDate == null &&
            description == null
        ) {

            return ApiResult.Error(
                message = "Tidak ada perubahan transaksi.",
                code = "EMPTY_UPDATE"
            )
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            transactionApiService.updateTransaction(

                authorization = authorization,

                id = id.toString(),

                request = UpdateTransactionRequest(

                    categoryId = categoryId?.toString(),

                    amount = amount
                        ?.stripTrailingZeros()
                        ?.toPlainString(),

                    transactionDate = transactionDate?.trim(),

                    // String kosong menghapus deskripsi lama.
                    // Null berarti deskripsi tidak diubah.

                    description = description?.trim()
                )
            )
        }
    }

    // ============================================
    // HAPUS TRANSAKSI
    // ============================================

    suspend fun deleteTransaction(
        id: Long
    ): ApiResult<DeleteTransactionResponse> {

        if (id <= 0L) {
            return invalidTransactionId()
        }

        return sessionApiManager.authenticatedCall {

                authorization ->

            transactionApiService.deleteTransaction(

                authorization = authorization,

                id = id.toString()
            )
        }
    }

    // ============================================
    // VALIDASI NOMINAL TRANSAKSI
    // ============================================

    private fun isValidAmount(
        amount: BigDecimal
    ): Boolean {

        val normalized = amount.stripTrailingZeros()

        return normalized > BigDecimal.ZERO &&
                normalized <= BigDecimal("9999999999999.99") &&
                normalized.scale() <= 2
    }

    private fun invalidAmount(): ApiResult.Error {

        return ApiResult.Error(
            message = "Nominal transaksi harus lebih dari nol, maksimal dua angka desimal, dan tidak melebihi batas maksimal.",
            code = "INVALID_TRANSACTION_AMOUNT"
        )
    }

    // ============================================
    // VALIDASI ID TRANSAKSI
    // ============================================

    private fun invalidTransactionId(): ApiResult.Error {

        return ApiResult.Error(
            message = "ID transaksi tidak valid.",
            code = "INVALID_TRANSACTION_ID"
        )
    }

    // ============================================
    // VALIDASI ID KATEGORI
    // ============================================

    private fun invalidCategoryId(): ApiResult.Error {

        return ApiResult.Error(
            message = "ID kategori tidak valid.",
            code = "INVALID_CATEGORY_ID"
        )
    }
}
