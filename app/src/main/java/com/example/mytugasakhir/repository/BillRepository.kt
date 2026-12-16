
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient
import com.example.mytugasakhir.network.dto.BillDto
import com.example.mytugasakhir.network.dto.CreateBillRequest
import com.example.mytugasakhir.network.dto.UpdateBillRequest
import com.example.mytugasakhir.network.dto.DeleteBillResponse
import com.example.mytugasakhir.network.service.BillApiService
import com.example.mytugasakhir.session.SessionApiManager

import java.math.BigDecimal

class BillRepository(

    private val sessionApiManager: SessionApiManager,

    private val billApiService: BillApiService =
        RetrofitClient.billApiService

) {

    // ============================================
    // TAMBAH TAGIHAN
    // ============================================

    suspend fun createBill(
        billName: String,
        amount: BigDecimal,
        dueDate: String,
        notes: String? = null
    ): ApiResult<BillDto> {

        if (billName.isBlank()) {
            return invalidBillName()
        }

        if (!isValidAmount(amount)) {
            return invalidAmount()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            billApiService.createBill(

                authorization = authorization,

                request = CreateBillRequest(

                    billName = billName.trim(),

                    amount = amount
                        .stripTrailingZeros()
                        .toPlainString(),

                    dueDate = dueDate.trim(),

                    notes = notes
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    // ============================================
    // DAFTAR, PENCARIAN, DAN FILTER TAGIHAN
    // ============================================

    suspend fun getBills(
        query: String? = null,
        status: String? = null,
        startDate: String? = null,
        endDate: String? = null
    ): ApiResult<List<BillDto>> {

        val normalizedStatus = status
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.isNotEmpty() }

        if (
            normalizedStatus != null &&
            !isValidStatus(normalizedStatus)
        ) {
            return invalidStatus()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            billApiService.getBills(

                authorization = authorization,

                query = query
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() },

                status = normalizedStatus,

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
    // DETAIL TAGIHAN
    // ============================================

    suspend fun getBillById(
        id: Long
    ): ApiResult<BillDto> {

        if (id <= 0L) {
            return invalidBillId()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            billApiService.getBillById(
                authorization = authorization,
                id = id.toString()
            )
        }
    }

    // ============================================
    // EDIT TAGIHAN
    // ============================================

    suspend fun updateBill(
        id: Long,
        billName: String? = null,
        amount: BigDecimal? = null,
        dueDate: String? = null,
        status: String? = null,
        notes: String? = null
    ): ApiResult<BillDto> {

        if (id <= 0L) {
            return invalidBillId()
        }

        if (billName != null && billName.isBlank()) {
            return invalidBillName()
        }

        if (amount != null && !isValidAmount(amount)) {
            return invalidAmount()
        }

        val normalizedStatus = status
            ?.trim()
            ?.lowercase()

        if (
            normalizedStatus != null &&
            !isValidStatus(normalizedStatus)
        ) {
            return invalidStatus()
        }

        if (
            billName == null &&
            amount == null &&
            dueDate == null &&
            status == null &&
            notes == null
        ) {

            return ApiResult.Error(
                message = "Tidak ada perubahan tagihan.",
                code = "EMPTY_UPDATE"
            )
        }

        return sessionApiManager.authenticatedCall { authorization ->

            billApiService.updateBill(

                authorization = authorization,

                id = id.toString(),

                request = UpdateBillRequest(

                    billName = billName?.trim(),

                    amount = amount
                        ?.stripTrailingZeros()
                        ?.toPlainString(),

                    dueDate = dueDate?.trim(),

                    status = normalizedStatus,

                    // String kosong menghapus catatan.
                    // Null berarti catatan tidak diubah.

                    notes = notes?.trim()
                )
            )
        }
    }

    // ============================================
    // UBAH STATUS TAGIHAN
    // ============================================

    suspend fun updateBillStatus(
        id: Long,
        status: String
    ): ApiResult<BillDto> {

        return updateBill(
            id = id,
            status = status
        )
    }

    // ============================================
    // HAPUS TAGIHAN
    // ============================================

    suspend fun deleteBill(
        id: Long
    ): ApiResult<DeleteBillResponse> {

        if (id <= 0L) {
            return invalidBillId()
        }

        return sessionApiManager.authenticatedCall { authorization ->

            billApiService.deleteBill(
                authorization = authorization,
                id = id.toString()
            )
        }
    }

    // ============================================
    // VALIDASI NOMINAL TAGIHAN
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
    // VALIDASI STATUS
    // ============================================

    private fun isValidStatus(
        status: String
    ): Boolean {

        return status == "belum_lunas" ||
                status == "lunas"
    }

    // ============================================
    // PESAN ERROR VALIDASI
    // ============================================

    private fun invalidBillId(): ApiResult.Error {

        return ApiResult.Error(
            message = "ID tagihan tidak valid.",
            code = "INVALID_BILL_ID"
        )
    }

    private fun invalidBillName(): ApiResult.Error {

        return ApiResult.Error(
            message = "Nama tagihan wajib diisi.",
            code = "INVALID_BILL_NAME"
        )
    }

    private fun invalidAmount(): ApiResult.Error {

        return ApiResult.Error(
            message = "Nominal tagihan harus lebih dari nol, maksimal dua angka desimal, dan tidak melebihi batas maksimal.",
            code = "INVALID_BILL_AMOUNT"
        )
    }

    private fun invalidStatus(): ApiResult.Error {

        return ApiResult.Error(
            message = "Status tagihan harus belum_lunas atau lunas.",
            code = "INVALID_BILL_STATUS"
        )
    }
}
