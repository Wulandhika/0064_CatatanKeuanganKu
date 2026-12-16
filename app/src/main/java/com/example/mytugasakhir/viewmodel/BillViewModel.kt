
package com.example.mytugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.dto.BillDto
import com.example.mytugasakhir.repository.BillRepository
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

data class BillUiState(
    val bills: List<BillDto> = emptyList(),
    val selectedBill: BillDto? = null,
    val searchQuery: String = "",
    val selectedStatus: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val isLoading: Boolean = false,
    val isDetailLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val isUpdatingStatus: Boolean = false,
    val isCreateSuccess: Boolean = false,
    val isUpdateSuccess: Boolean = false,
    val isDeleteSuccess: Boolean = false,
    val isStatusUpdateSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BillViewModel(
    private val billRepository: BillRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillUiState())
    val uiState: StateFlow<BillUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var detailJob: Job? = null
    private var mutationJob: Job? = null

    private var sessionGeneration = 0L
    private var listGeneration = 0L
    private var detailGeneration = 0L

    init {
        viewModelScope.launch {
            sessionManager.session
                .map { it?.userId }
                .distinctUntilChanged()
                .collect { userId ->
                    clearBills()
                    if (userId != null) loadBills()
                }
        }
    }

    // DAFTAR TAGIHAN
    fun loadBills(
        query: String = _uiState.value.searchQuery,
        status: String? = _uiState.value.selectedStatus,
        startDate: String? = _uiState.value.startDate,
        endDate: String? = _uiState.value.endDate
    ) {
        val userId = sessionManager.session.value?.userId
            ?: return

        if (status != null && !isValidStatus(status)) {
            showError("Status tagihan tidak valid.")
            return
        }

        if (
            (startDate != null && !isValidDate(startDate)) ||
            (endDate != null && !isValidDate(endDate))
        ) {
            showError("Rentang tanggal tidak valid.")
            return
        }

        if (
            startDate != null && endDate != null &&
            LocalDate.parse(startDate).isAfter(
                LocalDate.parse(endDate)
            )
        ) {
            showError("Tanggal awal melebihi tanggal akhir.")
            return
        }

        loadJob?.cancel()
        val generation = sessionGeneration
        val requestId = ++listGeneration

        _uiState.update {
            it.copy(
                searchQuery = query,
                selectedStatus = status,
                startDate = startDate,
                endDate = endDate,
                bills = emptyList(),
                isLoading = true,
                errorMessage = null
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val result = billRepository.getBills(
                    query = query,
                    status = status,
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
                                bills = result.data.orEmpty(),
                                errorMessage = if (result.data == null)
                                    "Data tagihan tidak tersedia."
                                else null
                            )
                        }
                    }
                    is ApiResult.Error -> showError(result.message)
                }

            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (
                    isCurrentSession(userId, generation) &&
                    requestId == listGeneration
                ) showError("Daftar tagihan gagal dimuat.")
            } finally {
                if (
                    isCurrentSession(userId, generation) &&
                    requestId == listGeneration
                ) {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    // PENCARIAN DAN FILTER
    fun searchBills(query: String) {
        loadBills(query = query)
    }

    fun filterByStatus(status: String?) {
        loadBills(status = status)
    }

    fun filterByDateRange(startDate: String?, endDate: String?) {
        loadBills(
            startDate = startDate?.trim()?.takeIf { it.isNotEmpty() },
            endDate = endDate?.trim()?.takeIf { it.isNotEmpty() }
        )
    }

    fun resetFilters() {
        loadBills(
            query = "",
            status = null,
            startDate = null,
            endDate = null
        )
    }

    fun refreshBills() {
        loadBills()
    }


    // DETAIL TAGIHAN
    fun loadBillDetail(id: Long) {
        val userId = sessionManager.session.value?.userId
            ?: return

        if (id <= 0L) {
            showError("ID tagihan tidak valid.")
            return
        }

        detailJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++detailGeneration

        _uiState.update {
            it.copy(
                selectedBill = null,
                isDetailLoading = true,
                errorMessage = null
            )
        }

        detailJob = viewModelScope.launch {
            try {
                val result = billRepository.getBillById(id)

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != detailGeneration
                ) return@launch

                when (result) {
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(
                                selectedBill = result.data,
                                errorMessage = if (result.data == null)
                                    "Detail tagihan tidak tersedia."
                                else null
                            )
                        }
                    }

                    is ApiResult.Error -> showError(result.message)
                }

            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (
                    isCurrentSession(userId, generation) &&
                    requestId == detailGeneration
                ) showError("Detail tagihan gagal dimuat.")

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

    // TAMBAH TAGIHAN
    fun createBill(
        billName: String,
        amount: BigDecimal,
        dueDate: String,
        notes: String? = null
    ) {
        if (!validateBill(billName, amount, dueDate, notes)) return

        executeMutation("create") {
            billRepository.createBill(
                billName = billName.trim(),
                amount = amount,
                dueDate = dueDate.trim(),
                notes = notes?.trim()
            )
        }
    }

    // EDIT TAGIHAN
    fun updateBill(
        id: Long,
        billName: String,
        amount: BigDecimal,
        dueDate: String,
        status: String,
        notes: String? = null
    ) {
        if (id <= 0L) {
            showError("ID tagihan tidak valid.")
            return
        }

        if (!validateBill(billName, amount, dueDate, notes)) return

        if (!isValidStatus(status)) {
            showError("Status tagihan tidak valid.")
            return
        }

        executeMutation("update") {
            billRepository.updateBill(
                id = id,
                billName = billName.trim(),
                amount = amount,
                dueDate = dueDate.trim(),
                status = status,
                notes = notes?.trim().orEmpty()
            )
        }
    }

    // UBAH STATUS TAGIHAN
    fun updateBillStatus(id: Long, status: String) {
        if (id <= 0L || !isValidStatus(status)) {
            showError("ID atau status tagihan tidak valid.")
            return
        }

        executeMutation("status") {
            billRepository.updateBillStatus(
                id = id,
                status = status
            )
        }
    }

    // HAPUS TAGIHAN
    fun deleteBill(id: Long) {
        if (id <= 0L) {
            showError("ID tagihan tidak valid.")
            return
        }

        executeMutation("delete") {
            billRepository.deleteBill(id)
        }
    }

    // PROSES OPERASI TAGIHAN
    private fun executeMutation(
        operation: String,
        action: suspend () -> ApiResult<*>
    ) {
        val state = _uiState.value

        if (
            state.isSaving ||
            state.isDeleting ||
            state.isUpdatingStatus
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
                isSaving = operation in listOf("create", "update"),
                isDeleting = operation == "delete",
                isUpdatingStatus = operation == "status",
                isCreateSuccess = false,
                isUpdateSuccess = false,
                isDeleteSuccess = false,
                isStatusUpdateSuccess = false,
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
                                selectedBill = when (operation) {
                                    "delete" -> null
                                    "create", "update", "status" ->
                                        result.data as? BillDto
                                    else -> it.selectedBill
                                },
                                isCreateSuccess = operation == "create",
                                isUpdateSuccess = operation == "update",
                                isDeleteSuccess = operation == "delete",
                                isStatusUpdateSuccess = operation == "status",
                                successMessage = result.message,
                                errorMessage = null
                            )
                        }

                        loadBills()
                    }

                    is ApiResult.Error -> showError(result.message)
                }

            } catch (error: CancellationException) {
                throw error

            } catch (_: Exception) {
                if (isCurrentSession(userId, generation)) {
                    showError("Operasi tagihan gagal. Silakan coba lagi.")
                }

            } finally {
                if (isCurrentSession(userId, generation)) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isDeleting = false,
                            isUpdatingStatus = false
                        )
                    }
                }
            }
        }
    }

    // VALIDASI INPUT
    private fun validateBill(
        billName: String,
        amount: BigDecimal,
        dueDate: String,
        notes: String?
    ): Boolean {

        val name = billName.trim()
        val nominal = amount.stripTrailingZeros()

        when {
            name.isBlank() -> {
                showError("Nama tagihan wajib diisi.")
                return false
            }

            name.length > 120 -> {
                showError("Nama tagihan maksimal 120 karakter.")
                return false
            }

            name.none { it.isLetterOrDigit() } ||
                    name.any { Character.isISOControl(it) } -> {
                showError("Nama tagihan tidak valid.")
                return false
            }

            nominal <= BigDecimal.ZERO ||
                    nominal > BigDecimal("9999999999999.99") ||
                    nominal.scale() > 2 -> {
                showError("Nominal tagihan tidak valid.")
                return false
            }

            !isValidDate(dueDate.trim()) -> {
                showError("Tanggal jatuh tempo tidak valid.")
                return false
            }

            (notes?.trim()?.length ?: 0) > 255 -> {
                showError("Catatan maksimal 255 karakter.")
                return false
            }
        }

        return true
    }

    private fun isValidStatus(status: String): Boolean {
        return status in listOf("belum_lunas", "lunas")
    }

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

    // PEMERIKSAAN SESI
    private fun isCurrentSession(
        userId: Long,
        generation: Long
    ): Boolean {
        return sessionManager.session.value?.userId == userId &&
                sessionGeneration == generation
    }

    // BERSIHKAN DATA SAAT AKUN BERGANTI
    fun clearBills() {
        sessionGeneration++
        listGeneration++
        detailGeneration++

        loadJob?.cancel()
        detailJob?.cancel()
        mutationJob?.cancel()

        loadJob = null
        detailJob = null
        mutationJob = null

        _uiState.value = BillUiState()
    }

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
                isStatusUpdateSuccess = false,
                errorMessage = null,
                successMessage = null
            )
        }
    }
}
