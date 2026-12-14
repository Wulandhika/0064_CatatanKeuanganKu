package com.example.mytugasakhir.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val BGBackground = Color(0xFF070D19)
private val BGNavy = Color(0xFF0B1E3D)
private val BGCard = Color(0xFF12243D)
private val BGBlue = Color(0xFF2563EB)
private val BGCyan = Color(0xFF00BFFF)
private val BGPurple = Color(0xFF8B5CF6)
private val BGGreen = Color(0xFF10B981)
private val BGRed = Color(0xFFEF4444)
private val BGWarning = Color(0xFFFBBF24)
private val BGMuted = Color(0xFFA6B8D0)
private val BGBorder = Color(0xFF344B69)


// ======================================================
// DATA TAMPILAN ANGGARAN
// ======================================================

data class BudgetUiItem(
    val id: Long,
    val categoryId: Long,
    val categoryName: String,
    val limitAmount: BigDecimal,
    val usedAmount: BigDecimal = BigDecimal.ZERO,
    val month: Int,
    val year: Int
) {

    val remainingAmount: BigDecimal
        get() = limitAmount.subtract(usedAmount)

    val isExceeded: Boolean
        get() = usedAmount > limitAmount

    val isLimitReached: Boolean
        get() = limitAmount.signum() > 0 &&
                usedAmount >= limitAmount

    val percentage: Int
        get() = calculateBudgetPercentage(
            usedAmount,
            limitAmount
        )

    val progress: Float
        get() = if (limitAmount.signum() > 0) {

            usedAmount.divide(
                limitAmount,
                4,
                RoundingMode.DOWN
            ).toFloat().coerceIn(0f, 1f)

        } else {
            0f
        }
}


// ======================================================
// PERHITUNGAN PERSENTASE ANGGARAN
// ======================================================

internal fun calculateBudgetPercentage(
    used: BigDecimal,
    limit: BigDecimal
): Int {

    if (limit.signum() <= 0) return 0

    return used
        .multiply(BigDecimal(100))
        .divide(
            limit,
            0,
            RoundingMode.DOWN
        )
        .coerceAtMost(
            BigDecimal(Int.MAX_VALUE)
        )
        .toInt()
        .coerceAtLeast(0)
}


// ======================================================
// WARNA STATUS ANGGARAN
// ======================================================

internal fun budgetStatusColor(
    percentage: Int
): Color {

    return when {

        percentage >= 100 -> BGRed

        percentage >= 80 -> BGWarning

        else -> BGCyan
    }
}


// ======================================================
// HALAMAN DAFTAR ANGGARAN BULANAN
// ======================================================

