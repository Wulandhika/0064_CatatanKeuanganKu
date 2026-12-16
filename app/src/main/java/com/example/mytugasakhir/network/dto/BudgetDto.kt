
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// RESPONSE DATA ANGGARAN
// ============================================

data class BudgetDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("category_id")
    val categoryId: String,

    @SerializedName("category_name")
    val categoryName: String,

    @SerializedName("limit_amount")
    val limitAmount: String,

    @SerializedName("used_amount")
    val usedAmount: String,

    @SerializedName("remaining_amount")
    val remainingAmount: String,

    @SerializedName("usage_percentage")
    val usagePercentage: Double,

    @SerializedName("month")
    val month: Int,

    @SerializedName("year")
    val year: Int,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

// ============================================
// REQUEST TAMBAH ANGGARAN
// ============================================

data class CreateBudgetRequest(

    @SerializedName("category_id")
    val categoryId: String,

    @SerializedName("limit_amount")
    val limitAmount: String,

    @SerializedName("month")
    val month: Int,

    @SerializedName("year")
    val year: Int
)

// ============================================
// REQUEST EDIT ANGGARAN
// ============================================

data class UpdateBudgetRequest(

    @SerializedName("category_id")
    val categoryId: String? = null,

    @SerializedName("limit_amount")
    val limitAmount: String? = null,

    @SerializedName("month")
    val month: Int? = null,

    @SerializedName("year")
    val year: Int? = null
)

// ============================================
// RESPONSE HAPUS ANGGARAN
// ============================================

data class DeleteBudgetResponse(

    @SerializedName("id")
    val id: String
)
