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
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val CatBackground = Color(0xFF070D19)
private val CatNavy = Color(0xFF0B1E3D)
private val CatCard = Color(0xFF12243D)
private val CatBlue = Color(0xFF2563EB)
private val CatCyan = Color(0xFF00BFFF)
private val CatPurple = Color(0xFF8B5CF6)
private val CatIncome = Color(0xFF10B981)
private val CatExpense = Color(0xFFEF4444)
private val CatMuted = Color(0xFFA6B8D0)
private val CatBorder = Color(0xFF344B69)
private val CatError = Color(0xFFFF7474)


// ======================================================
// DATA TAMPILAN KATEGORI
// Nantinya dipetakan dari model dan REST API.
// ======================================================

data class CategoryUiItem(
    val id: Long,
    val name: String,
    val type: String,
    val isUsed: Boolean = false
)


// ======================================================
// HALAMAN UTAMA KATEGORI
// ======================================================

@Composable
fun KategoriScreen(
    categories: List<CategoryUiItem> = emptyList(),
    isLoading: Boolean = false,
    isDeleting: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onDetailClick: (Long) -> Unit = {},
    onEditClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onRetry: () -> Unit = {}
) {

    // STATE PENCARIAN DAN FILTER

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedType by rememberSaveable {
        mutableStateOf("all")
    }

    var deleteCategory by remember {
        mutableStateOf<CategoryUiItem?>(null)
    }

    var localMessage by remember {
        mutableStateOf<String?>(null)
    }


    // ==================================================
    // PENCARIAN DAN FILTER KATEGORI
    // ==================================================

    val filteredCategories = remember(
        categories,
        searchQuery,
        selectedType
    ) {

        categories.filter { category ->

            val matchesSearch =
                category.name.contains(
                    searchQuery.trim(),
                    ignoreCase = true
                )

            val matchesType =
                selectedType == "all" ||
                        category.type.equals(
                            selectedType,
                            ignoreCase = true
                        )

            matchesSearch && matchesType

        }.sortedBy {
            it.name.lowercase(Locale.ROOT)
        }
    }


    // ==================================================
    // MENGHITUNG RINGKASAN KATEGORI
    // ==================================================

    val totalIncome = categories.count {

        it.type.equals(
            "income",
            ignoreCase = true
        )
    }

    val totalExpense = categories.count {

        it.type.equals(
            "expense",
            ignoreCase = true
        )
    }


    // ==================================================
    // DIALOG KONFIRMASI HAPUS
    // ==================================================

    deleteCategory?.let { category ->

        CategoryDeleteDialog(
            category = category,

            onDismiss = {
                deleteCategory = null
            },

            onConfirm = {

                deleteCategory = null

                when {

                    isDeleting -> Unit

                    category.isUsed -> {

                        localMessage =
                            "Kategori masih digunakan oleh " +
                                    "transaksi atau anggaran."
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
            }
        )
    }


    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(

        containerColor = CatBackground,

        topBar = {

            CategoryHeader(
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
                                colors = listOf(
                                    CatCyan,
                                    CatBlue,
                                    CatPurple
                                )
                            )
                        )
                        .clickable {
                            onAddClick()
                        }
                        .semantics {
                            contentDescription =
                                "Tambah kategori"
                        },

                    contentAlignment =
                        Alignment.Center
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

        when {

            // ==========================================
            // KONDISI LOADING
            // ==========================================

            isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = CatCyan
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        Text(
                            text = "Memuat kategori...",
                            color = CatMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }


            // ==========================================
            // KONDISI ERROR PENGAMBILAN DATA
            // ==========================================

            errorMessage != null &&
                    categories.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.Center
                ) {

                    PlanMenuIcon(
                        type = "category",
                        color = CatCyan,
                        modifier = Modifier.size(60.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Text(
                        text = "Gagal memuat kategori",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = errorMessage,
                        color = CatMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    PremiumGradientButton(
                        text = "Coba Lagi",
                        isLoading = false,
                        onClick = onRetry
                    )
                }
            }


            // ==========================================
            // DATA KATEGORI
            // ==========================================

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
                        Arrangement.spacedBy(12.dp)
                ) {

                    // RINGKASAN KATEGORI

                    item {

                        CategorySummaryCard(
                            total = categories.size,

                            income = totalIncome,

                            expense = totalExpense
                        )
                    }


                    // KOLOM PENCARIAN

                    item {

                        CategorySearchField(
                            value = searchQuery,

                            onValueChange = {
                                searchQuery = it
                            }
                        )
                    }


                    // FILTER JENIS

                    item {

                        CategoryTypeFilter(
                            selectedType = selectedType,

                            onSelected = {
                                selectedType = it
                            }
                        )
                    }


                    // PESAN ERROR OPERASI

                    val displayedMessage =
                        localMessage ?: errorMessage

                    if (displayedMessage != null) {

                        item {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
                                        CatError.copy(
                                            alpha = 0.08f
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        CatError.copy(
                                            alpha = 0.3f
                                        ),
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .padding(12.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = displayedMessage,
                                    color = CatError,
                                    fontSize = 12.sp,

                                    modifier =
                                        Modifier.weight(1f)
                                )

                                if (
                                    localMessage != null
                                ) {

                                    TextButton(
                                        onClick = {
                                            localMessage = null
                                        }
                                    ) {

                                        Text(
                                            text = "Tutup",
                                            color = CatCyan
                                        )
                                    }
                                }
                            }
                        }
                    }


                    // INDIKATOR HAPUS

                    if (isDeleting) {

                        item {

                            LinearProgressIndicator(
                                modifier =
                                    Modifier.fillMaxWidth(),

                                color = CatCyan,

                                trackColor = CatCard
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
                                text = "Kategori Pribadi",

                                color = Color.White,

                                fontSize = 17.sp,

                                fontWeight = FontWeight.Bold,

                                modifier =
                                    Modifier.weight(1f)
                            )

                            Text(
                                text =
                                    "${filteredCategories.size} kategori",

                                color = CatMuted,

                                fontSize = 11.sp
                            )
                        }
                    }


                    // DATA KOSONG

                    if (filteredCategories.isEmpty()) {

                        item {

                            CategoryEmptyState(
                                isSearching =
                                    searchQuery.isNotBlank() ||
                                            selectedType != "all",

                                onAddClick = onAddClick
                            )
                        }
                    }


                    // DAFTAR KATEGORI

                    items(
                        items = filteredCategories,

                        key = { it.id }
                    ) { category ->

                        CategoryListItem(
                            category = category,

                            enabled = !isDeleting,

                            onDetailClick = {

                                onDetailClick(category.id)
                            },

                            onEditClick = {

                                onEditClick(category.id)
                            },

                            onDeleteClick = {

                                if (category.isUsed) {

                                    localMessage =
                                        "Kategori ${category.name} " +
                                                "masih digunakan oleh " +
                                                "transaksi atau anggaran."

                                } else {

                                    deleteCategory = category
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}


// ======================================================
// HEADER HALAMAN KATEGORI
// ======================================================

@Composable
private fun CategoryHeader(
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
            text = "Kategori",

            color = Color.White,

            fontSize = 22.sp,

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
// KARTU RINGKASAN KATEGORI
// ======================================================

@Composable
private fun CategorySummaryCard(
    total: Int,
    income: Int,
    expense: Int
) {

    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF18385F),
                        CatNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                width = 1.dp,

                brush = Brush.linearGradient(
                    colors = listOf(
                        CatCyan.copy(alpha = 0.5f),
                        CatBlue.copy(alpha = 0.4f),
                        CatPurple.copy(alpha = 0.4f)
                    )
                ),

                shape = shape
            )
            .padding(20.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = "Total Kategori",

                color = CatMuted,

                fontSize = 12.sp
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            Text(
                text = total.toString(),

                color = Color.White,

                fontSize = 34.sp,

                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            CategorySummaryRow(
                title = "$income Pemasukan",
                type = "income",
                color = CatIncome
            )

            CategorySummaryRow(
                title = "$expense Pengeluaran",
                type = "expense",
                color = CatError
            )
        }
    }
}


@Composable
private fun CategorySummaryRow(
    title: String,
    type: String,
    color: Color
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        FinanceIcon(
            type = type,

            color = color,

            modifier = Modifier.size(20.dp)
        )

        Spacer(
            modifier = Modifier.width(7.dp)
        )

        Text(
            text = title,

            color = color,

            fontSize = 12.sp,

            fontWeight = FontWeight.Medium
        )
    }
}


// ======================================================
// KOLOM PENCARIAN
// ======================================================

@Composable
private fun CategorySearchField(
    value: String,
    onValueChange: (String) -> Unit
) {

    OutlinedTextField(
        value = value,

        onValueChange = onValueChange,

        modifier = Modifier.fillMaxWidth(),

        singleLine = true,

        shape = RoundedCornerShape(13.dp),

        placeholder = {

            Text(
                text = "Cari kategori...",

                color = CatMuted,

                fontSize = 13.sp
            )
        },

        leadingIcon = {

            FinanceIcon(
                type = "search",

                color = CatCyan,

                modifier = Modifier.size(21.dp)
            )
        },

        trailingIcon = if (value.isNotEmpty()) {

            {

                IconButton(
                    onClick = {
                        onValueChange("")
                    },

                    modifier = Modifier.semantics {
                        contentDescription =
                            "Hapus pencarian"
                    }
                ) {

                    Text(
                        text = "×",

                        color = CatMuted,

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

            focusedContainerColor = CatCard,

            unfocusedContainerColor = CatCard,

            focusedBorderColor = CatCyan,

            unfocusedBorderColor = CatBorder,

            cursorColor = CatCyan
        )
    )
}


// ======================================================
// FILTER JENIS KATEGORI
// ======================================================

@Composable
private fun CategoryTypeFilter(
    selectedType: String,
    onSelected: (String) -> Unit
) {

    val options = listOf(
        "all" to "Semua",
        "income" to "Pemasukan",
        "expense" to "Pengeluaran"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(CatCard)
            .border(
                1.dp,
                CatBorder,
                RoundedCornerShape(25.dp)
            )
            .padding(3.dp)
    ) {

        options.forEach { (type, label) ->

            val selected = selectedType == type

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (selected) {

                                listOf(
                                    CatCyan,
                                    CatBlue,
                                    CatPurple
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
                        onSelected(type)
                    }
                    .padding(vertical = 12.dp),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = label,

                    color = if (selected) {
                        Color.White
                    } else {
                        CatMuted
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
// ITEM DAFTAR KATEGORI
// ======================================================

@Composable
private fun CategoryListItem(
    category: CategoryUiItem,
    enabled: Boolean,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val isIncome = category.type.equals(
        "income",
        ignoreCase = true
    )

    val accent = if (isIncome) {
        CatIncome
    } else {
        CatError
    }

    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        CatCard,
                        CatNavy
                    )
                )
            )
            .border(
                1.dp,
                CatBorder.copy(alpha = 0.7f),
                shape
            )
            .clickable(
                enabled = enabled,
                onClick = onDetailClick
            )
            .padding(12.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    accent.copy(alpha = 0.12f)
                ),

            contentAlignment =
                Alignment.Center
        ) {

            PlanMenuIcon(
                type = "category",

                color = accent,

                modifier = Modifier.size(27.dp)
            )
        }

        Spacer(
            modifier = Modifier.width(13.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = category.name,

                color = Color.White,

                fontSize = 15.sp,

                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = if (isIncome) {
                    "Pemasukan"
                } else {
                    "Pengeluaran"
                },

                color = accent,

                fontSize = 12.sp
            )

            if (category.isUsed) {

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Sedang digunakan",

                    color = CatMuted,

                    fontSize = 10.sp
                )
            }
        }

        Box {

            IconButton(
                enabled = enabled,

                onClick = {
                    expanded = true
                },

                modifier = Modifier.semantics {
                    contentDescription =
                        "Pilihan kategori"
                }
            ) {

                Text(
                    text = "⋮",

                    color = CatMuted,

                    fontSize = 24.sp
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

                            color = CatError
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
}


// ======================================================
// KONDISI DATA KOSONG
// ======================================================

@Composable
private fun CategoryEmptyState(
    isSearching: Boolean,
    onAddClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 12.dp,
                vertical = 40.dp
            ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CatCard),

            contentAlignment =
                Alignment.Center
        ) {

            PlanMenuIcon(
                type = "category",

                color = CatCyan,

                modifier = Modifier.size(43.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = if (isSearching) {
                "Kategori tidak ditemukan"
            } else {
                "Belum ada kategori"
            },

            color = Color.White,

            fontSize = 18.sp,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text = if (isSearching) {

                "Coba gunakan kata kunci atau filter lain."

            } else {

                "Buat kategori pribadimu untuk " +
                        "mengelompokkan pemasukan dan pengeluaran."
            },

            color = CatMuted,

            fontSize = 13.sp,

            lineHeight = 20.sp,

            textAlign = TextAlign.Center
        )

        if (!isSearching) {

            Spacer(
                modifier = Modifier.height(23.dp)
            )

            PremiumGradientButton(
                text = "Tambah Kategori",

                isLoading = false,

                onClick = onAddClick
            )
        }
    }
}


// ======================================================
// DIALOG KONFIRMASI HAPUS KATEGORI
// ======================================================

@Composable
private fun CategoryDeleteDialog(
    category: CategoryUiItem,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,

        containerColor = CatCard,

        shape = RoundedCornerShape(22.dp),

        title = {

            Text(
                text = "Hapus Kategori?",

                color = Color.White,

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column {

                Text(
                    text =
                        "Apakah kamu yakin ingin menghapus " +
                                "kategori ${category.name}?",

                    color = CatMuted,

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

                    color = CatError,

                    fontSize = 12.sp,

                    lineHeight = 18.sp
                )
            }
        },

        confirmButton = {

            Button(
                onClick = onConfirm,

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = CatExpense,

                    contentColor = Color.White
                )
            ) {

                Text(
                    text = "Hapus",

                    fontWeight = FontWeight.Bold
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Batal",

                    color = CatCyan
                )
            }
        }
    )
}


// ======================================================
// PREVIEW KATEGORI
// Data contoh hanya digunakan untuk Preview.
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun KategoriScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CatBlue,

            background = CatBackground,

            surface = CatCard
        )
    ) {

        KategoriScreen(
            categories = listOf(

                CategoryUiItem(
                    id = 1,
                    name = "Gaji",
                    type = "income",
                    isUsed = true
                ),

                CategoryUiItem(
                    id = 2,
                    name = "Bonus",
                    type = "income"
                ),

                CategoryUiItem(
                    id = 3,
                    name = "Makan & Minum",
                    type = "expense",
                    isUsed = true
                ),

                CategoryUiItem(
                    id = 4,
                    name = "Transportasi",
                    type = "expense"
                ),

                CategoryUiItem(
                    id = 5,
                    name = "Belanja",
                    type = "expense"
                ),

                CategoryUiItem(
                    id = 6,
                    name = "Pendidikan",
                    type = "expense"
                )
            )
        )
    }
}


// ======================================================
// PREVIEW KATEGORI KOSONG
// ======================================================

@Preview(
    showBackground = true,
    name = "Kategori Kosong"
)
@Composable
private fun EmptyKategoriScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CatBlue,

            background = CatBackground,

            surface = CatCard
        )
    ) {

        KategoriScreen()
    }
}
