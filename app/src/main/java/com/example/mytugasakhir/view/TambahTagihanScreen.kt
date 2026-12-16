package com.example.mytugasakhir.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneOffset

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val BTFBackground = Color(0xFF070D19)
private val BTFNavy = Color(0xFF0B1E3D)
private val BTFCard = Color(0xFF12243D)
private val BTFBlue = Color(0xFF2563EB)
private val BTFCyan = Color(0xFF00BFFF)
private val BTFPurple = Color(0xFF8B5CF6)
private val BTFGreen = Color(0xFF10B981)
private val BTFWarning = Color(0xFFFBBF24)
private val BTFMuted = Color(0xFFA6B8D0)
private val BTFBorder = Color(0xFF344B69)
private val BTFError = Color(0xFFFF7474)

// ======================================================
// DATA FORM TAGIHAN
// ======================================================

data class BillFormData(
    val name: String,
    val amount: BigDecimal,
    val dueDate: String,
    val status: String = "belum_lunas",
    val notes: String? = null
)

// ======================================================
// HALAMAN TAMBAH TAGIHAN
// ======================================================

@Composable
fun TambahTagihanScreen(
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (BillFormData) -> Unit = {}
) {

    BillFormScreen(
        title = "Tambah Tagihan",
        isSaving = isSaving,
        backendReady = backendReady,
        errorMessage = errorMessage,
        onBackClick = onBackClick,
        onSaveClick = onSaveClick
    )
}

// ======================================================
// FORM REUSABLE TAMBAH DAN EDIT TAGIHAN
// ======================================================

