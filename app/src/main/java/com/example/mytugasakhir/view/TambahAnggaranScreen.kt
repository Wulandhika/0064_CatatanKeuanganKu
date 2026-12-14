package com.example.mytugasakhir.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.time.YearMonth
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val BFBackground = Color(0xFF070D19)
private val BFNavy = Color(0xFF0B1E3D)
private val BFCard = Color(0xFF12243D)
private val BFBlue = Color(0xFF2563EB)
private val BFCyan = Color(0xFF00BFFF)
private val BFPurple = Color(0xFF8B5CF6)
private val BFMuted = Color(0xFFA6B8D0)
private val BFBorder = Color(0xFF344B69)
private val BFError = Color(0xFFFF7474)

private val budgetMonthNames = listOf(
    "Januari",
    "Februari",
    "Maret",
    "April",
    "Mei",
    "Juni",
    "Juli",
    "Agustus",
    "September",
    "Oktober",
    "November",
    "Desember"
)

// ======================================================
// DATA FORM ANGGARAN
// ======================================================

data class BudgetFormData(
    val categoryId: Long,
    val limitAmount: BigDecimal,
    val month: Int,
    val year: Int
)

// ======================================================
// HALAMAN TAMBAH ANGGARAN
// ======================================================

@Composable
fun TambahAnggaranScreen(
    categories: List<CategoryUiItem> = emptyList(),
    budgets: List<BudgetUiItem> = emptyList(),
    initialMonth: Int = YearMonth.now().monthValue,
    initialYear: Int = YearMonth.now().year,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onCategoryClick: () -> Unit = {},
    onRetry: () -> Unit = {},
    onSaveClick: (BudgetFormData) -> Unit = {}
) {

    BudgetFormScreen(
        title = "Tambah Anggaran",
        categories = categories,
        budgets = budgets,
        initialMonth = initialMonth,
        initialYear = initialYear,
        isLoading = isLoading,
        isSaving = isSaving,
        backendReady = backendReady,
        errorMessage = errorMessage,
        onBackClick = onBackClick,
        onCategoryClick = onCategoryClick,
        onRetry = onRetry,
        onSaveClick = onSaveClick
    )
}

// ======================================================
// FORM ANGGARAN REUSABLE
// Digunakan untuk Tambah dan Edit Anggaran.
// ======================================================

