package com.example.mytugasakhir.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val FormBackground = Color(0xFF070D19)
private val FormNavy = Color(0xFF0B1E3D)
private val FormCard = Color(0xFF12243D)
private val FormBlue = Color(0xFF2563EB)
private val FormCyan = Color(0xFF00BFFF)
private val FormIncome = Color(0xFF10B981)
private val FormExpense = Color(0xFFEF4444)
private val FormMuted = Color(0xFFA6B8D0)
private val FormBorder = Color(0xFF344B69)
private val FormError = Color(0xFFFF7474)


// ======================================================
// DATA KATEGORI UNTUK FORM TRANSAKSI
// Nantinya berasal dari ViewModel dan REST API.
// ======================================================

data class TransactionCategoryOption(
    val id: Long,
    val name: String,
    val type: String
)


// ======================================================
// DATA PERMINTAAN SIMPAN TRANSAKSI
// ======================================================

data class TransactionFormData(
    val categoryId: Long,
    val amount: BigDecimal,
    val date: String,
    val description: String?
)


// ======================================================
// HALAMAN TAMBAH TRANSAKSI
// ======================================================

@Composable
fun TambahTransaksiScreen(
    categories: List<TransactionCategoryOption> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    backendReady: Boolean = false,
    onBackClick: () -> Unit = {},
    onSaveClick: (TransactionFormData) -> Unit = {},
    onCategoryClick: () -> Unit = {},
    onRetry: () -> Unit = {}
) {

    TransactionFormScreen(
        title = "Tambah Transaksi",
        categories = categories,
        isLoading = isLoading,
        isSaving = isSaving,
        errorMessage = errorMessage,
        backendReady = backendReady,
        onBackClick = onBackClick,
        onSaveClick = onSaveClick,
        onCategoryClick = onCategoryClick,
        onRetry = onRetry
    )
}


// ======================================================
// FORM TRANSAKSI REUSABLE
// Dapat digunakan kembali oleh EditTransaksiScreen.
// ======================================================

