
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// RESPONSE DATA TARGET TABUNGAN
// ============================================

data class SavingsGoalDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("goal_name")
    val goalName: String,

    @SerializedName("target_amount")
    val targetAmount: String,

    @SerializedName("current_amount")
    val currentAmount: String,

    @SerializedName("target_date")
    val targetDate: String? = null,

    @SerializedName("remaining_amount")
    val remainingAmount: String,

    @SerializedName("progress_percentage")
    val progressPercentage: Double,

    @SerializedName("is_completed")
    val isCompleted: Boolean,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

// ============================================
// REQUEST TAMBAH TARGET TABUNGAN
// ============================================

data class CreateSavingsGoalRequest(

    @SerializedName("goal_name")
    val goalName: String,

    @SerializedName("target_amount")
    val targetAmount: String,

    @SerializedName("target_date")
    val targetDate: String? = null
)

// ============================================
// REQUEST EDIT TARGET TABUNGAN
// ============================================

data class UpdateSavingsGoalRequest(

    @SerializedName("goal_name")
    val goalName: String? = null,

    @SerializedName("target_amount")
    val targetAmount: String? = null,

    @SerializedName("current_amount")
    val currentAmount: String? = null,

    @SerializedName("target_date")
    val targetDate: String? = null
)

// ============================================
// RESPONSE HAPUS TARGET TABUNGAN
// ============================================

data class DeleteSavingsGoalResponse(

    @SerializedName("id")
    val id: String
)
