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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val SDBackground = Color(0xFF070D19)
private val SDNavy = Color(0xFF0B1E3D)
private val SDCard = Color(0xFF12243D)
private val SDBlue = Color(0xFF2563EB)
private val SDCyan = Color(0xFF00BFFF)
private val SDPurple = Color(0xFF8B5CF6)
private val SDGreen = Color(0xFF10B981)
private val SDRed = Color(0xFFEF4444)
private val SDMuted = Color(0xFFA6B8D0)
private val SDBorder = Color(0xFF344B69)
private val SDError = Color(0xFFFF7474)

// ======================================================
// HALAMAN DETAIL TARGET TABUNGAN
// ======================================================

@Composable
fun DetailTargetTabunganScreen(
    goal: SavingsGoalUiItem? = null,
    photo: Painter? = null,
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onRetry: () -> Unit = {}
) {

    var showDeleteDialog by remember(goal?.id) {
        mutableStateOf(false)
    }

    var localMessage by remember(goal?.id) {
        mutableStateOf<String?>(null)
    }

    // ==================================================
    // KONFIRMASI HAPUS TARGET
    // ==================================================

    if (showDeleteDialog && goal != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            containerColor = SDCard,

            shape = RoundedCornerShape(22.dp),

            title = {
                Text(
                    text = "Hapus Target Tabungan?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text =
                            "Apakah kamu yakin ingin menghapus " +
                                    "target ${goal.name}?",

                        color = SDMuted,

                        fontSize = 13.sp,

                        lineHeight = 20.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SDNavy)
                            .padding(14.dp)
                    ) {

                        Text(
                            text = goal.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(7.dp))

                        Text(
                            text =
                                "Terkumpul: " +
                                        savingsRupiah(goal.savedAmount),

                            color = SDCyan,

                            fontSize = 13.sp
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text =
                            "Target dan catatan progresnya akan " +
                                    "dihapus tanpa mengubah saldo transaksi.",

                        color = SDError,

                        fontSize = 12.sp,

                        lineHeight = 18.sp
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

                                onDeleteClick(goal.id)

                            } else {

                                localMessage =
                                    "Server belum terhubung. " +
                                            "Target belum dapat dihapus."
                            }
                        }
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = SDRed,
                        contentColor = Color.White
                    ),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Text(
                        text = "Hapus",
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
                        color = SDCyan
                    )
                }
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = SDBackground,

        topBar = {

            CategoryPageHeader(
                title = "Detail Target Tabungan",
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

                // LOADING

                isLoading -> {

                    SavingsDetailStatus(
                        title = "Memuat target tabungan...",
                        message = "Sedang mengambil data target.",
                        isLoading = true
                    )
                }

                // ERROR PENGAMBILAN DATA

                goal == null &&
                        errorMessage != null -> {

                    SavingsDetailStatus(
                        title = "Gagal memuat target",
                        message = errorMessage,
                        buttonText = "Coba Lagi",
                        onButtonClick = onRetry
                    )
                }

                // DATA TIDAK DITEMUKAN

                goal == null -> {

                    SavingsDetailStatus(
                        title = "Target tidak ditemukan",

                        message =
                            "Target tabungan belum tersedia " +
                                    "atau tidak dapat diakses.",

                        onButtonClick = onBackClick
                    )
                }

                // DATA BERHASIL DIMUAT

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

                        SavingsDetailHero(
                            goal = goal,
                            photo = photo
                        )

                        Spacer(Modifier.height(25.dp))

                        Text(
                            text = "Informasi Tabungan",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        SavingsDetailInformation(
                            goal = goal
                        )

                        Spacer(Modifier.height(16.dp))

                        // INFORMASI PROGRES MANUAL

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(SDNavy)
                                .border(
                                    1.dp,
                                    SDCyan.copy(alpha = 0.2f),
                                    RoundedCornerShape(13.dp)
                                )
                                .padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(25.dp)
                                    .border(
                                        1.dp,
                                        SDCyan,
                                        RoundedCornerShape(50)
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = "i",
                                    color = SDCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Text(
                                text =
                                    "Progres tabungan diperbarui " +
                                            "secara manual dan tidak " +
                                            "memengaruhi saldo transaksi.",

                                color = SDMuted,

                                fontSize = 11.sp,

                                lineHeight = 18.sp,

                                modifier = Modifier.weight(1f)
                            )
                        }

                        // PESAN ERROR

                        val message =
                            localMessage ?: errorMessage

                        if (message != null) {

                            Spacer(Modifier.height(15.dp))

                            Text(
                                text = message,
                                color = SDError,
                                fontSize = 12.sp,
                                lineHeight = 19.sp
                            )
                        }

                        Spacer(Modifier.height(28.dp))

                        // TOMBOL UBAH TARGET

                        PremiumGradientButton(
                            text = "Ubah Target & Progres",

                            isLoading = isDeleting,

                            onClick = {

                                if (!isDeleting) {
                                    onEditClick(goal.id)
                                }
                            }
                        )

                        Spacer(Modifier.height(13.dp))

                        // TOMBOL HAPUS TARGET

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
                                SDRed
                            ),

                            colors =
                                ButtonDefaults
                                    .outlinedButtonColors(
                                        contentColor = SDError,

                                        containerColor =
                                            SDRed.copy(
                                                alpha = 0.06f
                                            )
                                    )
                        ) {

                            Text(
                                text = if (isDeleting) {
                                    "Menghapus..."
                                } else {
                                    "Hapus Target"
                                },

                                fontSize = 14.sp,

                                fontWeight =
                                    FontWeight.SemiBold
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
// KARTU UTAMA DETAIL TARGET
// ======================================================

@Composable
private fun SavingsDetailHero(
    goal: SavingsGoalUiItem,
    photo: Painter?
) {

    val accent = if (goal.isCompleted) {
        SDGreen
    } else {
        SDCyan
    }

    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF153B70),
                        SDNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                width = 1.dp,

                brush = Brush.linearGradient(
                    colors = listOf(
                        SDCyan.copy(alpha = 0.5f),
                        SDBlue.copy(alpha = 0.4f),
                        SDPurple.copy(alpha = 0.5f)
                    )
                ),

                shape = shape
            )
            .padding(22.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        SavingsGoalPhoto(
            photo = photo,
            modifier = Modifier.size(105.dp)
        )

        Spacer(Modifier.height(18.dp))

        Text(
            text = goal.name,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (goal.isCompleted) {
                "Target Tercapai"
            } else {
                "Sedang Berjalan"
            },

            color = accent,

            fontSize = 12.sp,

            fontWeight = FontWeight.Medium,

            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(
                    accent.copy(alpha = 0.12f)
                )
                .padding(
                    horizontal = 13.dp,
                    vertical = 7.dp
                )
        )

        Spacer(Modifier.height(22.dp))

        Text(
            text = "Nominal Terkumpul",
            color = SDMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = savingsRupiah(goal.savedAmount),
            color = accent,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        SavingsProgressBar(
            progress = goal.progress,
            completed = goal.isCompleted
        )

        Spacer(Modifier.height(11.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text =
                    "Dari ${savingsRupiah(goal.targetAmount)}",

                color = SDMuted,

                fontSize = 11.sp,

                modifier = Modifier.weight(1f)
            )

            Text(
                text = "${goal.percentage}%",

                color = accent,

                fontSize = 14.sp,

                fontWeight = FontWeight.Bold
            )
        }

        if (goal.isCompleted) {

            Spacer(Modifier.height(17.dp))

            Text(
                text = "Selamat! Target tabunganmu tercapai.",

                color = SDGreen,

                fontSize = 12.sp,

                textAlign = TextAlign.Center
            )
        }
    }
}

// ======================================================
// INFORMASI NOMINAL TARGET
// ======================================================

@Composable
private fun SavingsDetailInformation(
    goal: SavingsGoalUiItem
) {

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SDCard)
            .border(1.dp, SDBorder, shape)
            .padding(horizontal = 16.dp)
    ) {

        SavingsDetailRow(
            label = "Tanggal Target",
            value = goal.targetDate ?: "Tidak ditentukan",
            valueColor = Color.White
        )
        HorizontalDivider(color = SDBorder)

        SavingsDetailRow(
            label = "Nominal Target",
            value = savingsRupiah(goal.targetAmount),
            valueColor = Color.White
        )

        HorizontalDivider(color = SDBorder)

        SavingsDetailRow(
            label = "Terkumpul",
            value = savingsRupiah(goal.savedAmount),
            valueColor = SDCyan
        )

        HorizontalDivider(color = SDBorder)

        SavingsDetailRow(
            label = "Sisa Target",
            value = savingsRupiah(goal.remainingAmount),
            valueColor = if (goal.isCompleted) {
                SDGreen
            } else {
                Color.White
            }
        )
    }
}

