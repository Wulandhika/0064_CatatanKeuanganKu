
package com.example.mytugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.dto.SavingsGoalDto
import com.example.mytugasakhir.repository.SavingsGoalRepository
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
// SAVINGS GOAL UI STATE
// ============================================

data class SavingsGoalUiState(

    val goals: List<SavingsGoalDto> = emptyList(),

    val selectedGoal: SavingsGoalDto? = null,

    val searchQuery: String = "",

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
// SAVINGS GOAL VIEWMODEL
// ============================================

class SavingsGoalViewModel(

    private val savingsGoalRepository: SavingsGoalRepository,

    private val sessionManager: SessionManager

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(SavingsGoalUiState())

    val uiState: StateFlow<SavingsGoalUiState> =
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

                    clearSavingsGoals()

                    if (userId != null) {
                        loadSavingsGoals()
                    }
                }
        }
    }

    // ============================================
    // DAFTAR TARGET TABUNGAN
    // ============================================

    fun loadSavingsGoals(
        query: String = _uiState.value.searchQuery
    ) {

        val userId = sessionManager.session.value?.userId
            ?: return

        loadJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++listGeneration

        _uiState.update {
            it.copy(
                searchQuery = query,
                isLoading = true,
                errorMessage = null
            )
        }

        loadJob = viewModelScope.launch {

            try {

                val result =
                    savingsGoalRepository.getSavingsGoals(
                        query = query
                    )

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != listGeneration
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        _uiState.update {
                            it.copy(
                                goals = result.data.orEmpty(),
                                errorMessage = null
                            )
                        }
                    }

                    is ApiResult.Error -> {

                        _uiState.update {
                            it.copy(
                                goals = emptyList(),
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

                    showError(
                        "Daftar target tabungan gagal dimuat."
                    )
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
    // PENCARIAN DAN REFRESH
    // ============================================

    fun searchSavingsGoals(query: String) {
        loadSavingsGoals(query = query)
    }

    fun refreshSavingsGoals() {
        loadSavingsGoals()
    }

    // ============================================
    // DETAIL TARGET TABUNGAN
    // ============================================

    fun loadSavingsGoalDetail(id: Long) {

        val userId = sessionManager.session.value?.userId
            ?: return

        if (id <= 0L) {

            showError("ID target tabungan tidak valid.")
            return
        }

        detailJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++detailGeneration

        _uiState.update {
            it.copy(
                selectedGoal = null,
                isDetailLoading = true,
                errorMessage = null
            )
        }

        detailJob = viewModelScope.launch {

            try {

                val result =
                    savingsGoalRepository.getSavingsGoalById(id)

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != detailGeneration
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        _uiState.update {
                            it.copy(
                                selectedGoal = result.data,
                                errorMessage =
                                    if (result.data == null) {
                                        "Detail target tabungan tidak tersedia."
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

                    showError(
                        "Detail target tabungan gagal dimuat."
                    )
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
    // TAMBAH TARGET TABUNGAN
    // ============================================

    fun createSavingsGoal(
        goalName: String,
        targetAmount: BigDecimal,
        targetDate: String? = null
    ) {

        if (
            !validateSavingsGoal(
                goalName,
                targetAmount,
                BigDecimal.ZERO,
                targetDate
            )
        ) return

        executeMutation(operation = "create") {

            savingsGoalRepository.createSavingsGoal(

                goalName = goalName.trim(),

                targetAmount = targetAmount,

                targetDate = targetDate
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            )
        }
    }

    // ============================================
    // EDIT TARGET TABUNGAN
    // ============================================

    fun updateSavingsGoal(
        id: Long,
        goalName: String,
        targetAmount: BigDecimal,
        currentAmount: BigDecimal,
        targetDate: String? = null
    ) {

        if (id <= 0L) {

            showError("ID target tabungan tidak valid.")
            return
        }

        if (
            !validateSavingsGoal(
                goalName,
                targetAmount,
                currentAmount,
                targetDate
            )
        ) return

        executeMutation(operation = "update") {

            savingsGoalRepository.updateSavingsGoal(

                id = id,

                goalName = goalName.trim(),

                targetAmount = targetAmount,

                currentAmount = currentAmount,

                // String kosong menghapus tanggal target.
                targetDate = targetDate?.trim().orEmpty()
            )
        }
    }

    // ============================================
    // UPDATE PROGRES TABUNGAN SECARA MANUAL
    // ============================================

    fun updateSavingsProgress(
        id: Long,
        currentAmount: BigDecimal
    ) {

        if (id <= 0L) {

            showError("ID target tabungan tidak valid.")
            return
        }

        if (!isValidAmount(currentAmount, true)) {

            showError("Nominal tabungan terkumpul tidak valid.")
            return
        }

        executeMutation(operation = "update") {

            savingsGoalRepository.updateSavingsGoal(

                id = id,

                currentAmount = currentAmount
            )
        }
    }

    // ============================================
    // HAPUS TARGET TABUNGAN
    // ============================================

    fun deleteSavingsGoal(id: Long) {

        if (id <= 0L) {

            showError("ID target tabungan tidak valid.")
            return
        }

        executeMutation(operation = "delete") {

            savingsGoalRepository.deleteSavingsGoal(id)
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

                                selectedGoal =
                                    when (operation) {

                                        "delete" -> null

                                        "create", "update" ->
                                            result.data as? SavingsGoalDto

                                        else ->
                                            it.selectedGoal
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

                        loadSavingsGoals()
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
                        "Operasi target tabungan gagal. Silakan coba lagi."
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

    // VALIDASI INPUT TARGET TABUNGAN
    // ============================================

    private fun validateSavingsGoal(
        goalName: String,
        targetAmount: BigDecimal,
        currentAmount: BigDecimal,
        targetDate: String?
    ): Boolean {

        val normalizedName = goalName.trim()

        val normalizedDate = targetDate?.trim()

        when {

            normalizedName.isBlank() -> {

                showError("Nama target tabungan wajib diisi.")
                return false
            }

            normalizedName.length > 100 -> {

                showError(
                    "Nama target tabungan maksimal 100 karakter."
                )
                return false
            }

            normalizedName.none { it.isLetterOrDigit() } ||
                    normalizedName.any { Character.isISOControl(it) } -> {

                showError("Nama target tabungan tidak valid.")
                return false
            }

            !isValidAmount(targetAmount, false) -> {

                showError(
                    "Nominal target tabungan harus lebih dari nol dan maksimal dua angka desimal."
                )
                return false
            }

            !isValidAmount(currentAmount, true) -> {

                showError(
                    "Nominal tabungan terkumpul tidak valid."
                )
                return false
            }

            !normalizedDate.isNullOrEmpty() &&
                    !isValidDate(normalizedDate) -> {

                showError(
                    "Tanggal target tidak valid. Gunakan format YYYY-MM-DD."
                )
                return false
            }
        }

        return true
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

    // ============================================
    // VALIDASI TANGGAL TARGET
    // ============================================

    private fun isValidDate(value: String): Boolean {

        if (
            !Regex("^\\d{4}-\\d{2}-\\d{2}$")
                .matches(value)
        ) {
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

        return sessionManager.session.value?.userId ==
                userId &&
                sessionGeneration == generation
    }

    // ============================================
    // BERSIHKAN DATA SAAT AKUN BERGANTI
    // ============================================

    fun clearSavingsGoals() {

        sessionGeneration++
        listGeneration++
        detailGeneration++

        loadJob?.cancel()
        detailJob?.cancel()
        mutationJob?.cancel()

        loadJob = null
        detailJob = null
        mutationJob = null

        _uiState.value = SavingsGoalUiState()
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
