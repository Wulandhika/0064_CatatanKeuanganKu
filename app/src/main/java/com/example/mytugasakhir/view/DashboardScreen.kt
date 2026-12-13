
package com.example.mytugasakhir.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val DashBackground = Color(0xFF070D19)
private val DashNavy = Color(0xFF0B1E3D)
private val DashCard = Color(0xFF12243D)
private val DashBlue = Color(0xFF2563EB)
private val DashCyan = Color(0xFF00BFFF)
private val DashPurple = Color(0xFF8B5CF6)
private val DashIncome = Color(0xFF10B981)
private val DashExpense = Color(0xFFEF4444)
private val DashSecondary = Color(0xFFA6B8D0)
private val DashBorder = Color(0xFF294261)


// ======================================================
// DATA RINGKASAN DASHBOARD
// Nantinya diperoleh melalui ViewModel dan REST API.
// ======================================================

data class DashboardUiData(
    val userName: String = "",
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val totalBudget: BigDecimal = BigDecimal.ZERO,
    val usedBudget: BigDecimal = BigDecimal.ZERO,
    val activeSavingsGoals: Int = 0,
    val unpaidBills: Int = 0,
    val periodLabel: String = "Bulan ini"
) {

    val balance: BigDecimal
        get() = totalIncome.subtract(totalExpense)

    val remainingBudget: BigDecimal
        get() = totalBudget.subtract(usedBudget)

    val budgetPercentage: Int
        get() = if (totalBudget.signum() > 0) {
            usedBudget.multiply(BigDecimal(100))
                .divide(
                    totalBudget,
                    0,
                    RoundingMode.HALF_UP
                )
                .coerceAtMost(
                    BigDecimal(Int.MAX_VALUE)
                )
                .toInt()
                .coerceAtLeast(0)
        } else {
            0
        }
}


// ======================================================
// FORMAT NOMINAL RUPIAH
// ======================================================

private fun dashboardRupiah(
    amount: BigDecimal
): String {

    val formatter = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    )

    formatter.minimumFractionDigits = 0
    formatter.maximumFractionDigits = 2

    return "Rp ${formatter.format(amount)}"
}


// ======================================================
// HALAMAN DASHBOARD
// ======================================================

@Composable
fun DashboardScreen(
    data: DashboardUiData? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onTransactionsClick: () -> Unit = {},
    onPlanClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onBudgetClick: () -> Unit = {},
    onSavingsClick: () -> Unit = {},
    onBillsClick: () -> Unit = {}
) {

    var balanceVisible by rememberSaveable {
        mutableStateOf(true)
    }

    Scaffold(

        containerColor = DashBackground,

        bottomBar = {

            DashboardBottomNavigation(
                onHomeClick = onHomeClick,
                onTransactionsClick =
                    onTransactionsClick,
                onPlanClick = onPlanClick,
                onProfileClick = onProfileClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DashBackground)
                .padding(innerPadding)
        ) {

            when {

                // ======================================
                // KONDISI LOADING
                // ======================================

                isLoading -> {

                    Column(
                        modifier = Modifier.align(
                            Alignment.Center
                        ),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = DashCyan
                        )

                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )

                        Text(
                            text =
                                "Memuat ringkasan keuangan...",
                            color = DashSecondary,
                            fontSize = 13.sp
                        )
                    }
                }


                // ======================================
                // KONDISI ERROR
                // ======================================

                errorMessage != null -> {

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Gagal memuat data",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text = errorMessage,
                            color = DashSecondary,
                            fontSize = 13.sp,
                            textAlign =
                                TextAlign.Center
                        )

                        Spacer(
                            modifier =
                                Modifier.height(24.dp)
                        )

                        PremiumGradientButton(
                            text = "Coba Lagi",
                            isLoading = false,
                            onClick = onRetry
                        )
                    }
                }


                // ======================================
                // KONDISI DATA BELUM TERSEDIA
                // ======================================

                data == null -> {

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        FinanceLogo()

                        Spacer(
                            modifier =
                                Modifier.height(20.dp)
                        )

                        Text(
                            text =
                                "Ringkasan belum tersedia",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight =
                                FontWeight.Bold,
                            textAlign =
                                TextAlign.Center
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text =
                                "Data keuangan akan ditampilkan " +
                                        "setelah akun terhubung.",
                            color = DashSecondary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }


                // ======================================
                // KONDISI DATA BERHASIL DIMUAT
                // ======================================

                else -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(
                                rememberScrollState()
                            )
                            .padding(
                                horizontal = 18.dp,
                                vertical = 16.dp
                            ),

                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        DashboardHeader(
                            userName = data.userName,
                            onProfileClick =
                                onProfileClick
                        )

                        BalanceCard(
                            balance = data.balance,
                            isVisible = balanceVisible,
                            onToggleVisibility = {

                                balanceVisible =
                                    !balanceVisible
                            }
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    10.dp
                                )
                        ) {

                            FinanceSummaryCard(
                                title = "Pemasukan",
                                amount = data.totalIncome,
                                icon = "income",
                                accentColor = DashIncome,

                                modifier =
                                    Modifier.weight(1f)
                            )

                            FinanceSummaryCard(
                                title = "Pengeluaran",
                                amount = data.totalExpense,
                                icon = "expense",
                                accentColor = DashExpense,

                                modifier =
                                    Modifier.weight(1f)
                            )
                        }

                        BudgetSummarySection(
                            data = data,
                            onClick = onBudgetClick
                        )

                        DashboardFeatureCard(
                            title = "Target Tabungan",

                            subtitle =
                                "${data.activeSavingsGoals} " +
                                        "target aktif",

                            icon = "target",

                            accent = DashCyan,

                            onClick = onSavingsClick
                        )

                        DashboardFeatureCard(
                            title = "Tagihan",

                            subtitle =
                                "${data.unpaidBills} " +
                                        "tagihan belum lunas",

                            icon = "bill",

                            accent = if (
                                data.unpaidBills > 0
                            ) {
                                Color(0xFFFBBF24)
                            } else {
                                DashIncome
                            },

                            onClick = onBillsClick
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )
                    }
                }
            }
        }
    }
}


