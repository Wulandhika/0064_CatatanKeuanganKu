
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// RESPONSE DATA KATEGORI
// ============================================

data class CategoryDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("is_used")
    val isUsed: Boolean,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

// ============================================
// REQUEST TAMBAH KATEGORI
// ============================================

data class CreateCategoryRequest(

    @SerializedName("name")
    val name: String,

    @SerializedName("type")
    val type: String
)

// ============================================
// REQUEST EDIT KATEGORI
// ============================================

data class UpdateCategoryRequest(

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("type")
    val type: String? = null
)

// ============================================
// RESPONSE HAPUS KATEGORI
// ============================================

data class DeleteCategoryResponse(

    @SerializedName("id")
    val id: String
)
