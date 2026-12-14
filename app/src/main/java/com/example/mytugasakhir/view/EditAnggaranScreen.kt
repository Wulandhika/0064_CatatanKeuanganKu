package com.example.mytugasakhir.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import java.math.BigDecimal

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val EBBackground = Color(0xFF070D19)
private val EBCard = Color(0xFF12243D)
private val EBBlue = Color(0xFF2563EB)

// ======================================================
// HALAMAN EDIT ANGGARAN
// ======================================================

@Composable
fun EditAnggaranScreen(
    budget: BudgetUiItem? = null,
    categories: List<CategoryUiItem> = emptyList(),
    budgets: List<BudgetUiItem> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onCategoryClick: () -> Unit = {},
    onUpdateClick: (Long, BudgetFormData) -> Unit =
        { _, _ -> },
    onRetry: () -> Unit = {}
) {

    when {

        // ==============================================
        // LOADING
        // ==============================================

        isLoading && budget == null -> {

            EditBudgetStatusScreen(
                title = "Memuat anggaran...",

                message =
                    "Sedang mengambil data anggaran.",

                isLoading = true,

                onBackClick = onBackClick
            )
        }

        // ==============================================
        // ERROR
        // ==============================================

        budget == null && errorMessage != null -> {

            EditBudgetStatusScreen(
                title = "Gagal memuat anggaran",

                message = errorMessage,

                buttonText = "Coba Lagi",

                onButtonClick = onRetry,

                onBackClick = onBackClick
            )
        }

        // ==============================================
        // DATA TIDAK DITEMUKAN
        // ==============================================

        budget == null -> {

            EditBudgetStatusScreen(
                title = "Anggaran tidak ditemukan",

                message =
                    "Anggaran belum tersedia atau " +
                            "tidak dapat diakses.",

                buttonText = "Kembali",

                onButtonClick = onBackClick,

                onBackClick = onBackClick
            )
        }

        // ==============================================
        // FORM EDIT ANGGARAN
        // ==============================================

        else -> {

            BudgetFormScreen(
                title = "Ubah Anggaran",

                categories = categories,

                budgets = budgets,

                initialBudget = budget,

                initialMonth = budget.month,

                initialYear = budget.year,

                isLoading = isLoading,

                isSaving = isSaving,

                backendReady = backendReady,

                errorMessage = errorMessage,

                onBackClick = onBackClick,

                onCategoryClick = onCategoryClick,

                onRetry = onRetry,

                onSaveClick = { updatedData ->

                    onUpdateClick(
                        budget.id,
                        updatedData
                    )
                }
            )
        }
    }
}

// ======================================================
// HALAMAN STATUS EDIT ANGGARAN
// ======================================================

@Composable
private fun EditBudgetStatusScreen(
    title: String,
    message: String,
    isLoading: Boolean = false,
    buttonText: String = "Kembali",
    onButtonClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {

    Scaffold(
        containerColor = EBBackground,

        topBar = {

            CategoryPageHeader(
                title = "Ubah Anggaran",
                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            BudgetDetailStatus(
                title = title,

                message = message,

                isLoading = isLoading,

                buttonText = buttonText,

                onButtonClick = onButtonClick
            )
        }
    }
}

// ======================================================
// PREVIEW EDIT ANGGARAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun EditAnggaranPreview() {

    val sampleBudget = BudgetUiItem(
        id = 1,
        categoryId = 2,
        categoryName = "Makan & Minum",
        limitAmount = BigDecimal("1500000"),
        usedAmount = BigDecimal("900000"),
        month = 12,
        year = 2026
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EBBlue,
            background = EBBackground,
            surface = EBCard
        )
    ) {

        EditAnggaranScreen(
            budget = sampleBudget,

            categories = listOf(

                CategoryUiItem(
                    id = 1,
                    name = "Gaji",
                    type = "income"
                ),

                CategoryUiItem(
                    id = 2,
                    name = "Makan & Minum",
                    type = "expense"
                ),

                CategoryUiItem(
                    id = 3,
                    name = "Transportasi",
                    type = "expense"
                ),

                CategoryUiItem(
                    id = 4,
                    name = "Belanja",
                    type = "expense"
                )
            ),

            budgets = listOf(
                sampleBudget,

                BudgetUiItem(
                    id = 2,
                    categoryId = 3,
                    categoryName = "Transportasi",
                    limitAmount = BigDecimal("1000000"),
                    usedAmount = BigDecimal("800000"),
                    month = 12,
                    year = 2026
                )
            )
        )
    }
}

// ======================================================
// PREVIEW DATA TIDAK DITEMUKAN
// ======================================================

@Preview(
    showBackground = true,
    name = "Anggaran Tidak Ditemukan"
)
@Composable
private fun EmptyEditAnggaranPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EBBlue,
            background = EBBackground,
            surface = EBCard
        )
    ) {

        EditAnggaranScreen()
    }
}
