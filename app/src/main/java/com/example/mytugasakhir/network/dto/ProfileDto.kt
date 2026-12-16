
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// RESPONSE PROFIL PENGGUNA
// ============================================

data class ProfileDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String
)

// ============================================
// REQUEST EDIT PROFIL PENGGUNA
// ============================================

data class UpdateProfileRequest(

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null
)