@Composable
internal fun BillFormScreen(
    title: String,
    initialBill: BillUiItem? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (BillFormData) -> Unit = {}
) {

    val billKey = initialBill?.id

    val isEditing = initialBill != null

    var name by rememberSaveable(billKey) {
        mutableStateOf(
            initialBill?.name ?: ""
        )
    }

    var amount by rememberSaveable(billKey) {
        mutableStateOf(
            initialBill?.amount
                ?.stripTrailingZeros()
                ?.toPlainString()
                ?.replace('.', ',')
                ?: ""
        )
    }

    var dueDate by rememberSaveable(billKey) {
        mutableStateOf(
            initialBill?.dueDate
                ?: LocalDate.now().toString()
        )
    }

    var notes by rememberSaveable(billKey) { mutableStateOf(initialBill?.notes.orEmpty()) }

    var status by rememberSaveable(billKey) {
        mutableStateOf(
            if (initialBill?.isPaid == true) {
                "lunas"
            } else {
                "belum_lunas"
            }
        )
    }

    var nameError by remember(billKey) {
        mutableStateOf<String?>(null)
    }

    var amountError by remember(billKey) {
        mutableStateOf<String?>(null)
    }

    var dateError by remember(billKey) {
        mutableStateOf<String?>(null)
    }

    var localMessage by remember(billKey) {
        mutableStateOf<String?>(null)
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current

    val formEnabled = !isLoading && !isSaving

    // ==================================================
    // VALIDASI DAN SIMPAN TAGIHAN
    // ==================================================

    fun submitBill() {

        if (!formEnabled) return

        focusManager.clearFocus()

        localMessage = null

        val cleanName = name.trim()
            .replace(Regex("\\s+"), " ")

        val parsedAmount = parseBillAmount(amount)

        val parsedDate = runCatching {
            LocalDate.parse(dueDate)
        }.getOrNull()

        nameError = when {

            cleanName.isBlank() ->
                "Nama tagihan wajib diisi."

            else -> null
        }

        amountError = when {

            amount.isBlank() ->
                "Nominal tagihan wajib diisi."

            parsedAmount == null ->
                "Masukkan nominal yang valid."

            parsedAmount.signum() <= 0 ->
                "Nominal tagihan harus lebih dari Rp 0."

            else -> null
        }

        dateError = when {

            parsedDate == null ->
                "Tanggal jatuh tempo tidak valid."

            else -> null
        }

        if (
            nameError != null ||
            amountError != null ||
            dateError != null
        ) {
            return
        }

        val finalAmount = parsedAmount ?: return

        val finalDate = parsedDate ?: return

        // TAGIHAN BARU SELALU BELUM LUNAS

        val finalStatus = if (isEditing) {

            status

        } else {

            "belum_lunas"
        }

        if (
            finalStatus != "lunas" &&
            finalStatus != "belum_lunas"
        ) {

            localMessage = "Status tagihan tidak valid."

            return
        }

        // SERVER BELUM TERHUBUNG

        if (!backendReady) {

            localMessage =
                "Server belum terhubung. " +
                        "Tagihan belum dapat disimpan."

            return
        }

        // KIRIM DATA KE VIEWMODEL

        onSaveClick(
            BillFormData(
                name = cleanName,
                amount = finalAmount,
                dueDate = finalDate.toString(),
                status = finalStatus,
                notes = notes.trim().takeIf { it.isNotEmpty() }
            )
        )
    }

    // ==================================================
    // KALENDER JATUH TEMPO
    // ==================================================

    if (showDatePicker) {

        BillDueDatePicker(
            selectedDate = dueDate,

            onDismiss = {
                showDatePicker = false
            },

            onDateSelected = { date ->

                dueDate = date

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
        containerColor = BTFBackground,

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
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 22.dp,
                    vertical = 18.dp
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            // ==========================================
            // IKON TAGIHAN
            // ==========================================

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF153B70),
                                BTFNavy,
                                BTFCard
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                BTFCyan,
                                BTFBlue,
                                BTFPurple
                            )
                        ),
                        shape = RoundedCornerShape(23.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                PlanMenuIcon(
                    type = "bill",
                    color = BTFCyan,
                    modifier = Modifier.size(47.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = if (isEditing) {
                    "Perbarui Tagihanmu"
                } else {
                    "Catat Tagihanmu"
                },
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text =
                    "Kelola tagihan dan jangan lewatkan " +
                            "tanggal jatuh tempo.",
                color = BTFMuted,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            if (isLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = BTFCyan,
                    trackColor = BTFCard
                )

                Spacer(Modifier.height(18.dp))
            }

            // ==========================================
            // NAMA TAGIHAN
            // ==========================================

            BillFormField(
                label = "Nama Tagihan",

                value = name,

                placeholder = "Contoh: Tagihan Listrik",

                enabled = formEnabled,

                error = nameError,

                onValueChange = {

                    name = it

                    nameError = null

                    localMessage = null
                }
            )

            Spacer(Modifier.height(20.dp))

            // ==========================================
            // NOMINAL TAGIHAN
            // ==========================================

            BillFormField(
                label = "Nominal Tagihan",

                value = amount,

                placeholder = "0",

                isMoney = true,

                enabled = formEnabled,

                error = amountError,

                onValueChange = { value ->

                    if (isBillAmountInput(value)) {

                        amount = value

                        amountError = null

                        localMessage = null
                    }
                }
            )

            Text(
                text = "Masukkan nominal tanpa pemisah ribuan.",

                color = BTFMuted,

                fontSize = 10.sp,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = 7.dp)
            )

            Spacer(Modifier.height(20.dp))

            // ==========================================
            // TANGGAL JATUH TEMPO
            // ==========================================

            BillDateField(
                date = dueDate,

                enabled = formEnabled,

                error = dateError,

                onClick = {

                    focusManager.clearFocus()

                    showDatePicker = true
                }
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 255) notes = it },
                label = { Text("Catatan (Opsional)") },
                enabled = formEnabled,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )
            Spacer(Modifier.height(20.dp))

            // ==========================================
            // STATUS TAGIHAN
            // ==========================================

            BillFormStatusField(
                status = status,

                enabled = formEnabled && isEditing,

                onStatusChanged = { newStatus ->

                    status = newStatus

                    localMessage = null
                }
            )

            if (!isEditing) {

                Text(
                    text =
                        "Tagihan baru dimulai dengan status " +
                                "Belum Lunas.",

                    color = BTFMuted,

                    fontSize = 11.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, top = 7.dp)
                )
            }

            // ==========================================
            // PERINGATAN JATUH TEMPO
            // ==========================================

            val selectedDate = runCatching {

                LocalDate.parse(dueDate)

            }.getOrNull()

            if (
                status == "belum_lunas" &&
                selectedDate?.isBefore(
                    LocalDate.now()
                ) == true
            ) {

                Spacer(Modifier.height(16.dp))

                Text(
                    text =
                        "Tanggal jatuh tempo telah terlewati. " +
                                "Tagihan akan ditampilkan sebagai Terlambat.",

                    color = BTFWarning,

                    fontSize = 12.sp,

                    lineHeight = 19.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            BTFWarning.copy(alpha = 0.08f)
                        )
                        .padding(13.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            // ==========================================
            // INFORMASI STATUS TAGIHAN
            // ==========================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(BTFNavy)
                    .border(
                        width = 1.dp,
                        color = BTFCyan.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(13.dp)
                    )
                    .padding(14.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "ⓘ",
                    color = BTFCyan,
                    fontSize = 24.sp
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text =
                        "Perubahan status menjadi Lunas tidak " +
                                "otomatis membuat transaksi pengeluaran " +
                                "atau mengurangi saldo keuanganmu.",

                    color = BTFMuted,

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

                    color = BTFError,

                    fontSize = 12.sp,

                    lineHeight = 19.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            BTFError.copy(alpha = 0.08f)
                        )
                        .padding(13.dp)
                )
            }

            Spacer(Modifier.height(30.dp))

            // ==========================================
            // TOMBOL SIMPAN
            // ==========================================

            PremiumGradientButton(
                text = if (isEditing) {
                    "Simpan Perubahan"
                } else {
                    "Simpan Tagihan"
                },

                isLoading = isSaving || isLoading,

                onClick = {
                    submitBill()
                }
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ======================================================
// INPUT FIELD REUSABLE
// ======================================================

@Composable
private fun BillFormField(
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
            color = BTFMuted,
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
                    color = BTFMuted,
                    fontSize = 13.sp
                )
            },

            leadingIcon = {

                if (isMoney) {

                    Text(
                        text = "Rp",
                        color = BTFCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                } else {

                    PlanMenuIcon(
                        type = "bill",
                        color = BTFCyan,
                        modifier = Modifier.size(23.dp)
                    )
                }
            },

            keyboardOptions = if (isMoney) {

                KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )

            } else {

                KeyboardOptions(
                    capitalization =
                        KeyboardCapitalization.Sentences
                )
            },

            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                disabledTextColor = BTFMuted,
                errorTextColor = Color.White,

                focusedContainerColor = BTFCard,
                unfocusedContainerColor = BTFCard,
                disabledContainerColor = BTFCard,
                errorContainerColor = BTFCard,

                focusedBorderColor = BTFCyan,
                unfocusedBorderColor = BTFBorder,
                disabledBorderColor = BTFBorder,
                errorBorderColor = BTFError,

                cursorColor = BTFCyan
            )
        )

        if (error != null) {

            Text(
                text = error,
                color = BTFError,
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
// FIELD TANGGAL JATUH TEMPO
// ======================================================

@Composable
private fun BillDateField(
    date: String,
    enabled: Boolean,
    error: String?,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Tanggal Jatuh Tempo",
            color = BTFMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = onClick,

            enabled = enabled,

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp),

            shape = RoundedCornerShape(13.dp),

            border = BorderStroke(
                1.dp,
                if (error != null) {
                    BTFError
                } else {
                    BTFBorder
                }
            ),

            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = BTFCard,
                contentColor = Color.White,
                disabledContainerColor = BTFCard
            )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "▦",
                    color = BTFCyan,
                    fontSize = 25.sp
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = formatBillDate(date),

                    color = Color.White,

                    fontSize = 14.sp,

                    modifier = Modifier.weight(1f)
                )

                FinanceIcon(
                    type = "chevron",
                    color = BTFCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (error != null) {

            Text(
                text = error,
                color = BTFError,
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
// KALENDER PEMILIHAN TANGGAL
// ======================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillDueDatePicker(
    selectedDate: String,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {

    val initialDate = runCatching {

        LocalDate.parse(selectedDate)

    }.getOrDefault(
        LocalDate.now()
    )

    val initialMillis = initialDate
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BTFCyan,
            onPrimary = BTFBackground,
            surface = BTFCard,
            onSurface = Color.White,
            onSurfaceVariant = BTFMuted
        )
    ) {

        DatePickerDialog(
            onDismissRequest = onDismiss,

            confirmButton = {

                TextButton(
                    enabled =
                        datePickerState.selectedDateMillis != null,

                    onClick = {

                        val selectedMillis =
                            datePickerState.selectedDateMillis

                        if (selectedMillis != null) {

                            val date = Instant
                                .ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()

                            onDateSelected(
                                date.toString()
                            )
                        }
                    }
                ) {

                    Text(
                        text = "Pilih",
                        color = BTFCyan
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = onDismiss
                ) {

                    Text(
                        text = "Batal",
                        color = BTFMuted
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
// FIELD STATUS TAGIHAN
// ======================================================

@Composable
private fun BillFormStatusField(
    status: String,
    enabled: Boolean,
    onStatusChanged: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val isPaid = status == "lunas"

    val accent = if (isPaid) {
        BTFGreen
    } else {
        BTFWarning
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Status Tagihan",
            color = BTFMuted,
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

                border = BorderStroke(
                    1.dp,
                    BTFBorder
                ),

                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BTFCard,
                    disabledContainerColor = BTFCard,
                    contentColor = Color.White
                )
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accent)
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = if (isPaid) {
                            "Lunas"
                        } else {
                            "Belum Lunas"
                        },

                        color = accent,

                        fontSize = 14.sp,

                        fontWeight = FontWeight.Medium,

                        modifier = Modifier.weight(1f)
                    )

                    if (enabled) {

                        FinanceIcon(
                            type = "chevron",
                            color = BTFCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = expanded && enabled,

                onDismissRequest = {
                    expanded = false
                }
            ) {

                DropdownMenuItem(
                    text = {

                        Text(
                            text = "Belum Lunas",
                            color = BTFWarning
                        )
                    },

                    onClick = {

                        expanded = false

                        onStatusChanged("belum_lunas")
                    }
                )

                DropdownMenuItem(
                    text = {

                        Text(
                            text = "Lunas",
                            color = BTFGreen
                        )
                    },

                    onClick = {

                        expanded = false

                        onStatusChanged("lunas")
                    }
                )
            }
        }
    }
}

// ======================================================
// VALIDASI FORMAT NOMINAL
// ======================================================

private fun isBillAmountInput(
    value: String
): Boolean {

    return Regex(
        """[0-9]*([.,][0-9]{0,2})?"""
    ).matches(value)
}

private fun parseBillAmount(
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
// PREVIEW TAMBAH TAGIHAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TambahTagihanPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BTFBlue,
            background = BTFBackground,
            surface = BTFCard
        )
    ) {

        TambahTagihanScreen()
    }
}
