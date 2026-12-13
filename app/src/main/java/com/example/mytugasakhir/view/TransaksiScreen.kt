package com.example.mytugasakhir.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val TxBackground = Color(0xFF070D19)
private val TxNavy = Color(0xFF0B1E3D)
private val TxCard = Color(0xFF12243D)
private val TxBlue = Color(0xFF2563EB)
private val TxCyan = Color(0xFF00BFFF)
private val TxPurple = Color(0xFF8B5CF6)
private val TxIncome = Color(0xFF10B981)
private val TxExpense = Color(0xFFEF4444)
private val TxMuted = Color(0xFFA6B8D0)
private val TxBorder = Color(0xFF344B69)

// ======================================================
// DATA TAMPILAN TRANSAKSI
// ======================================================

data class TransactionUiItem(
    val id: Long,
    val categoryId: Long,
    val categoryName: String,
    val type: String,
    val amount: BigDecimal,
    val date: String,
    val description: String = ""
)

private fun transactionRupiah(
    amount: BigDecimal
): String {
    val formatter = NumberFormat.getNumberInstance(
        Locale("id", "ID")
    ).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }

    return "Rp ${formatter.format(amount)}"
}

private fun transactionDate(
    value: String
): String {

    return runCatching {

        LocalDate.parse(value).format(
            DateTimeFormatter.ofPattern(
                "EEEE, dd MMMM yyyy",
                Locale("id", "ID")
            )
        )

    }.getOrDefault(value)
}

private fun isValidTransactionDate(
    value: String
): Boolean {

    if (value.isBlank()) return true

    return runCatching {
        LocalDate.parse(value)
    }.isSuccess
}

// ======================================================
// HALAMAN DAFTAR TRANSAKSI
// ======================================================

