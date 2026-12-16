
package com.example.mytugasakhir.network.dto

import com.google.gson.annotations.SerializedName

// ============================================
// RESPONSE UTAMA DASHBOARD
// ============================================

data class DashboardDto(

    @SerializedName("user")
    val user: DashboardUserDto,

    @SerializedName("period")
    val period: DashboardPeriodDto,

    @SerializedName("summary")
    val summary: DashboardSummaryDto,

    @SerializedName("budgets")
    val budgets: DashboardBudgetDto,

    @SerializedName("savings_goals")
    val savingsGoals: DashboardSavingsDto,

    @SerializedName("bills")
    val bills: DashboardBillDto
)

// ============================================
// IDENTITAS PENGGUNA
// ============================================

data class DashboardUserDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String
)

// ============================================
// PERIODE DASHBOARD
// ============================================

data class DashboardPeriodDto(

    @SerializedName("month")
    val month: Int,

    @SerializedName("year")
    val year: Int,

    @SerializedName("label")
    val label: String
)

// ============================================
// RINGKASAN KEUANGAN
// ============================================

data class DashboardSummaryDto(

    @SerializedName("total_income")
    val totalIncome: String,

    @SerializedName("total_expense")
    val totalExpense: String,

    @SerializedName("balance")
    val balance: String,

    @SerializedName("total_transactions")
    val totalTransactions: Int
)

// ============================================
// RINGKASAN ANGGARAN
// ============================================

data class DashboardBudgetDto(

    @SerializedName("total_budgets")
    val totalBudgets: Int,

    @SerializedName("total_budget")
    val totalBudget: String,

    @SerializedName("used_budget")
    val usedBudget: String,

    @SerializedName("remaining_budget")
    val remainingBudget: String,

    @SerializedName("usage_percentage")
    val usagePercentage: Double,

    @SerializedName("exceeded_budgets")
    val exceededBudgets: Int
)

// ============================================
// RINGKASAN TARGET TABUNGAN
// ============================================

data class DashboardSavingsDto(

    @SerializedName("total_goals")
    val totalGoals: Int,

    @SerializedName("active_goals")
    val activeGoals: Int,

    @SerializedName("completed_goals")
    val completedGoals: Int,

    @SerializedName("total_target_amount")
    val totalTargetAmount: String,

    @SerializedName("total_current_amount")
    val totalCurrentAmount: String
)

// ============================================
// RINGKASAN TAGIHAN
// ============================================

data class DashboardBillDto(

    @SerializedName("total_bills")
    val totalBills: Int,

    @SerializedName("unpaid_bills")
    val unpaidBills: Int,

    @SerializedName("paid_bills")
    val paidBills: Int,

    @SerializedName("total_unpaid_amount")
    val totalUnpaidAmount: String,

    @SerializedName("total_paid_amount")
    val totalPaidAmount: String
)
