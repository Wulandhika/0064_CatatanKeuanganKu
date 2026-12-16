
package com.example.mytugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.dto.DashboardDto
import com.example.mytugasakhir.repository.DashboardRepository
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
// DASHBOARD UI STATE
// ============================================

data class DashboardUiState(

    val data: DashboardDto? = null,

    val isLoading: Boolean = false,

    val errorMessage: String? = null,

    val selectedMonth: Int? = null,

    val selectedYear: Int? = null
)

// ============================================
// DASHBOARD VIEWMODEL
// ============================================

class DashboardViewModel(

    private val dashboardRepository: DashboardRepository,

    private val sessionManager: SessionManager

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(DashboardUiState())

    val uiState: StateFlow<DashboardUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null

    private var requestGeneration = 0L

    // ============================================
    // PANTAU PERUBAHAN AKUN
    // ============================================

    init {

        viewModelScope.launch {

            sessionManager.session
                .map { it?.userId }
                .distinctUntilChanged()
                .collect { userId ->

                    clearDashboard()

                    if (userId != null) {

                        loadDashboard()
                    }
                }
        }
    }

    // ============================================
    // AMBIL DATA DASHBOARD
    // ============================================

    fun loadDashboard(
        month: Int? = null,
        year: Int? = null
    ) {

        val userId =
            sessionManager.session.value?.userId

        if (userId == null) {

            clearDashboard()

            return
        }

        loadJob?.cancel()

        val generation = ++requestGeneration

        _uiState.update {

            it.copy(

                data = null,

                isLoading = true,

                errorMessage = null,

                selectedMonth = month,

                selectedYear = year
            )
        }

        loadJob = viewModelScope.launch {

            try {

                val result =
                    dashboardRepository.getDashboard(
                        month = month,
                        year = year
                    )

                // Abaikan response dari sesi atau request lama.

                if (
                    !isCurrentRequest(
                        userId,
                        generation
                    )
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        if (result.data == null) {

                            _uiState.update {

                                it.copy(
                                    data = null,
                                    errorMessage =
                                        "Data dashboard tidak tersedia."
                                )
                            }

                        } else {

                            _uiState.update {

                                it.copy(
                                    data = result.data,
                                    errorMessage = null
                                )
                            }
                        }
                    }

                    is ApiResult.Error -> {

                        _uiState.update {

                            it.copy(
                                data = null,
                                errorMessage = result.message
                            )
                        }
                    }
                }

            } catch (error: CancellationException) {

                throw error

            } catch (_: Exception) {

                if (
                    isCurrentRequest(
                        userId,
                        generation
                    )
                ) {

                    _uiState.update {

                        it.copy(
                            data = null,
                            errorMessage =
                                "Dashboard gagal dimuat. Silakan coba lagi."
                        )
                    }
                }

            } finally {

                if (
                    isCurrentRequest(
                        userId,
                        generation
                    )
                ) {

                    _uiState.update {

                        it.copy(
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    // ============================================
    // GANTI PERIODE DASHBOARD
    // ============================================

    fun changePeriod(
        month: Int,
        year: Int
    ) {

        loadDashboard(
            month = month,
            year = year
        )
    }

    // ============================================
    // REFRESH DATA
    // ============================================

    fun refreshDashboard() {

        val currentState = _uiState.value

        loadDashboard(
            month = currentState.selectedMonth,
            year = currentState.selectedYear
        )
    }

    // ============================================
    // KEMBALI KE BULAN BERJALAN
    // ============================================

    fun resetPeriod() {

        loadDashboard()
    }

    // ============================================
    // PEMERIKSAAN REQUEST AKTIF
    // ============================================

    private fun isCurrentRequest(
        userId: Long,
        generation: Long
    ): Boolean {

        return sessionManager.session.value?.userId ==
                userId &&
                requestGeneration == generation
    }

    // ============================================
    // BERSIHKAN DATA DASHBOARD
    // ============================================

    fun clearDashboard() {

        requestGeneration++

        loadJob?.cancel()

        loadJob = null

        _uiState.value = DashboardUiState()
    }

    // ============================================
    // RESET PESAN ERROR
    // ============================================

    fun clearError() {

        _uiState.update {

            it.copy(
                errorMessage = null
            )
        }
    }
}