// ======================================================
// HEADER DASHBOARD
// ======================================================

@Composable
private fun DashboardHeader(
    userName: String,
    onProfileClick: () -> Unit
) {

    val firstName = userName
        .trim()
        .substringBefore(" ")
        .ifBlank { "Pengguna" }

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = "Hai, $firstName! 👋",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = "Kelola keuanganmu hari ini",
                color = DashSecondary,
                fontSize = 12.sp
            )
        }

        IconButton(
            onClick = onProfileClick,

            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(DashCard)
                .border(
                    1.dp,
                    DashBorder,
                    CircleShape
                )
        ) {

            DashboardIcon(
                type = "profile",
                color = DashCyan,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}


// ======================================================
// KARTU SALDO PREMIUM
// ======================================================

@Composable
private fun BalanceCard(
    balance: BigDecimal,
    isVisible: Boolean,
    onToggleVisibility: () -> Unit
) {

    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF153B70),
                        Color(0xFF091A39),
                        Color(0xFF101B52)
                    )
                )
            )
            .border(
                width = 1.dp,

                brush = Brush.linearGradient(
                    colors = listOf(
                        DashCyan.copy(alpha = 0.65f),
                        DashBlue.copy(alpha = 0.4f),
                        DashPurple.copy(alpha = 0.5f)
                    )
                ),

                shape = shape
            )
    ) {

        // Ornamen gelombang pada kartu saldo.

        Canvas(
            modifier = Modifier.matchParentSize()
        ) {

            val w = size.width
            val h = size.height

            val wave = Path().apply {

                moveTo(
                    w * 0.10f,
                    h * 1.05f
                )

                cubicTo(
                    w * 0.48f,
                    h * 0.45f,
                    w * 0.72f,
                    h * 1.05f,
                    w * 1.08f,
                    h * 0.18f
                )

                lineTo(w * 1.1f, h * 1.1f)
                close()
            }

            drawPath(
                path = wave,

                brush = Brush.linearGradient(
                    colors = listOf(
                        DashPurple.copy(alpha = 0.2f),
                        DashBlue.copy(alpha = 0.55f),
                        DashCyan.copy(alpha = 0.8f)
                    )
                )
            )

            val glowLine = Path().apply {

                moveTo(
                    w * 0.10f,
                    h * 1.05f
                )

                cubicTo(
                    w * 0.48f,
                    h * 0.45f,
                    w * 0.72f,
                    h * 1.05f,
                    w * 1.08f,
                    h * 0.18f
                )
            }

            drawPath(
                path = glowLine,
                color = DashCyan.copy(alpha = 0.75f),
                style = Stroke(
                    width = 1.5.dp.toPx()
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Saldo Saat Ini",
                    color = Color(0xFFD2E5FF),
                    fontSize = 13.sp
                )

                IconButton(
                    onClick = onToggleVisibility,
                    modifier = Modifier.size(44.dp)
                ) {

                    DashboardIcon(
                        type = if (isVisible) {
                            "eye"
                        } else {
                            "eyeOff"
                        },

                        color = Color(0xFFD2E5FF),

                        modifier =
                            Modifier.size(19.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = if (isVisible) {
                    dashboardRupiah(balance)
                } else {
                    "Rp ••••••••"
                },

                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Text(
                text = "Ringkasan keuangan pribadi",
                color = Color(0xFFBCD9FF),
                fontSize = 11.sp
            )
        }
    }
}


// ======================================================
// KARTU PEMASUKAN DAN PENGELUARAN
// ======================================================

@Composable
private fun FinanceSummaryCard(
    title: String,
    amount: BigDecimal,
    icon: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {

    val shape = RoundedCornerShape(15.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(DashCard)
            .border(
                1.dp,
                DashBorder,
                shape
            )
            .padding(12.dp)
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        accentColor.copy(alpha = 0.13f)
                    ),

                contentAlignment = Alignment.Center
            ) {

                DashboardIcon(
                    type = icon,
                    color = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(
                modifier = Modifier.width(7.dp)
            )

            Text(
                text = title,
                fontSize = 10.sp,
                color = DashSecondary
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Text(
            text = dashboardRupiah(amount),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


// ======================================================
// RINGKASAN ANGGARAN
// ======================================================

@Composable
private fun BudgetSummarySection(
    data: DashboardUiData,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(18.dp)

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "Ringkasan Anggaran",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,

                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = onClick
            ) {

                Text(
                    text = data.periodLabel,
                    color = DashCyan,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DashCard,
                            DashNavy
                        )
                    )
                )
                .border(
                    1.dp,
                    DashBorder,
                    shape
                )
                .clickable {
                    onClick()
                }
                .padding(16.dp)
        ) {

            if (maxWidth >= 270.dp) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    BudgetDonutChart(
                        percentage =
                            data.budgetPercentage,

                        hasBudget =
                            data.totalBudget.signum() > 0
                    )

                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        BudgetLegend(data)
                    }
                }

            } else {

                Column(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    BudgetDonutChart(
                        percentage =
                            data.budgetPercentage,

                        hasBudget =
                            data.totalBudget.signum() > 0
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    BudgetLegend(data)
                }
            }
        }

        if (data.totalBudget.signum() == 0) {

            Text(
                text = "Belum ada anggaran bulan ini.",
                color = DashSecondary,
                fontSize = 11.sp,

                modifier = Modifier.padding(
                    start = 4.dp,
                    top = 8.dp
                )
            )

        } else if (
            data.remainingBudget.signum() < 0
        ) {

            Text(
                text = "Batas anggaran telah terlampaui.",
                color = DashExpense,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,

                modifier = Modifier.padding(
                    start = 4.dp,
                    top = 8.dp
                )
            )
        }
    }
}


// ======================================================
// DIAGRAM DONAT ANGGARAN
// ======================================================

@Composable
private fun BudgetDonutChart(
    percentage: Int,
    hasBudget: Boolean
) {

    val progress = (
            percentage.toFloat() / 100f
            ).coerceIn(0f, 1f)

    Box(
        modifier = Modifier.size(108.dp),

        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val strokeWidth = 11.dp.toPx()
            val inset = strokeWidth / 2f

            val arcSize = Size(
                width = size.width - strokeWidth,
                height = size.height - strokeWidth
            )

            val position = Offset(
                inset,
                inset
            )

            // Lingkaran dasar.

            drawArc(
                color = Color(0xFF233D70),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = position,
                size = arcSize,

                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )

            // Persentase pemakaian anggaran.

            if (progress > 0f) {

                drawArc(
                    brush = Brush.sweepGradient(
                        colors = if (percentage > 100) {

                            listOf(
                                DashExpense,
                                Color(0xFFF97316),
                                DashExpense
                            )

                        } else {

                            listOf(
                                DashCyan,
                                DashBlue,
                                DashPurple,
                                DashCyan
                            )
                        }
                    ),

                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = position,
                    size = arcSize,

                    style = Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round
                    )
                )
            }
        }

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = if (hasBudget) {
                    "$percentage%"
                } else {
                    "—"
                },

                color = Color.White,

                fontSize = if (percentage >= 1000) {
                    13.sp
                } else {
                    22.sp
                },

                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Terpakai",
                color = DashSecondary,
                fontSize = 10.sp
            )
        }
    }
}


