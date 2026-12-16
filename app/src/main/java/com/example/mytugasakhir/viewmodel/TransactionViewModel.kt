
package com.example.mytugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.dto.TransactionDto
import com.example.mytugasakhir.repository.TransactionRepository
import com.example.mytugasakhir.session.SessionManager

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import java.math.BigDecimal
import java.time.LocalDate

// ============================================
// TRANSACTION UI STATE
// ============================================

data class TransactionUiState(
    val transactions: List<TransactionDto> = emptyList(),
    val selectedTransaction: TransactionDto? = null,

    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val selectedType: String? = null,
    val selectedMonth: Int? = null,
    val selectedYear: Int? = null,
    val startDate: String? = null,
    val endDate: String? = null,

    val isLoading: Boolean = false,
    val isDetailLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,

    val isCreateSuccess: Boolean = false,
    val isUpdateSuccess: Boolean = false,
    val isDeleteSuccess: Boolean = false,

    val errorMessage: String? = null,
    val successMessage: String? = null
)

// ============================================
// TRANSACTION VIEWMODEL
// ============================================

class TransactionViewModel(
    private val transactionRepository: TransactionRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(TransactionUiState())

    val uiState: StateFlow<TransactionUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var detailJob: Job? = null
    private var mutationJob: Job? = null

    private var sessionGeneration = 0L
    private var listGeneration = 0L
    private var detailGeneration = 0L

    // ============================================
    // PANTAU PERUBAHAN AKUN
    // ============================================

    init {
        viewModelScope.launch {

            sessionManager.session
                .map { it?.userId }
                .distinctUntilChanged()
                .collect { userId ->

                    clearTransactions()

                    if (userId != null) {
                        loadTransactions()
                    }
                }
        }
    }

    // ============================================
    // DAFTAR TRANSAKSI
    // ============================================

    fun loadTransactions(
        query: String = _uiState.value.searchQuery,
        categoryId: Long? = _uiState.value.selectedCategoryId,
        type: String? = _uiState.value.selectedType,
        month: Int? = _uiState.value.selectedMonth,
        year: Int? = _uiState.value.selectedYear,
        startDate: String? = _uiState.value.startDate,
        endDate: String? = _uiState.value.endDate
    ) {

        val userId = sessionManager.session.value?.userId
            ?: return

        loadJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++listGeneration

        _uiState.update {
            it.copy(
                searchQuery = query,
                selectedCategoryId = categoryId,
                selectedType = type,
                selectedMonth = month,
                selectedYear = year,
                startDate = startDate,
                endDate = endDate,
                isLoading = true,
                errorMessage = null
            )
        }

        loadJob = viewModelScope.launch {

            try {

                val result =
                    transactionRepository.getTransactions(
                        query = query,
                        categoryId = categoryId,
                        type = type,
                        month = month,
                        year = year,
                        startDate = startDate,
                        endDate = endDate
                    )

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != listGeneration
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        _uiState.update {
                            it.copy(
                                transactions = result.data.orEmpty(),
                                errorMessage = null
                            )
                        }
                    }

                    is ApiResult.Error -> {

                        _uiState.update {
                            it.copy(
                                transactions = emptyList(),
                                errorMessage = result.message
                            )
                        }
                    }
                }

            } catch (error: CancellationException) {
                throw error

            } catch (_: Exception) {

                if (
                    isCurrentSession(userId, generation) &&
                    requestId == listGeneration
                ) {
                    showError("Daftar transaksi gagal dimuat.")
                }

            } finally {

                if (
                    isCurrentSession(userId, generation) &&
                    requestId == listGeneration
                ) {
                    _uiState.update {
                        it.copy(isLoading = false)
                    }
                }
            }
        }
    }

    // ============================================
    // PENCARIAN TRANSAKSI
    // ============================================

    fun searchTransactions(query: String) {
        loadTransactions(query = query)
    }

    // ============================================
    // FILTER KATEGORI
    // ============================================

    fun filterByCategory(categoryId: Long?) {
        loadTransactions(categoryId = categoryId)
    }

    // ============================================
    // FILTER JENIS TRANSAKSI
    // ============================================

    fun filterByType(type: String?) {
        loadTransactions(type = type)
    }

    // ============================================
    // FILTER BULAN DAN TAHUN
    // ============================================

    fun filterByPeriod(month: Int?, year: Int?) {

        if (
            (month != null && month !in 1..12) ||
            (year != null && year !in 1..9999) ||
            (month != null && year == null)
        ) {
            showError("Periode transaksi tidak valid.")
            return
        }

        loadTransactions(
            month = month,
            year = year,
            startDate = null,
            endDate = null
        )
    }

    // ============================================
    // FILTER RENTANG TANGGAL
    // ============================================

    fun filterByDateRange(
        startDate: String?,
        endDate: String?
    ) {

        val start = startDate?.trim()
            ?.takeIf { it.isNotEmpty() }

        val end = endDate?.trim()
            ?.takeIf { it.isNotEmpty() }

        if (
            (start != null && !isValidDate(start)) ||
            (end != null && !isValidDate(end))
        ) {
            showError("Rentang tanggal tidak valid.")
            return
        }

        if (
            start != null &&
            end != null &&
            LocalDate.parse(start).isAfter(LocalDate.parse(end))
        ) {
            showError(
                "Tanggal awal tidak boleh melebihi tanggal akhir."
            )
            return
        }

        loadTransactions(
            month = null,
            year = null,
            startDate = start,
            endDate = end
        )
    }

    // ============================================
    // RESET FILTER DAN REFRESH
    // ============================================

    fun resetFilters() {
        loadTransactions(
            query = "",
            categoryId = null,
            type = null,
            month = null,
            year = null,
            startDate = null,
            endDate = null
        )
    }

    fun refreshTransactions() {
        loadTransactions()
    }

    // ============================================
    // DETAIL TRANSAKSI
    // ============================================

    fun loadTransactionDetail(id: Long) {

        val userId = sessionManager.session.value?.userId
            ?: return

        if (id <= 0L) {
            showError("ID transaksi tidak valid.")
            return
        }

        detailJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++detailGeneration

        _uiState.update {
            it.copy(
                selectedTransaction = null,
                isDetailLoading = true,
                errorMessage = null
            )
        }

        detailJob = viewModelScope.launch {

            try {

                val result =
                    transactionRepository.getTransactionById(id)

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != detailGeneration
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        _uiState.update {
                            it.copy(
                                selectedTransaction = result.data,
                                errorMessage =
                                    if (result.data == null) {
                                        "Detail transaksi tidak tersedia."
                                    } else {
                                        null
                                    }
                            )
                        }
                    }

                    is ApiResult.Error -> {
                        showError(result.message)
                    }
                }

            } catch (error: CancellationException) {
                throw error

            } catch (_: Exception) {

                if (
                    isCurrentSession(userId, generation) &&
                    requestId == detailGeneration
                ) {
                    showError("Detail transaksi gagal dimuat.")
                }

            } finally {

                if (
                    isCurrentSession(userId, generation) &&
                    requestId == detailGeneration
                ) {
                    _uiState.update {
                        it.copy(isDetailLoading = false)
                    }
                }
            }
        }
    }

    // ============================================
    // TAMBAH TRANSAKSI
    // ============================================

    fun createTransaction(
        categoryId: Long,
        amount: BigDecimal,
        transactionDate: String,
        description: String? = null
    ) {

        if (
            !validateTransaction(
                categoryId,
                amount,
                transactionDate,
                description
            )
        ) return

        executeMutation(operation = "create") {

            transactionRepository.createTransaction(
                categoryId = categoryId,
                amount = amount,
                transactionDate = transactionDate.trim(),
                description = description?.trim()
            )
        }
    }

    // ============================================
    // EDIT TRANSAKSI
    // ============================================

    fun updateTransaction(
        id: Long,
        categoryId: Long,
        amount: BigDecimal,
        transactionDate: String,
        description: String? = null
    ) {

        if (id <= 0L) {
            showError("ID transaksi tidak valid.")
            return
        }

        if (
            !validateTransaction(
                categoryId,
                amount,
                transactionDate,
                description
            )
        ) return

        executeMutation(operation = "update") {

            transactionRepository.updateTransaction(
                id = id,
                categoryId = categoryId,
                amount = amount,
                transactionDate = transactionDate.trim(),
                description = description?.trim().orEmpty()
            )
        }
    }

    // ============================================
    // HAPUS TRANSAKSI
    // ============================================

    fun deleteTransaction(id: Long) {

        if (id <= 0L) {
            showError("ID transaksi tidak valid.")
            return
        }

        executeMutation(operation = "delete") {
            transactionRepository.deleteTransaction(id)
        }
    }

    // ============================================
    // PROSES TAMBAH, EDIT, DAN HAPUS
    // ============================================

    private fun executeMutation(
        operation: String,
        action: suspend () -> ApiResult<*>
    ) {

        if (
            _uiState.value.isSaving ||
            _uiState.value.isDeleting
        ) return

        val userId = sessionManager.session.value?.userId
            ?: return

        val generation = sessionGeneration

        loadJob?.cancel()
        detailJob?.cancel()

        listGeneration++
        detailGeneration++

        _uiState.update {
            it.copy(
                isLoading = false,
                isDetailLoading = false,
                isSaving = operation != "delete",
                isDeleting = operation == "delete",

                isCreateSuccess = false,
                isUpdateSuccess = false,
                isDeleteSuccess = false,

                errorMessage = null,
                successMessage = null
            )
        }

        mutationJob = viewModelScope.launch {

            try {

                val result = action()

                if (
                    !isCurrentSession(userId, generation)
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        _uiState.update {
                            it.copy(

                                selectedTransaction =
                                    when (operation) {

                                        "delete" -> null

                                        "update" ->
                                            result.data as? TransactionDto

                                        else ->
                                            it.selectedTransaction
                                    },

                                isCreateSuccess =
                                    operation == "create",

                                isUpdateSuccess =
                                    operation == "update",

                                isDeleteSuccess =
                                    operation == "delete",

                                successMessage = result.message,
                                errorMessage = null
                            )
                        }

                        loadTransactions()
                    }

                    is ApiResult.Error -> {
                        showError(result.message)
                    }
                }

            } catch (error: CancellationException) {
                throw error

            } catch (_: Exception) {

                if (
                    isCurrentSession(userId, generation)
                ) {
                    showError(
                        "Operasi transaksi gagal. Silakan coba lagi."
                    )
                }

            } finally {

                if (
                    isCurrentSession(userId, generation)
                ) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isDeleting = false
                        )
                    }
                }
            }
        }
    }

    // ============================================
    // VALIDASI INPUT TRANSAKSI
    // ============================================

    private fun validateTransaction(
        categoryId: Long,
        amount: BigDecimal,
        transactionDate: String,
        description: String?
    ): Boolean {

        val normalizedAmount = amount.stripTrailingZeros()

        when {

            categoryId <= 0L -> {
                showError("Silakan pilih kategori transaksi.")
                return false
            }

            normalizedAmount <= BigDecimal.ZERO -> {
                showError("Nominal transaksi harus lebih dari nol.")
                return false
            }

            normalizedAmount > BigDecimal("9999999999999.99") ||
                    normalizedAmount.scale() > 2 -> {

                showError("Nominal transaksi tidak valid.")
                return false
            }

            !isValidDate(transactionDate.trim()) -> {

                showError(
                    "Tanggal transaksi tidak valid. Gunakan format YYYY-MM-DD."
                )
                return false
            }

            (description?.trim()?.length ?: 0) > 255 -> {

                showError("Deskripsi maksimal 255 karakter.")
                return false
            }
        }

        return true
    }

    // ============================================
    // VALIDASI TANGGAL
    // ============================================

    private fun isValidDate(value: String): Boolean {

        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(value)) {
            return false
        }

        return try {
            LocalDate.parse(value).year in 1..9999
        } catch (_: Exception) {
            false
        }
    }

    // ============================================
    // PEMERIKSAAN SESI AKTIF
    // ============================================

    private fun isCurrentSession(
        userId: Long,
        generation: Long
    ): Boolean {

        return sessionManager.session.value?.userId == userId &&
                sessionGeneration == generation
    }

    // ============================================
    // BERSIHKAN DATA SAAT AKUN BERGANTI
    // ============================================

    fun clearTransactions() {

        sessionGeneration++
        listGeneration++
        detailGeneration++

        loadJob?.cancel()
        detailJob?.cancel()
        mutationJob?.cancel()

        loadJob = null
        detailJob = null
        mutationJob = null

        _uiState.value = TransactionUiState()
    }

    // ============================================
    // PESAN ERROR
    // ============================================

    private fun showError(message: String) {

        _uiState.update {
            it.copy(
                errorMessage = message,
                successMessage = null
            )
        }
    }

    fun clearMessages() {

        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null
            )
        }
    }

    // ============================================
    // RESET STATUS OPERASI
    // ============================================

    fun resetActionStatus() {

        _uiState.update {
            it.copy(
                isCreateSuccess = false,
                isUpdateSuccess = false,
                isDeleteSuccess = false,
                errorMessage = null,
                successMessage = null
            )
        }
    }
}
