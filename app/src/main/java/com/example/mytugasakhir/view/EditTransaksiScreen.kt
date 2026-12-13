package com.example.mytugasakhir.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val EditBackground = Color(0xFF070D19)
private val EditCard = Color(0xFF12243D)
private val EditBlue = Color(0xFF2563EB)
private val EditCyan = Color(0xFF00BFFF)
private val EditMuted = Color(0xFFA6B8D0)


// ======================================================
// HALAMAN EDIT TRANSAKSI
// ======================================================

@Composable
fun EditTransaksiScreen(
    transaction: TransactionUiItem? = null,
    categories: List<TransactionCategoryOption> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    backendReady: Boolean = false,
    onBackClick: () -> Unit = {},
    onUpdateClick: (Long, TransactionFormData) -> Unit =
        { _, _ -> },
    onCategoryClick: () -> Unit = {},
    onRetry: () -> Unit = {}
) {

    when {

        // ==============================================
        // KONDISI LOADING
        // ==============================================

        isLoading && transaction == null -> {

            EditTransactionStatusScreen(
                isLoading = true,

                title = "Memuat transaksi...",

                message =
                    "Sedang mengambil data transaksi.",

                onBackClick = onBackClick
            )
        }


        // ==============================================
        // KONDISI ERROR
        // ==============================================

        transaction == null &&
                errorMessage != null -> {

            EditTransactionStatusScreen(
                title = "Gagal memuat transaksi",

                message = errorMessage,

                buttonText = "Coba Lagi",

                onButtonClick = onRetry,

                onBackClick = onBackClick
            )
        }


        // ==============================================
        // DATA TIDAK DITEMUKAN
        // ==============================================

        transaction == null -> {

            EditTransactionStatusScreen(
                title = "Transaksi tidak ditemukan",

                message =
                    "Data transaksi belum tersedia " +
                            "atau tidak dapat diakses.",

                buttonText = "Kembali",

                onButtonClick = onBackClick,

                onBackClick = onBackClick
            )
        }


        // ==============================================
        // FORM EDIT TRANSAKSI
        // ==============================================

        else -> {

            TransactionFormScreen(

                title = "Ubah Transaksi",

                categories = categories,

                initialTransaction = transaction,

                isLoading = isLoading,

                isSaving = isSaving,

                errorMessage = errorMessage,

                backendReady = backendReady,

                onBackClick = onBackClick,

                onCategoryClick = onCategoryClick,

                onRetry = onRetry,

                onSaveClick = { updatedData ->

                    onUpdateClick(
                        transaction.id,
                        updatedData
                    )
                }
            )
        }
    }
}


// ======================================================
// HALAMAN STATUS EDIT TRANSAKSI
// Loading, error, dan data tidak ditemukan.
// ======================================================

@Composable
private fun EditTransactionStatusScreen(
    title: String,
    message: String,
    isLoading: Boolean = false,
    buttonText: String = "Kembali",
    onButtonClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {

    Scaffold(

        containerColor = EditBackground,

        topBar = {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        horizontal = 10.dp,
                        vertical = 10.dp
                    ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBackClick,

                    modifier = Modifier.semantics {
                        contentDescription = "Kembali"
                    }
                ) {

                    FinanceIcon(
                        type = "back",

                        color = Color.White,

                        modifier = Modifier.size(25.dp)
                    )
                }

                Text(
                    text = "Ubah Transaksi",

                    color = Color.White,

                    fontSize = 20.sp,

                    fontWeight = FontWeight.Bold,

                    textAlign = TextAlign.Center,

                    modifier = Modifier.weight(1f)
                )

                Spacer(
                    modifier = Modifier.width(48.dp)
                )
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(EditBackground)
                .padding(innerPadding)
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.Center
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    color = EditCyan,

                    modifier = Modifier.size(42.dp),

                    strokeWidth = 3.dp
                )

            } else {

                FinanceIcon(
                    type = "transactions",

                    color = EditCyan,

                    modifier = Modifier.size(65.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(22.dp)
            )

            Text(
                text = title,

                color = Color.White,

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold,

                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Text(
                text = message,

                color = EditMuted,

                fontSize = 13.sp,

                lineHeight = 21.sp,

                textAlign = TextAlign.Center
            )

            if (!isLoading) {

                Spacer(
                    modifier = Modifier.height(26.dp)
                )

                PremiumGradientButton(
                    text = buttonText,

                    isLoading = false,

                    onClick = onButtonClick
                )
            }
        }
    }
}


// ======================================================
// PREVIEW EDIT TRANSAKSI
// Data contoh hanya digunakan untuk Preview.
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun EditTransaksiScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EditBlue,
            background = EditBackground,
            surface = EditCard
        )
    ) {

        EditTransaksiScreen(

            transaction = TransactionUiItem(

                id = 1,

                categoryId = 3,

                categoryName = "Makan & Minum",

                type = "expense",

                amount = BigDecimal("85000"),

                date = "2026-12-13",

                description =
                    "Makan siang di restoran"
            ),

            categories = listOf(

                TransactionCategoryOption(
                    id = 1,
                    name = "Gaji",
                    type = "income"
                ),

                TransactionCategoryOption(
                    id = 2,
                    name = "Bonus",
                    type = "income"
                ),

                TransactionCategoryOption(
                    id = 3,
                    name = "Makan & Minum",
                    type = "expense"
                ),

                TransactionCategoryOption(
                    id = 4,
                    name = "Transportasi",
                    type = "expense"
                )
            )
        )
    }
}


// ======================================================
// PREVIEW TRANSAKSI TIDAK DITEMUKAN
// ======================================================

@Preview(
    showBackground = true,
    name = "Transaksi Tidak Ditemukan"
)
@Composable
private fun EmptyEditTransaksiPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EditBlue,
            background = EditBackground,
            surface = EditCard
        )
    ) {

        EditTransaksiScreen()
    }
}