@Composable
internal fun BudgetFormScreen(
    title: String,
    categories: List<CategoryUiItem>,
    budgets: List<BudgetUiItem>,
    initialBudget: BudgetUiItem? = null,
    initialMonth: Int = YearMonth.now().monthValue,
    initialYear: Int = YearMonth.now().year,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onCategoryClick: () -> Unit = {},
    onRetry: () -> Unit = {},
    onSaveClick: (BudgetFormData) -> Unit = {}
) {

    val budgetKey = initialBudget?.id

    val isEditing = initialBudget != null

    var selectedCategoryId by rememberSaveable(budgetKey) {
        mutableStateOf<Long?>(
            initialBudget?.categoryId
        )
    }

    var amount by rememberSaveable(budgetKey) {
        mutableStateOf(
            initialBudget?.limitAmount
                ?.stripTrailingZeros()
                ?.toPlainString()
                ?.replace('.', ',')
                ?: ""
        )
    }

    var selectedMonth by rememberSaveable(budgetKey) {
        mutableStateOf(
            initialBudget?.month
                ?: initialMonth.coerceIn(1, 12)
        )
    }

    var yearInput by rememberSaveable(budgetKey) {
        mutableStateOf(
            (initialBudget?.year ?: initialYear)
                .toString()
        )
    }

    var categoryError by remember(budgetKey) {
        mutableStateOf<String?>(null)
    }

    var amountError by remember(budgetKey) {
        mutableStateOf<String?>(null)
    }

    var yearError by remember(budgetKey) {
        mutableStateOf<String?>(null)
    }

    var localMessage by remember(budgetKey) {
        mutableStateOf<String?>(null)
    }

    val focusManager = LocalFocusManager.current

    val formEnabled = !isLoading && !isSaving

    // ==================================================
    // FILTER KHUSUS KATEGORI PENGELUARAN
    // ==================================================

    val expenseCategories = remember(categories) {

        categories.filter {

            it.type.equals(
                "expense",
                ignoreCase = true
            )

        }.sortedBy {

            it.name.lowercase(Locale.ROOT)
        }
    }

    val selectedCategory = expenseCategories.find {

        it.id == selectedCategoryId
    }

    // ==================================================
    // VALIDASI DAN SIMPAN ANGGARAN
    // ==================================================

    fun submitBudget() {

        if (!formEnabled) return

        focusManager.clearFocus()

        localMessage = null

        val parsedAmount = parseBudgetAmount(amount)

        val parsedYear = yearInput.toIntOrNull()

        // VALIDASI KATEGORI

        categoryError = when {

            selectedCategoryId == null ->
                "Kategori wajib dipilih."

            selectedCategory == null ->
                "Kategori pengeluaran tidak valid."

            else -> null
        }

        // VALIDASI NOMINAL

        amountError = when {

            amount.isBlank() ->
                "Nominal anggaran wajib diisi."

            parsedAmount == null ->
                "Masukkan nominal yang valid."

            parsedAmount.signum() <= 0 ->
                "Nominal anggaran harus lebih dari Rp 0."

            else -> null
        }

        // VALIDASI TAHUN

        yearError = when {

            yearInput.isBlank() ->
                "Tahun wajib diisi."

            parsedYear == null ||
                    yearInput.length != 4 ||
                    parsedYear !in 1900..9999 ->

                "Masukkan tahun yang valid."

            else -> null
        }

        if (
            categoryError != null ||
            amountError != null ||
            yearError != null
        ) {
            return
        }

        val category = selectedCategory ?: return

        val finalAmount = parsedAmount ?: return

        val finalYear = parsedYear ?: return

        // VALIDASI DUPLIKASI ANGGARAN

        val duplicateBudget = budgets.any { budget ->

            budget.id != initialBudget?.id &&

                    budget.categoryId == category.id &&

                    budget.month == selectedMonth &&

                    budget.year == finalYear
        }

        if (duplicateBudget) {

            localMessage =
                "Anggaran kategori ${category.name} " +
                        "pada ${budgetMonthNames[selectedMonth - 1]} " +
                        "$finalYear sudah tersedia."

            return
        }

        // VALIDASI KONEKSI BACKEND

        if (!backendReady) {

            localMessage =
                "Server belum terhubung. " +
                        "Anggaran belum dapat disimpan."

            return
        }

        // KIRIM DATA KE VIEWMODEL

        onSaveClick(
            BudgetFormData(
                categoryId = category.id,
                limitAmount = finalAmount,
                month = selectedMonth,
                year = finalYear
            )
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = BFBackground,

        topBar = {

            CategoryPageHeader(
                title = title,
                enabled = !isSaving,
                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 22.dp,
                    vertical = 18.dp
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            // ==========================================
            // IKON ANGGARAN
            // ==========================================

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF153B70),
                                BFNavy,
                                BFCard
                            )
                        )
                    )
                    .border(
                        width = 1.dp,

                        brush = Brush.linearGradient(
                            listOf(
                                BFCyan,
                                BFBlue,
                                BFPurple
                            )
                        ),

                        shape = RoundedCornerShape(23.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                PlanMenuIcon(
                    type = "budget",
                    color = BFCyan,
                    modifier = Modifier.size(47.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = if (isEditing) {
                    "Sesuaikan Anggaranmu"
                } else {
                    "Atur Batas Pengeluaran"
                },

                color = Color.White,

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold,

                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text =
                    "Rencanakan keuanganmu agar pengeluaran " +
                            "lebih terkontrol setiap bulan.",

                color = BFMuted,

                fontSize = 13.sp,

                lineHeight = 20.sp,

                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            // ==========================================
            // LOADING
            // ==========================================

            if (isLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = BFCyan,
                    trackColor = BFCard
                )

                Spacer(Modifier.height(18.dp))
            }

            // ==========================================
            // DROPDOWN KATEGORI PENGELUARAN
            // ==========================================

            BudgetCategoryField(
                categories = expenseCategories,

                selectedCategory = selectedCategory,

                enabled = formEnabled,

                error = categoryError,

                onSelected = { category ->

                    selectedCategoryId = category.id

                    categoryError = null

                    localMessage = null
                }
            )

            if (
                expenseCategories.isEmpty() &&
                !isLoading
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text =
                            "Belum ada kategori pengeluaran.",

                        color = BFMuted,

                        fontSize = 11.sp,

                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        enabled = formEnabled,
                        onClick = onCategoryClick
                    ) {

                        Text(
                            text = "Kelola Kategori",
                            color = BFCyan,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ==========================================
            // NOMINAL ANGGARAN
            // ==========================================

            BudgetFormField(
                label = "Nominal Anggaran",

                value = amount,

                placeholder = "0",

                isMoney = true,

                enabled = formEnabled,

                error = amountError,

                onValueChange = { value ->

                    if (isBudgetAmountInput(value)) {

                        amount = value

                        amountError = null

                        localMessage = null
                    }
                }
            )

            Text(
                text = "Masukkan nominal tanpa pemisah ribuan.",

                color = BFMuted,

                fontSize = 10.sp,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 4.dp,
                        top = 7.dp
                    )
            )

            Spacer(Modifier.height(23.dp))

            // ==========================================
            // PERIODE ANGGARAN
            // ==========================================

            Text(
                text = "Periode Anggaran",

                color = BFMuted,

                fontSize = 13.sp,

                fontWeight = FontWeight.Medium,

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                BudgetMonthField(
                    selectedMonth = selectedMonth,

                    enabled = formEnabled,

                    modifier = Modifier.weight(1.4f),

                    onMonthSelected = { month ->

                        selectedMonth = month

                        localMessage = null
                    }
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    OutlinedTextField(
                        value = yearInput,

                        onValueChange = { value ->

                            if (
                                value.length <= 4 &&
                                value.all {
                                    it in '0'..'9'
                                }
                            ) {

                                yearInput = value

                                yearError = null

                                localMessage = null
                            }
                        },

                        modifier = Modifier.fillMaxWidth(),

                        enabled = formEnabled,

                        singleLine = true,

                        isError = yearError != null,

                        placeholder = {

                            Text(
                                text = "Tahun",
                                color = BFMuted
                            )
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),

                        shape = RoundedCornerShape(13.dp),

                        colors = budgetFieldColors()
                    )

                    if (yearError != null) {

                        Text(
                            text = yearError.orEmpty(),

                            color = BFError,

                            fontSize = 10.sp,

                            modifier = Modifier.padding(
                                top = 6.dp
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ==========================================
            // RINGKASAN PEMAKAIAN SAAT EDIT
            // ==========================================

            if (initialBudget != null) {

                val parsedAmount =
                    parseBudgetAmount(amount)

                val sameScope =
                    selectedCategoryId ==
                            initialBudget.categoryId &&
                            selectedMonth ==
                            initialBudget.month &&
                            yearInput.toIntOrNull() ==
                            initialBudget.year

                if (
                    sameScope &&
                    parsedAmount != null &&
                    parsedAmount.signum() > 0
                ) {

                    val previewBudget =
                        initialBudget.copy(
                            limitAmount = parsedAmount
                        )

                    BudgetFormPreviewCard(
                        budget = previewBudget
                    )

                    Spacer(Modifier.height(20.dp))

                } else if (!sameScope) {

                    Text(
                        text =
                            "Pemakaian anggaran akan dihitung " +
                                    "ulang sesuai kategori dan periode baru.",

                        color = BFMuted,

                        fontSize = 12.sp,

                        lineHeight = 19.sp,

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(20.dp))
                }
            }

            // ==========================================
            // INFORMASI PERHITUNGAN ANGGARAN
            // ==========================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(BFNavy)
                    .border(
                        1.dp,

                        BFCyan.copy(alpha = 0.2f),

                        RoundedCornerShape(13.dp)
                    )
                    .padding(14.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .border(
                            1.dp,
                            BFCyan,
                            RoundedCornerShape(50)
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "i",
                        color = BFCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text =
                        "Pemakaian anggaran dihitung otomatis " +
                                "dari transaksi pengeluaran pada kategori " +
                                "dan periode yang dipilih.",

                    color = BFMuted,

                    fontSize = 11.sp,

                    lineHeight = 18.sp,

                    modifier = Modifier.weight(1f)
                )
            }

            // ==========================================
            // PESAN ERROR
            // ==========================================

            val message = localMessage ?: errorMessage

            if (message != null) {

                Spacer(Modifier.height(16.dp))

                Text(
                    text = message,

                    color = BFError,

                    fontSize = 12.sp,

                    lineHeight = 19.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            BFError.copy(alpha = 0.08f)
                        )
                        .padding(13.dp)
                )

                if (
                    errorMessage != null &&
                    !isLoading &&
                    !isSaving
                ) {

                    TextButton(
                        onClick = onRetry
                    ) {

                        Text(
                            text = "Coba Lagi",
                            color = BFCyan
                        )
                    }
                }
            }

            Spacer(Modifier.height(30.dp))

            // ==========================================
            // TOMBOL SIMPAN
            // ==========================================

            PremiumGradientButton(
                text = if (isEditing) {
                    "Simpan Perubahan"
                } else {
                    "Simpan Anggaran"
                },

                isLoading = isSaving || isLoading,

                onClick = {
                    submitBudget()
                }
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ======================================================
// DROPDOWN KATEGORI
// ======================================================

@Composable
private fun BudgetCategoryField(
    categories: List<CategoryUiItem>,
    selectedCategory: CategoryUiItem?,
    enabled: Boolean,
    error: String?,
    onSelected: (CategoryUiItem) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Kategori Pengeluaran",

            color = BFMuted,

            fontSize = 13.sp,

            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(8.dp))

        Box {

            OutlinedButton(
                onClick = {
                    expanded = true
                },

                enabled = enabled,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp),

                shape = RoundedCornerShape(13.dp),

                border = androidx.compose.foundation.BorderStroke(
                    1.dp,

                    if (error != null) {
                        BFError
                    } else {
                        BFBorder
                    }
                ),

                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BFCard,
                    contentColor = Color.White,
                    disabledContainerColor = BFCard
                )
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    PlanMenuIcon(
                        type = "category",
                        color = BFCyan,
                        modifier = Modifier.size(23.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = selectedCategory?.name
                            ?: "Pilih kategori",

                        fontSize = 13.sp,

                        color = if (selectedCategory != null) {
                            Color.White
                        } else {
                            BFMuted
                        },

                        modifier = Modifier.weight(1f)
                    )

                    FinanceIcon(
                        type = "chevron",
                        color = BFCyan,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded && enabled,

                onDismissRequest = {
                    expanded = false
                }
            ) {

                if (categories.isEmpty()) {

                    DropdownMenuItem(
                        text = {

                            Text(
                                "Belum ada kategori pengeluaran"
                            )
                        },

                        enabled = false,

                        onClick = {}
                    )

                } else {

                    categories.forEach { category ->

                        DropdownMenuItem(
                            text = {
                                Text(category.name)
                            },

                            onClick = {

                                expanded = false

                                onSelected(category)
                            }
                        )
                    }
                }
            }
        }

        if (error != null) {

            Text(
                text = error,

                color = BFError,

                fontSize = 11.sp,

                modifier = Modifier.padding(
                    start = 4.dp,
                    top = 6.dp
                )
            )
        }
    }
}

// ======================================================
// INPUT NOMINAL
// ======================================================

@Composable
private fun BudgetFormField(
    label: String,
    value: String,
    placeholder: String,
    enabled: Boolean,
    error: String?,
    isMoney: Boolean = false,
    onValueChange: (String) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,
            color = BFMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = value,

            onValueChange = onValueChange,

            modifier = Modifier.fillMaxWidth(),

            enabled = enabled,

            singleLine = true,

            isError = error != null,

            shape = RoundedCornerShape(13.dp),

            placeholder = {

                Text(
                    text = placeholder,
                    color = BFMuted
                )
            },

            leadingIcon = if (isMoney) {

                {

                    Text(
                        text = "Rp",
                        color = BFCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

            } else {
                null
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = if (isMoney) {
                    KeyboardType.Decimal
                } else {
                    KeyboardType.Text
                }
            ),

            colors = budgetFieldColors()
        )

        if (error != null) {

            Text(
                text = error,

                color = BFError,

                fontSize = 11.sp,

                modifier = Modifier.padding(
                    start = 4.dp,
                    top = 6.dp
                )
            )
        }
    }
}

// ======================================================
// DROPDOWN BULAN
// ======================================================

@Composable
private fun BudgetMonthField(
    selectedMonth: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onMonthSelected: (Int) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Box(modifier = modifier) {

        OutlinedButton(
            onClick = {
                expanded = true
            },

            enabled = enabled,

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),

            shape = RoundedCornerShape(13.dp),

            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                BFBorder
            ),

            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = BFCard,
                contentColor = Color.White,
                disabledContainerColor = BFCard
            )
        ) {

            Text(
                text = budgetMonthNames[
                    selectedMonth.coerceIn(1, 12) - 1
                ],

                fontSize = 13.sp,

                modifier = Modifier.weight(1f)
            )

            Text(
                text = "⌄",
                color = BFCyan,
                fontSize = 20.sp
            )
        }

        DropdownMenu(
            expanded = expanded && enabled,

            onDismissRequest = {
                expanded = false
            }
        ) {

            budgetMonthNames.forEachIndexed { index, month ->

                DropdownMenuItem(
                    text = {
                        Text(month)
                    },

                    onClick = {

                        expanded = false

                        onMonthSelected(index + 1)
                    }
                )
            }
        }
    }
}

// ======================================================
// WARNA INPUT FIELD
// ======================================================

@Composable
private fun budgetFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        disabledTextColor = BFMuted,
        errorTextColor = Color.White,

        focusedContainerColor = BFCard,
        unfocusedContainerColor = BFCard,
        disabledContainerColor = BFCard,
        errorContainerColor = BFCard,

        focusedBorderColor = BFCyan,
        unfocusedBorderColor = BFBorder,
        disabledBorderColor = BFBorder,
        errorBorderColor = BFError,

        cursorColor = BFCyan
    )

// ======================================================
// PREVIEW PEMAKAIAN KETIKA EDIT ANGGARAN
// ======================================================

@Composable
private fun BudgetFormPreviewCard(
    budget: BudgetUiItem
) {

    val accent = budgetStatusColor(
        budget.percentage
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(BFCard)
            .border(
                1.dp,
                BFBorder,
                RoundedCornerShape(15.dp)
            )
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "Estimasi Pemakaian",

                color = Color.White,

                fontSize = 14.sp,

                fontWeight = FontWeight.SemiBold,

                modifier = Modifier.weight(1f)
            )

            Text(
                text = "${budget.percentage}%",

                color = accent,

                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(14.dp))

        BudgetProgressBar(
            progress = budget.progress,
            percentage = budget.percentage
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text =
                "Terpakai: " +
                        savingsRupiah(budget.usedAmount),

            color = BFMuted,

            fontSize = 12.sp
        )

        Spacer(Modifier.height(7.dp))

        Text(
            text =
                "Sisa anggaran: " +
                        savingsRupiah(budget.remainingAmount),

            color = accent,

            fontSize = 12.sp,

            fontWeight = FontWeight.Medium
        )
    }
}

// ======================================================
// VALIDASI FORMAT NOMINAL
// ======================================================

private fun isBudgetAmountInput(
    value: String
): Boolean {

    return Regex(
        """[0-9]*([.,][0-9]{0,2})?"""
    ).matches(value)
}

private fun parseBudgetAmount(
    value: String
): BigDecimal? {

    val normalized = value.trim()

    if (
        !Regex(
            """[0-9]+([.,][0-9]{1,2})?"""
        ).matches(normalized)
    ) {
        return null
    }

    return normalized
        .replace(',', '.')
        .toBigDecimalOrNull()
}

// ======================================================
// PREVIEW TAMBAH ANGGARAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TambahAnggaranPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BFBlue,
            background = BFBackground,
            surface = BFCard
        )
    ) {

        TambahAnggaranScreen(
            initialMonth = 12,

            initialYear = 2026,

            categories = listOf(

                CategoryUiItem(
                    id = 1,
                    name = "Gaji",
                    type = "income"
                ),

                CategoryUiItem(
                    id = 2,
                    name = "Makan & Minum",
                    type = "expense"
                ),

                CategoryUiItem(
                    id = 3,
                    name = "Transportasi",
                    type = "expense"
                ),

                CategoryUiItem(
                    id = 4,
                    name = "Belanja",
                    type = "expense"
                )
            ),

            budgets = listOf(

                BudgetUiItem(
                    id = 1,
                    categoryId = 2,
                    categoryName = "Makan & Minum",
                    limitAmount = BigDecimal("1500000"),
                    usedAmount = BigDecimal("900000"),
                    month = 12,
                    year = 2026
                )
            )
        )
    }
}
