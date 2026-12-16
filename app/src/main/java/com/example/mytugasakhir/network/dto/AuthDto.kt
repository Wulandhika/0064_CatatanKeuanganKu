
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// REQUEST REGISTER
// ============================================

data class RegisterRequest(

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)

// ============================================
// REQUEST LOGIN
// ============================================

data class LoginRequest(

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)

// ============================================
// REQUEST REFRESH TOKEN
// ============================================

data class RefreshTokenRequest(

    @SerializedName("refresh_token")
    val refreshToken: String
)

// ============================================
// DATA PENGGUNA
// ============================================

data class UserDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String
)

// ============================================
// RESPONSE REGISTER
// ============================================

data class RegisterResponse(

    @SerializedName("user")
    val user: UserDto
)

// ============================================
// RESPONSE LOGIN DAN REFRESH TOKEN
// ============================================

data class AuthResponse(

    @SerializedName("user")
    val user: UserDto,

    @SerializedName("access_token")
    val accessToken: String,

    @SerializedName("refresh_token")
    val refreshToken: String,

    @SerializedName("token_type")
    val tokenType: String
)