@Composable
private fun SavingsDetailRow(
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

            color = SDMuted,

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
// LOADING DAN ERROR STATE REUSABLE
// ======================================================

@Composable
internal fun SavingsDetailStatus(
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
                color = SDCyan
            )

        } else {

            SavingsGoalPhoto(
                photo = null,
                modifier = Modifier.size(85.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = message,
            color = SDMuted,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        if (!isLoading) {

            Spacer(Modifier.height(25.dp))

            PremiumGradientButton(
                text = buttonText,
                isLoading = false,
                onClick = onButtonClick
            )
        }
    }
}

// ======================================================
// PREVIEW DETAIL TARGET TABUNGAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Target Aktif"
)
@Composable
private fun DetailSavingsPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SDBlue,
            background = SDBackground,
            surface = SDCard
        )
    ) {

        DetailTargetTabunganScreen(
            goal = SavingsGoalUiItem(
                id = 1,
                name = "Laptop Baru",
                targetAmount = BigDecimal("12000000"),
                savedAmount = BigDecimal("6000000")
            )
        )
    }
}

@Preview(
    showBackground = true,
    name = "Target Tercapai"
)
@Composable
private fun CompletedSavingsPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SDBlue,
            background = SDBackground,
            surface = SDCard
        )
    ) {

        DetailTargetTabunganScreen(
            goal = SavingsGoalUiItem(
                id = 2,
                name = "Dana Liburan",
                targetAmount = BigDecimal("8000000"),
                savedAmount = BigDecimal("8500000")
            )
        )
    }
}
