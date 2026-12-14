package com.example.mytugasakhir.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import java.math.BigDecimal

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val ESBackground = Color(0xFF070D19)
private val ESCard = Color(0xFF12243D)
private val ESBlue = Color(0xFF2563EB)

// ======================================================
// HALAMAN EDIT TARGET TABUNGAN
// ======================================================

@Composable
fun EditTargetTabunganScreen(
    goal: SavingsGoalUiItem? = null,
    existingPhoto: Painter? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    photoProvider: @Composable (String) -> Painter? = {
        null
    },
    onBackClick: () -> Unit = {},
    onUpdateClick: (Long, SavingsGoalFormData) -> Unit =
        { _, _ -> },
    onRetry: () -> Unit = {}
) {

    when {

        // ==============================================
        // LOADING DATA
        // ==============================================

        isLoading && goal == null -> {

            EditSavingsStatusScreen(
                title = "Memuat target tabungan...",

                message =
                    "Sedang mengambil data target.",

                isLoading = true,

                onBackClick = onBackClick
            )
        }

        // ==============================================
        // ERROR PENGAMBILAN DATA
        // ==============================================

        goal == null &&
                errorMessage != null -> {

            EditSavingsStatusScreen(
                title = "Gagal memuat target",

                message = errorMessage,

                buttonText = "Coba Lagi",

                onButtonClick = onRetry,

                onBackClick = onBackClick
            )
        }

        // ==============================================
        // TARGET TIDAK DITEMUKAN
        // ==============================================

        goal == null -> {

            EditSavingsStatusScreen(
                title = "Target tidak ditemukan",

                message =
                    "Target tabungan belum tersedia " +
                            "atau tidak dapat diakses.",

                buttonText = "Kembali",

                onButtonClick = onBackClick,

                onBackClick = onBackClick
            )
        }

        // ==============================================
        // FORM EDIT TARGET TABUNGAN
        // ==============================================

        else -> {

            SavingsGoalFormScreen(
                title = "Ubah Target Tabungan",

                initialGoal = goal,

                existingPhoto = existingPhoto,

                isLoading = isLoading,

                isSaving = isSaving,

                backendReady = backendReady,

                errorMessage = errorMessage,

                photoProvider = photoProvider,

                onBackClick = onBackClick,

                onSaveClick = { updatedData ->

                    onUpdateClick(
                        goal.id,
                        updatedData
                    )
                }
            )
        }
    }
}

// ======================================================
// HALAMAN STATUS EDIT TARGET
// ======================================================

@Composable
private fun EditSavingsStatusScreen(
    title: String,
    message: String,
    isLoading: Boolean = false,
    buttonText: String = "Kembali",
    onButtonClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {

    Scaffold(
        containerColor = ESBackground,

        topBar = {

            CategoryPageHeader(
                title = "Ubah Target Tabungan",

                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            SavingsDetailStatus(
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
// PREVIEW EDIT TARGET TABUNGAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Edit Target Tabungan"
)
@Composable
private fun EditSavingsPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = ESBlue,
            background = ESBackground,
            surface = ESCard
        )
    ) {

        EditTargetTabunganScreen(
            goal = SavingsGoalUiItem(
                id = 1,

                name = "Laptop Baru",

                targetAmount =
                    BigDecimal("12000000"),

                savedAmount =
                    BigDecimal("6000000")
            )
        )
    }
}

// ======================================================
// PREVIEW TARGET TIDAK DITEMUKAN
// ======================================================

@Preview(
    showBackground = true,
    name = "Target Tidak Ditemukan"
)
@Composable
private fun EmptyEditSavingsPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = ESBlue,
            background = ESBackground,
            surface = ESCard
        )
    ) {

        EditTargetTabunganScreen()
    }
}
