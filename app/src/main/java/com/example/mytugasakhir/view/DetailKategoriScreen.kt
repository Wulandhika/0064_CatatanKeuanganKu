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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val DKBackground = Color(0xFF070D19)
private val DKNavy = Color(0xFF0B1E3D)
private val DKCard = Color(0xFF12243D)
private val DKBlue = Color(0xFF2563EB)
private val DKCyan = Color(0xFF00BFFF)
private val DKPurple = Color(0xFF8B5CF6)
private val DKIncome = Color(0xFF10B981)
private val DKExpense = Color(0xFFEF4444)
private val DKMuted = Color(0xFFA6B8D0)
private val DKBorder = Color(0xFF344B69)
private val DKError = Color(0xFFFF7474)
private val DKWarning = Color(0xFFFBBF24)


// ======================================================
// HALAMAN DETAIL KATEGORI
// ======================================================

@Composable
fun DetailKategoriScreen(
    category: CategoryUiItem? = null,
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onRetry: () -> Unit = {}
) {

    var showDeleteDialog by remember(category?.id) {
        mutableStateOf(false)
    }

    var localMessage by remember(category?.id) {
        mutableStateOf<String?>(null)
    }

    // ==================================================
    // KONFIRMASI HAPUS KATEGORI
    // ==================================================

    if (showDeleteDialog && category != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            containerColor = DKCard,

            shape = RoundedCornerShape(22.dp),

            title = {

                Text(
                    text = "Hapus Kategori?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text =
                            "Apakah kamu yakin ingin menghapus " +
                                    "kategori ${category.name}?",

                        color = DKMuted,

                        fontSize = 13.sp,

                        lineHeight = 20.sp
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text =
                            "Kategori yang masih digunakan oleh " +
                                    "transaksi atau anggaran tidak dapat dihapus.",

                        color = DKError,

                        fontSize = 12.sp,

                        lineHeight = 18.sp
                    )
                }
            },

            confirmButton = {

                Button(
                    enabled = !isDeleting && !category.isUsed,

                    onClick = {

                        showDeleteDialog = false

                        when {

                            isDeleting -> Unit

                            category.isUsed -> {

                                localMessage =
                                    "Kategori masih digunakan."
                            }

                            !backendReady -> {

                                localMessage =
                                    "Server belum terhubung. " +
                                            "Kategori belum dapat dihapus."
                            }

                            else -> {

                                localMessage = null

                                onDeleteClick(category.id)
                            }
                        }
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = DKExpense,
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
                        color = DKCyan
                    )
                }
            }
        )
    }


    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = DKBackground,

        topBar = {

            CategoryPageHeader(
                title = "Detail Kategori",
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

                    CategoryStatusContent(
                        title = "Memuat kategori...",
                        message = "Sedang mengambil data kategori.",
                        isLoading = true
                    )
                }

                category == null &&
                        errorMessage != null -> {

                    CategoryStatusContent(
                        title = "Gagal memuat kategori",
                        message = errorMessage,
                        buttonText = "Coba Lagi",
                        onButtonClick = onRetry
                    )
                }

                category == null -> {

                    CategoryStatusContent(
                        title = "Kategori tidak ditemukan",

                        message =
                            "Kategori belum tersedia " +
                                    "atau tidak dapat diakses.",

                        buttonText = "Kembali",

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
                                vertical = 18.dp
                            )
                    ) {

                        // KARTU UTAMA KATEGORI

                        CategoryDetailHero(
                            category = category
                        )

                        Spacer(
                            modifier = Modifier.height(26.dp)
                        )

                        Text(
                            text = "Informasi Kategori",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        // INFORMASI KATEGORI

                        CategoryDetailInformation(
                            category = category
                        )

                        if (category.isUsed) {

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Text(
                                text =
                                    "Kategori ini sedang digunakan " +
                                            "oleh transaksi atau anggaran " +
                                            "sehingga tidak dapat dihapus.",

                                color = DKWarning,

                                fontSize = 12.sp,

                                lineHeight = 19.sp,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
                                        DKWarning.copy(
                                            alpha = 0.08f
                                        )
                                    )
                                    .padding(13.dp)
                            )
                        }

                        val displayedError =
                            localMessage ?: errorMessage

                        if (displayedError != null) {

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Text(
                                text = displayedError,
                                color = DKError,
                                fontSize = 12.sp,
                                lineHeight = 19.sp
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(30.dp)
                        )


                        // TOMBOL UBAH

                        PremiumGradientButton(
                            text = "Ubah Kategori",

                            isLoading = isDeleting,

                            onClick = {

                                if (!isDeleting) {

                                    onEditClick(category.id)
                                }
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(13.dp)
                        )


                        // TOMBOL HAPUS

                        OutlinedButton(
                            onClick = {
                                showDeleteDialog = true
                            },

                            enabled =
                                !category.isUsed &&
                                        !isDeleting,

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(53.dp),

                            shape = RoundedCornerShape(28.dp),

                            border = BorderStroke(
                                1.dp,

                                if (category.isUsed) {
                                    DKBorder
                                } else {
                                    DKExpense
                                }
                            ),

                            colors =
                                ButtonDefaults
                                    .outlinedButtonColors(
                                        contentColor = DKError,

                                        containerColor =
                                            DKExpense.copy(
                                                alpha = 0.06f
                                            ),

                                        disabledContentColor =
                                            DKMuted.copy(
                                                alpha = 0.6f
                                            )
                                    )
                        ) {

                            Text(
                                text = if (isDeleting) {
                                    "Menghapus..."
                                } else {
                                    "Hapus Kategori"
                                },

                                fontSize = 14.sp,

                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(22.dp)
                        )
                    }
                }
            }
        }
    }
}


