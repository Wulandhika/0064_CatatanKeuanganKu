
package com.example.mytugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mytugasakhir.di.AppContainer

class ViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        val viewModel: ViewModel = when (modelClass) {

            AuthViewModel::class.java -> {
                AuthViewModel(
                    authRepository = container.authRepository,
                    sessionManager = container.sessionManager
                )
            }

            DashboardViewModel::class.java -> {
                DashboardViewModel(
                    dashboardRepository = container.dashboardRepository,
                    sessionManager = container.sessionManager
                )
            }

            CategoryViewModel::class.java -> {
                CategoryViewModel(
                    categoryRepository = container.categoryRepository,
                    sessionManager = container.sessionManager
                )
            }

            TransactionViewModel::class.java -> {
                TransactionViewModel(
                    transactionRepository = container.transactionRepository,
                    sessionManager = container.sessionManager
                )
            }

            SavingsGoalViewModel::class.java -> {
                SavingsGoalViewModel(
                    savingsGoalRepository = container.savingsGoalRepository,
                    sessionManager = container.sessionManager
                )
            }

            BudgetViewModel::class.java -> {
                BudgetViewModel(
                    budgetRepository = container.budgetRepository,
                    sessionManager = container.sessionManager
                )
            }

            BillViewModel::class.java -> {
                BillViewModel(
                    billRepository = container.billRepository,
                    sessionManager = container.sessionManager
                )
            }

            ProfileViewModel::class.java -> {
                ProfileViewModel(
                    profileRepository = container.profileRepository,
                    sessionManager = container.sessionManager
                )
            }

            ReportViewModel::class.java -> {
                ReportViewModel(
                    transactionRepository = container.transactionRepository,
                    sessionManager = container.sessionManager
                )
            }

            else -> {
                throw IllegalArgumentException(
                    "ViewModel tidak dikenali: ${modelClass.name}"
                )
            }
        }

        return viewModel as T
    }
}
