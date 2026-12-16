
package com.example.mytugasakhir.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mytugasakhir.ui.theme.MidnightBlueColors
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DetailTransaksiScreen(
    transaction: TransactionUiItem? = null,
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    errorMessage: String? = null,
    backendReady: Boolean = false,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onRetry: () -> Unit = {}
) {

    var showDeleteDialog by remember(transaction?.id) {
        mutableStateOf(false)
    }

    val colors = MidnightBlueColors

    val isIncome = transaction?.type == "income"

    val transactionColor = if (isIncome) {
        colors.Income
    } else {
        colors.Expense
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp)
    ) {

        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBackClick,
                enabled = !isDeleting,
                contentPadding = PaddingValues(8.dp)
            ) {
                Text(
                    text = "‹",
                    color = colors.TextPrimary,
                    fontSize = 32.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = "Detail Transaksi",
                color = colors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        when {

            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.Cyan
                    )
                }
            }

            transaction == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = errorMessage
                            ?: if (!backendReady) {
                                "Data transaksi belum terhubung."
                            } else {
                                "Transaksi tidak ditemukan."
                            },
                        color = colors.TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (backendReady) {
                        Spacer(Modifier.height(16.dp))

                        Button(onClick = onRetry) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            else -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // KARTU NOMINAL
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colors.Navy
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = transactionColor.copy(
                                    alpha = 0.15f
                                )
                            ) {
                                Text(
                                    text = if (isIncome) "↓" else "↑",
                                    color = transactionColor,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(
                                        horizontal = 22.dp,
                                        vertical = 12.dp
                                    )
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            Text(
                                text = if (isIncome) {
                                    "Pemasukan"
                                } else {
                                    "Pengeluaran"
                                },
                                color = colors.TextSecondary,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = (if (isIncome) "+ " else "- ") +
                                        NumberFormat.getCurrencyInstance(
                                            Locale("id", "ID")
                                        ).format(transaction.amount),
                                color = transactionColor,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // INFORMASI TRANSAKSI
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colors.Card
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Text(
                                text = "Informasi Transaksi",
                                color = colors.TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(Modifier.height(20.dp))

                            TransactionDetailField(
                                label = "Jenis Transaksi",
                                value = if (isIncome) {
                                    "Pemasukan"
                                } else {
                                    "Pengeluaran"
                                },
                                valueColor = transactionColor
                            )

                            TransactionDetailDivider()

                            TransactionDetailField(
                                label = "Kategori",
                                value = transaction.categoryName
                            )

                            TransactionDetailDivider()

                            TransactionDetailField(
                                label = "Tanggal Transaksi",
                                value = formatTransactionDetailDate(
                                    transaction.date
                                )
                            )

                            TransactionDetailDivider()

                            TransactionDetailField(
                                label = "Deskripsi",
                                value = transaction.description
                                    .ifBlank {
                                        "Tidak ada deskripsi"
                                    }
                            )
                        }
                    }

                    // PESAN KESALAHAN
                    if (!errorMessage.isNullOrBlank()) {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.Expense.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = errorMessage,
                                color = colors.Expense,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }

                // TOMBOL EDIT
                Button(
                    onClick = onEditClick,
                    enabled = backendReady && !isDeleting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.Primary
                    )
                ) {
                    Text(
                        text = "Edit Transaksi",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(12.dp))

                // TOMBOL HAPUS
                OutlinedButton(
                    onClick = {
                        showDeleteDialog = true
                    },
                    enabled = backendReady && !isDeleting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        colors.Expense
                    )
                ) {

                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = colors.Expense,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Hapus Transaksi",
                            color = colors.Expense,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // KONFIRMASI HAPUS
    if (showDeleteDialog && transaction != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            containerColor = colors.Card,
            title = {
                Text(
                    text = "Hapus Transaksi?",
                    color = colors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Transaksi ini akan dihapus secara permanen. Saldo dan penggunaan anggaran akan disesuaikan.",
                    color = colors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        if (backendReady && !isDeleting) {
                            onDeleteClick()
                        }
                    }
                ) {
                    Text(
                        text = "Hapus",
                        color = colors.Expense,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = colors.TextSecondary
                    )
                }
            }
        )
    }
}

// KOMPONEN INFORMASI DETAIL
@Composable
private fun TransactionDetailField(
    label: String,
    value: String,
    valueColor: Color = MidnightBlueColors.TextPrimary
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            color = MidnightBlueColors.TextSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = value,
            color = valueColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TransactionDetailDivider() {

    HorizontalDivider(
        modifier = Modifier.padding(vertical = 16.dp),
        thickness = 1.dp,
        color = MidnightBlueColors.TextSecondary.copy(
            alpha = 0.15f
        )
    )
}

// FORMAT TANGGAL INDONESIA
private fun formatTransactionDetailDate(
    date: String
): String {

    return try {

        LocalDate.parse(date).format(
            DateTimeFormatter.ofPattern(
                "dd MMMM yyyy",
                Locale("id", "ID")
            )
        )

    } catch (_: Exception) {
        date
    }
}
