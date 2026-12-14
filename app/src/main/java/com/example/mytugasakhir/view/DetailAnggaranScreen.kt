package com.example.mytugasakhir.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val BDBackground = Color(0xFF070D19)
private val BDNavy = Color(0xFF0B1E3D)
private val BDCard = Color(0xFF12243D)
private val BDBlue = Color(0xFF2563EB)
private val BDCyan = Color(0xFF00BFFF)
private val BDGreen = Color(0xFF10B981)
private val BDWarning = Color(0xFFFBBF24)
private val BDRed = Color(0xFFEF4444)
private val BDMuted = Color(0xFFA6B8D0)
private val BDBorder = Color(0xFF344B69)
private val BDError = Color(0xFFFF7474)

// ======================================================
// HALAMAN DETAIL ANGGARAN
// ======================================================

@Composable
fun DetailAnggaranScreen(
    budget: BudgetUiItem? = null,
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onRetry: () -> Unit = {}
) {

    var showDeleteDialog by remember(budget?.id) {
        mutableStateOf(false)
    }

    var localMessage by remember(budget?.id) {
        mutableStateOf<String?>(null)
    }

    // ==================================================
    // KONFIRMASI HAPUS ANGGARAN
    // ==================================================

    if (showDeleteDialog && budget != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            containerColor = BDCard,

            shape = RoundedCornerShape(22.dp),

            title = {
                Text(
                    text = "Hapus Anggaran?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text =
                            "Apakah kamu yakin ingin menghapus " +
                                    "anggaran ${budget.categoryName}?",

                        color = BDMuted,

                        fontSize = 13.sp,

                        lineHeight = 20.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text =
                            "Transaksi pengeluaran yang sudah " +
                                    "tercatat tidak akan ikut terhapus.",

                        color = BDWarning,

                        fontSize = 12.sp,

                        lineHeight = 19.sp
                    )
                }
            },

            confirmButton = {

                Button(
                    enabled = !isDeleting,

                    onClick = {

                        showDeleteDialog = false

                        if (!isDeleting) {

                            if (backendReady) {

                                localMessage = null

                                onDeleteClick(budget.id)

                            } else {

                                localMessage =
                                    "Server belum terhubung. " +
                                            "Anggaran belum dapat dihapus."
                            }
                        }
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = BDRed,
                        contentColor = Color.White
                    )
                ) {

                    Text("Hapus")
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
                        color = BDCyan
                    )
                }
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = BDBackground,

        topBar = {

            CategoryPageHeader(
                title = "Detail Anggaran",
                enabled = !isDeleting,
                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when {

                isLoading -> {

                    BudgetDetailStatus(
                        title = "Memuat anggaran...",
                        message = "Sedang mengambil data anggaran.",
                        isLoading = true
                    )
                }

                budget == null && errorMessage != null -> {

                    BudgetDetailStatus(
                        title = "Gagal memuat anggaran",
                        message = errorMessage,
                        buttonText = "Coba Lagi",
                        onButtonClick = onRetry
                    )
                }

                budget == null -> {

                    BudgetDetailStatus(
                        title = "Anggaran tidak ditemukan",

                        message =
                            "Anggaran belum tersedia atau " +
                                    "tidak dapat diakses.",

                        onButtonClick = onBackClick
                    )
                }

                else -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(
                                rememberScrollState()
                            )
                            .padding(
                                horizontal = 20.dp,
                                vertical = 16.dp
                            )
                    ) {

                        BudgetDetailHero(budget)

                        Spacer(Modifier.height(24.dp))

                        Text(
                            text = "Rincian Anggaran",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        BudgetDetailInformation(budget)

                        Spacer(Modifier.height(18.dp))

                        // INFORMASI PERHITUNGAN

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(BDNavy)
                                .border(
                                    1.dp,
                                    BDCyan.copy(alpha = 0.2f),
                                    RoundedCornerShape(13.dp)
                                )
                                .padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "ⓘ",
                                color = BDCyan,
                                fontSize = 24.sp
                            )

                            Spacer(Modifier.width(12.dp))

                            Text(
                                text =
                                    "Pemakaian dihitung otomatis " +
                                            "berdasarkan transaksi pengeluaran " +
                                            "pada kategori dan periode terkait.",

                                color = BDMuted,

                                fontSize = 11.sp,

                                lineHeight = 18.sp,

                                modifier = Modifier.weight(1f)
                            )
                        }

                        // PESAN ERROR

                        val message =
                            localMessage ?: errorMessage

                        if (message != null) {

                            Spacer(Modifier.height(16.dp))

                            Text(
                                text = message,

                                color = BDError,

                                fontSize = 12.sp,

                                lineHeight = 19.sp,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(12.dp)
                                    )
                                    .background(
                                        BDRed.copy(alpha = 0.08f)
                                    )
                                    .padding(13.dp)
                            )
                        }

                        Spacer(Modifier.height(28.dp))

                        // TOMBOL EDIT

                        PremiumGradientButton(
                            text = "Ubah Anggaran",

                            isLoading = isDeleting,

                            onClick = {

                                if (!isDeleting) {
                                    onEditClick(budget.id)
                                }
                            }
                        )

                        Spacer(Modifier.height(13.dp))

                        // TOMBOL HAPUS

                        OutlinedButton(
                            enabled = !isDeleting,

                            onClick = {
                                showDeleteDialog = true
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(53.dp),

                            shape = RoundedCornerShape(28.dp),

                            border = BorderStroke(
                                1.dp,
                                BDRed
                            ),

                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor =
                                        BDRed.copy(alpha = 0.06f),

                                    contentColor = BDError
                                )
                        ) {

                            Text(
                                text = if (isDeleting) {
                                    "Menghapus..."
                                } else {
                                    "Hapus Anggaran"
                                },

                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ======================================================
// KARTU UTAMA DETAIL ANGGARAN
// ======================================================

@Composable
private fun BudgetDetailHero(
    budget: BudgetUiItem
) {

    val percentage = budget.percentage

    val accent = budgetStatusColor(percentage)

    val period = YearMonth.of(
        budget.year,
        budget.month
    ).format(
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale("id", "ID")
        )
    )

    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF153B70),
                        BDNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                1.dp,
                BDCyan.copy(alpha = 0.35f),
                shape
            )
            .padding(22.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = budget.categoryName,

            color = Color.White,

            fontSize = 23.sp,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = period,
            color = BDMuted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(25.dp))

        BudgetUsageDonut(
            percentage = percentage,

            hasBudget = budget.limitAmount.signum() > 0,

            modifier = Modifier.size(145.dp)
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Total Pengeluaran",
            color = BDMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = savingsRupiah(budget.usedAmount),

            color = accent,

            fontSize = 27.sp,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Dari ${savingsRupiah(budget.limitAmount)}",

            color = BDMuted,

            fontSize = 13.sp,

            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        BudgetProgressBar(
            progress = budget.progress,
            percentage = percentage
        )

        Spacer(Modifier.height(15.dp))

        val statusText = when {

            budget.isExceeded ->
                "Anggaran terlampaui"

            budget.isLimitReached ->
                "Batas anggaran tercapai"

            percentage >= 80 ->
                "Mendekati batas anggaran"

            else ->
                "Anggaran masih aman"
        }

        val statusColor = if (percentage < 80) {
            BDGreen
        } else {
            accent
        }

        Text(
            text = statusText,

            color = statusColor,

            fontSize = 12.sp,

            fontWeight = FontWeight.SemiBold,

            textAlign = TextAlign.Center,

            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(
                    statusColor.copy(alpha = 0.1f)
                )
                .padding(
                    horizontal = 14.dp,
                    vertical = 8.dp
                )
        )
    }
}

// ======================================================
// RINCIAN NOMINAL ANGGARAN
// ======================================================

@Composable
private fun BudgetDetailInformation(
    budget: BudgetUiItem
) {

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BDCard)
            .border(1.dp, BDBorder, shape)
            .padding(horizontal = 16.dp)
    ) {

        BudgetDetailRow(
            label = "Batas Anggaran",
            value = savingsRupiah(budget.limitAmount),
            valueColor = Color.White
        )

        HorizontalDivider(color = BDBorder)

        BudgetDetailRow(
            label = "Total Pengeluaran",
            value = savingsRupiah(budget.usedAmount),
            valueColor = BDCyan
        )

        HorizontalDivider(color = BDBorder)

        BudgetDetailRow(
            label = "Sisa Anggaran",
            value = savingsRupiah(budget.remainingAmount),

            valueColor = when {

                budget.remainingAmount.signum() < 0 ->
                    BDRed

                budget.remainingAmount.signum() == 0 ->
                    BDWarning

                else ->
                    BDGreen
            }
        )
    }
}