@Composable
internal fun TransactionFormScreen(
    title: String,
    categories: List<TransactionCategoryOption>,
    initialTransaction: TransactionUiItem? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    backendReady: Boolean = false,
    onBackClick: () -> Unit = {},
    onSaveClick: (TransactionFormData) -> Unit = {},
    onCategoryClick: () -> Unit = {},
    onRetry: () -> Unit = {}
) {

    val transactionKey = initialTransaction?.id

    var selectedType by rememberSaveable(transactionKey) {
        mutableStateOf(
            if (
                initialTransaction?.type.equals(
                    "income",
                    ignoreCase = true
                )
            ) {
                "income"
            } else {
                "expense"
            }
        )
    }

    var selectedCategoryId by rememberSaveable(
        transactionKey
    ) {
        mutableStateOf<Long?>(
            initialTransaction?.categoryId
        )
    }

    var amount by rememberSaveable(transactionKey) {
        mutableStateOf(
            initialTransaction?.amount
                ?.stripTrailingZeros()
                ?.toPlainString()
                ?.replace('.', ',')
                ?: ""
        )
    }

    var selectedDate by rememberSaveable(
        transactionKey
    ) {
        mutableStateOf(
            initialTransaction?.date
                ?: LocalDate.now().toString()
        )
    }

    var description by rememberSaveable(
        transactionKey
    ) {
        mutableStateOf(
            initialTransaction?.description ?: ""
        )
    }

    // STATE VALIDASI

    var categoryError by remember {
        mutableStateOf<String?>(null)
    }

    var amountError by remember {
        mutableStateOf<String?>(null)
    }

    var dateError by remember {
        mutableStateOf<String?>(null)
    }

    var localMessage by remember {
        mutableStateOf<String?>(null)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current

    val formEnabled = !isSaving && !isLoading


    // ==================================================
    // FILTER KATEGORI BERDASARKAN JENIS TRANSAKSI
    // ==================================================

    val availableCategories = remember(
        categories,
        selectedType
    ) {
        categories.filter {
            it.type.equals(
                selectedType,
                ignoreCase = true
            )
        }.sortedBy {
            it.name.lowercase(Locale.ROOT)
        }
    }

    val selectedCategory = availableCategories.find {
        it.id == selectedCategoryId
    }


    // ==================================================
    // VALIDASI DAN SIMPAN TRANSAKSI
    // ==================================================

    fun submitTransaction() {

        if (!formEnabled) return

        focusManager.clearFocus()

        localMessage = null

        val parsedAmount = amount
            .trim()
            .replace(',', '.')
            .toBigDecimalOrNull()

        val validAmountFormat = Regex(
            """[0-9]+([.,][0-9]{1,2})?"""
        ).matches(amount.trim())


        // VALIDASI KATEGORI

        categoryError = when {

            selectedCategoryId == null ->
                "Kategori wajib dipilih."

            selectedCategory == null ->
                "Kategori tidak sesuai jenis transaksi."

            else -> null
        }


        // VALIDASI NOMINAL

        amountError = when {

            amount.isBlank() ->
                "Nominal wajib diisi."

            !validAmountFormat || parsedAmount == null ->
                "Masukkan nominal yang valid."

            parsedAmount.signum() <= 0 ->
                "Nominal harus lebih dari Rp 0."

            else -> null
        }


        // VALIDASI TANGGAL

        dateError = when {

            selectedDate.isBlank() ->
                "Tanggal wajib dipilih."

            runCatching {
                LocalDate.parse(selectedDate)
            }.isFailure ->
                "Tanggal tidak valid."

            else -> null
        }


        // PERIKSA SELURUH INPUT

        if (
            categoryError != null ||
            amountError != null ||
            dateError != null
        ) {
            return
        }

        val category = selectedCategory ?: return

        val finalAmount = parsedAmount ?: return


        // BELUM TERHUBUNG BACKEND

        if (!backendReady) {

            localMessage =
                "Server belum terhubung. " +
                        "Transaksi belum dapat disimpan."

            return
        }


        // KIRIM DATA KE VIEWMODEL NANTINYA

        onSaveClick(
            TransactionFormData(
                categoryId = category.id,
                amount = finalAmount,
                date = selectedDate,
                description = description
                    .trim()
                    .takeIf { it.isNotEmpty() }
            )
        )
    }


    // ==================================================
    // DATE PICKER
    // ==================================================

    if (showDatePicker) {

        TransactionDatePicker(
            currentDate = selectedDate,

            onDismiss = {
                showDatePicker = false
            },

            onDateSelected = {

                selectedDate = it

                dateError = null
                localMessage = null

                showDatePicker = false
            }
        )
    }


    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = FormBackground,

        topBar = {

            TransactionFormHeader(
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
                )
        ) {

            // ==========================================
            // PILIH PEMASUKAN / PENGELUARAN
            // ==========================================

            TransactionTypeSelector(
                selectedType = selectedType,
                enabled = formEnabled,

                onTypeSelected = { type ->

                    if (selectedType != type) {

                        selectedType = type

                        // Reset kategori saat jenis berubah.

                        selectedCategoryId = null

                        categoryError = null
                        localMessage = null
                    }
                }
            )

            Spacer(
                modifier = Modifier.height(26.dp)
            )


            // ==========================================
            // KONDISI LOADING KATEGORI
            // ==========================================

            if (isLoading) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.Center,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = FormCyan,
                        strokeWidth = 2.dp
                    )

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Text(
                        text = "Memuat kategori...",
                        color = FormMuted,
                        fontSize = 13.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )
            }


            // ==========================================
            // DROPDOWN KATEGORI
            // ==========================================

            TransactionCategoryField(
                categories = availableCategories,

                selectedCategory = selectedCategory,

                enabled = formEnabled,

                error = categoryError,

                onCategorySelected = { category ->

                    selectedCategoryId = category.id

                    categoryError = null
                    localMessage = null
                }
            )


            // JIKA BELUM ADA KATEGORI

            if (
                availableCategories.isEmpty() &&
                !isLoading
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Belum ada kategori yang sesuai.",
                        color = FormMuted,
                        fontSize = 11.sp,

                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        enabled = formEnabled,
                        onClick = onCategoryClick
                    ) {

                        Text(
                            text = "Kelola Kategori",
                            color = FormCyan,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )


            // ==========================================
            // INPUT NOMINAL
            // ==========================================

            TransactionTextField(
                value = amount,

                onValueChange = { value ->

                    if (
                        value.all {
                            it in '0'..'9' ||
                                    it == ',' ||
                                    it == '.'
                        } &&
                        value.count {
                            it == ',' || it == '.'
                        } <= 1
                    ) {

                        amount = value

                        amountError = null
                        localMessage = null
                    }
                },

                label = "Jumlah",

                placeholder = "0",

                iconType = "money",

                prefixText = "Rp ",

                keyboardType = KeyboardType.Decimal,

                error = amountError,

                enabled = formEnabled
            )

            Text(
                text =
                    "Masukkan nominal tanpa pemisah ribuan.",

                color = FormMuted,

                fontSize = 10.sp,

                modifier = Modifier.padding(
                    start = 5.dp,
                    top = 6.dp
                )
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // ==========================================
            // INPUT TANGGAL
            // ==========================================

            TransactionSelectionField(
                label = "Tanggal",

                value = formatTransactionFormDate(
                    selectedDate
                ),

                iconType = "calendar",

                enabled = formEnabled,

                error = dateError,

                onClick = {

                    focusManager.clearFocus()

                    showDatePicker = true
                }
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )


            // ==========================================
            // INPUT DESKRIPSI OPSIONAL
            // ==========================================

            TransactionTextField(
                value = description,

                onValueChange = {

                    description = it
                    localMessage = null
                },

                label = "Deskripsi (opsional)",

                placeholder = "Contoh: Makan siang",

                iconType = "description",

                enabled = formEnabled,

                singleLine = false,

                minLines = 3
            )


            // ==========================================
            // PESAN ERROR
            // ==========================================

            val displayedMessage =
                localMessage ?: errorMessage

            if (displayedMessage != null) {

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            FormError.copy(alpha = 0.08f)
                        )
                        .border(
                            1.dp,
                            FormError.copy(alpha = 0.3f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(13.dp)
                ) {

                    Text(
                        text = displayedMessage,
                        color = FormError,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }

                if (errorMessage != null && !isSaving) {

                    TextButton(
                        enabled = !isLoading,
                        onClick = onRetry
                    ) {

                        Text(
                            text = "Coba Lagi",
                            color = FormCyan
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(34.dp)
            )


            // ==========================================
            // TOMBOL SIMPAN
            // ==========================================

            PremiumGradientButton(
                text = "Simpan",

                isLoading = isSaving || isLoading,

                onClick = {
                    submitTransaction()
                }
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )
        }
    }
}


// ======================================================
// HEADER HALAMAN
// ======================================================

@Composable
private fun TransactionFormHeader(
    title: String,
    enabled: Boolean,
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
            enabled = enabled,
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
// TOMBOL PILIH JENIS TRANSAKSI
// ======================================================

@Composable
private fun TransactionTypeSelector(
    selectedType: String,
    enabled: Boolean,
    onTypeSelected: (String) -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        TransactionTypeButton(
            title = "Pemasukan",
            type = "income",
            accent = FormIncome,
            selected = selectedType == "income",
            enabled = enabled,
            modifier = Modifier.weight(1f),

            onClick = {
                onTypeSelected("income")
            }
        )

        TransactionTypeButton(
            title = "Pengeluaran",
            type = "expense",
            accent = FormExpense,
            selected = selectedType == "expense",
            enabled = enabled,
            modifier = Modifier.weight(1f),

            onClick = {
                onTypeSelected("expense")
            }
        )
    }
}


@Composable
private fun TransactionTypeButton(
    title: String,
    type: String,
    accent: Color,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(
                if (selected) {
                    accent.copy(alpha = 0.15f)
                } else {
                    FormCard
                }
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,

                color = if (selected) {
                    accent
                } else {
                    FormBorder
                },

                shape = shape
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(10.dp),

        horizontalArrangement =
            Arrangement.Center,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        FinanceIcon(
            type = type,

            color = if (selected) {
                accent
            } else {
                FormMuted
            },

            modifier = Modifier.size(20.dp)
        )

        Spacer(
            modifier = Modifier.width(6.dp)
        )

        Text(
            text = title,

            color = if (selected) {
                accent
            } else {
                FormMuted
            },

            fontSize = 12.sp,

            fontWeight = FontWeight.SemiBold
        )
    }
}


// ======================================================
// DROPDOWN KATEGORI
// ======================================================

@Composable
private fun TransactionCategoryField(
    categories: List<TransactionCategoryOption>,
    selectedCategory: TransactionCategoryOption?,
    enabled: Boolean,
    error: String?,
    onCategorySelected: (TransactionCategoryOption) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        TransactionSelectionField(
            label = "Kategori",

            value = selectedCategory?.name
                ?: "Pilih kategori",

            iconType = "category",

            enabled = enabled,

            error = error,

            onClick = {
                expanded = true
            }
        )

        DropdownMenu(
            expanded = expanded,

            onDismissRequest = {
                expanded = false
            }
        ) {

            if (categories.isEmpty()) {

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Belum ada kategori",
                            color = FormMuted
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

                            onCategorySelected(category)

                            expanded = false
                        }
                    )
                }
            }
        }
    }
}