// ======================================================
// KARTU UTAMA DETAIL KATEGORI
// ======================================================

@Composable
private fun CategoryDetailHero(
    category: CategoryUiItem
) {

    val isIncome = category.type.equals(
        "income",
        ignoreCase = true
    )

    val accent = if (isIncome) {
        DKIncome
    } else {
        DKError
    }

    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF18385F),
                        DKNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                width = 1.dp,

                brush = Brush.linearGradient(
                    colors = listOf(
                        DKCyan.copy(alpha = 0.5f),
                        DKBlue.copy(alpha = 0.4f),
                        DKPurple.copy(alpha = 0.5f)
                    )
                ),

                shape = shape
            )
            .padding(25.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(
                    accent.copy(alpha = 0.14f)
                )
                .border(
                    1.dp,

                    accent.copy(alpha = 0.45f),

                    RoundedCornerShape(21.dp)
                ),

            contentAlignment = Alignment.Center
        ) {

            PlanMenuIcon(
                type = "category",

                color = accent,

                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = category.name,
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(25.dp))
                .background(
                    accent.copy(alpha = 0.12f)
                )
                .padding(
                    horizontal = 14.dp,
                    vertical = 8.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            FinanceIcon(
                type = if (isIncome) {
                    "income"
                } else {
                    "expense"
                },

                color = accent,

                modifier = Modifier.size(17.dp)
            )

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = if (isIncome) {
                    "Pemasukan"
                } else {
                    "Pengeluaran"
                },

                color = accent,

                fontSize = 12.sp,

                fontWeight = FontWeight.Medium
            )
        }

        Spacer(
            modifier = Modifier.height(13.dp)
        )

        Text(
            text = "Kategori pribadi",

            color = DKMuted,

            fontSize = 11.sp
        )
    }
}


// ======================================================
// INFORMASI DETAIL KATEGORI
// ======================================================

@Composable
private fun CategoryDetailInformation(
    category: CategoryUiItem
) {

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DKCard)
            .border(
                1.dp,
                DKBorder,
                shape
            )
            .padding(17.dp)
    ) {

        Text(
            text = "Jenis Kategori",
            color = DKMuted,
            fontSize = 12.sp
        )

        Spacer(
            modifier = Modifier.height(7.dp)
        )

        Text(
            text = if (
                category.type.equals(
                    "income",
                    ignoreCase = true
                )
            ) {
                "Pemasukan"
            } else {
                "Pengeluaran"
            },

            color = Color.White,

            fontSize = 15.sp,

            fontWeight = FontWeight.Medium
        )

        Spacer(
            modifier = Modifier.height(17.dp)
        )

        HorizontalDivider(
            color = DKBorder
        )

        Spacer(
            modifier = Modifier.height(17.dp)
        )

        Text(
            text = "Status Penggunaan",

            color = DKMuted,

            fontSize = 12.sp
        )

        Spacer(
            modifier = Modifier.height(7.dp)
        )

        Text(
            text = if (category.isUsed) {
                "Sedang digunakan"
            } else {
                "Belum digunakan"
            },

            color = if (category.isUsed) {
                DKWarning
            } else {
                DKIncome
            },

            fontSize = 14.sp,

            fontWeight = FontWeight.Medium
        )
    }
}


// ======================================================
// HEADER REUSABLE
// Digunakan juga oleh EditKategoriScreen.
// ======================================================

@Composable
internal fun CategoryPageHeader(
    title: String,
    enabled: Boolean = true,
    onBackClick: () -> Unit
) {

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

            enabled = enabled,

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
            text = title,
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


// ======================================================
// STATUS REUSABLE
// Loading, error, dan data tidak ditemukan.
// ======================================================

@Composable
internal fun CategoryStatusContent(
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
                color = DKCyan
            )

        } else {

            Box(
                modifier = Modifier
                    .size(85.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(DKCard),

                contentAlignment = Alignment.Center
            ) {

                PlanMenuIcon(
                    type = "category",

                    color = DKCyan,

                    modifier = Modifier.size(43.dp)
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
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

            color = DKMuted,

            fontSize = 13.sp,

            lineHeight = 20.sp,

            textAlign = TextAlign.Center
        )

        if (!isLoading) {

            Spacer(
                modifier = Modifier.height(25.dp)
            )

            PremiumGradientButton(
                text = buttonText,

                isLoading = false,

                onClick = onButtonClick
            )
        }
    }
}


// ======================================================
// PREVIEW DETAIL KATEGORI
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Kategori Digunakan"
)
@Composable
private fun DetailKategoriPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = DKBlue,
            background = DKBackground,
            surface = DKCard
        )
    ) {

        DetailKategoriScreen(
            category = CategoryUiItem(
                id = 1,
                name = "Makan & Minum",
                type = "expense",
                isUsed = true
            )
        )
    }
}


@Preview(
    showBackground = true,
    name = "Kategori Belum Digunakan"
)
@Composable
private fun UnusedKategoriPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = DKBlue,
            background = DKBackground,
            surface = DKCard
        )
    ) {

        DetailKategoriScreen(
            category = CategoryUiItem(
                id = 2,
                name = "Bonus",
                type = "income",
                isUsed = false
            )
        )
    }
}
