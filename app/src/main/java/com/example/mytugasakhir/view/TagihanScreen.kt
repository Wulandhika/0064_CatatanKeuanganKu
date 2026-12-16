package com.example.mytugasakhir.view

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val BLBackground = Color(0xFF070D19)
private val BLNavy = Color(0xFF0B1E3D)
private val BLCard = Color(0xFF12243D)
private val BLBlue = Color(0xFF2563EB)
private val BLCyan = Color(0xFF00BFFF)
private val BLPurple = Color(0xFF8B5CF6)
private val BLGreen = Color(0xFF10B981)
private val BLRed = Color(0xFFEF4444)
private val BLWarning = Color(0xFFFBBF24)
private val BLMuted = Color(0xFFA6B8D0)
private val BLBorder = Color(0xFF344B69)

// ======================================================
// DATA TAMPILAN TAGIHAN
// ======================================================

data class BillUiItem(
    val id: Long,
    val name: String,
    val amount: BigDecimal,
    val dueDate: String,
    val status: String = "belum_lunas",
    val notes: String? = null
) {

    val isPaid: Boolean
        get() = status.equals(
            "lunas",
            ignoreCase = true
        )

    val parsedDueDate: LocalDate?
        get() = runCatching {
            LocalDate.parse(dueDate)
        }.getOrNull()

    fun isOverdue(
        today: LocalDate = LocalDate.now()
    ): Boolean {

        return !isPaid &&
                parsedDueDate?.isBefore(today) == true
    }

    fun statusLabel(
        today: LocalDate = LocalDate.now()
    ): String {

        return when {
            isPaid -> "Lunas"
            isOverdue(today) -> "Terlambat"
            else -> "Belum Lunas"
        }
    }
}

// ======================================================
// FORMAT TANGGAL TAGIHAN
// ======================================================

internal fun formatBillDate(date: String): String {

    return runCatching {

        LocalDate.parse(date).format(
            DateTimeFormatter.ofPattern(
                "d MMMM yyyy",
                Locale("id", "ID")
            )
        )

    }.getOrDefault("Tanggal tidak valid")
}

// ======================================================
// WARNA STATUS TAGIHAN
// ======================================================

internal fun billStatusColor(
    bill: BillUiItem,
    today: LocalDate = LocalDate.now()
): Color {

    return when {
        bill.isPaid -> BLGreen
        bill.isOverdue(today) -> BLRed
        else -> BLWarning
    }
}

// ======================================================
// HALAMAN DAFTAR TAGIHAN
// ======================================================

