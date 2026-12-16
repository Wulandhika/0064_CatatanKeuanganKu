
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// RESPONSE DATA TRANSAKSI
// ============================================

data class TransactionDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("category_id")
    val categoryId: String,

    @SerializedName("category_name")
    val categoryName: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("amount")
    val amount: String,

    @SerializedName("transaction_date")
    val transactionDate: String,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

// ============================================
// REQUEST TAMBAH TRANSAKSI
// ============================================

data class CreateTransactionRequest(

    @SerializedName("category_id")
    val categoryId: String,

    @SerializedName("amount")
    val amount: String,

    @SerializedName("transaction_date")
    val transactionDate: String,

    @SerializedName("description")
    val description: String? = null
)

// ============================================
// REQUEST EDIT TRANSAKSI
// ============================================

data class UpdateTransactionRequest(

    @SerializedName("category_id")
    val categoryId: String? = null,

    @SerializedName("amount")
    val amount: String? = null,

    @SerializedName("transaction_date")
    val transactionDate: String? = null,

    @SerializedName("description")
    val description: String? = null
)

// ============================================
// RESPONSE HAPUS TRANSAKSI
// ============================================

data class DeleteTransactionResponse(

    @SerializedName("id")
    val id: String
)
