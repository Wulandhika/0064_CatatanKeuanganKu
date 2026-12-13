
package com.example.mytugasakhir.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val EKBackground = Color(0xFF070D19)
private val EKCard = Color(0xFF12243D)
private val EKBlue = Color(0xFF2563EB)


// ======================================================
// HALAMAN EDIT KATEGORI
// ======================================================

@Composable
fun EditKategoriScreen(
    category: CategoryUiItem? = null,
    categories: List<CategoryUiItem> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onUpdateClick: (Long, CategoryFormData) -> Unit =
        { _, _ -> },
    onRetry: () -> Unit = {}
) {

    when {

        // ==============================================
        // KONDISI LOADING
        // ==============================================

        isLoading && category == null -> {

            EditCategoryStatusScreen(
                title = "Memuat kategori...",

                message =
                    "Sedang mengambil data kategori.",

                isLoading = true,

                onBackClick = onBackClick
            )
        }


        // ==============================================
        // KONDISI ERROR
        // ==============================================

        category == null &&
                errorMessage != null -> {

            EditCategoryStatusScreen(
                title = "Gagal memuat kategori",

                message = errorMessage,

                buttonText = "Coba Lagi",

                onButtonClick = onRetry,

                onBackClick = onBackClick
            )
        }


        // ==============================================
        // DATA TIDAK DITEMUKAN
        // ==============================================

        category == null -> {

            EditCategoryStatusScreen(
                title = "Kategori tidak ditemukan",

                message =
                    "Kategori belum tersedia " +
                            "atau tidak dapat diakses.",

                buttonText = "Kembali",

                onButtonClick = onBackClick,

                onBackClick = onBackClick
            )
        }


        // ==============================================
        // FORM EDIT KATEGORI
        // ==============================================

        else -> {

            CategoryFormScreen(
                title = "Ubah Kategori",

                categories = categories,

                initialCategory = category,

                isLoading = isLoading,

                isSaving = isSaving,

                backendReady = backendReady,

                errorMessage = errorMessage,

                onBackClick = onBackClick,

                onSaveClick = { updatedData ->

                    onUpdateClick(
                        category.id,
                        updatedData
                    )
                }
            )
        }
    }
}


// ======================================================
// HALAMAN STATUS EDIT KATEGORI
// ======================================================

@Composable
private fun EditCategoryStatusScreen(
    title: String,
    message: String,
    isLoading: Boolean = false,
    buttonText: String = "Kembali",
    onButtonClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {

    Scaffold(
        containerColor = EKBackground,

        topBar = {

            CategoryPageHeader(
                title = "Ubah Kategori",

                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            CategoryStatusContent(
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
// PREVIEW EDIT KATEGORI
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Edit Kategori"
)
@Composable
private fun EditKategoriScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EKBlue,
            background = EKBackground,
            surface = EKCard
        )
    ) {

        EditKategoriScreen(

            category = CategoryUiItem(
                id = 1,
                name = "Makan & Minum",
                type = "expense",
                isUsed = true
            ),

            categories = listOf(

                CategoryUiItem(
                    id = 1,
                    name = "Makan & Minum",
                    type = "expense",
                    isUsed = true
                ),

                CategoryUiItem(
                    id = 2,
                    name = "Transportasi",
                    type = "expense"
                ),

                CategoryUiItem(
                    id = 3,
                    name = "Gaji",
                    type = "income"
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
    name = "Kategori Tidak Ditemukan"
)
@Composable
private fun EmptyEditKategoriPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EKBlue,
            background = EKBackground,
            surface = EKCard
        )
    ) {

        EditKategoriScreen()
    }
}