@Composable
fun TransaksiScreen(
    transactions: List<TransactionUiItem> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onDetailClick: (Long) -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onPlanClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedType by rememberSaveable {
        mutableStateOf("all")
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var selectedDate by rememberSaveable {
        mutableStateOf("")
    }

    var showFilter by remember {
        mutableStateOf(false)
    }

    var selectedTransaction by remember {
        mutableStateOf<TransactionUiItem?>(null)
    }

    // ==================================================
    // FILTER DAN PENCARIAN
    // ==================================================

    val filteredTransactions = remember(
        transactions,
        searchQuery,
        selectedType,
        selectedCategory,
        selectedDate
    ) {

        transactions.filter { transaction ->

            val matchesSearch =
                transaction.categoryName.contains(
                    searchQuery.trim(),
                    ignoreCase = true
                ) ||
                        transaction.description.contains(
                            searchQuery.trim(),
                            ignoreCase = true
                        )

            val matchesType =
                selectedType == "all" ||
                        transaction.type.equals(
                            selectedType,
                            ignoreCase = true
                        )

            val matchesCategory =
                selectedCategory == null ||
                        transaction.categoryId == selectedCategory

            val matchesDate =
                selectedDate.isBlank() ||
                        transaction.date == selectedDate

            matchesSearch &&
                    matchesType &&
                    matchesCategory &&
                    matchesDate

        }.sortedByDescending { it.date }
    }

    val groupedTransactions = remember(
        filteredTransactions
    ) {
        filteredTransactions.groupBy { it.date }
    }

    val totalIncome = remember(transactions) {

        transactions.filter {
            it.type.equals(
                "income",
                ignoreCase = true
            )
        }.fold(BigDecimal.ZERO) { total, item ->
            total.add(item.amount)
        }
    }

    val totalExpense = remember(transactions) {

        transactions.filter {
            it.type.equals(
                "expense",
                ignoreCase = true
            )
        }.fold(BigDecimal.ZERO) { total, item ->
            total.add(item.amount)
        }
    }

    val categories = remember(transactions) {

        transactions.distinctBy {
            it.categoryId
        }.sortedBy {
            it.categoryName
        }
    }

    // ==================================================
    // KONFIRMASI HAPUS TRANSAKSI
    // ==================================================

    selectedTransaction?.let { transaction ->

        AlertDialog(
            onDismissRequest = {
                selectedTransaction = null
            },
            containerColor = TxCard,

            title = {
                Text(
                    text = "Hapus Transaksi?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text =
                        "Transaksi ${transaction.categoryName} " +
                                "sebesar ${transactionRupiah(transaction.amount)} " +
                                "akan dihapus.",
                    color = TxMuted
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        selectedTransaction = null
                        onDeleteClick(transaction.id)
                    },
                    enabled = !isLoading
                ) {
                    Text(
                        text = "Hapus",
                        color = TxExpense
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        selectedTransaction = null
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = TxCyan
                    )
                }
            }
        )
    }

    // ==================================================
    // DIALOG FILTER
    // ==================================================

    if (showFilter) {

        TransactionFilterDialog(
            categories = categories,
            selectedCategory = selectedCategory,
            selectedDate = selectedDate,

            onDismiss = {
                showFilter = false
            },

            onApply = { categoryId, date ->

                selectedCategory = categoryId
                selectedDate = date
                showFilter = false
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = TxBackground,

        bottomBar = {

            FinanceBottomBar(
                selectedIndex = 1,
                onHomeClick = onHomeClick,
                onTransactionsClick = {},
                onPlanClick = onPlanClick,
                onProfileClick = onProfileClick
            )
        },

        floatingActionButton = {

            if (!isLoading) {

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(
                            RoundedCornerShape(18.dp)
                        )
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    TxCyan,
                                    TxBlue,
                                    TxPurple
                                )
                            )
                        )
                        .clickable {
                            onAddClick()
                        }
                        .semantics {
                            contentDescription =
                                "Tambah transaksi"
                        },

                    contentAlignment = Alignment.Center
                ) {

                    FinanceIcon(
                        type = "add",
                        color = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
        ) {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // JUDUL HALAMAN

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Transaksi",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        showFilter = true
                    }
                ) {

                    FinanceIcon(
                        type = "filter",
                        color = TxCyan,
                        modifier = Modifier
                            .size(24.dp)
                            .semantics {
                                contentDescription =
                                    "Filter transaksi"
                            }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // KOLOM PENCARIAN

            OutlinedTextField(
                value = searchQuery,

                onValueChange = {
                    searchQuery = it
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                placeholder = {
                    Text(
                        text = "Cari transaksi...",
                        color = TxMuted,
                        fontSize = 13.sp
                    )
                },

                leadingIcon = {
                    FinanceIcon(
                        type = "search",
                        color = TxCyan,
                        modifier = Modifier.size(21.dp)
                    )
                },

                trailingIcon = if (
                    searchQuery.isNotEmpty()
                ) {
                    {
                        TextButton(
                            onClick = {
                                searchQuery = ""
                            }
                        ) {
                            Text(
                                text = "×",
                                color = TxMuted,
                                fontSize = 23.sp
                            )
                        }
                    }
                } else {
                    null
                },

                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),

                shape = RoundedCornerShape(13.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = TxCard,
                    unfocusedContainerColor = TxCard,
                    focusedBorderColor = TxCyan,
                    unfocusedBorderColor = TxBorder,
                    cursorColor = TxCyan
                )
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // FILTER JENIS TRANSAKSI

            TransactionTypeTabs(
                selectedType = selectedType,
                onTypeSelected = {
                    selectedType = it
                }
            )

            if (
                selectedCategory != null ||
                selectedDate.isNotBlank()
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Filter tambahan aktif",
                        color = TxCyan,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        onClick = {
                            selectedCategory = null
                            selectedDate = ""
                        }
                    ) {
                        Text(
                            text = "Reset",
                            color = TxMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // KONDISI LOADING, ERROR DAN DATA

            when {

                isLoading -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = TxCyan
                        )
                    }
                }

                errorMessage != null -> {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Text(
                            text = "Gagal memuat transaksi",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = errorMessage,
                            color = TxMuted,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        PremiumGradientButton(
                            text = "Coba Lagi",
                            isLoading = false,
                            onClick = onRetry
                        )
                    }
                }

                else -> {

                    // RINGKASAN PEMASUKAN DAN PENGELUARAN

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        TransactionSummaryCard(
                            title = "Total Pemasukan",
                            amount = totalIncome,
                            isIncome = true,
                            modifier = Modifier.weight(1f)
                        )

                        TransactionSummaryCard(
                            title = "Total Pengeluaran",
                            amount = totalExpense,
                            isIncome = false,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )

                    Text(
                        text = "Riwayat Transaksi",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    if (filteredTransactions.isEmpty()) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(bottom = 70.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.Center
                        ) {

                            FinanceIcon(
                                type = "transactions",
                                color = TxCyan,
                                modifier = Modifier.size(55.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            Text(
                                text = if (
                                    transactions.isEmpty()
                                ) {
                                    "Belum ada transaksi"
                                } else {
                                    "Transaksi tidak ditemukan"
                                },

                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text = if (
                                    transactions.isEmpty()
                                ) {
                                    "Mulai catat pemasukan dan pengeluaranmu."
                                } else {
                                    "Coba ubah kata kunci atau filter."
                                },

                                color = TxMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                    } else {

                        // LAZYCOLUMN AGAR DAFTAR LEBIH RINGAN

                        LazyColumn(
                            modifier = Modifier.weight(1f),

                            contentPadding = PaddingValues(
                                bottom = 90.dp
                            ),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            groupedTransactions.forEach {
                                    (date, dailyTransactions) ->

                                item(
                                    key = "header_$date"
                                ) {

                                    Text(
                                        text =
                                            transactionDate(date),

                                        color = TxMuted,
                                        fontSize = 12.sp,
                                        fontWeight =
                                            FontWeight.Medium,

                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(
                                                RoundedCornerShape(
                                                    6.dp
                                                )
                                            )
                                            .background(TxNavy)
                                            .padding(10.dp)
                                    )
                                }

                                items(
                                    items = dailyTransactions,
                                    key = { it.id }
                                ) { transaction ->

                                    TransactionListItem(
                                        transaction = transaction,

                                        onClick = {
                                            onDetailClick(
                                                transaction.id
                                            )
                                        },

                                        onEdit = {
                                            onEditClick(
                                                transaction.id
                                            )
                                        },

                                        onDelete = {
                                            selectedTransaction =
                                                transaction
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ======================================================
// FILTER JENIS TRANSAKSI
// ======================================================

@Composable
private fun TransactionTypeTabs(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {

    val options = listOf(
        "all" to "Semua",
        "income" to "Pemasukan",
        "expense" to "Pengeluaran"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(TxCard)
            .border(
                1.dp,
                TxBorder,
                RoundedCornerShape(24.dp)
            )
            .padding(3.dp)
    ) {

        options.forEach { (value, label) ->

            val selected = selectedType == value

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            if (selected) {
                                listOf(
                                    TxCyan,
                                    TxBlue,
                                    TxPurple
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
                        onTypeSelected(value)
                    }
                    .padding(vertical = 10.dp),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = label,
                    color = if (selected) {
                        Color.White
                    } else {
                        TxMuted
                    },
                    fontSize = 11.sp,
                    fontWeight = if (selected) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}

// ======================================================
// KARTU RINGKASAN NOMINAL
// ======================================================

@Composable
private fun TransactionSummaryCard(
    title: String,
    amount: BigDecimal,
    isIncome: Boolean,
    modifier: Modifier = Modifier
) {

    val accent = if (isIncome) {
        TxIncome
    } else {
        TxExpense
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(TxCard)
            .border(
                1.dp,
                TxBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(27.dp)
                    .clip(CircleShape)
                    .background(
                        accent.copy(alpha = 0.14f)
                    ),

                contentAlignment = Alignment.Center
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
            }

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = title,
                color = TxMuted,
                fontSize = 10.sp
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text = transactionRupiah(amount),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ======================================================
// ITEM TRANSAKSI
// ======================================================

@Composable
private fun TransactionListItem(
    transaction: TransactionUiItem,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    var showMenu by remember {
        mutableStateOf(false)
    }

    val isIncome = transaction.type.equals(
        "income",
        ignoreCase = true
    )

    val accent = if (isIncome) {
        TxIncome
    } else {
        TxExpense
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                TxCard.copy(alpha = 0.65f)
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 10.dp,
                vertical = 11.dp
            ),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(43.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    accent.copy(alpha = 0.13f)
                ),

            contentAlignment = Alignment.Center
        ) {

            FinanceIcon(
                type = if (isIncome) {
                    "income"
                } else {
                    "expense"
                },
                color = accent,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(
            modifier = Modifier.width(10.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = transaction.categoryName,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (transaction.description.isNotBlank()) {

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = transaction.description,
                    color = TxMuted,
                    fontSize = 11.sp,
                    maxLines = 2
                )
            }
        }

        Spacer(
            modifier = Modifier.width(5.dp)
        )

        Text(
            text =
                (if (isIncome) "+ " else "- ") +
                        transactionRupiah(transaction.amount),

            color = accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Box {

            IconButton(
                onClick = {
                    showMenu = true
                },
                modifier = Modifier.size(36.dp)
            ) {

                Text(
                    text = "⋮",
                    color = TxMuted,
                    fontSize = 23.sp
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = {
                    showMenu = false
                }
            ) {

                DropdownMenuItem(
                    text = {
                        Text("Lihat Detail")
                    },
                    onClick = {
                        showMenu = false
                        onClick()
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text("Ubah")
                    },
                    onClick = {
                        showMenu = false
                        onEdit()
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Hapus",
                            color = TxExpense
                        )
                    },
                    onClick = {
                        showMenu = false
                        onDelete()
                    }
                )
            }
        }
    }
}

// ======================================================
// DIALOG FILTER KATEGORI DAN TANGGAL
// ======================================================

@Composable
private fun TransactionFilterDialog(
    categories: List<TransactionUiItem>,
    selectedCategory: Long?,
    selectedDate: String,
    onDismiss: () -> Unit,
    onApply: (Long?, String) -> Unit
) {

    var categoryId by remember {
        mutableStateOf(selectedCategory)
    }

    var date by remember {
        mutableStateOf(selectedDate)
    }

    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    val validDate = isValidTransactionDate(
        date.trim()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TxCard,

        title = {
            Text(
                text = "Filter Transaksi",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column {

                Text(
                    text = "Kategori",
                    color = TxMuted,
                    fontSize = 12.sp
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Box {

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            categoryExpanded = true
                        }
                    ) {

                        Text(
                            text = categories.find {
                                it.categoryId == categoryId
                            }?.categoryName
                                ?: "Semua kategori",

                            color = TxCyan
                        )
                    }

                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = {
                            categoryExpanded = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Semua kategori")
                            },
                            onClick = {
                                categoryId = null
                                categoryExpanded = false
                            }
                        )

                        categories.forEach { category ->

                            DropdownMenuItem(
                                text = {
                                    Text(category.categoryName)
                                },
                                onClick = {
                                    categoryId =
                                        category.categoryId

                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                OutlinedTextField(
                    value = date,

                    onValueChange = {
                        date = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    label = {
                        Text("Tanggal")
                    },

                    placeholder = {
                        Text("2026-12-13")
                    },

                    isError = !validDate,

                    supportingText = {

                        Text(
                            text = if (validDate) {
                                "Format YYYY-MM-DD, kosongkan untuk semua tanggal."
                            } else {
                                "Tanggal tidak valid."
                            },
                            fontSize = 10.sp
                        )
                    },

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = TxCyan,
                        unfocusedBorderColor = TxBorder,
                        focusedLabelColor = TxCyan,
                        unfocusedLabelColor = TxMuted
                    )
                )
            }
        },

        confirmButton = {

            TextButton(
                enabled = validDate,
                onClick = {
                    onApply(
                        categoryId,
                        date.trim()
                    )
                }
            ) {

                Text(
                    text = "Terapkan",
                    color = if (validDate) {
                        TxCyan
                    } else {
                        TxMuted
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = {
                    categoryId = null
                    date = ""
                }
            ) {
                Text(
                    text = "Reset",
                    color = TxMuted
                )
            }
        }
    )
}

// ======================================================
// BOTTOM NAVIGATION REUSABLE
// Dapat digunakan halaman lain nantinya.
// ======================================================

@Composable
internal fun FinanceBottomBar(
    selectedIndex: Int,
    onHomeClick: () -> Unit,
    onTransactionsClick: () -> Unit,
    onPlanClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    val labels = listOf(
        "Beranda",
        "Transaksi",
        "Rencana",
        "Profil"
    )

    val icons = listOf(
        "home",
        "transactions",
        "plan",
        "profile"
    )

    val actions = listOf(
        onHomeClick,
        onTransactionsClick,
        onPlanClick,
        onProfileClick
    )

    NavigationBar(
        containerColor = Color(0xFF0A1528),
        tonalElevation = 0.dp
    ) {

        labels.forEachIndexed { index, label ->

            val selected = selectedIndex == index

            NavigationBarItem(
                selected = selected,
                onClick = actions[index],

                icon = {

                    FinanceIcon(
                        type = icons[index],
                        color = if (selected) {
                            TxCyan
                        } else {
                            TxMuted
                        },
                        modifier = Modifier.size(23.dp)
                    )
                },

                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp
                    )
                },

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TxCyan,
                    selectedTextColor = TxCyan,
                    unselectedIconColor = TxMuted,
                    unselectedTextColor = TxMuted,
                    indicatorColor =
                        TxBlue.copy(alpha = 0.17f)
                )
            )
        }
    }
}

// ======================================================
// CUSTOM ICONS REUSABLE
// ======================================================

@Composable
internal fun FinanceIcon(
    type: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()

        fun point(x: Float, y: Float): Offset {
            return Offset(w * x, h * y)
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

            "add" -> {
                line(0.5f, 0.12f, 0.5f, 0.88f)
                line(0.12f, 0.5f, 0.88f, 0.5f)
            }

            "back" -> {
                line(0.82f, 0.5f, 0.18f, 0.5f)
                line(0.18f, 0.5f, 0.48f, 0.18f)
                line(0.18f, 0.5f, 0.48f, 0.82f)
            }

            "chevron" -> {
                line(0.3f, 0.15f, 0.7f, 0.5f)
                line(0.7f, 0.5f, 0.3f, 0.85f)
            }

            "search" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.30f,
                    center = point(0.40f, 0.40f),
                    style = Stroke(stroke)
                )

                line(0.63f, 0.63f, 0.90f, 0.90f)
            }

            "filter" -> {

                line(0.12f, 0.23f, 0.88f, 0.23f)
                line(0.12f, 0.50f, 0.88f, 0.50f)
                line(0.12f, 0.77f, 0.88f, 0.77f)

                drawCircle(
                    color,
                    radius = w * 0.10f,
                    center = point(0.35f, 0.23f)
                )

                drawCircle(
                    color,
                    radius = w * 0.10f,
                    center = point(0.65f, 0.50f)
                )

                drawCircle(
                    color,
                    radius = w * 0.10f,
                    center = point(0.40f, 0.77f)
                )
            }

            "income" -> {

                line(0.5f, 0.85f, 0.5f, 0.15f)
                line(0.5f, 0.15f, 0.2f, 0.45f)
                line(0.5f, 0.15f, 0.8f, 0.45f)
            }

            "expense" -> {

                line(0.5f, 0.15f, 0.5f, 0.85f)
                line(0.5f, 0.85f, 0.2f, 0.55f)
                line(0.5f, 0.85f, 0.8f, 0.55f)
            }

            "home" -> {

                outline(
                    Path().apply {

                        moveTo(w * 0.08f, h * 0.42f)
                        lineTo(w * 0.5f, h * 0.08f)
                        lineTo(w * 0.92f, h * 0.42f)
                        lineTo(w * 0.8f, h * 0.42f)
                        lineTo(w * 0.8f, h * 0.9f)
                        lineTo(w * 0.6f, h * 0.9f)
                        lineTo(w * 0.6f, h * 0.62f)
                        lineTo(w * 0.4f, h * 0.62f)
                        lineTo(w * 0.4f, h * 0.9f)
                        lineTo(w * 0.2f, h * 0.9f)
                        lineTo(w * 0.2f, h * 0.42f)
                        close()
                    }
                )
            }

            "transactions" -> {

                drawRoundRect(
                    color = color,
                    topLeft = point(0.15f, 0.1f),
                    size = Size(w * 0.7f, h * 0.8f),
                    cornerRadius = CornerRadius(
                        w * 0.09f
                    ),
                    style = Stroke(stroke)
                )

                line(0.3f, 0.32f, 0.7f, 0.32f)
                line(0.3f, 0.50f, 0.6f, 0.50f)
                line(0.3f, 0.68f, 0.7f, 0.68f)
            }

            "plan" -> {

                listOf(
                    0.30f,
                    0.55f,
                    0.80f
                ).forEachIndexed { index, bar ->

                    drawRoundRect(
                        color = color,

                        topLeft = Offset(
                            w * (0.12f + index * 0.28f),
                            h * (0.9f - bar)
                        ),

                        size = Size(
                            w * 0.17f,
                            h * bar
                        ),

                        cornerRadius = CornerRadius(
                            w * 0.035f
                        ),

                        style = Stroke(stroke)
                    )
                }
            }

            "profile" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.18f,
                    center = point(0.5f, 0.25f),
                    style = Stroke(stroke)
                )

                outline(
                    Path().apply {

                        moveTo(w * 0.12f, h * 0.9f)

                        cubicTo(
                            w * 0.12f,
                            h * 0.48f,
                            w * 0.88f,
                            h * 0.48f,
                            w * 0.88f,
                            h * 0.9f
                        )

                        close()
                    }
                )
            }
        }
    }
}

// ======================================================
// PREVIEW DATA CONTOH
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TransaksiScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = TxBlue,
            background = TxBackground,
            surface = TxCard
        )
    ) {

        TransaksiScreen(
            transactions = listOf(

                TransactionUiItem(
                    id = 1,
                    categoryId = 1,
                    categoryName = "Makan & Minum",
                    type = "expense",
                    amount = BigDecimal("85000"),
                    date = "2026-12-13",
                    description = "Restoran"
                ),

                TransactionUiItem(
                    id = 2,
                    categoryId = 2,
                    categoryName = "Transportasi",
                    type = "expense",
                    amount = BigDecimal("32000"),
                    date = "2026-12-13",
                    description = "Ojek online"
                ),

                TransactionUiItem(
                    id = 3,
                    categoryId = 3,
                    categoryName = "Gaji",
                    type = "income",
                    amount = BigDecimal("15000000"),
                    date = "2026-12-12",
                    description = "Pemasukan bulanan"
                ),

                TransactionUiItem(
                    id = 4,
                    categoryId = 4,
                    categoryName = "Belanja Bulanan",
                    type = "expense",
                    amount = BigDecimal("356000"),
                    date = "2026-12-12",
                    description = "Supermarket"
                )
            )
        )
    }
}

@Preview(
    showBackground = true,
    name = "Transaksi Kosong"
)
@Composable
private fun EmptyTransactionPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = TxBlue,
            background = TxBackground,
            surface = TxCard
        )
    ) {
        TransaksiScreen()
    }
}