// ======================================================
// KETERANGAN DIAGRAM ANGGARAN
// ======================================================

@Composable
private fun BudgetLegend(
    data: DashboardUiData
) {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(11.dp)
    ) {

        BudgetLegendItem(
            label = "Anggaran",
            amount = data.totalBudget,
            color = DashBlue
        )

        BudgetLegendItem(
            label = "Terpakai",
            amount = data.usedBudget,
            color = DashCyan
        )

        BudgetLegendItem(
            label = "Sisa",
            amount = data.remainingBudget,

            color = if (
                data.remainingBudget.signum() < 0
            ) {
                DashExpense
            } else {
                DashPurple
            }
        )
    }
}


@Composable
private fun BudgetLegendItem(
    label: String,
    amount: BigDecimal,
    color: Color
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        Column {

            Text(
                text = label,
                color = DashSecondary,
                fontSize = 10.sp
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = dashboardRupiah(amount),

                color = if (amount.signum() < 0) {
                    DashExpense
                } else {
                    Color.White
                },

                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// ======================================================
// KARTU TARGET TABUNGAN DAN TAGIHAN
// ======================================================

@Composable
private fun DashboardFeatureCard(
    title: String,
    subtitle: String,
    icon: String,
    accent: Color,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF10294D),
                        DashCard,
                        Color(0xFF242052)
                    )
                )
            )
            .border(
                1.dp,
                DashBorder,
                shape
            )
            .clickable {
                onClick()
            }
            .padding(15.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    accent.copy(alpha = 0.10f)
                ),

            contentAlignment = Alignment.Center
        ) {

            DashboardIcon(
                type = icon,
                color = accent,
                modifier = Modifier.size(29.dp)
            )
        }

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = subtitle,
                color = DashSecondary,
                fontSize = 12.sp
            )
        }

        DashboardIcon(
            type = "chevron",
            color = DashCyan,
            modifier = Modifier.size(20.dp)
        )
    }
}


