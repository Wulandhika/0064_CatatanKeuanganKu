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
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val BTDBg = Color(0xFF070D19)
private val BTDNavy = Color(0xFF0B1E3D)
private val BTDCard = Color(0xFF12243D)
private val BTDBlue = Color(0xFF2563EB)
private val BTDCyan = Color(0xFF00BFFF)
private val BTDGreen = Color(0xFF10B981)
private val BTDRed = Color(0xFFEF4444)
private val BTDWarning = Color(0xFFFBBF24)
private val BTDMuted = Color(0xFFA6B8D0)
private val BTDBorder = Color(0xFF344B69)

// ======================================================
// HALAMAN DETAIL TAGIHAN
// ======================================================

@Composable
fun DetailTagihanScreen(
    bill: BillUiItem? = null,
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    isUpdatingStatus: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    today: LocalDate = LocalDate.now(),
    onBackClick: () -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onStatusChange: (Long, String) -> Unit = { _, _ -> },
    onRetry: () -> Unit = {}
) {

    var showDeleteDialog by remember(bill?.id) {
        mutableStateOf(false)
    }

    var showStatusDialog by remember(bill?.id) {
        mutableStateOf(false)
    }

    var localMessage by remember(bill?.id) {
        mutableStateOf<String?>(null)
    }

    val isBusy = isDeleting || isUpdatingStatus

    // ==================================================
    // KONFIRMASI HAPUS TAGIHAN
    // ==================================================

    if (showDeleteDialog && bill != null) {

        BillDetailConfirmDialog(
            title = "Hapus Tagihan?",
            message =
                "Apakah kamu yakin ingin menghapus " +
                        "tagihan ${bill.name}? " +
                        "Penghapusan tidak memengaruhi transaksi " +
                        "atau saldo keuanganmu.",

            confirmText = "Hapus",
            confirmColor = BTDRed,
            enabled = !isBusy,

            onDismiss = {
                showDeleteDialog = false
            },

            onConfirm = {

                showDeleteDialog = false

                if (!isBusy) {

                    if (backendReady) {

                        localMessage = null
                        onDeleteClick(bill.id)

                    } else {

                        localMessage =
                            "Server belum terhubung. " +
                                    "Tagihan belum dapat dihapus."
                    }
                }
            }
        )
    }

    // ==================================================
    // KONFIRMASI PERUBAHAN STATUS
    // ==================================================

    if (showStatusDialog && bill != null) {

        val newStatus = if (bill.isPaid) {
            "belum_lunas"
        } else {
            "lunas"
        }

        BillDetailConfirmDialog(
            title = if (bill.isPaid) {
                "Tandai Belum Lunas?"
            } else {
                "Tandai Lunas?"
            },

            message =
                "Ubah status ${bill.name} dengan nominal " +
                        "${savingsRupiah(bill.amount)}? " +
                        "Perubahan status tidak otomatis " +
                        "membuat transaksi pengeluaran.",

            confirmText = if (bill.isPaid) {
                "Belum Lunas"
            } else {
                "Tandai Lunas"
            },

            confirmColor = if (bill.isPaid) {
                BTDBlue
            } else {
                BTDGreen
            },

            enabled = !isBusy,

            onDismiss = {
                showStatusDialog = false
            },

            onConfirm = {

                showStatusDialog = false

                if (!isBusy) {

                    if (backendReady) {

                        localMessage = null

                        onStatusChange(
                            bill.id,
                            newStatus
                        )

                    } else {

                        localMessage =
                            "Server belum terhubung. " +
                                    "Status belum dapat diperbarui."
                    }
                }
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = BTDBg,

        topBar = {
            CategoryPageHeader(
                title = "Detail Tagihan",
                enabled = !isBusy,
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

                    BillStatusContent(
                        title = "Memuat tagihan...",
                        message = "Sedang mengambil data tagihan.",
                        isLoading = true
                    )
                }

                bill == null && errorMessage != null -> {

                    BillStatusContent(
                        title = "Gagal memuat tagihan",
                        message = errorMessage,
                        buttonText = "Coba Lagi",
                        onButtonClick = onRetry
                    )
                }

                bill == null -> {

                    BillStatusContent(
                        title = "Tagihan tidak ditemukan",
                        message =
                            "Tagihan belum tersedia atau " +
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

                        BillDetailHero(
                            bill = bill,
                            today = today
                        )

                        Spacer(Modifier.height(24.dp))

                        Text(
                            text = "Informasi Tagihan",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        BillDetailInformation(
                            bill = bill,
                            today = today
                        )

                        Spacer(Modifier.height(18.dp))

                        // INFORMASI PERUBAHAN STATUS

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(BTDNavy)
                                .border(
                                    1.dp,
                                    BTDCyan.copy(alpha = 0.2f),
                                    RoundedCornerShape(13.dp)
                                )
                                .padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "ⓘ",
                                color = BTDCyan,
                                fontSize = 24.sp
                            )

                            Spacer(Modifier.width(12.dp))

                            Text(
                                text =
                                    "Menandai tagihan sebagai Lunas " +
                                            "tidak otomatis mencatat " +
                                            "transaksi pengeluaran.",

                                color = BTDMuted,
                                fontSize = 11.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        val message =
                            localMessage ?: errorMessage

                        if (message != null) {

                            Spacer(Modifier.height(15.dp))

                            Text(
                                text = message,
                                color = Color(0xFFFF7474),
                                fontSize = 12.sp,
                                lineHeight = 19.sp,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(12.dp)
                                    )
                                    .background(
                                        BTDRed.copy(alpha = 0.08f)
                                    )
                                    .padding(13.dp)
                            )
                        }

                        Spacer(Modifier.height(25.dp))

                        // TOMBOL PERUBAHAN STATUS

                        Button(
                            enabled = !isBusy,

                            onClick = {
                                showStatusDialog = true
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(53.dp),

                            shape = RoundedCornerShape(28.dp),

                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (bill.isPaid) {
                                    BTDWarning
                                } else {
                                    BTDGreen
                                },

                                contentColor = if (bill.isPaid) {
                                    BTDBg
                                } else {
                                    Color.White
                                }
                            )
                        ) {

                            if (isUpdatingStatus) {

                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )

                            } else {

                                Text(
                                    text = if (bill.isPaid) {
                                        "Tandai Belum Lunas"
                                    } else {
                                        "Tandai Lunas"
                                    },

                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(13.dp))

                        // TOMBOL EDIT

                        PremiumGradientButton(
                            text = "Ubah Tagihan",
                            isLoading = isBusy,

                            onClick = {
                                if (!isBusy) {
                                    onEditClick(bill.id)
                                }
                            }
                        )

                        Spacer(Modifier.height(13.dp))

                        // TOMBOL HAPUS

                        OutlinedButton(
                            enabled = !isBusy,

                            onClick = {
                                showDeleteDialog = true
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(53.dp),

                            shape = RoundedCornerShape(28.dp),

                            border = BorderStroke(
                                1.dp,
                                BTDRed
                            ),

                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor =
                                        Color(0xFFFF7474),

                                    containerColor =
                                        BTDRed.copy(alpha = 0.06f)
                                )
                        ) {

                            Text(
                                text = if (isDeleting) {
                                    "Menghapus..."
                                } else {
                                    "Hapus Tagihan"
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
// KARTU UTAMA DETAIL TAGIHAN
// ======================================================

@Composable
private fun BillDetailHero(
    bill: BillUiItem,
    today: LocalDate
) {

    val accent = billStatusColor(bill, today)

    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF153B70),
                        BTDNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                1.dp,
                BTDCyan.copy(alpha = 0.35f),
                shape
            )
            .padding(23.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        BillIconBox(
            accent = accent,
            modifier = Modifier.size(90.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = bill.name,
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Nominal Tagihan",
            color = BTDMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = savingsRupiah(bill.amount),
            color = Color.White,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(17.dp))

        BillStatusLabel(
            bill = bill,
            today = today
        )
    }
}

// ======================================================
// INFORMASI DETAIL TAGIHAN
// ======================================================

@Composable
private fun BillDetailInformation(
    bill: BillUiItem,
    today: LocalDate
) {

    val accent = billStatusColor(bill, today)

    val dueDate = bill.parsedDueDate

    val remainingDays = dueDate?.let {
        ChronoUnit.DAYS.between(today, it)
    }

    val remainingText = when {

        bill.isPaid ->
            "Sudah lunas"

        remainingDays == null ->
            "Tanggal tidak valid"

        remainingDays < 0 ->
            "Terlambat ${-remainingDays} hari"

        remainingDays == 0L ->
            "Jatuh tempo hari ini"

        else ->
            "$remainingDays hari lagi"
    }

    val remainingColor = when {

        bill.isPaid -> BTDGreen

        remainingDays == null -> BTDMuted

        remainingDays < 0 -> BTDRed

        remainingDays <= 3 -> BTDWarning

        else -> BTDCyan
    }

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BTDCard)
            .border(1.dp, BTDBorder, shape)
            .padding(horizontal = 16.dp)
    ) {

        BillDetailRow(
            label = "Catatan",
            value = bill.notes?.takeIf { it.isNotBlank() } ?: "Tidak ada catatan",
            valueColor = Color.White
        )
        HorizontalDivider(color = BTDBorder)

        BillDetailRow(
            label = "Jatuh Tempo",
            value = formatBillDate(bill.dueDate),

            valueColor = if (bill.isOverdue(today)) {
                BTDRed
            } else {
                Color.White
            }
        )

        HorizontalDivider(color = BTDBorder)

        BillDetailRow(
            label = "Sisa Waktu",
            value = remainingText,
            valueColor = remainingColor
        )

        HorizontalDivider(color = BTDBorder)

        BillDetailRow(
            label = "Status Tagihan",
            value = bill.statusLabel(today),
            valueColor = accent
        )
    }
}

@Composable
private fun BillDetailRow(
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
            color = BTDMuted,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.3f)
        )
    }
}

// ======================================================
// DIALOG KONFIRMASI REUSABLE
// ======================================================

@Composable
private fun BillDetailConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,

        containerColor = BTDCard,

        shape = RoundedCornerShape(22.dp),

        title = {

            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Text(
                text = message,
                color = BTDMuted,
                fontSize = 13.sp,
                lineHeight = 21.sp
            )
        },

        confirmButton = {

            Button(
                enabled = enabled,
                onClick = onConfirm,

                colors = ButtonDefaults.buttonColors(
                    containerColor = confirmColor,
                    contentColor = Color.White
                )
            ) {

                Text(confirmText)
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Batal",
                    color = BTDCyan
                )
            }
        }
    )
}

// ======================================================
// PREVIEW TAGIHAN BELUM LUNAS
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun DetailTagihanPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BTDBlue,
            background = BTDBg,
            surface = BTDCard
        )
    ) {

        DetailTagihanScreen(
            today = LocalDate.of(2026, 12, 14),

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
// PREVIEW TAGIHAN TERLAMBAT
// ======================================================

@Preview(
    showBackground = true,
    name = "Tagihan Terlambat"
)
@Composable
private fun OverdueBillDetailPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BTDBlue,
            background = BTDBg,
            surface = BTDCard
        )
    ) {

        DetailTagihanScreen(
            today = LocalDate.of(2026, 12, 14),

            bill = BillUiItem(
                id = 2,
                name = "Internet WiFi",
                amount = BigDecimal("350000"),
                dueDate = "2026-12-10",
                status = "belum_lunas"
            )
        )
    }
}

// ======================================================
// PREVIEW TAGIHAN LUNAS
// ======================================================

@Preview(
    showBackground = true,
    name = "Tagihan Lunas"
)
@Composable
private fun PaidBillDetailPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BTDBlue,
            background = BTDBg,
            surface = BTDCard
        )
    ) {

        DetailTagihanScreen(
            today = LocalDate.of(2026, 12, 14),

            bill = BillUiItem(
                id = 3,
                name = "Tagihan Air",
                amount = BigDecimal("120000"),
                dueDate = "2026-12-05",
                status = "lunas"
            )
        )
    }
}