@Composable
fun AnggaranScreen(
    budgets: List<BudgetUiItem> = emptyList(),
    initialMonth: Int = YearMonth.now().monthValue,
    initialYear: Int = YearMonth.now().year,
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onAddClick: (Int, Int) -> Unit = { _, _ -> },
    onDetailClick: (Long) -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onPeriodChanged: (Int, Int) -> Unit = { _, _ -> },
    onRetry: () -> Unit = {}
) {

    var selectedMonth by rememberSaveable {
        mutableStateOf(initialMonth)
    }

    var selectedYear by rememberSaveable {
        mutableStateOf(initialYear)
    }

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var deleteBudget by remember {
        mutableStateOf<BudgetUiItem?>(null)
    }

    var localMessage by remember {
        mutableStateOf<String?>(null)
    }

    val selectedPeriod = YearMonth.of(
        selectedYear,
        selectedMonth
    )

    // ==================================================
    // FILTER BERDASARKAN PERIODE
    // ==================================================

    val monthlyBudgets = remember(
        budgets,
        selectedMonth,
        selectedYear
    ) {

        budgets.filter {

            it.month == selectedMonth &&
                    it.year == selectedYear
        }
    }

    // PENCARIAN ANGGARAN

    val filteredBudgets = remember(
        monthlyBudgets,
        searchQuery
    ) {

        monthlyBudgets.filter {

            it.categoryName.contains(
                searchQuery.trim(),
                ignoreCase = true
            )

        }.sortedBy {

            it.categoryName.lowercase(Locale.ROOT)
        }
    }

    // ==================================================
    // RINGKASAN ANGGARAN
    // ==================================================

    val totalBudget = remember(monthlyBudgets) {

        monthlyBudgets.fold(
            BigDecimal.ZERO
        ) { total, budget ->

            total.add(budget.limitAmount)
        }
    }

    val totalUsed = remember(monthlyBudgets) {

        monthlyBudgets.fold(
            BigDecimal.ZERO
        ) { total, budget ->

            total.add(budget.usedAmount)
        }
    }

    val totalRemaining = totalBudget.subtract(
        totalUsed
    )

    val totalPercentage = calculateBudgetPercentage(
        totalUsed,
        totalBudget
    )

    // ==================================================
    // PERUBAHAN BULAN
    // ==================================================

    fun changePeriod(monthOffset: Long) {

        if (isLoading || isDeleting) return

        val newPeriod = selectedPeriod.plusMonths(
            monthOffset
        )

        selectedMonth = newPeriod.monthValue

        selectedYear = newPeriod.year

        localMessage = null

        onPeriodChanged(
            selectedMonth,
            selectedYear
        )
    }

    // ==================================================
    // KONFIRMASI HAPUS ANGGARAN
    // ==================================================

    deleteBudget?.let { budget ->

        AlertDialog(
            onDismissRequest = {
                deleteBudget = null
            },

            containerColor = BGCard,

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

                        color = BGMuted,

                        fontSize = 13.sp,

                        lineHeight = 20.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text =
                            "Penghapusan anggaran tidak akan " +
                                    "menghapus transaksi pengeluaran " +
                                    "yang sudah tercatat.",

                        color = BGWarning,

                        fontSize = 12.sp,

                        lineHeight = 18.sp
                    )
                }
            },

            confirmButton = {

                Button(
                    enabled = !isDeleting,

                    onClick = {

                        deleteBudget = null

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
                        containerColor = BGRed,
                        contentColor = Color.White
                    )
                ) {

                    Text("Hapus")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        deleteBudget = null
                    }
                ) {

                    Text(
                        text = "Batal",
                        color = BGCyan
                    )
                }
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = BGBackground,

        topBar = {

            CategoryPageHeader(
                title = "Anggaran Bulanan",
                enabled = !isDeleting,
                onBackClick = onBackClick
            )
        },

        floatingActionButton = {

            if (!isLoading && !isDeleting) {

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    BGCyan,
                                    BGBlue,
                                    BGPurple
                                )
                            )
                        )
                        .clickable {

                            onAddClick(
                                selectedMonth,
                                selectedYear
                            )
                        }
                        .semantics {
                            contentDescription =
                                "Tambah anggaran"
                        },

                    contentAlignment = Alignment.Center
                ) {

                    FinanceIcon(
                        type = "add",
                        color = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 100.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            // ==========================================
            // PEMILIH PERIODE
            // ==========================================

            item {

                BudgetPeriodSelector(
                    period = selectedPeriod,
                    enabled = !isLoading && !isDeleting,

                    onPrevious = {
                        changePeriod(-1)
                    },

                    onNext = {
                        changePeriod(1)
                    }
                )
            }

            // ==========================================
            // LOADING
            // ==========================================

            if (isLoading) {

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 65.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = BGCyan
                        )

                        Spacer(Modifier.height(15.dp))

                        Text(
                            text = "Memuat anggaran...",
                            color = BGMuted,
                            fontSize = 13.sp
                        )
                    }
                }

            } else if (
                errorMessage != null &&
                monthlyBudgets.isEmpty()
            ) {

                // ======================================
                // ERROR PENGAMBILAN DATA
                // ======================================

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 45.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        PlanMenuIcon(
                            type = "budget",
                            color = BGCyan,
                            modifier = Modifier.size(60.dp)
                        )

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "Gagal memuat anggaran",

                            color = Color.White,

                            fontSize = 18.sp,

                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = errorMessage,
                            color = BGMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(24.dp))

                        PremiumGradientButton(
                            text = "Coba Lagi",
                            isLoading = false,
                            onClick = onRetry
                        )
                    }
                }

            } else {

                // ======================================
                // KARTU RINGKASAN
                // ======================================

                item {

                    BudgetOverviewCard(
                        totalBudget = totalBudget,
                        totalUsed = totalUsed,
                        totalRemaining = totalRemaining,
                        percentage = totalPercentage
                    )
                }

                // ======================================
                // PERINGATAN ANGGARAN TERLAMPAUI
                // ======================================

                val exceededCount = monthlyBudgets.count {
                    it.isExceeded
                }

                if (exceededCount > 0) {

                    item {

                        Text(
                            text =
                                "$exceededCount kategori telah " +
                                        "melampaui batas anggaran.",

                            color = BGRed,

                            fontSize = 12.sp,

                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(
                                    RoundedCornerShape(12.dp)
                                )
                                .background(
                                    BGRed.copy(alpha = 0.09f)
                                )
                                .padding(13.dp)
                        )
                    }
                }

                // ======================================
                // PENCARIAN
                // ======================================

                item {

                    OutlinedTextField(
                        value = searchQuery,

                        onValueChange = {
                            searchQuery = it
                        },

                        modifier = Modifier.fillMaxWidth(),

                        singleLine = true,

                        shape = RoundedCornerShape(13.dp),

                        placeholder = {

                            Text(
                                text = "Cari anggaran...",
                                color = BGMuted,
                                fontSize = 13.sp
                            )
                        },

                        leadingIcon = {

                            FinanceIcon(
                                type = "search",
                                color = BGCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        },

                        trailingIcon = if (
                            searchQuery.isNotEmpty()
                        ) {

                            {

                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                    }
                                ) {

                                    Text(
                                        text = "×",
                                        color = BGMuted,
                                        fontSize = 23.sp
                                    )
                                }
                            }

                        } else {
                            null
                        },

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = BGCard,
                            unfocusedContainerColor = BGCard,
                            focusedBorderColor = BGCyan,
                            unfocusedBorderColor = BGBorder,
                            cursorColor = BGCyan
                        )
                    )
                }

                // ======================================
                // STATUS PENGHAPUSAN
                // ======================================

                if (isDeleting) {

                    item {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = BGCyan,
                            trackColor = BGCard
                        )
                    }
                }

                val message = localMessage ?: errorMessage

                if (message != null) {

                    item {

                        Text(
                            text = message,
                            color = BGRed,
                            fontSize = 12.sp,

                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(
                                    RoundedCornerShape(12.dp)
                                )
                                .background(
                                    BGRed.copy(alpha = 0.08f)
                                )
                                .padding(13.dp)
                        )
                    }
                }

                // ======================================
                // JUDUL DAFTAR
                // ======================================

                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Anggaran Saya",

                            color = Color.White,

                            fontSize = 18.sp,

                            fontWeight = FontWeight.Bold,

                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text =
                                "${filteredBudgets.size} anggaran",

                            color = BGMuted,

                            fontSize = 11.sp
                        )
                    }
                }

                // ======================================
                // KONDISI DATA KOSONG
                // ======================================

                if (filteredBudgets.isEmpty()) {

                    item {

                        BudgetEmptyState(
                            isSearching =
                                searchQuery.isNotBlank(),

                            enabled = !isDeleting,

                            onAddClick = {

                                onAddClick(
                                    selectedMonth,
                                    selectedYear
                                )
                            }
                        )
                    }
                }

                // ======================================
                // DAFTAR ANGGARAN
                // ======================================

                items(
                    items = filteredBudgets,
                    key = { it.id }
                ) { budget ->

                    BudgetListCard(
                        budget = budget,

                        enabled = !isDeleting,

                        onDetailClick = {

                            onDetailClick(budget.id)
                        },

                        onEditClick = {

                            onEditClick(budget.id)
                        },

                        onDeleteClick = {

                            deleteBudget = budget
                        }
                    )
                }
            }
        }
    }
}


