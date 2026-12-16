
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient
import com.example.mytugasakhir.network.dto.BudgetDto
import com.example.mytugasakhir.network.dto.CreateBudgetRequest
import com.example.mytugasakhir.network.dto.UpdateBudgetRequest
import com.example.mytugasakhir.network.dto.DeleteBudgetResponse
import com.example.mytugasakhir.network.service.BudgetApiService
import com.example.mytugasakhir.session.SessionApiManager

import java.math.BigDecimal

class BudgetRepository(

    private val sessionApiManager: SessionApiManager,

    private val budgetApiService: BudgetApiService =
        RetrofitClient.budgetApiService

) {

    // ============================================
    // TAMBAH ANGGARAN BULANAN
    // ============================================

    suspend fun createBudget(
        categoryId: Long,
        limitAmount: BigDecimal,
        month: Int,
        year: Int
    ): ApiResult<BudgetDto> {

        if (categoryId <= 0L) {
            return invalidCategoryId()
        }

        if (!isValidAmount(limitAmount)) {
            return invalidAmount()
        }

        if (!isValidPeriod(month, year)) {
            return invalidPeriod()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            budgetApiService.createBudget(

                authorization = authorization,

                request = CreateBudgetRequest(

                    categoryId = categoryId.toString(),

                    limitAmount = limitAmount
                        .stripTrailingZeros()
                        .toPlainString(),

                    month = month,

                    year = year
                )
            )
        }
    }

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER ANGGARAN
    // ============================================

    suspend fun getBudgets(
        query: String? = null,
        categoryId: Long? = null,
        month: Int? = null,
        year: Int? = null
    ): ApiResult<List<BudgetDto>> {

        if (categoryId != null && categoryId <= 0L) {
            return invalidCategoryId()
        }

        if (
            (month != null && month !in 1..12) ||
            (year != null && year !in 1900..9999) ||
            (month != null && year == null)
        ) {
            return invalidPeriod()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            budgetApiService.getBudgets(

                authorization = authorization,

                query = query
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() },

                categoryId = categoryId?.toString(),

                month = month,

                year = year
            )
        }
    }

    // ============================================
    // DETAIL ANGGARAN
    // ============================================

    suspend fun getBudgetById(
        id: Long
    ): ApiResult<BudgetDto> {

        if (id <= 0L) {
            return invalidBudgetId()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            budgetApiService.getBudgetById(
                authorization = authorization,
                id = id.toString()
            )
        }
    }

    // ============================================
    // EDIT ANGGARAN
    // ============================================

    suspend fun updateBudget(
        id: Long,
        categoryId: Long? = null,
        limitAmount: BigDecimal? = null,
        month: Int? = null,
        year: Int? = null
    ): ApiResult<BudgetDto> {

        if (id <= 0L) {
            return invalidBudgetId()
        }

        if (categoryId != null && categoryId <= 0L) {
            return invalidCategoryId()
        }

        if (
            limitAmount != null &&
            !isValidAmount(limitAmount)
        ) {
            return invalidAmount()
        }

        if (
            (month != null && month !in 1..12) ||
            (year != null && year !in 1900..9999)
        ) {
            return invalidPeriod()
        }

        if (
            categoryId == null &&
            limitAmount == null &&
            month == null &&
            year == null
        ) {

            return ApiResult.Error(
                message = "Tidak ada perubahan anggaran.",
                code = "EMPTY_UPDATE"
            )
        }

        return sessionApiManager.authenticatedCall { authorization ->

            budgetApiService.updateBudget(

                authorization = authorization,

                id = id.toString(),

                request = UpdateBudgetRequest(

                    categoryId = categoryId?.toString(),

                    limitAmount = limitAmount
                        ?.stripTrailingZeros()
                        ?.toPlainString(),

                    month = month,

                    year = year
                )
            )
        }
    }

    // ============================================
    // HAPUS ANGGARAN
    // ============================================

    suspend fun deleteBudget(
        id: Long
    ): ApiResult<DeleteBudgetResponse> {

        if (id <= 0L) {
            return invalidBudgetId()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            budgetApiService.deleteBudget(
                authorization = authorization,
                id = id.toString()
            )
        }
    }

    // ============================================
    // VALIDASI NOMINAL ANGGARAN
    // ============================================

    private fun isValidAmount(
        amount: BigDecimal
    ): Boolean {

        val normalized = amount.stripTrailingZeros()

        return normalized > BigDecimal.ZERO &&
                normalized <= BigDecimal("9999999999999.99") &&
                normalized.scale() <= 2
    }

    // ============================================
    // VALIDASI PERIODE
    // ============================================

    private fun isValidPeriod(
        month: Int,
        year: Int
    ): Boolean {

        return month in 1..12 &&
                year in 1900..9999
    }

    // ============================================
    // PESAN ERROR VALIDASI
    // ============================================

    private fun invalidAmount(): ApiResult.Error {

        return ApiResult.Error(
            message = "Nominal anggaran harus lebih dari nol, maksimal dua angka desimal, dan tidak melebihi batas maksimal.",
            code = "INVALID_BUDGET_AMOUNT"
        )
    }

    private fun invalidPeriod(): ApiResult.Error {

        return ApiResult.Error(
            message = "Periode bulan atau tahun anggaran tidak valid.",
            code = "INVALID_BUDGET_PERIOD"
        )
    }

    private fun invalidBudgetId(): ApiResult.Error {

        return ApiResult.Error(
            message = "ID anggaran tidak valid.",
            code = "INVALID_BUDGET_ID"
        )
    }

    private fun invalidCategoryId(): ApiResult.Error {

        return ApiResult.Error(
            message = "ID kategori tidak valid.",
            code = "INVALID_CATEGORY_ID"
        )
    }
}
