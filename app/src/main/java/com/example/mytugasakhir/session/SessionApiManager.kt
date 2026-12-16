
package com.example.mytugasakhir.session

import com.example.mytugasakhir.network.ApiConfig
import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient
import com.example.mytugasakhir.network.safeApiCall

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.AuthResponse
import com.example.mytugasakhir.network.dto.LoginRequest
import com.example.mytugasakhir.network.dto.RefreshTokenRequest
import com.example.mytugasakhir.network.service.AuthApiService

import com.google.gson.JsonElement

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

import retrofit2.Response

class SessionApiManager(
    private val sessionManager: SessionManager,
    private val authApiService: AuthApiService =
        RetrofitClient.authApiService
) {

    private val sessionMutex = Mutex()

    @Volatile
    private var sessionGeneration = 0L

    // ============================================
    // MEMULIHKAN SESI LOKAL
    // ============================================

    suspend fun restoreSession(): UserSession? =
        sessionMutex.withLock {

            sessionGeneration++

            sessionManager.restoreSession()
        }

    // ============================================
    // LOGIN DAN PENYIMPANAN SESI
    // ============================================

    suspend fun login(
        request: LoginRequest
    ): ApiResult<AuthResponse> =
        sessionMutex.withLock {

            if (sessionManager.session.value != null) {

                return@withLock ApiResult.Error(
                    message = "Silakan logout dari akun sebelumnya.",
                    code = "SESSION_ALREADY_ACTIVE"
                )
            }

            when (
                val result = safeApiCall {
                    authApiService.login(request)
                }
            ) {

                is ApiResult.Error -> result

                is ApiResult.Success -> {

                    val data = result.data

                    val userId = data?.user?.id?.toLongOrNull()

                    if (
                        data == null ||
                        userId == null ||
                        userId <= 0L ||
                        data.accessToken.isNullOrBlank() ||
                        data.refreshToken.isNullOrBlank()
                    ) {

                        return@withLock ApiResult.Error(
                            message = "Data sesi dari server tidak valid.",
                            code = "INVALID_SESSION_RESPONSE"
                        )
                    }

                    try {

                        sessionManager.saveSession(
                            userId = userId,
                            name = data.user.name,
                            email = data.user.email,
                            accessToken = data.accessToken,
                            refreshToken = data.refreshToken
                        )

                        sessionGeneration++

                        result

                    } catch (error: CancellationException) {

                        throw error

                    } catch (_: Exception) {

                        ApiResult.Error(
                            message = "Sesi pengguna gagal disimpan.",
                            code = "SESSION_STORAGE_ERROR"
                        )
                    }
                }
            }
        }

    // ============================================
    // REQUEST API YANG MEMBUTUHKAN AUTENTIKASI
    // ============================================

    suspend fun <T> authenticatedCall(
        request: suspend (String) -> Response<ApiResponse<T>>
    ): ApiResult<T> {

        val expectedGeneration = sessionGeneration

        val expectedUserId =
            sessionManager.session.value?.userId
                ?: return sessionRequired()

        return sessionMutex.withLock {

            val currentSession =
                sessionManager.session.value

            if (
                currentSession == null ||
                currentSession.userId != expectedUserId ||
                sessionGeneration != expectedGeneration
            ) {

                return@withLock ApiResult.Error(
                    message = "Sesi pengguna telah berubah.",
                    code = "SESSION_CHANGED"
                )
            }

            authenticatedCallLocked(request)
        }
    }

    // ============================================
    // REQUEST DAN REFRESH TOKEN OTOMATIS
    // ============================================

    private suspend fun <T> authenticatedCallLocked(
        request: suspend (String) -> Response<ApiResponse<T>>
    ): ApiResult<T> {

        val currentSession =
            sessionManager.session.value
                ?: return sessionRequired()

        val authorization =
            "${ApiConfig.TOKEN_TYPE} ${currentSession.accessToken}"

        val result = safeApiCall {
            request(authorization)
        }

        if (result !is ApiResult.Error) {
            return result
        }

        if (result.httpCode != 401) {
            return result
        }

        // Refresh hanya untuk access token yang ditolak
        // sebelum request mencapai operasi CRUDS.

        if (
            result.code != "ACCESS_TOKEN_EXPIRED" &&
            result.code != "ACCESS_TOKEN_REPLACED"
        ) {

            if (isSessionInvalid(result.code)) {
                clearSessionLocked()
            }

            return result
        }

        // ========================================
        // MEMPERBARUI TOKEN
        // ========================================

        val refreshResult = safeApiCall {

            authApiService.refreshToken(
                RefreshTokenRequest(
                    refreshToken = currentSession.refreshToken
                )
            )
        }

        when (refreshResult) {

            is ApiResult.Error -> {

                if (refreshResult.httpCode == 401) {

                    clearSessionLocked()

                    return ApiResult.Error(
                        message = "Sesi telah berakhir. Silakan login kembali.",
                        httpCode = 401,
                        code = "SESSION_EXPIRED"
                    )
                }

                return refreshResult
            }

            is ApiResult.Success -> {

                val data = refreshResult.data

                if (
                    data == null ||
                    data.user?.id?.toLongOrNull() !=
                    currentSession.userId ||
                    data.accessToken.isNullOrBlank() ||
                    data.refreshToken.isNullOrBlank()
                ) {

                    clearSessionLocked()

                    return ApiResult.Error(
                        message = "Sesi baru dari server tidak valid.",
                        code = "INVALID_SESSION_RESPONSE"
                    )
                }

                val updated = try {

                    sessionManager.updateTokens(
                        expectedUserId = currentSession.userId,
                        expectedRefreshToken =
                            currentSession.refreshToken,
                        accessToken = data.accessToken,
                        refreshToken = data.refreshToken
                    )

                } catch (error: CancellationException) {

                    throw error

                } catch (_: Exception) {

                    clearSessionLocked()

                    return ApiResult.Error(
                        message = "Token baru gagal disimpan. Silakan login kembali.",
                        code = "SESSION_STORAGE_ERROR"
                    )
                }

                if (!updated) {

                    return ApiResult.Error(
                        message = "Sesi pengguna telah berubah.",
                        code = "SESSION_CHANGED"
                    )
                }

                // Mengulangi request maksimal satu kali.

                val newAuthorization =
                    "${ApiConfig.TOKEN_TYPE} ${data.accessToken}"

                val retryResult = safeApiCall {
                    request(newAuthorization)
                }

                if (
                    retryResult is ApiResult.Error &&
                    retryResult.httpCode == 401 &&
                    isSessionInvalid(retryResult.code)
                ) {

                    clearSessionLocked()
                }

                return retryResult
            }
        }
    }

    // ============================================
    // LOGOUT
    // ============================================

    suspend fun logout(): ApiResult<JsonElement> {

        val expectedGeneration = sessionGeneration

        val expectedUserId =
            sessionManager.session.value?.userId
                ?: return sessionRequired()

        return sessionMutex.withLock {

            if (
                sessionGeneration != expectedGeneration ||
                sessionManager.session.value?.userId !=
                expectedUserId
            ) {

                return@withLock ApiResult.Error(
                    message = "Sesi pengguna telah berubah.",
                    code = "SESSION_CHANGED"
                )
            }

            val result = authenticatedCallLocked {

                    authorization ->

                authApiService.logout(authorization)
            }

            if (result is ApiResult.Success) {

                clearSessionLocked()
            }

            result
        }
    }

    // ============================================
    // HAPUS SESI LOKAL
    // ============================================

    private suspend fun clearSessionLocked() {

        sessionGeneration++

        sessionManager.clearSession()
    }

    // ============================================
    // PEMERIKSAAN STATUS SESI
    // ============================================

    private fun isSessionInvalid(
        code: String?
    ): Boolean {

        return code in setOf(
            "AUTH_REQUIRED",
            "INVALID_AUTH_FORMAT",
            "INVALID_TOKEN",
            "USER_NOT_FOUND",
            "SESSION_REVOKED",
            "INVALID_SESSION",
            "SESSION_EXPIRED"
        )
    }

    private fun sessionRequired(): ApiResult.Error {

        return ApiResult.Error(
            message = "Silakan login terlebih dahulu.",
            httpCode = 401,
            code = "AUTH_REQUIRED"
        )
    }
}