// ======================================================
// PEMILIH BULAN DAN TAHUN
// ======================================================

@Composable
private fun BudgetPeriodSelector(
    period: YearMonth,
    enabled: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {

    val formattedPeriod = period.format(
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale("id", "ID")
        )
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(BGCard)
            .border(
                1.dp,
                BGBorder,
                RoundedCornerShape(13.dp)
            )
            .padding(horizontal = 4.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(
            enabled = enabled,

            onClick = onPrevious,

            modifier = Modifier.semantics {
                contentDescription = "Bulan sebelumnya"
            }
        ) {

            FinanceIcon(
                type = "back",
                color = BGCyan,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = formattedPeriod,

            color = Color.White,

            fontSize = 15.sp,

            fontWeight = FontWeight.SemiBold,

            textAlign = TextAlign.Center,

            modifier = Modifier.weight(1f)
        )

        IconButton(
            enabled = enabled,

            onClick = onNext,

            modifier = Modifier.semantics {
                contentDescription = "Bulan berikutnya"
            }
        ) {

            FinanceIcon(
                type = "chevron",
                color = BGCyan,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}


// ======================================================
// KARTU RINGKASAN ANGGARAN
// ======================================================

@Composable
private fun BudgetOverviewCard(
    totalBudget: BigDecimal,
    totalUsed: BigDecimal,
    totalRemaining: BigDecimal,
    percentage: Int
) {

    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF153B70),
                        BGNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                1.dp,
                BGCyan.copy(alpha = 0.35f),
                shape
            )
            .padding(18.dp)
    ) {

        Text(
            text = "Ringkasan Anggaran",

            color = Color.White,

            fontSize = 15.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            BudgetUsageDonut(
                percentage = percentage,
                hasBudget = totalBudget.signum() > 0,
                modifier = Modifier.size(108.dp)
            )

            Spacer(Modifier.width(18.dp))

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(13.dp)
            ) {

                BudgetOverviewValue(
                    label = "Total Anggaran",
                    amount = totalBudget,
                    color = Color.White
                )

                BudgetOverviewValue(
                    label = "Terpakai",
                    amount = totalUsed,
                    color = BGCyan
                )

                BudgetOverviewValue(
                    label = "Sisa Anggaran",

                    amount = totalRemaining,

                    color = if (
                        totalRemaining.signum() < 0
                    ) {
                        BGRed
                    } else {
                        BGGreen
                    }
                )
            }
        }
    }
}

@Composable
private fun BudgetOverviewValue(
    label: String,
    amount: BigDecimal,
    color: Color
) {

    Column {

        Text(
            text = label,
            color = BGMuted,
            fontSize = 10.sp
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = savingsRupiah(amount),
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


// ======================================================
// DIAGRAM DONAT REUSABLE
// ======================================================

@Composable
internal fun BudgetUsageDonut(
    percentage: Int,
    hasBudget: Boolean = true,
    modifier: Modifier = Modifier.size(110.dp)
) {

    val progress = (
            percentage.toFloat() / 100f
            ).coerceIn(0f, 1f)

    val accent = budgetStatusColor(percentage)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val strokeWidth = 10.dp.toPx()

            val inset = strokeWidth / 2f

            val arcSize = Size(
                width = size.width - strokeWidth,
                height = size.height - strokeWidth
            )

            drawArc(
                color = BGBorder,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )

            if (progress > 0f && hasBudget) {

                drawArc(
                    brush = Brush.sweepGradient(
                        colors = when {

                            percentage >= 100 -> listOf(
                                BGRed,
                                Color(0xFFF97316),
                                BGRed
                            )

                            percentage >= 80 -> listOf(
                                BGWarning,
                                Color(0xFFF59E0B),
                                BGWarning
                            )

                            else -> listOf(
                                BGCyan,
                                BGBlue,
                                BGPurple,
                                BGCyan
                            )
                        }
                    ),

                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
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

                color = accent,

                fontSize = when {
                    percentage >= 100000 -> 10.sp
                    percentage >= 1000 -> 14.sp
                    else -> 22.sp
                },

                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Terpakai",
                color = BGMuted,
                fontSize = 10.sp
            )
        }
    }
}


// ======================================================
// PROGRESS BAR ANGGARAN REUSABLE
// ======================================================

@Composable
internal fun BudgetProgressBar(
    progress: Float,
    percentage: Int
) {

    val accent = budgetStatusColor(percentage)

    val shape = RoundedCornerShape(50)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(shape)
            .background(BGBorder)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(
                    progress.coerceIn(0f, 1f)
                )
                .fillMaxHeight()
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        colors = if (
                            percentage >= 80
                        ) {

                            listOf(
                                accent.copy(alpha = 0.7f),
                                accent
                            )

                        } else {

                            listOf(
                                BGCyan,
                                BGBlue,
                                BGPurple
                            )
                        }
                    )
                )
        )
    }
}


