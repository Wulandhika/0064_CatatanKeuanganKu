
package com.example.mytugasakhir.network

import com.example.mytugasakhir.network.dto.ApiResponse
import com.example.mytugasakhir.network.dto.ApiFieldError

import com.google.gson.JsonParseException

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import retrofit2.Response

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

// ============================================
// HASIL REQUEST API
// ============================================

sealed class ApiResult<out T> {

    data class Success<T>(
        val data: T?,
        val message: String,
        val total: Int? = null
    ) : ApiResult<T>()

    data class Error(
        val message: String,
        val httpCode: Int? = null,
        val code: String? = null,
        val errors: List<ApiFieldError> = emptyList()
    ) : ApiResult<Nothing>()
}

// ============================================
// PENANGANAN REQUEST API
// ============================================

suspend fun <T> safeApiCall(
    request: suspend () -> Response<ApiResponse<T>>
): ApiResult<T> = withContext(Dispatchers.IO) {

    try {

        val response = request()

        val body = response.body()

        // ========================================
        // RESPONSE BERHASIL
        // ========================================

        if (response.isSuccessful) {

            if (body == null) {

                return@withContext ApiResult.Error(
                    message = "Response server kosong.",
                    httpCode = response.code(),
                    code = "EMPTY_RESPONSE"
                )
            }

            if (body.success) {

                return@withContext ApiResult.Success(
                    data = body.data,
                    message = body.message,
                    total = body.total
                )
            }

            return@withContext ApiResult.Error(
                message = body.message,
                httpCode = response.code(),
                code = body.code,
                errors = body.errors.orEmpty()
            )
        }

        // ========================================
        // RESPONSE ERROR DARI BACKEND
        // ========================================

        val errorResponse = try {

            response.errorBody()?.use { errorBody ->

                RetrofitClient.gson.fromJson(
                    errorBody.string(),
                    ApiResponse::class.java
                )
            }

        } catch (error: CancellationException) {

            throw error

        } catch (_: Exception) {

            null
        }

        ApiResult.Error(

            message = errorResponse?.message
                ?: getHttpErrorMessage(response.code()),

            httpCode = response.code(),

            code = errorResponse?.code,

            errors = errorResponse?.errors.orEmpty()
        )

    } catch (error: CancellationException) {

        // Pembatalan coroutine harus diteruskan.
        throw error

    } catch (_: SocketTimeoutException) {

        ApiResult.Error(
            message = "Waktu koneksi habis. Silakan coba lagi.",
            code = "CONNECTION_TIMEOUT"
        )

    } catch (_: ConnectException) {

        ApiResult.Error(
            message = "Tidak dapat terhubung ke server. Pastikan backend berjalan.",
            code = "SERVER_UNREACHABLE"
        )

    } catch (_: UnknownHostException) {

        ApiResult.Error(
            message = "Alamat server tidak dapat ditemukan.",
            code = "UNKNOWN_HOST"
        )

    } catch (_: JsonParseException) {

        ApiResult.Error(
            message = "Format data dari server tidak valid.",
            code = "INVALID_RESPONSE"
        )

    } catch (_: IOException) {

        ApiResult.Error(
            message = "Koneksi terganggu. Periksa jaringan dan coba lagi.",
            code = "NETWORK_ERROR"
        )

    } catch (_: Exception) {

        ApiResult.Error(
            message = "Terjadi kesalahan. Silakan coba lagi.",
            code = "UNEXPECTED_ERROR"
        )
    }
}

// ============================================
// PESAN ERROR HTTP DEFAULT
// ============================================

private fun getHttpErrorMessage(
    httpCode: Int
): String {

    return when (httpCode) {

        400 -> "Data yang dimasukkan tidak valid."

        401 -> "Sesi tidak valid. Silakan login kembali."

        403 -> "Anda tidak memiliki izin untuk mengakses data."

        404 -> "Data tidak ditemukan."

        409 -> "Data sudah tersedia atau mengalami konflik."

        413 -> "Ukuran data terlalu besar."

        422 -> "Data tidak dapat diproses."

        429 -> "Terlalu banyak permintaan. Silakan coba lagi nanti."

        500 -> "Terjadi kesalahan pada server."

        502 -> "Server sedang mengalami gangguan."

        503 -> "Server atau database belum tersedia."

        504 -> "Server terlalu lama memberikan respons."

        else -> "Permintaan tidak dapat diproses. (HTTP $httpCode)"
    }
}
