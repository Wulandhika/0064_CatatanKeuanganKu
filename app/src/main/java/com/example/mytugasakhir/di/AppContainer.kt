
package com.example.mytugasakhir.di

import android.content.Context

import com.example.mytugasakhir.repository.AuthRepository
import com.example.mytugasakhir.repository.CategoryRepository
import com.example.mytugasakhir.repository.TransactionRepository
import com.example.mytugasakhir.repository.SavingsGoalRepository
import com.example.mytugasakhir.repository.BudgetRepository
import com.example.mytugasakhir.repository.BillRepository
import com.example.mytugasakhir.repository.DashboardRepository
import com.example.mytugasakhir.repository.ProfileRepository

import com.example.mytugasakhir.session.SessionManager
import com.example.mytugasakhir.session.SessionApiManager

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    // ============================================
    // SESSION MANAGEMENT
    // ============================================

    val sessionManager: SessionManager by lazy {
        SessionManager(appContext)
    }

    val sessionApiManager: SessionApiManager by lazy {
        SessionApiManager(sessionManager)
    }

    // ============================================
    // AUTENTIKASI
    // ============================================

    val authRepository: AuthRepository by lazy {
        AuthRepository(sessionApiManager)
    }

    // ============================================
    // KATEGORI
    // ============================================

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(sessionApiManager)
    }

    // ============================================
    // TRANSAKSI
    // ============================================

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(sessionApiManager)
    }

    // ============================================
    // TARGET TABUNGAN
    // ============================================

    val savingsGoalRepository: SavingsGoalRepository by lazy {
        SavingsGoalRepository(sessionApiManager)
    }

    // ============================================
    // ANGGARAN BULANAN
    // ============================================

    val budgetRepository: BudgetRepository by lazy {
        BudgetRepository(sessionApiManager)
    }

    // ============================================
    // TAGIHAN
    // ============================================

    val billRepository: BillRepository by lazy {
        BillRepository(sessionApiManager)
    }

    // ============================================
    // DASHBOARD
    // ============================================

    val dashboardRepository: DashboardRepository by lazy {
        DashboardRepository(sessionApiManager)
    }

    // ============================================
    // PROFIL PENGGUNA
    // ============================================

    val profileRepository: ProfileRepository by lazy {
        ProfileRepository(sessionApiManager)
    }
}