// ======================================================
// KARTU DAFTAR ANGGARAN
// ======================================================

@Composable
private fun BudgetListCard(
    budget: BudgetUiItem,
    enabled: Boolean,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val accent = budgetStatusColor(
        budget.percentage
    )

    val shape = RoundedCornerShape(17.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BGCard)
            .border(1.dp, BGBorder, shape)
            .clickable(
                enabled = enabled,
                onClick = onDetailClick
            )
            .padding(15.dp)
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        accent.copy(alpha = 0.12f)
                    ),

                contentAlignment = Alignment.Center
            ) {

                PlanMenuIcon(
                    type = "budget",
                    color = accent,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = budget.categoryName,

                    color = Color.White,

                    fontSize = 16.sp,

                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    text =
                        savingsRupiah(budget.usedAmount) +
                                " / " +
                                savingsRupiah(budget.limitAmount),

                    color = BGMuted,

                    fontSize = 11.sp
                )
            }

            Box {

                IconButton(
                    enabled = enabled,

                    onClick = {
                        expanded = true
                    }
                ) {

                    Text(
                        text = "⋮",
                        color = BGMuted,
                        fontSize = 25.sp
                    )
                }

                DropdownMenu(
                    expanded = expanded,

                    onDismissRequest = {
                        expanded = false
                    }
                ) {

                    DropdownMenuItem(
                        enabled = enabled,

                        text = {
                            Text("Lihat Detail")
                        },

                        onClick = {

                            expanded = false

                            onDetailClick()
                        }
                    )

                    DropdownMenuItem(
                        enabled = enabled,

                        text = {
                            Text("Ubah")
                        },

                        onClick = {

                            expanded = false

                            onEditClick()
                        }
                    )

                    DropdownMenuItem(
                        enabled = enabled,

                        text = {
                            Text(
                                text = "Hapus",
                                color = BGRed
                            )
                        },

                        onClick = {

                            expanded = false

                            onDeleteClick()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(17.dp))

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier.weight(1f)
            ) {

                BudgetProgressBar(
                    progress = budget.progress,
                    percentage = budget.percentage
                )
            }

            Spacer(Modifier.width(10.dp))

            Text(
                text = "${budget.percentage}%",

                color = accent,

                fontSize = 13.sp,

                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = when {

                budget.isExceeded ->

                    "Melebihi batas " +
                            savingsRupiah(
                                budget.remainingAmount.abs()
                            )

                budget.isLimitReached ->

                    "Batas anggaran tercapai"

                else ->

                    "Sisa " +
                            savingsRupiah(
                                budget.remainingAmount
                            )
            },

            color = accent,

            fontSize = 12.sp,

            fontWeight = FontWeight.Medium
        )
    }
}


