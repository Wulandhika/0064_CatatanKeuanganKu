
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
import java.time.YearMonth
import java.time.ZoneId

data class ReportUiState(
    val month: Int =
        YearMonth.now(ZoneId.of("Asia/Jakarta")).monthValue,
    val year: Int =
        YearMonth.now(ZoneId.of("Asia/Jakarta")).year,
    val ownerId: Long? = null,
    val transactions: List<TransactionDto> = emptyList(),
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val isLoading: Boolean = false,
    val isLoaded: Boolean = false,
    val errorMessage: String? = null
) {
    val balance: BigDecimal
        get() = totalIncome.subtract(totalExpense)

    val transactionCount: Int
        get() = transactions.size
}

class ReportViewModel(
    private val transactionRepository: TransactionRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())

    val uiState: StateFlow<ReportUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var sessionGeneration = 0L
    private var requestGeneration = 0L

    // Pantau pergantian akun.
    init {
        viewModelScope.launch {
            sessionManager.session
                .map { it?.userId }
                .distinctUntilChanged()
                .collect {
                    clearReport()
                }
        }
    }

    // AMBIL LAPORAN BERDASARKAN PERIODE
    fun loadReport(
        month: Int = _uiState.value.month,
        year: Int = _uiState.value.year
    ) {
        val userId = sessionManager.session.value?.userId
            ?: return

        if (month !in 1..12 || year !in 1900..9999) {
            showError("Periode laporan tidak valid.")
            return
        }

        loadJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++requestGeneration

        _uiState.value = ReportUiState(
            month = month,
            year = year,
            ownerId = userId,
            isLoading = true
        )

        loadJob = viewModelScope.launch {
            try {
                val result = transactionRepository.getTransactions(
                    month = month,
                    year = year
                )

                if (
                    !isCurrentRequest(
                        userId, generation, requestId
                    )
                ) return@launch

                when (result) {
                    is ApiResult.Success -> {
                        val transactions = result.data

                        if (transactions == null) {
                            showError("Data laporan tidak tersedia.")
                            return@launch
                        }

                        var income = BigDecimal.ZERO
                        var expense = BigDecimal.ZERO

                        for (transaction in transactions) {
                            val amount =
                                transaction.amount.toBigDecimalOrNull()

                            if (amount == null ||
                                amount <= BigDecimal.ZERO
                            ) {
                                showError("Nominal transaksi tidak valid.")
                                return@launch
                            }

                            when (transaction.type) {
                                "income" -> {
                                    income = income.add(amount)
                                }

                                "expense" -> {
                                    expense = expense.add(amount)
                                }

                                else -> {
                                    showError("Jenis transaksi tidak valid.")
                                    return@launch
                                }
                            }
                        }

                        _uiState.update {
                            it.copy(
                                transactions = transactions.toList(),
                                totalIncome = income,
                                totalExpense = expense,
                                isLoaded = true,
                                errorMessage = null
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
                    isCurrentRequest(
                        userId, generation, requestId
                    )
                ) {
                    showError(
                        "Laporan gagal dimuat. Silakan coba lagi."
                    )
                }

            } finally {
                if (
                    isCurrentRequest(
                        userId, generation, requestId
                    )
                ) {
                    _uiState.update {
                        it.copy(isLoading = false)
                    }
                }
            }
        }
    }

    // GANTI PERIODE LAPORAN
    fun changePeriod(month: Int, year: Int) {
        loadReport(month, year)
    }

    // MUAT ULANG LAPORAN
    fun refreshReport() {
        loadReport()
    }

    // AMBIL TRANSAKSI UNTUK EKSPOR
    fun getTransactionsForExport(
        month: Int,
        year: Int
    ): List<TransactionDto>? {

        val state = _uiState.value
        val userId = sessionManager.session.value?.userId
            ?: return null

        if (
            state.ownerId != userId ||
            state.isLoading ||
            !state.isLoaded ||
            state.errorMessage != null ||
            state.month != month ||
            state.year != year
        ) return null

        return state.transactions.toList()
    }

    // PEMERIKSAAN REQUEST DAN SESI
    private fun isCurrentRequest(
        userId: Long,
        generation: Long,
        requestId: Long
    ): Boolean {
        return sessionManager.session.value?.userId == userId &&
                sessionGeneration == generation &&
                requestGeneration == requestId
    }

    // BERSIHKAN LAPORAN SAAT AKUN BERGANTI
    fun clearReport() {
        sessionGeneration++
        requestGeneration++

        loadJob?.cancel()
        loadJob = null

        _uiState.value = ReportUiState()
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(errorMessage = message)
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }
}