// ======================================================
// FIELD PILIHAN KATEGORI DAN TANGGAL
// ======================================================

@Composable
private fun TransactionSelectionField(
    label: String,
    value: String,
    iconType: String,
    enabled: Boolean,
    error: String? = null,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(13.dp)

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 65.dp)
                .clip(shape)
                .background(FormCard)
                .border(
                    1.dp,

                    if (error != null) {
                        FormError
                    } else {
                        FormBorder
                    },

                    shape
                )
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick
                )
                .padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            TransactionFormIcon(
                type = iconType,
                color = FormCyan
            )

            Spacer(
                modifier = Modifier.width(14.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = label,
                    color = FormMuted,
                    fontSize = 11.sp
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = value,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            FinanceIcon(
                type = "chevron",
                color = FormCyan,
                modifier = Modifier.size(20.dp)
            )
        }

        if (error != null) {

            Text(
                text = error,
                color = FormError,
                fontSize = 11.sp,

                modifier = Modifier.padding(
                    start = 5.dp,
                    top = 6.dp
                )
            )
        }
    }
}


// ======================================================
// INPUT NOMINAL DAN DESKRIPSI
// ======================================================

@Composable
private fun TransactionTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    iconType: String,
    enabled: Boolean,
    prefixText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    error: String? = null
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedTextField(
            value = value,

            onValueChange = onValueChange,

            modifier = Modifier.fillMaxWidth(),

            enabled = enabled,

            singleLine = singleLine,

            minLines = minLines,

            isError = error != null,

            shape = RoundedCornerShape(13.dp),

            label = {

                Text(
                    text = label,
                    fontSize = 13.sp
                )
            },

            placeholder = {

                Text(
                    text = placeholder,
                    color = FormMuted,
                    fontSize = 13.sp
                )
            },

            leadingIcon = {

                TransactionFormIcon(
                    type = iconType,
                    color = FormCyan
                )
            },

            prefix = if (prefixText != null) {

                {
                    Text(
                        text = prefixText,
                        color = Color.White
                    )
                }

            } else {
                null
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType
            ),

            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                errorTextColor = Color.White,

                focusedContainerColor = FormCard,
                unfocusedContainerColor = FormCard,
                errorContainerColor = FormCard,
                disabledContainerColor = FormCard,

                focusedBorderColor = FormCyan,
                unfocusedBorderColor = FormBorder,
                errorBorderColor = FormError,

                focusedLabelColor = FormCyan,
                unfocusedLabelColor = FormMuted,
                errorLabelColor = FormError,

                cursorColor = FormCyan
            )
        )

        if (error != null) {

            Text(
                text = error,
                color = FormError,
                fontSize = 11.sp,

                modifier = Modifier.padding(
                    start = 5.dp,
                    top = 6.dp
                )
            )
        }
    }
}


