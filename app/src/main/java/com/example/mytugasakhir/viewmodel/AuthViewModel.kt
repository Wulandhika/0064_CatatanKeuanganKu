
package com.example.mytugasakhir.viewmodel

import android.util.Patterns

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.repository.AuthRepository
import com.example.mytugasakhir.session.SessionManager
import com.example.mytugasakhir.session.UserSession

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ============================================
// AUTHENTICATION UI STATE
// ============================================

data class AuthUiState(

    val isLoading: Boolean = false,

    val isSessionChecking: Boolean = true,

    val isLoginSuccess: Boolean = false,

    val isRegisterSuccess: Boolean = false,

    val isLogoutSuccess: Boolean = false,

    val errorMessage: String? = null,

    val successMessage: String? = null
)

// ============================================
// AUTHENTICATION VIEWMODEL
// ============================================

class AuthViewModel(

    private val authRepository: AuthRepository,

    sessionManager: SessionManager

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(AuthUiState())

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    val session: StateFlow<UserSession?> =
        sessionManager.session

    init {
        restoreSession()
    }

    // ============================================
    // MEMULIHKAN SESI PENGGUNA
    // ============================================

    private fun restoreSession() {

        viewModelScope.launch {

            try {

                authRepository.restoreSession()

            } catch (error: CancellationException) {

                throw error

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        errorMessage =
                            "Sesi pengguna gagal dipulihkan."
                    )
                }

            } finally {

                _uiState.update {

                    it.copy(
                        isSessionChecking = false
                    )
                }
            }
        }
    }

    // ============================================
    // REGISTER
    // ============================================

    fun register(
        name: String,
        email: String,
        password: String
    ) {

        if (
            _uiState.value.isLoading ||
            _uiState.value.isSessionChecking ||
            session.value != null
        ) return

        val normalizedName = name.trim()

        val normalizedEmail = email.trim()

        val namePattern =
            Regex("^[\\p{L}\\p{M} .'-]+$")

        when {

            normalizedName.isBlank() -> {

                showError("Nama lengkap wajib diisi.")
                return
            }

            normalizedName.length > 100 ||
                    !namePattern.matches(normalizedName) ||
                    normalizedName.none { it.isLetter() } -> {

                showError(
                    "Nama lengkap tidak boleh mengandung angka atau karakter yang tidak valid."
                )
                return
            }

            !isValidEmail(normalizedEmail) -> {

                showError("Format email tidak valid.")
                return
            }

            password.codePointCount(
                0,
                password.length
            ) < 8 -> {

                showError(
                    "Password minimal 8 karakter."
                )
                return
            }

            password.isBlank() ||
                    password.contains('\u0000') ||
                    password.toByteArray(Charsets.UTF_8).size > 72 -> {

                showError("Password tidak valid.")
                return
            }
        }

        startLoading()

        viewModelScope.launch {

            try {

                when (
                    val result = authRepository.register(

                        name = normalizedName,

                        email = normalizedEmail,

                        password = password
                    )
                ) {

                    is ApiResult.Success -> {

                        _uiState.update {

                            it.copy(

                                isRegisterSuccess = true,

                                successMessage =
                                    result.message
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

                showError(
                    "Pendaftaran gagal. Silakan coba lagi."
                )

            } finally {

                stopLoading()
            }
        }
    }

    // ============================================
    // LOGIN
    // ============================================

    fun login(
        email: String,
        password: String
    ) {

        if (
            _uiState.value.isLoading ||
            _uiState.value.isSessionChecking
        ) return

        if (session.value != null) {

            showError(
                "Silakan logout dari akun sebelumnya."
            )

            return
        }

        val normalizedEmail = email.trim()

        if (!isValidEmail(normalizedEmail)) {

            showError("Format email tidak valid.")
            return
        }

        if (password.isBlank()) {

            showError("Password wajib diisi.")
            return
        }

        startLoading()

        viewModelScope.launch {

            try {

                when (
                    val result = authRepository.login(

                        email = normalizedEmail,

                        password = password
                    )
                ) {

                    is ApiResult.Success -> {

                        _uiState.update {

                            it.copy(

                                isLoginSuccess = true,

                                successMessage =
                                    result.message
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

                showError(
                    "Login gagal. Silakan coba lagi."
                )

            } finally {

                stopLoading()
            }
        }
    }

    // ============================================
    // LOGOUT
    // ============================================

    fun logout() {

        if (
            _uiState.value.isLoading ||
            _uiState.value.isSessionChecking
        ) return

        startLoading()

        viewModelScope.launch {

            try {

                when (
                    val result = authRepository.logout()
                ) {

                    is ApiResult.Success -> {

                        _uiState.update {

                            it.copy(

                                isLogoutSuccess = true,

                                successMessage =
                                    result.message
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

                showError(
                    "Logout gagal. Silakan coba lagi."
                )

            } finally {

                stopLoading()
            }
        }
    }

    // ============================================
    // VALIDASI EMAIL
    // ============================================

    private fun isValidEmail(
        email: String
    ): Boolean {

        return email.isNotBlank() &&
                email.length <= 120 &&
                Patterns.EMAIL_ADDRESS
                    .matcher(email)
                    .matches()
    }

    // ============================================
    // LOADING STATE
    // ============================================

    private fun startLoading() {

        _uiState.update {

            it.copy(

                isLoading = true,

                isLoginSuccess = false,

                isRegisterSuccess = false,

                isLogoutSuccess = false,

                errorMessage = null,

                successMessage = null
            )
        }
    }

    private fun stopLoading() {

        _uiState.update {

            it.copy(isLoading = false)
        }
    }

    // ============================================
    // ERROR STATE
    // ============================================

    private fun showError(message: String) {

        _uiState.update {

            it.copy(

                errorMessage = message,

                successMessage = null
            )
        }
    }

    // ============================================
    // RESET PESAN
    // ============================================

    fun clearMessages() {

        _uiState.update {

            it.copy(

                errorMessage = null,

                successMessage = null
            )
        }
    }

    // ============================================
    // RESET STATUS NAVIGASI
    // ============================================

    fun resetAuthStatus() {

        _uiState.update {

            it.copy(

                isLoginSuccess = false,

                isRegisterSuccess = false,

                isLogoutSuccess = false,

                errorMessage = null,

                successMessage = null
            )
        }
    }
}
