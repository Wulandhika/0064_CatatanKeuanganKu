
package com.example.mytugasakhir.repository

import com.example.mytugasakhir.network.ApiResult
import com.example.mytugasakhir.network.RetrofitClient
import com.example.mytugasakhir.network.dto.ProfileDto
import com.example.mytugasakhir.network.dto.UpdateProfileRequest
import com.example.mytugasakhir.network.service.ProfileApiService
import com.example.mytugasakhir.session.SessionApiManager

class ProfileRepository(

    private val sessionApiManager: SessionApiManager,

    private val profileApiService: ProfileApiService =
        RetrofitClient.profileApiService

) {

    // ============================================
    // LIHAT PROFIL PENGGUNA
    // ============================================

    suspend fun getProfile(): ApiResult<ProfileDto> {

        return sessionApiManager.authenticatedCall { authorization ->

            profileApiService.getProfile(
                authorization = authorization
            )
        }
    }

    // ============================================
    // EDIT PROFIL PENGGUNA
    // ============================================

    suspend fun updateProfile(
        name: String? = null,
        email: String? = null
    ): ApiResult<ProfileDto> {

        if (name == null && email == null) {

            return ApiResult.Error(
                message = "Tidak ada perubahan profil.",
                code = "EMPTY_UPDATE"
            )
        }

        if (name != null && name.isBlank()) {

            return ApiResult.Error(
                message = "Nama lengkap wajib diisi.",
                code = "INVALID_PROFILE_NAME"
            )
        }

        if (email != null && email.isBlank()) {

            return ApiResult.Error(
                message = "Email wajib diisi.",
                code = "INVALID_PROFILE_EMAIL"
            )
        }

        return sessionApiManager.authenticatedCall { authorization ->

            profileApiService.updateProfile(

                authorization = authorization,

                request = UpdateProfileRequest(

                    name = name?.trim(),

                    email = email?.trim()
                )
            )
        }
    }
}