// ======================================================
// DATE PICKER MATERIAL 3
// ======================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDatePicker(
    currentDate: String,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {

    val initialMillis = remember(currentDate) {

        runCatching {

            LocalDate.parse(currentDate)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()

        }.getOrElse {

            LocalDate.now()
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = FormCyan,
            onPrimary = FormBackground,
            surface = FormCard,
            onSurface = Color.White
        )
    ) {

        DatePickerDialog(
            onDismissRequest = onDismiss,

            confirmButton = {

                TextButton(
                    enabled =
                        datePickerState.selectedDateMillis
                                != null,

                    onClick = {

                        val millis =
                            datePickerState.selectedDateMillis

                        if (millis != null) {

                            val date = Instant
                                .ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()

                            onDateSelected(date)
                        }
                    }
                ) {

                    Text(
                        text = "Pilih",
                        color = FormCyan
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = onDismiss
                ) {

                    Text(
                        text = "Batal",
                        color = FormMuted
                    )
                }
            }
        ) {

            DatePicker(
                state = datePickerState
            )
        }
    }
}


// ======================================================
// FORMAT TANGGAL INDONESIA
// ======================================================

private fun formatTransactionFormDate(
    value: String
): String {

    return runCatching {

        LocalDate.parse(value).format(
            DateTimeFormatter.ofPattern(
                "dd MMMM yyyy",
                Locale("id", "ID")
            )
        )

    }.getOrDefault(value)
}


// ======================================================
// IKON CUSTOM FORM TRANSAKSI
// ======================================================

@Composable
private fun TransactionFormIcon(
    type: String,
    color: Color
) {

    if (type == "money") {

        Box(
            modifier = Modifier
                .size(24.dp)
                .border(
                    1.5.dp,
                    color,
                    RoundedCornerShape(50)
                ),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "Rp",
                color = color,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        return
    }

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {

        val w = size.width
        val h = size.height
        val strokeWidth = 1.6.dp.toPx()

        when (type) {

            // IKON KATEGORI

            "category" -> {

                for (row in 0..1) {

                    for (column in 0..1) {

                        drawRoundRect(
                            color = color,

                            topLeft = Offset(
                                w * (0.08f + column * 0.47f),
                                h * (0.08f + row * 0.47f)
                            ),

                            size = Size(
                                w * 0.36f,
                                h * 0.36f
                            ),

                            cornerRadius =
                                CornerRadius(w * 0.06f),

                            style = Stroke(strokeWidth)
                        )
                    }
                }
            }


            // IKON KALENDER

            "calendar" -> {

                drawRoundRect(
                    color = color,

                    topLeft = Offset(
                        w * 0.10f,
                        h * 0.18f
                    ),

                    size = Size(
                        w * 0.80f,
                        h * 0.72f
                    ),

                    cornerRadius =
                        CornerRadius(w * 0.08f),

                    style = Stroke(strokeWidth)
                )

                drawLine(
                    color = color,

                    start = Offset(
                        w * 0.10f,
                        h * 0.40f
                    ),

                    end = Offset(
                        w * 0.90f,
                        h * 0.40f
                    ),

                    strokeWidth = strokeWidth
                )

                listOf(0.30f, 0.70f).forEach { x ->

                    drawLine(
                        color = color,

                        start = Offset(
                            w * x,
                            h * 0.06f
                        ),

                        end = Offset(
                            w * x,
                            h * 0.29f
                        ),

                        strokeWidth = strokeWidth
                    )
                }

                for (row in 0..1) {

                    for (column in 0..2) {

                        drawCircle(
                            color = color,

                            radius = w * 0.038f,

                            center = Offset(
                                w * (0.30f + column * 0.20f),
                                h * (0.55f + row * 0.18f)
                            )
                        )
                    }
                }
            }


            // IKON DESKRIPSI

            "description" -> {

                drawRoundRect(
                    color = color,

                    topLeft = Offset(
                        w * 0.14f,
                        h * 0.08f
                    ),

                    size = Size(
                        w * 0.72f,
                        h * 0.84f
                    ),

                    cornerRadius =
                        CornerRadius(w * 0.07f),

                    style = Stroke(strokeWidth)
                )

                listOf(
                    0.30f,
                    0.49f,
                    0.68f
                ).forEach { y ->

                    drawLine(
                        color = color,

                        start = Offset(
                            w * 0.29f,
                            h * y
                        ),

                        end = Offset(
                            w * 0.71f,
                            h * y
                        ),

                        strokeWidth = strokeWidth
                    )
                }
            }
        }
    }
}


// ======================================================
// PREVIEW TAMBAH TRANSAKSI
// Data contoh hanya digunakan untuk Preview.
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TambahTransaksiScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = FormBlue,
            background = FormBackground,
            surface = FormCard
        )
    ) {

        TambahTransaksiScreen(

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