// ======================================================
// KONDISI ANGGARAN KOSONG
// ======================================================

@Composable
private fun BudgetEmptyState(
    isSearching: Boolean,
    enabled: Boolean,
    onAddClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 35.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(85.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(BGCard),

            contentAlignment = Alignment.Center
        ) {

            PlanMenuIcon(
                type = "budget",
                color = BGCyan,
                modifier = Modifier.size(45.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = if (isSearching) {

                "Anggaran tidak ditemukan"

            } else {

                "Belum ada anggaran"
            },

            color = Color.White,

            fontSize = 18.sp,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (isSearching) {

                "Coba gunakan kata kunci lainnya."

            } else {

                "Atur batas pengeluaranmu agar keuangan " +
                        "lebih terencana setiap bulan."
            },

            color = BGMuted,

            fontSize = 13.sp,

            lineHeight = 20.sp,

            textAlign = TextAlign.Center
        )

        if (!isSearching && enabled) {

            Spacer(Modifier.height(22.dp))

            PremiumGradientButton(
                text = "Buat Anggaran",
                isLoading = false,
                onClick = onAddClick
            )
        }
    }
}


// ======================================================
// PREVIEW ANGGARAN BULANAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun AnggaranScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BGBlue,
            background = BGBackground,
            surface = BGCard
        )
    ) {

        AnggaranScreen(
            initialMonth = 12,
            initialYear = 2026,

            budgets = listOf(

                BudgetUiItem(
                    id = 1,
                    categoryId = 1,
                    categoryName = "Makan & Minum",
                    limitAmount = BigDecimal("1500000"),
                    usedAmount = BigDecimal("900000"),
                    month = 12,
                    year = 2026
                ),

                BudgetUiItem(
                    id = 2,
                    categoryId = 2,
                    categoryName = "Transportasi",
                    limitAmount = BigDecimal("1000000"),
                    usedAmount = BigDecimal("800000"),
                    month = 12,
                    year = 2026
                ),

                BudgetUiItem(
                    id = 3,
                    categoryId = 3,
                    categoryName = "Belanja",
                    limitAmount = BigDecimal("500000"),
                    usedAmount = BigDecimal("500000"),
                    month = 12,
                    year = 2026
                )
            )
        )
    }
}


// ======================================================
// PREVIEW ANGGARAN KOSONG
// ======================================================

@Preview(
    showBackground = true,
    name = "Anggaran Kosong"
)
@Composable
private fun EmptyBudgetPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BGBlue,
            background = BGBackground,
            surface = BGCard
        )
    ) {

        AnggaranScreen()
    }
}
