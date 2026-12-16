
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// RESPONSE DATA TAGIHAN
// ============================================

data class BillDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("bill_name")
    val billName: String,

    @SerializedName("amount")
    val amount: String,

    @SerializedName("due_date")
    val dueDate: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("notes")
    val notes: String? = null,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

// ============================================
// REQUEST TAMBAH TAGIHAN
// ============================================

data class CreateBillRequest(

    @SerializedName("bill_name")
    val billName: String,

    @SerializedName("amount")
    val amount: String,

    @SerializedName("due_date")
    val dueDate: String,

    @SerializedName("notes")
    val notes: String? = null
)

// ============================================
// REQUEST EDIT TAGIHAN
// ============================================

data class UpdateBillRequest(

    @SerializedName("bill_name")
    val billName: String? = null,

    @SerializedName("amount")
    val amount: String? = null,

    @SerializedName("due_date")
    val dueDate: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("notes")
    val notes: String? = null
)

// ============================================
// RESPONSE HAPUS TAGIHAN
// ============================================

data class DeleteBillResponse(

    @SerializedName("id")
    val id: String
)