// ======================================================
// BOTTOM NAVIGATION
// Nantinya dipisahkan ke komponen navigasi utama.
// ======================================================

@Composable
private fun DashboardBottomNavigation(
    onHomeClick: () -> Unit,
    onTransactionsClick: () -> Unit,
    onPlanClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    NavigationBar(
        containerColor = Color(0xFF0A1528),
        contentColor = Color.White,
        tonalElevation = 0.dp
    ) {

        NavigationBarItem(
            selected = true,

            onClick = onHomeClick,

            icon = {

                DashboardIcon(
                    type = "home",
                    color = DashCyan,
                    modifier = Modifier.size(23.dp)
                )
            },

            label = {

                Text(
                    text = "Beranda",
                    fontSize = 11.sp
                )
            },

            colors = dashboardNavigationColors()
        )

        NavigationBarItem(
            selected = false,

            onClick = onTransactionsClick,

            icon = {

                DashboardIcon(
                    type = "transactions",
                    color = DashSecondary,
                    modifier = Modifier.size(23.dp)
                )
            },

            label = {

                Text(
                    text = "Transaksi",
                    fontSize = 11.sp
                )
            },

            colors = dashboardNavigationColors()
        )

        NavigationBarItem(
            selected = false,

            onClick = onPlanClick,

            icon = {

                DashboardIcon(
                    type = "plan",
                    color = DashSecondary,
                    modifier = Modifier.size(23.dp)
                )
            },

            label = {

                Text(
                    text = "Rencana",
                    fontSize = 11.sp
                )
            },

            colors = dashboardNavigationColors()
        )

        NavigationBarItem(
            selected = false,

            onClick = onProfileClick,

            icon = {

                DashboardIcon(
                    type = "profile",
                    color = DashSecondary,
                    modifier = Modifier.size(23.dp)
                )
            },

            label = {

                Text(
                    text = "Profil",
                    fontSize = 11.sp
                )
            },

            colors = dashboardNavigationColors()
        )
    }
}