@Composable
fun TagihanScreen(
    bills: List<BillUiItem> = emptyList(),
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    isUpdatingStatus: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    today: LocalDate = LocalDate.now(),
    onBackClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onDetailClick: (Long) -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onStatusChange: (Long, String) -> Unit = { _, _ -> },
    onRetry: () -> Unit = {}
) {

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedFilter by rememberSaveable {
        mutableStateOf("all")
    }

    var deleteBill by remember {
        mutableStateOf<BillUiItem?>(null)
    }

    var paymentBill by remember {
        mutableStateOf<BillUiItem?>(null)
    }

    var localMessage by remember {
        mutableStateOf<String?>(null)
    }

    val isBusy = isDeleting || isUpdatingStatus

    // ==================================================
    // PENCARIAN DAN FILTER
    // ==================================================

    val filteredBills = remember(
        bills,
        searchQuery,
        selectedFilter,
        today
    ) {

        bills.filter { bill ->

            val matchesSearch = bill.name.contains(
                searchQuery.trim(),
                ignoreCase = true
            )

            val matchesFilter = when (selectedFilter) {

                "unpaid" -> !bill.isPaid

                "paid" -> bill.isPaid

                "overdue" -> bill.isOverdue(today)

                else -> true
            }

            matchesSearch && matchesFilter

        }.sortedWith(
            compareBy<BillUiItem> { it.isPaid }
                .thenBy {
                    it.parsedDueDate ?: LocalDate.MAX
                }
                .thenBy { it.id }
        )
    }

    // ==================================================
    // RINGKASAN TAGIHAN
    // ==================================================

    val totalUnpaid = remember(bills) {

        bills.filter { !it.isPaid }
            .fold(BigDecimal.ZERO) { total, bill ->
                total.add(bill.amount)
            }
    }

    val unpaidCount = bills.count {
        !it.isPaid
    }

    val paidCount = bills.count {
        it.isPaid
    }

    val overdueCount = bills.count {
        it.isOverdue(today)
    }

    // ==================================================
    // KONFIRMASI HAPUS TAGIHAN
    // ==================================================

    deleteBill?.let { bill ->

        AlertDialog(
            onDismissRequest = {
                deleteBill = null
            },
            containerColor = BLCard,
            title = {
                Text(
                    "Hapus Tagihan?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text =
                        "Tagihan ${bill.name} akan dihapus. " +
                                "Penghapusan tidak memengaruhi " +
                                "transaksi maupun saldo keuanganmu.",
                    color = BLMuted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {

                Button(
                    enabled = !isBusy,

                    onClick = {

                        deleteBill = null

                        if (backendReady) {

                            localMessage = null
                            onDeleteClick(bill.id)

                        } else {

                            localMessage =
                                "Server belum terhubung. " +
                                        "Tagihan belum dapat dihapus."
                        }
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = BLRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        deleteBill = null
                    }
                ) {
                    Text("Batal", color = BLCyan)
                }
            }
        )
    }

    // ==================================================
    // KONFIRMASI PERUBAHAN STATUS
    // ==================================================

    paymentBill?.let { bill ->

        val newStatus = if (bill.isPaid) {
            "belum_lunas"
        } else {
            "lunas"
        }

        AlertDialog(
            onDismissRequest = {
                paymentBill = null
            },
            containerColor = BLCard,

            title = {

                Text(
                    text = if (bill.isPaid) {
                        "Tandai Belum Lunas?"
                    } else {
                        "Tandai Lunas?"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text = bill.name,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = savingsRupiah(bill.amount),
                        color = BLCyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text =
                            "Perubahan status hanya mengubah " +
                                    "catatan tagihan dan tidak otomatis " +
                                    "membuat transaksi pengeluaran.",
                        color = BLMuted,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
            },

            confirmButton = {

                Button(
                    enabled = !isBusy,

                    onClick = {

                        paymentBill = null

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
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (bill.isPaid) {
                            BLBlue
                        } else {
                            BLGreen
                        },
                        contentColor = Color.White
                    )
                ) {

                    Text(
                        if (bill.isPaid) {
                            "Belum Lunas"
                        } else {
                            "Tandai Lunas"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        paymentBill = null
                    }
                ) {

                    Text("Batal", color = BLCyan)
                }
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = BLBackground,

        topBar = {

            CategoryPageHeader(
                title = "Tagihan Saya",
                enabled = !isBusy,
                onBackClick = onBackClick
            )
        },

        floatingActionButton = {

            if (!isLoading && !isBusy) {

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    BLCyan,
                                    BLBlue,
                                    BLPurple
                                )
                            )
                        )
                        .clickable(onClick = onAddClick)
                        .semantics {
                            contentDescription =
                                "Tambah tagihan"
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

        when {

            // LOADING DATA

            isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = BLCyan
                    )
                }
            }

            // ERROR PENGAMBILAN DATA

            errorMessage != null && bills.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {

                    BillStatusContent(
                        title = "Gagal memuat tagihan",
                        message = errorMessage,
                        buttonText = "Coba Lagi",
                        onButtonClick = onRetry
                    )
                }
            }

            // DATA BERHASIL DIMUAT

            else -> {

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

                    item {

                        BillSummaryCard(
                            totalUnpaid = totalUnpaid,
                            unpaidCount = unpaidCount,
                            paidCount = paidCount,
                            overdueCount = overdueCount
                        )
                    }

                    // PERINGATAN KETERLAMBATAN

                    if (overdueCount > 0) {

                        item {

                            Text(
                                text =
                                    "$overdueCount tagihan " +
                                            "melewati tanggal jatuh tempo.",

                                color = BLRed,
                                fontSize = 12.sp,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(12.dp)
                                    )
                                    .background(
                                        BLRed.copy(alpha = 0.08f)
                                    )
                                    .padding(13.dp)
                            )
                        }
                    }

                    // KOLOM PENCARIAN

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
                                    "Cari tagihan...",
                                    color = BLMuted,
                                    fontSize = 13.sp
                                )
                            },

                            leadingIcon = {

                                FinanceIcon(
                                    type = "search",
                                    color = BLCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            },

                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = BLCard,
                                unfocusedContainerColor = BLCard,
                                focusedBorderColor = BLCyan,
                                unfocusedBorderColor = BLBorder,
                                cursorColor = BLCyan
                            )
                        )
                    }

                    // FILTER STATUS

                    item {

                        BillFilterTabs(
                            selected = selectedFilter,

                            onSelected = {
                                selectedFilter = it
                            }
                        )
                    }

                    if (isBusy) {

                        item {

                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = BLCyan,
                                trackColor = BLCard
                            )
                        }
                    }

                    // PESAN ERROR

                    val message = localMessage ?: errorMessage

                    if (message != null) {

                        item {

                            Text(
                                text = message,
                                color = Color(0xFFFF7474),
                                fontSize = 12.sp,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(12.dp)
                                    )
                                    .background(
                                        BLRed.copy(alpha = 0.08f)
                                    )
                                    .padding(13.dp)
                            )
                        }
                    }

                    // JUDUL DAFTAR

                    item {

                        Row(
                            modifier = Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "Daftar Tagihan",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text =
                                    "${filteredBills.size} tagihan",
                                color = BLMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // KONDISI DATA KOSONG

                    if (filteredBills.isEmpty()) {

                        item {

                            BillEmptyState(
                                isSearching =
                                    searchQuery.isNotBlank() ||
                                            selectedFilter != "all",

                                enabled = !isBusy,

                                onAddClick = onAddClick
                            )
                        }
                    }

                    // DAFTAR TAGIHAN

                    items(
                        items = filteredBills,
                        key = { it.id }
                    ) { bill ->

                        BillListCard(
                            bill = bill,
                            today = today,
                            enabled = !isBusy,

                            onDetailClick = {
                                onDetailClick(bill.id)
                            },

                            onEditClick = {
                                onEditClick(bill.id)
                            },

                            onStatusClick = {
                                paymentBill = bill
                            },

                            onDeleteClick = {
                                deleteBill = bill
                            }
                        )
                    }
                }
            }
        }
    }
}

