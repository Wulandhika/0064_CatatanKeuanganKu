
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// Format umum response REST API.
data class ApiResponse<T>(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: T? = null,

    @SerializedName("total")
    val total: Int? = null,

    @SerializedName("code")
    val code: String? = null,

    @SerializedName("errors")
    val errors: List<ApiFieldError>? = null
)

// Format kesalahan validasi input.
data class ApiFieldError(

    @SerializedName("field")
    val field: String,

    @SerializedName("message")
    val message: String
)
