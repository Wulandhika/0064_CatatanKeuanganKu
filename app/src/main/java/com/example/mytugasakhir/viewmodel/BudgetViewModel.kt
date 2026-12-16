
package com.example.mytugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.dto.BudgetDto
import com.example.mytugasakhir.repository.BudgetRepository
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
import java.time.YearMonth
import java.time.ZoneId

// ============================================
// BUDGET UI STATE
// ============================================

data class BudgetUiState(
    val budgets: List<BudgetDto> = emptyList(),
    val selectedBudget: BudgetDto? = null,

    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,

    val selectedMonth: Int =
        YearMonth.now(ZoneId.of("Asia/Jakarta")).monthValue,

    val selectedYear: Int =
        YearMonth.now(ZoneId.of("Asia/Jakarta")).year,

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
// BUDGET VIEWMODEL
// ============================================

class BudgetViewModel(
    private val budgetRepository: BudgetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())

    val uiState: StateFlow<BudgetUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var detailJob: Job? = null
    private var mutationJob: Job? = null

    private var sessionGeneration = 0L
    private var listGeneration = 0L
    private var detailGeneration = 0L

    // Pantau perubahan akun.
    init {
        viewModelScope.launch {
            sessionManager.session
                .map { it?.userId }
                .distinctUntilChanged()
                .collect { userId ->

                    clearBudgets()

                    if (userId != null) {
                        loadBudgets()
                    }
                }
        }
    }

    // ============================================
    // DAFTAR ANGGARAN
    // ============================================

    fun loadBudgets(
        query: String = _uiState.value.searchQuery,
        categoryId: Long? = _uiState.value.selectedCategoryId,
        month: Int = _uiState.value.selectedMonth,
        year: Int = _uiState.value.selectedYear
    ) {
        val userId = sessionManager.session.value?.userId
            ?: return

        if (month !in 1..12 || year !in 1900..9999) {
            showError("Periode anggaran tidak valid.")
            return
        }

        if (categoryId != null && categoryId <= 0L) {
            showError("Kategori anggaran tidak valid.")
            return
        }

        loadJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++listGeneration

        _uiState.update {
            it.copy(
                searchQuery = query,
                selectedCategoryId = categoryId,
                selectedMonth = month,
                selectedYear = year,
                budgets = emptyList(),
                isLoading = true,
                errorMessage = null
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val result = budgetRepository.getBudgets(
                    query = query,
                    categoryId = categoryId,
                    month = month,
                    year = year
                )

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != listGeneration
                ) return@launch

                when (result) {
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(
                                budgets = result.data.orEmpty(),
                                errorMessage = if (result.data == null) {
                                    "Data anggaran tidak tersedia."
                                } else null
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
                    requestId == listGeneration
                ) {
                    showError("Daftar anggaran gagal dimuat.")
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
    // PENCARIAN DAN FILTER
    // ============================================

    fun searchBudgets(query: String) {
        loadBudgets(query = query)
    }

    fun filterByCategory(categoryId: Long?) {
        loadBudgets(categoryId = categoryId)
    }

    fun changePeriod(month: Int, year: Int) {
        loadBudgets(
            month = month,
            year = year
        )
    }

    fun refreshBudgets() {
        loadBudgets()
    }

    fun resetFilters() {
        loadBudgets(
            query = "",
            categoryId = null
        )
    }

    // ============================================
    // DETAIL ANGGARAN
    // ============================================

    fun loadBudgetDetail(id: Long) {
        val userId = sessionManager.session.value?.userId
            ?: return

        if (id <= 0L) {
            showError("ID anggaran tidak valid.")
            return
        }

        detailJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++detailGeneration

        _uiState.update {
            it.copy(
                selectedBudget = null,
                isDetailLoading = true,
                errorMessage = null
            )
        }

        detailJob = viewModelScope.launch {
            try {
                val result = budgetRepository.getBudgetById(id)

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != detailGeneration
                ) return@launch

                when (result) {
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(
                                selectedBudget = result.data,
                                errorMessage = if (result.data == null) {
                                    "Detail anggaran tidak tersedia."
                                } else null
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
                    showError("Detail anggaran gagal dimuat.")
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
    // TAMBAH ANGGARAN
    // ============================================


    fun createBudget(
        categoryId: Long,
        limitAmount: BigDecimal,
        month: Int,
        year: Int
    ) {
        if (!validateBudget(
                categoryId, limitAmount, month, year
            )
        ) return

        executeMutation(operation = "create") {
            budgetRepository.createBudget(
                categoryId = categoryId,
                limitAmount = limitAmount,
                month = month,
                year = year
            )
        }
    }

    // ============================================
    // EDIT ANGGARAN
    // ============================================

    fun updateBudget(
        id: Long,
        categoryId: Long,
        limitAmount: BigDecimal,
        month: Int,
        year: Int
    ) {
        if (id <= 0L) {
            showError("ID anggaran tidak valid.")
            return
        }

        if (!validateBudget(
                categoryId, limitAmount, month, year
            )
        ) return

        executeMutation(operation = "update") {
            budgetRepository.updateBudget(
                id = id,
                categoryId = categoryId,
                limitAmount = limitAmount,
                month = month,
                year = year
            )
        }
    }

    // ============================================
    // HAPUS ANGGARAN
    // ============================================

    fun deleteBudget(id: Long) {
        if (id <= 0L) {
            showError("ID anggaran tidak valid.")
            return
        }

        executeMutation(operation = "delete") {
            budgetRepository.deleteBudget(id)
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
                                selectedBudget = when (operation) {
                                    "delete" -> null
                                    "create", "update" ->
                                        result.data as? BudgetDto
                                    else -> it.selectedBudget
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

                        loadBudgets()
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
                        "Operasi anggaran gagal. Silakan coba lagi."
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
    // VALIDASI INPUT ANGGARAN
    // ============================================

    private fun validateBudget(
        categoryId: Long,
        limitAmount: BigDecimal,
        month: Int,
        year: Int
    ): Boolean {

        val amount = limitAmount.stripTrailingZeros()

        when {
            categoryId <= 0L -> {
                showError(
                    "Silakan pilih kategori pengeluaran."
                )
                return false
            }

            amount <= BigDecimal.ZERO -> {
                showError(
                    "Nominal anggaran harus lebih dari nol."
                )
                return false
            }

            amount > BigDecimal("9999999999999.99") ||
                    amount.scale() > 2 -> {
                showError("Nominal anggaran tidak valid.")
                return false
            }

            month !in 1..12 || year !in 1900..9999 -> {
                showError("Periode anggaran tidak valid.")
                return false
            }
        }

        return true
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

    fun clearBudgets() {
        sessionGeneration++
        listGeneration++
        detailGeneration++

        loadJob?.cancel()
        detailJob?.cancel()
        mutationJob?.cancel()

        loadJob = null
        detailJob = null
        mutationJob = null

        _uiState.value = BudgetUiState()
    }

    // ============================================
    // PESAN ERROR DAN RESET STATUS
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