// ======================================================
// KARTU RINGKASAN TAGIHAN
// ======================================================

@Composable
private fun BillSummaryCard(
    totalUnpaid: BigDecimal,
    unpaidCount: Int,
    paidCount: Int,
    overdueCount: Int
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
                        BLNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                1.dp,
                BLCyan.copy(alpha = 0.35f),
                shape
            )
            .padding(20.dp)
    ) {

        Text(
            text = "Total Tagihan Belum Lunas",
            color = BLMuted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = savingsRupiah(totalUnpaid),
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        HorizontalDivider(color = BLBorder)

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            BillSummaryValue(
                label = "Belum Lunas",
                value = unpaidCount,
                color = BLWarning,
                modifier = Modifier.weight(1f)
            )

            BillSummaryValue(
                label = "Lunas",
                value = paidCount,
                color = BLGreen,
                modifier = Modifier.weight(1f)
            )

            BillSummaryValue(
                label = "Terlambat",
                value = overdueCount,
                color = BLRed,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text =
                "Tagihan terlambat termasuk dalam belum lunas.",
            color = BLMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun BillSummaryValue(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier,

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = value.toString(),
            color = color,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = label,
            color = BLMuted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}

// ======================================================
// FILTER STATUS TAGIHAN
// ======================================================

@Composable
private fun BillFilterTabs(
    selected: String,
    onSelected: (String) -> Unit
) {

    val options = listOf(
        "all" to "Semua",
        "unpaid" to "Belum Lunas",
        "paid" to "Lunas",
        "overdue" to "Terlambat"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(BLCard)
            .padding(3.dp)
    ) {

        options.forEach { (value, label) ->

            val active = selected == value

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (active) {

                                listOf(
                                    BLBlue,
                                    BLPurple
                                )

                            } else {

                                listOf(
                                    Color.Transparent,
                                    Color.Transparent
                                )
                            }
                        )
                    )
                    .clickable {
                        onSelected(value)
                    }
                    .heightIn(min = 42.dp)
                    .padding(horizontal = 3.dp),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = label,

                    color = if (active) {
                        Color.White
                    } else {
                        BLMuted
                    },

                    fontSize = 10.sp,

                    fontWeight = FontWeight.Medium,

                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ======================================================
// KARTU DAFTAR TAGIHAN
// ======================================================

@Composable
private fun BillListCard(
    bill: BillUiItem,
    today: LocalDate,
    enabled: Boolean,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onStatusClick: () -> Unit,
    onDeleteClick: () -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val accent = billStatusColor(
        bill,
        today
    )

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BLCard)
            .border(1.dp, BLBorder, shape)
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

            BillIconBox(
                accent = accent,
                modifier = Modifier.size(50.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = bill.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = savingsRupiah(bill.amount),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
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
                        color = BLMuted,
                        fontSize = 25.sp
                    )
                }

                DropdownMenu(
                    expanded = expanded && enabled,

                    onDismissRequest = {
                        expanded = false
                    }
                ) {

                    DropdownMenuItem(
                        text = {
                            Text("Lihat Detail")
                        },
                        onClick = {
                            expanded = false
                            onDetailClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Ubah Tagihan")
                        },
                        onClick = {
                            expanded = false
                            onEditClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {

                            Text(
                                text = if (bill.isPaid) {
                                    "Tandai Belum Lunas"
                                } else {
                                    "Tandai Lunas"
                                },
                                color = if (bill.isPaid) {
                                    BLWarning
                                } else {
                                    BLGreen
                                }
                            )
                        },

                        onClick = {
                            expanded = false
                            onStatusClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Hapus", color = BLRed)
                        },
                        onClick = {
                            expanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        HorizontalDivider(color = BLBorder)

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Jatuh Tempo",
                    color = BLMuted,
                    fontSize = 10.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = formatBillDate(bill.dueDate),
                    color = if (bill.isOverdue(today)) {
                        BLRed
                    } else {
                        Color.White
                    },
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            BillStatusLabel(
                bill = bill,
                today = today
            )
        }
    }
}

// ======================================================
// IKON TAGIHAN REUSABLE
// ======================================================

@Composable
internal fun BillIconBox(
    accent: Color = BLCyan,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                accent.copy(alpha = 0.12f)
            ),

        contentAlignment = Alignment.Center
    ) {

        PlanMenuIcon(
            type = "bill",
            color = accent,
            modifier = Modifier.fillMaxSize(0.55f)
        )
    }
}

// ======================================================
// LABEL STATUS REUSABLE
// ======================================================

@Composable
internal fun BillStatusLabel(
    bill: BillUiItem,
    today: LocalDate = LocalDate.now()
) {

    val accent = billStatusColor(
        bill,
        today
    )

    Text(
        text = bill.statusLabel(today),
        color = accent,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,

        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                accent.copy(alpha = 0.12f)
            )
            .padding(
                horizontal = 10.dp,
                vertical = 6.dp
            )
    )
}

// ======================================================
// KONDISI DATA KOSONG
// ======================================================

@Composable
private fun BillEmptyState(
    isSearching: Boolean,
    enabled: Boolean,
    onAddClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 30.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        BillIconBox(
            modifier = Modifier.size(85.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = if (isSearching) {
                "Tagihan tidak ditemukan"
            } else {
                "Belum ada tagihan"
            },
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (isSearching) {
                "Coba gunakan kata kunci atau filter lain."
            } else {
                "Catat tagihanmu agar tidak melewatkan jatuh tempo."
            },
            color = BLMuted,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        if (!isSearching && enabled) {

            Spacer(Modifier.height(22.dp))

            PremiumGradientButton(
                text = "Tambah Tagihan",
                isLoading = false,
                onClick = onAddClick
            )
        }
    }
}

// ======================================================
// STATUS LOADING DAN ERROR REUSABLE
// ======================================================

@Composable
internal fun BillStatusContent(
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
                color = BLCyan
            )

        } else {

            BillIconBox(
                modifier = Modifier.size(85.dp)
            )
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
            color = BLMuted,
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
// PREVIEW HALAMAN TAGIHAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TagihanScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BLBlue,
            background = BLBackground,
            surface = BLCard
        )
    ) {

        TagihanScreen(
            today = LocalDate.of(2026, 12, 14),

            bills = listOf(

                BillUiItem(
                    id = 1,
                    name = "Tagihan Listrik",
                    amount = BigDecimal("450000"),
                    dueDate = "2026-12-20",
                    status = "belum_lunas"
                ),

                BillUiItem(
                    id = 2,
                    name = "Internet WiFi",
                    amount = BigDecimal("350000"),
                    dueDate = "2026-12-10",
                    status = "belum_lunas"
                ),

                BillUiItem(
                    id = 3,
                    name = "Tagihan Air",
                    amount = BigDecimal("120000"),
                    dueDate = "2026-12-05",
                    status = "lunas"
                )
            )
        )
    }
}

@Preview(
    showBackground = true,
    name = "Tagihan Kosong"
)
@Composable
private fun EmptyBillPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BLBlue,
            background = BLBackground,
            surface = BLCard
        )
    ) {

        TagihanScreen()
    }
}
