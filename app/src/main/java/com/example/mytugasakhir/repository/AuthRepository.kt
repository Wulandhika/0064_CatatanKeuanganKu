
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient
import com.example.mytugasakhir.network.safeApiCall

import com.example.mytugasakhir.network.dto.LoginRequest
import com.example.mytugasakhir.network.dto.RegisterRequest
import com.example.mytugasakhir.network.dto.UserDto
import com.example.mytugasakhir.network.service.AuthApiService

import com.example.mytugasakhir.session.SessionApiManager
import com.example.mytugasakhir.session.UserSession

class AuthRepository(

    private val sessionApiManager: SessionApiManager,

    private val authApiService: AuthApiService =
        RetrofitClient.authApiService

) {

    // ============================================
    // REGISTER
    // ============================================

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): ApiResult<UserDto> {

        val result = safeApiCall {

            authApiService.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password
                )
            )
        }

        return when (result) {

            is ApiResult.Error -> result

            is ApiResult.Success -> {

                val user = result.data?.user

                if (
                    user == null ||
                    (user.id.toLongOrNull() ?: 0L) <= 0L
                ) {

                    ApiResult.Error(
                        message = "Data pengguna dari server tidak valid.",
                        code = "INVALID_USER_RESPONSE"
                    )

                } else {

                    ApiResult.Success(
                        data = user,
                        message = result.message
                    )
                }
            }
        }
    }

    // ============================================
    // LOGIN
    // ============================================

    suspend fun login(
        email: String,
        password: String
    ): ApiResult<UserDto> {

        val result = sessionApiManager.login(

            LoginRequest(
                email = email.trim(),
                password = password
            )
        )

        return when (result) {

            is ApiResult.Error -> result

            is ApiResult.Success -> {

                val user = result.data?.user

                if (user == null) {

                    ApiResult.Error(
                        message = "Data pengguna tidak ditemukan.",
                        code = "INVALID_USER_RESPONSE"
                    )

                } else {

                    ApiResult.Success(
                        data = user,
                        message = result.message
                    )
                }
            }
        }
    }

    // ============================================
    // MEMULIHKAN SESI PENGGUNA
    // ============================================

    suspend fun restoreSession(): UserSession? {

        return sessionApiManager.restoreSession()
    }

    // ============================================
    // LOGOUT
    // ============================================

    suspend fun logout(): ApiResult<Unit> {

        return when (
            val result = sessionApiManager.logout()
        ) {

            is ApiResult.Error -> result

            is ApiResult.Success -> {

                ApiResult.Success(
                    data = Unit,
                    message = result.message
                )
            }
        }
    }
}
