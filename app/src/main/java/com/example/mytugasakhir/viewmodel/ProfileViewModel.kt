
package com.example.mytugasakhir.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.dto.ProfileDto
import com.example.mytugasakhir.repository.ProfileRepository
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

data class ProfileUiState(
    val profile: ProfileDto? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUpdateSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())

    val uiState: StateFlow<ProfileUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var updateJob: Job? = null

    private var sessionGeneration = 0L
    private var requestGeneration = 0L

    // Pantau perubahan akun.
    init {
        viewModelScope.launch {
            sessionManager.session
                .map { it?.userId }
                .distinctUntilChanged()
                .collect { userId ->

                    clearProfile()

                    if (userId != null) {
                        loadProfile()
                    }
                }
        }
    }

    // ============================================
    // AMBIL PROFIL
    // ============================================

    fun loadProfile() {

        if (_uiState.value.isSaving) return

        val userId = sessionManager.session.value?.userId
            ?: return

        loadJob?.cancel()

        val generation = sessionGeneration
        val requestId = ++requestGeneration

        _uiState.update {
            it.copy(
                profile = null,
                isLoading = true,
                errorMessage = null
            )
        }

        loadJob = viewModelScope.launch {
            try {

                val result = profileRepository.getProfile()

                if (
                    !isCurrentSession(userId, generation) ||
                    requestId != requestGeneration
                ) return@launch

                when (result) {
                    is ApiResult.Success -> {

                        val profile = result.data

                        if (
                            profile == null ||
                            profile.id.toLongOrNull() != userId
                        ) {
                            showError("Data profil tidak valid.")
                        } else {
                            _uiState.update {
                                it.copy(
                                    profile = profile,
                                    errorMessage = null
                                )
                            }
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
                    requestId == requestGeneration
                ) {
                    showError("Profil gagal dimuat.")
                }

            } finally {
                if (
                    isCurrentSession(userId, generation) &&
                    requestId == requestGeneration
                ) {
                    _uiState.update {
                        it.copy(isLoading = false)
                    }
                }
            }
        }
    }

    // ============================================
    // EDIT PROFIL
    // ============================================

    fun updateProfile(
        name: String,
        email: String
    ) {

        if (_uiState.value.isSaving) return

        val userId = sessionManager.session.value?.userId
            ?: return

        val normalizedName = name.trim()
        val normalizedEmail = email.trim()

        if (
            !validateProfile(
                normalizedName,
                normalizedEmail
            )
        ) return

        loadJob?.cancel()
        requestGeneration++

        val generation = sessionGeneration

        _uiState.update {
            it.copy(
                isLoading = false,
                isSaving = true,
                isUpdateSuccess = false,
                errorMessage = null,
                successMessage = null
            )
        }

        updateJob = viewModelScope.launch {
            try {

                val result = profileRepository.updateProfile(
                    name = normalizedName,
                    email = normalizedEmail
                )

                if (
                    !isCurrentSession(userId, generation)
                ) return@launch

                when (result) {

                    is ApiResult.Success -> {

                        val profile = result.data

                        if (
                            profile == null ||
                            profile.id.toLongOrNull() != userId
                        ) {
                            showError("Respons profil tidak valid.")
                            return@launch
                        }

                        _uiState.update {
                            it.copy(
                                profile = profile,
                                isUpdateSuccess = true,
                                successMessage = result.message,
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
                if (isCurrentSession(userId, generation)) {
                    showError(
                        "Profil gagal diperbarui. Silakan coba lagi."
                    )
                }

            } finally {
                if (isCurrentSession(userId, generation)) {
                    _uiState.update {
                        it.copy(isSaving = false)
                    }
                }
            }
        }
    }

    // ============================================
    // VALIDASI NAMA DAN EMAIL
    // ============================================

    private fun validateProfile(
        name: String,
        email: String
    ): Boolean {

        val namePattern =
            Regex("^[\\p{L}\\p{M} .'-]+$")

        when {
            name.isBlank() -> {
                showError("Nama lengkap wajib diisi.")
                return false
            }

            name.length > 100 -> {
                showError("Nama maksimal 100 karakter.")
                return false
            }

            !namePattern.matches(name) ||
                    name.none { it.isLetter() } -> {

                showError(
                    "Nama tidak boleh mengandung angka atau karakter yang tidak valid."
                )
                return false
            }

            email.isBlank() -> {
                showError("Email wajib diisi.")
                return false
            }

            email.length > 120 ||
                    !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {

                showError("Format email tidak valid.")
                return false
            }
        }

        return true
    }

    // ============================================
    // REFRESH PROFIL
    // ============================================

    fun refreshProfile() {
        loadProfile()
    }

    // ============================================
    // PEMERIKSAAN SESI
    // ============================================

    private fun isCurrentSession(
        userId: Long,
        generation: Long
    ): Boolean {

        return sessionManager.session.value?.userId == userId &&
                sessionGeneration == generation
    }

    // ============================================
    // BERSIHKAN PROFIL SAAT AKUN BERGANTI
    // ============================================

    fun clearProfile() {

        sessionGeneration++
        requestGeneration++

        loadJob?.cancel()
        updateJob?.cancel()

        loadJob = null
        updateJob = null

        _uiState.value = ProfileUiState()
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
                isUpdateSuccess = false,
                errorMessage = null,
                successMessage = null
            )
        }
    }
}