@Composable
private fun BudgetDetailRow(
    label: String,
    value: String,
    valueColor: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = label,
            color = BDMuted,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(10.dp))

        Text(
            text = value,
            color = valueColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// ======================================================
// STATUS LOADING DAN ERROR REUSABLE
// ======================================================

@Composable
internal fun BudgetDetailStatus(
    title: String,
    message: String,
    isLoading: Boolean = false,
    buttonText: String = "Kembali",
    onButtonClick: () -> Unit = {}
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(25.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        if (isLoading) {

            CircularProgressIndicator(
                color = BDCyan
            )

        } else {

            Box(
                modifier = Modifier
                    .size(85.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(BDCard),

                contentAlignment = Alignment.Center
            ) {

                PlanMenuIcon(
                    type = "budget",
                    color = BDCyan,
                    modifier = Modifier.size(45.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = message,
            color = BDMuted,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        if (!isLoading) {

            Spacer(Modifier.height(24.dp))

            PremiumGradientButton(
                text = buttonText,
                isLoading = false,
                onClick = onButtonClick
            )
        }
    }
}

// ======================================================
// PREVIEW DETAIL ANGGARAN NORMAL
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun DetailAnggaranPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BDBlue,
            background = BDBackground,
            surface = BDCard
        )
    ) {

        DetailAnggaranScreen(
            budget = BudgetUiItem(
                id = 1,
                categoryId = 1,
                categoryName = "Makan & Minum",
                limitAmount = BigDecimal("1500000"),
                usedAmount = BigDecimal("900000"),
                month = 12,
                year = 2026
            )
        )
    }
}

// ======================================================
// PREVIEW ANGGARAN TERLAMPAUI
// ======================================================

@Preview(
    showBackground = true,
    name = "Anggaran Terlampaui"
)
@Composable
private fun ExceededBudgetPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BDBlue,
            background = BDBackground,
            surface = BDCard
        )
    ) {

        DetailAnggaranScreen(
            budget = BudgetUiItem(
                id = 2,
                categoryId = 2,
                categoryName = "Belanja",
                limitAmount = BigDecimal("500000"),
                usedAmount = BigDecimal("650000"),
                month = 12,
                year = 2026
            )
        )
    }
}