@Composable
private fun dashboardNavigationColors():
        NavigationBarItemColors {

    return NavigationBarItemDefaults.colors(
        selectedIconColor = DashCyan,
        selectedTextColor = DashCyan,
        unselectedIconColor = DashSecondary,
        unselectedTextColor = DashSecondary,

        indicatorColor =
            DashBlue.copy(alpha = 0.17f)
    )
}


// ======================================================
// CUSTOM ICONS DASHBOARD
// Tidak membutuhkan dependency material icons tambahan.
// ======================================================

@Composable
private fun DashboardIcon(
    type: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()

        fun point(x: Float, y: Float): Offset {

            return Offset(
                w * x,
                h * y
            )
        }

        fun line(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float
        ) {

            drawLine(
                color = color,
                start = point(x1, y1),
                end = point(x2, y2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }

        fun outline(path: Path) {

            drawPath(
                path = path,
                color = color,

                style = Stroke(
                    width = stroke,
                    cap = StrokeCap.Round
                )
            )
        }

        when (type) {

            // ==========================================
            // IKON PEMASUKAN
            // ==========================================

            "income" -> {

                line(0.5f, 0.85f, 0.5f, 0.15f)

                line(0.5f, 0.15f, 0.2f, 0.45f)

                line(0.5f, 0.15f, 0.8f, 0.45f)
            }


            // ==========================================
            // IKON PENGELUARAN
            // ==========================================

            "expense" -> {

                line(0.5f, 0.15f, 0.5f, 0.85f)

                line(0.5f, 0.85f, 0.2f, 0.55f)

                line(0.5f, 0.85f, 0.8f, 0.55f)
            }


            // ==========================================
            // IKON TARGET TABUNGAN
            // ==========================================

            "target" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.40f,
                    center = point(0.46f, 0.54f),
                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,
                    radius = w * 0.24f,
                    center = point(0.46f, 0.54f),
                    style = Stroke(stroke)
                )

                drawCircle(
                    color = color,
                    radius = w * 0.08f,
                    center = point(0.46f, 0.54f)
                )

                line(0.46f, 0.54f, 0.91f, 0.09f)

                line(0.91f, 0.09f, 0.91f, 0.32f)

                line(0.91f, 0.09f, 0.69f, 0.09f)
            }


            // ==========================================
            // IKON TAGIHAN
            // ==========================================

            "bill" -> {

                val receipt = Path().apply {

                    moveTo(w * 0.20f, h * 0.08f)
                    lineTo(w * 0.80f, h * 0.08f)
                    lineTo(w * 0.80f, h * 0.92f)
                    lineTo(w * 0.65f, h * 0.80f)
                    lineTo(w * 0.50f, h * 0.92f)
                    lineTo(w * 0.35f, h * 0.80f)
                    lineTo(w * 0.20f, h * 0.92f)
                    close()
                }

                outline(receipt)

                line(0.34f, 0.30f, 0.66f, 0.30f)

                line(0.34f, 0.48f, 0.66f, 0.48f)

                line(0.34f, 0.65f, 0.54f, 0.65f)
            }


            // ==========================================
            // IKON BERANDA
            // ==========================================

            "home" -> {

                val house = Path().apply {

                    moveTo(w * 0.07f, h * 0.43f)
                    lineTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.93f, h * 0.43f)
                    lineTo(w * 0.80f, h * 0.43f)
                    lineTo(w * 0.80f, h * 0.91f)
                    lineTo(w * 0.60f, h * 0.91f)
                    lineTo(w * 0.60f, h * 0.62f)
                    lineTo(w * 0.40f, h * 0.62f)
                    lineTo(w * 0.40f, h * 0.91f)
                    lineTo(w * 0.20f, h * 0.91f)
                    lineTo(w * 0.20f, h * 0.43f)
                    close()
                }

                outline(house)
            }


            // ==========================================
            // IKON TRANSAKSI
            // ==========================================

            "transactions" -> {

                drawRoundRect(
                    color = color,

                    topLeft = point(0.12f, 0.12f),

                    size = Size(
                        w * 0.76f,
                        h * 0.76f
                    ),

                    cornerRadius =
                        androidx.compose.ui.geometry
                            .CornerRadius(w * 0.10f),

                    style = Stroke(stroke)
                )

                line(0.27f, 0.34f, 0.73f, 0.34f)

                line(0.27f, 0.51f, 0.60f, 0.51f)

                line(0.27f, 0.68f, 0.73f, 0.68f)
            }


            // ==========================================
            // IKON RENCANA
            // ==========================================

            "plan" -> {

                val barHeights = listOf(
                    0.33f,
                    0.56f,
                    0.80f
                )

                barHeights.forEachIndexed { index, bar ->

                    drawRoundRect(
                        color = color,

                        topLeft = Offset(
                            w * (
                                    0.12f + index * 0.28f
                                    ),

                            h * (0.90f - bar)
                        ),

                        size = Size(
                            w * 0.17f,
                            h * bar
                        ),

                        cornerRadius =
                            androidx.compose.ui.geometry
                                .CornerRadius(w * 0.035f),

                        style = Stroke(stroke)
                    )
                }
            }


            // ==========================================
            // IKON PROFIL
            // ==========================================

            "profile" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.19f,
                    center = point(0.50f, 0.25f),
                    style = Stroke(stroke)
                )

                val person = Path().apply {

                    moveTo(w * 0.12f, h * 0.90f)

                    cubicTo(
                        w * 0.12f,
                        h * 0.48f,
                        w * 0.88f,
                        h * 0.48f,
                        w * 0.88f,
                        h * 0.90f
                    )

                    close()
                }

                outline(person)
            }


            // ==========================================
            // IKON MATA
            // ==========================================

            "eye", "eyeOff" -> {

                val eye = Path().apply {

                    moveTo(w * 0.05f, h * 0.5f)

                    quadraticBezierTo(
                        w * 0.50f,
                        -h * 0.08f,
                        w * 0.95f,
                        h * 0.50f
                    )

                    quadraticBezierTo(
                        w * 0.50f,
                        h * 1.08f,
                        w * 0.05f,
                        h * 0.50f
                    )

                    close()
                }

                outline(eye)

                drawCircle(
                    color = color,
                    radius = w * 0.14f,
                    center = point(0.5f, 0.5f),
                    style = Stroke(stroke)
                )

                if (type == "eyeOff") {

                    line(
                        0.10f,
                        0.10f,
                        0.90f,
                        0.90f
                    )
                }
            }


            // ==========================================
            // IKON PANAH KANAN
            // ==========================================

            "chevron" -> {

                line(0.30f, 0.15f, 0.68f, 0.50f)

                line(0.68f, 0.50f, 0.30f, 0.85f)
            }
        }
    }
}


// ======================================================
// PREVIEW DASHBOARD
// DATA CONTOH HANYA DIGUNAKAN DALAM PREVIEW.
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun DashboardScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = DashBlue,
            background = DashBackground,
            surface = DashCard
        )
    ) {

        DashboardScreen(

            data = DashboardUiData(
                userName = "Wulan",

                totalIncome =
                    BigDecimal("18500000"),

                totalExpense =
                    BigDecimal("5750000"),

                totalBudget =
                    BigDecimal("7500000"),

                usedBudget =
                    BigDecimal("5750000"),

                activeSavingsGoals = 2,

                unpaidBills = 2,

                periodLabel = "Desember 2026"
            )
        )
    }
}


// ======================================================
// PREVIEW DASHBOARD AKUN BARU
// ======================================================

@Preview(
    showBackground = true,
    name = "Dashboard Akun Baru"
)
@Composable
private fun EmptyDashboardPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = DashBlue,
            background = DashBackground,
            surface = DashCard
        )
    ) {

        DashboardScreen(
            data = DashboardUiData(
                userName = "Pengguna"
            )
        )
    }
}
