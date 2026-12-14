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

private val ETBackground = Color(0xFF070D19)
private val ETCard = Color(0xFF12243D)
private val ETBlue = Color(0xFF2563EB)

// ======================================================
// HALAMAN EDIT TAGIHAN
// ======================================================

@Composable
fun EditTagihanScreen(
    bill: BillUiItem? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onUpdateClick: (Long, BillFormData) -> Unit =
        { _, _ -> },
    onRetry: () -> Unit = {}
) {

    when {

        // ==============================================
        // LOADING DATA
        // ==============================================

        isLoading && bill == null -> {

            EditBillStatusScreen(
                title = "Memuat tagihan...",
                message = "Sedang mengambil data tagihan.",
                isLoading = true,
                onBackClick = onBackClick
            )
        }

        // ==============================================
        // ERROR PENGAMBILAN DATA
        // ==============================================

        bill == null && errorMessage != null -> {

            EditBillStatusScreen(
                title = "Gagal memuat tagihan",
                message = errorMessage,
                buttonText = "Coba Lagi",
                onButtonClick = onRetry,
                onBackClick = onBackClick
            )
        }

        // ==============================================
        // DATA TIDAK DITEMUKAN
        // ==============================================

        bill == null -> {

            EditBillStatusScreen(
                title = "Tagihan tidak ditemukan",

                message =
                    "Tagihan belum tersedia atau " +
                            "tidak dapat diakses.",

                buttonText = "Kembali",
                onButtonClick = onBackClick,
                onBackClick = onBackClick
            )
        }

        // ==============================================
        // FORM EDIT TAGIHAN
        // ==============================================

        else -> {

            BillFormScreen(
                title = "Ubah Tagihan",
                initialBill = bill,
                isLoading = isLoading,
                isSaving = isSaving,
                backendReady = backendReady,
                errorMessage = errorMessage,
                onBackClick = onBackClick,

                onSaveClick = { updatedData ->

                    onUpdateClick(
                        bill.id,
                        updatedData
                    )
                }
            )
        }
    }
}

// ======================================================
// HALAMAN STATUS EDIT TAGIHAN
// ======================================================

@Composable
private fun EditBillStatusScreen(
    title: String,
    message: String,
    isLoading: Boolean = false,
    buttonText: String = "Kembali",
    onButtonClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {

    Scaffold(
        containerColor = ETBackground,

        topBar = {

            CategoryPageHeader(
                title = "Ubah Tagihan",
                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            BillStatusContent(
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
// PREVIEW EDIT TAGIHAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun EditTagihanPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = ETBlue,
            background = ETBackground,
            surface = ETCard
        )
    ) {

        EditTagihanScreen(
            bill = BillUiItem(
                id = 1,
                name = "Tagihan Listrik",
                amount = BigDecimal("450000"),
                dueDate = "2026-12-20",
                status = "belum_lunas"
            )
        )
    }
}

// ======================================================
// PREVIEW EDIT TAGIHAN LUNAS
// ======================================================

@Preview(
    showBackground = true,
    name = "Edit Tagihan Lunas"
)
@Composable
private fun EditPaidBillPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = ETBlue,
            background = ETBackground,
            surface = ETCard
        )
    ) {

        EditTagihanScreen(
            bill = BillUiItem(
                id = 2,
                name = "Tagihan Air",
                amount = BigDecimal("120000"),
                dueDate = "2026-12-05",
                status = "lunas"
            )
        )
    }
}

// ======================================================
// PREVIEW TAGIHAN TIDAK DITEMUKAN
// ======================================================

@Preview(
    showBackground = true,
    name = "Tagihan Tidak Ditemukan"
)
@Composable
private fun EmptyEditBillPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = ETBlue,
            background = ETBackground,
            surface = ETCard
        )
    ) {

        EditTagihanScreen()
    }
}
