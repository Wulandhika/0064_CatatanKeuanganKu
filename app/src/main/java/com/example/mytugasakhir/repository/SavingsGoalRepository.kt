
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient
import com.example.mytugasakhir.network.dto.SavingsGoalDto
import com.example.mytugasakhir.network.dto.CreateSavingsGoalRequest
import com.example.mytugasakhir.network.dto.UpdateSavingsGoalRequest
import com.example.mytugasakhir.network.dto.DeleteSavingsGoalResponse
import com.example.mytugasakhir.network.service.SavingsGoalApiService
import com.example.mytugasakhir.session.SessionApiManager

import java.math.BigDecimal

class SavingsGoalRepository(

    private val sessionApiManager: SessionApiManager,

    private val savingsGoalApiService: SavingsGoalApiService =
        RetrofitClient.savingsGoalApiService

) {

    // ============================================
    // TAMBAH TARGET TABUNGAN
    // ============================================

    suspend fun createSavingsGoal(
        goalName: String,
        targetAmount: BigDecimal,
        targetDate: String? = null
    ): ApiResult<SavingsGoalDto> {

        if (goalName.isBlank()) {
            return invalidGoalName()
        }

        if (!isValidAmount(targetAmount, false)) {
            return invalidTargetAmount()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            savingsGoalApiService.createSavingsGoal(

                authorization = authorization,

                request = CreateSavingsGoalRequest(
                    goalName = goalName.trim(),

                    targetAmount = targetAmount
                        .stripTrailingZeros()
                        .toPlainString(),

                    targetDate = targetDate
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    // ============================================
    // DAFTAR DAN PENCARIAN TARGET TABUNGAN
    // ============================================

    suspend fun getSavingsGoals(
        query: String? = null
    ): ApiResult<List<SavingsGoalDto>> {

        return sessionApiManager.authenticatedCall { authorization ->

            savingsGoalApiService.getSavingsGoals(

                authorization = authorization,

                query = query
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            )
        }
    }

    // ============================================
    // DETAIL TARGET TABUNGAN
    // ============================================

    suspend fun getSavingsGoalById(
        id: Long
    ): ApiResult<SavingsGoalDto> {

        if (id <= 0L) {
            return invalidGoalId()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            savingsGoalApiService.getSavingsGoalById(
                authorization = authorization,
                id = id.toString()
            )
        }
    }

    // ============================================
    // EDIT TARGET DAN PROGRES TABUNGAN
    // ============================================

    suspend fun updateSavingsGoal(
        id: Long,
        goalName: String? = null,
        targetAmount: BigDecimal? = null,
        currentAmount: BigDecimal? = null,
        targetDate: String? = null
    ): ApiResult<SavingsGoalDto> {

        if (id <= 0L) {
            return invalidGoalId()
        }

        if (goalName != null && goalName.isBlank()) {
            return invalidGoalName()
        }

        if (
            targetAmount != null &&
            !isValidAmount(targetAmount, false)
        ) {
            return invalidTargetAmount()
        }

        if (
            currentAmount != null &&
            !isValidAmount(currentAmount, true)
        ) {

            return ApiResult.Error(
                message = "Nominal tabungan terkumpul tidak valid.",
                code = "INVALID_CURRENT_AMOUNT"
            )
        }

        if (
            goalName == null &&
            targetAmount == null &&
            currentAmount == null &&
            targetDate == null
        ) {

            return ApiResult.Error(
                message = "Tidak ada perubahan target tabungan.",
                code = "EMPTY_UPDATE"
            )
        }

        return sessionApiManager.authenticatedCall { authorization ->

            savingsGoalApiService.updateSavingsGoal(

                authorization = authorization,

                id = id.toString(),

                request = UpdateSavingsGoalRequest(

                    goalName = goalName?.trim(),

                    targetAmount = targetAmount
                        ?.stripTrailingZeros()
                        ?.toPlainString(),

                    currentAmount = currentAmount
                        ?.stripTrailingZeros()
                        ?.toPlainString(),

                    // String kosong menghapus tanggal target.
                    // Null berarti tanggal tidak diubah.

                    targetDate = targetDate?.trim()
                )
            )
        }
    }

    // ============================================
    // HAPUS TARGET TABUNGAN
    // ============================================

    suspend fun deleteSavingsGoal(
        id: Long
    ): ApiResult<DeleteSavingsGoalResponse> {

        if (id <= 0L) {
            return invalidGoalId()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            savingsGoalApiService.deleteSavingsGoal(
                authorization = authorization,
                id = id.toString()
            )
        }
    }

    // ============================================
    // VALIDASI NOMINAL
    // ============================================

    private fun isValidAmount(
        amount: BigDecimal,
        allowZero: Boolean
    ): Boolean {

        val normalized = amount.stripTrailingZeros()

        val validMinimum = if (allowZero) {
            normalized >= BigDecimal.ZERO
        } else {
            normalized > BigDecimal.ZERO
        }

        return validMinimum &&
                normalized <= BigDecimal("9999999999999.99") &&
                normalized.scale() <= 2
    }

    private fun invalidGoalId(): ApiResult.Error {

        return ApiResult.Error(
            message = "ID target tabungan tidak valid.",
            code = "INVALID_SAVINGS_GOAL_ID"
        )
    }

    private fun invalidGoalName(): ApiResult.Error {

        return ApiResult.Error(
            message = "Nama target tabungan wajib diisi.",
            code = "INVALID_GOAL_NAME"
        )
    }

    private fun invalidTargetAmount(): ApiResult.Error {

        return ApiResult.Error(
            message = "Nominal target harus lebih dari nol dan maksimal dua angka desimal serta tidak melebihi batas maksimal.",
            code = "INVALID_TARGET_AMOUNT"
        )
    }
}
