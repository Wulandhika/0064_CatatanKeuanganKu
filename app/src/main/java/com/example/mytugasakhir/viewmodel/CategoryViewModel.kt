
package com.example.mytugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.dto.CategoryDto
import com.example.mytugasakhir.repository.CategoryRepository
import com.example.mytugasakhir.session.SessionManager

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ============================================
// CATEGORY UI STATE
// ============================================

data class CategoryUiState(

    val categories: List<CategoryDto> = emptyList(),

    val selectedCategory: CategoryDto? = null,

    val searchQuery: String = "",

    val selectedType: String? = null,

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
// CATEGORY VIEWMODEL
// ============================================

class CategoryViewModel(

    private val categoryRepository: CategoryRepository,

    private val sessionManager: SessionManager

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(CategoryUiState())

    val uiState: StateFlow<CategoryUiState> =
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

                    clearCategories()

                    if (userId != null) {

                        loadCategories()
                    }
                }
        }
    }

    // ============================================
    // DAFTAR KATEGORI
    // ============================================

    fun loadCategories(
        query: String = _uiState.value.searchQuery,
        type: String? = _uiState.value.selectedType
    ) {

        val userId =
            sessionManager.session.value?.userId
                ?: return

        loadJob?.cancel()

        val generation = sessionGeneration

        val requestId = ++listGeneration

        _uiState.update {

            it.copy(
                searchQuery = query,
                selectedType = type,
                isLoading = true,
                errorMessage = null
            )
        }

        loadJob = viewModelScope.launch {

            try {

                val result =
                    categoryRepository.getCategories(
                        query = query,
                        type = type
                    )

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != listGeneration
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        _uiState.update {

                            it.copy(
                                categories =
                                    result.data.orEmpty(),
                                errorMessage = null
                            )
                        }
                    }

                    is ApiResult.Error -> {

                        _uiState.update {

                            it.copy(
                                categories = emptyList(),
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
                        "Daftar kategori gagal dimuat."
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
    // PENCARIAN DAN FILTER
    // ============================================

    fun searchCategories(query: String) {

        loadCategories(
            query = query,
            type = _uiState.value.selectedType
        )
    }

    fun filterCategories(type: String?) {

        loadCategories(
            query = _uiState.value.searchQuery,
            type = type
        )
    }

    fun refreshCategories() {

        loadCategories()
    }

    // ============================================
    // DETAIL KATEGORI
    // ============================================

    fun loadCategoryDetail(id: Long) {

        val userId =
            sessionManager.session.value?.userId
                ?: return

        if (id <= 0L) {

            showError("ID kategori tidak valid.")
            return
        }

        detailJob?.cancel()

        val generation = sessionGeneration

        val requestId = ++detailGeneration

        _uiState.update {

            it.copy(
                selectedCategory = null,
                isDetailLoading = true,
                errorMessage = null
            )
        }

        detailJob = viewModelScope.launch {

            try {

                val result =
                    categoryRepository.getCategoryById(id)

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != detailGeneration
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        _uiState.update {

                            it.copy(
                                selectedCategory = result.data,
                                errorMessage =
                                    if (result.data == null) {
                                        "Detail kategori tidak tersedia."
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
                        "Detail kategori gagal dimuat."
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
    // TAMBAH KATEGORI
    // ============================================

    fun createCategory(
        name: String,
        type: String
    ) {

        if (!validateCategory(name, type)) return

        executeMutation(
            operation = "create"
        ) {

            categoryRepository.createCategory(
                name = name.trim(),
                type = type.trim().lowercase()
            )
        }
    }

    // ============================================
    // EDIT KATEGORI
    // ============================================

    fun updateCategory(
        id: Long,
        name: String,
        type: String
    ) {

        if (id <= 0L) {

            showError("ID kategori tidak valid.")
            return
        }

        if (!validateCategory(name, type)) return

        executeMutation(
            operation = "update"
        ) {

            categoryRepository.updateCategory(
                id = id,
                name = name.trim(),
                type = type.trim().lowercase()
            )
        }
    }

    // ============================================
    // HAPUS KATEGORI
    // ============================================

    fun deleteCategory(id: Long) {

        if (id <= 0L) {

            showError("ID kategori tidak valid.")
            return
        }

        executeMutation(
            operation = "delete"
        ) {

            categoryRepository.deleteCategory(id)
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

        val userId =
            sessionManager.session.value?.userId
                ?: return

        val generation = sessionGeneration

        detailJob?.cancel()
        detailGeneration++

        loadJob?.cancel()
        listGeneration++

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

                                selectedCategory =
                                    when (operation) {

                                        "delete" -> null

                                        "update" ->
                                            result.data as? CategoryDto

                                        else ->
                                            it.selectedCategory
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

                        loadCategories()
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
                        "Operasi kategori gagal. Silakan coba lagi."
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
    // VALIDASI INPUT
    // ============================================

    private fun validateCategory(
        name: String,
        type: String
    ): Boolean {

        val normalizedName = name.trim()

        val normalizedType =
            type.trim().lowercase()

        when {

            normalizedName.isBlank() -> {

                showError("Nama kategori wajib diisi.")
                return false
            }

            normalizedName.length > 80 -> {

                showError(
                    "Nama kategori maksimal 80 karakter."
                )
                return false
            }

            normalizedName.none {
                it.isLetterOrDigit()
            } ||
                    normalizedName.any {
                        Character.isISOControl(it)
                    } -> {

                showError("Nama kategori tidak valid.")
                return false
            }

            normalizedType !in listOf(
                "income",
                "expense"
            ) -> {

                showError(
                    "Jenis kategori harus pemasukan atau pengeluaran."
                )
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

        return sessionManager.session.value?.userId ==
                userId &&
                sessionGeneration == generation
    }

    // ============================================
    // BERSIHKAN DATA SAAT AKUN BERGANTI
    // ============================================

    fun clearCategories() {

        sessionGeneration++
        listGeneration++
        detailGeneration++

        loadJob?.cancel()
        detailJob?.cancel()
        mutationJob?.cancel()

        loadJob = null
        detailJob = null
        mutationJob = null

        _uiState.value = CategoryUiState()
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