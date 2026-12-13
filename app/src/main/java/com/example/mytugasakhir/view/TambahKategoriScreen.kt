package com.example.mytugasakhir.view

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val CFBackground = Color(0xFF070D19)
private val CFNavy = Color(0xFF0B1E3D)
private val CFCard = Color(0xFF12243D)
private val CFBlue = Color(0xFF2563EB)
private val CFCyan = Color(0xFF00BFFF)
private val CFPurple = Color(0xFF8B5CF6)
private val CFIncome = Color(0xFF10B981)
private val CFExpense = Color(0xFFEF4444)
private val CFMuted = Color(0xFFA6B8D0)
private val CFBorder = Color(0xFF344B69)
private val CFError = Color(0xFFFF7474)


// ======================================================
// DATA PERMINTAAN SIMPAN KATEGORI
// ======================================================

data class CategoryFormData(
    val name: String,
    val type: String
)


// ======================================================
// HALAMAN TAMBAH KATEGORI
// ======================================================

@Composable
fun TambahKategoriScreen(
    categories: List<CategoryUiItem> = emptyList(),
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (CategoryFormData) -> Unit = {}
) {

    CategoryFormScreen(
        title = "Tambah Kategori",
        categories = categories,
        isLoading = isLoading,
        isSaving = isSaving,
        backendReady = backendReady,
        errorMessage = errorMessage,
        onBackClick = onBackClick,
        onSaveClick = onSaveClick
    )
}


// ======================================================
// FORM KATEGORI REUSABLE
// Digunakan untuk Tambah dan Edit Kategori.
// ======================================================

@Composable
internal fun CategoryFormScreen(
    title: String,
    categories: List<CategoryUiItem>,
    initialCategory: CategoryUiItem? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (CategoryFormData) -> Unit = {}
) {

    val categoryKey = initialCategory?.id

    var categoryName by rememberSaveable(categoryKey) {
        mutableStateOf(initialCategory?.name ?: "")
    }

    var selectedType by rememberSaveable(categoryKey) {
        mutableStateOf(
            initialCategory?.type ?: "expense"
        )
    }

    var nameError by remember(categoryKey) {
        mutableStateOf<String?>(null)
    }

    var localMessage by remember(categoryKey) {
        mutableStateOf<String?>(null)
    }

    val focusManager = LocalFocusManager.current

    val formEnabled = !isLoading && !isSaving

    // Tipe kategori yang sudah digunakan dikunci
    // untuk menjaga konsistensi transaksi dan anggaran.

    val typeLocked = initialCategory?.isUsed == true


    // ==================================================
    // VALIDASI DAN SIMPAN KATEGORI
    // ==================================================

    fun submitCategory() {

        if (!formEnabled) return

        focusManager.clearFocus()

        localMessage = null

        val normalizedName = categoryName
            .trim()
            .replace(Regex("\\s+"), " ")

        val duplicateCategory = categories.any { category ->

            category.id != initialCategory?.id &&

                    category.name
                        .trim()
                        .replace(Regex("\\s+"), " ")
                        .equals(
                            normalizedName,
                            ignoreCase = true
                        ) &&

                    category.type.equals(
                        selectedType,
                        ignoreCase = true
                    )
        }

        nameError = when {

            normalizedName.isBlank() ->
                "Nama kategori wajib diisi."

            duplicateCategory ->
                "Kategori dengan nama dan jenis ini sudah ada."

            else -> null
        }

        if (nameError != null) return

        if (
            selectedType != "income" &&
            selectedType != "expense"
        ) {

            localMessage = "Jenis kategori tidak valid."

            return
        }

        if (
            typeLocked &&
            selectedType != initialCategory?.type
        ) {

            localMessage =
                "Jenis kategori yang sedang digunakan " +
                        "tidak dapat diubah."

            return
        }

        if (!backendReady) {

            localMessage =
                "Server belum terhubung. " +
                        "Kategori belum dapat disimpan."

            return
        }

        onSaveClick(
            CategoryFormData(
                name = normalizedName,
                type = selectedType
            )
        )
    }


    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = CFBackground,

        topBar = {

            CategoryFormHeader(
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
            // IKON KATEGORI
            // ==========================================

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(
                        RoundedCornerShape(23.dp)
                    )
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF153B70),
                                CFNavy,
                                CFCard
                            )
                        )
                    )
                    .border(
                        width = 1.dp,

                        brush = Brush.linearGradient(
                            colors = listOf(
                                CFCyan,
                                CFBlue,
                                CFPurple
                            )
                        ),

                        shape =
                            RoundedCornerShape(23.dp)
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                PlanMenuIcon(
                    type = "category",
                    color = CFCyan,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = if (initialCategory == null) {
                    "Buat Kategori Pribadi"
                } else {
                    "Ubah Kategori Pribadi"
                },

                color = Color.White,

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold,

                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text =
                    "Kelompokkan transaksi keuanganmu " +
                            "dengan mudah.",

                color = CFMuted,

                fontSize = 13.sp,

                lineHeight = 20.sp,

                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(30.dp)
            )


            // ==========================================
            // LOADING DATA
            // ==========================================

            if (isLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = CFCyan,
                    trackColor = CFCard
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )
            }


            // ==========================================
            // PILIH JENIS KATEGORI
            // ==========================================

            Text(
                text = "Jenis Kategori",

                color = CFMuted,

                fontSize = 13.sp,

                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                CategoryFormTypeButton(
                    label = "Pemasukan",
                    type = "income",
                    accent = CFIncome,

                    selected =
                        selectedType == "income",

                    enabled =
                        formEnabled && !typeLocked,

                    modifier = Modifier.weight(1f),

                    onClick = {

                        selectedType = "income"

                        nameError = null
                        localMessage = null
                    }
                )

                CategoryFormTypeButton(
                    label = "Pengeluaran",
                    type = "expense",
                    accent = CFExpense,

                    selected =
                        selectedType == "expense",

                    enabled =
                        formEnabled && !typeLocked,

                    modifier = Modifier.weight(1f),

                    onClick = {

                        selectedType = "expense"

                        nameError = null
                        localMessage = null
                    }
                )
            }

            if (typeLocked) {

                Text(
                    text =
                        "Jenis kategori tidak dapat diubah " +
                                "karena sedang digunakan.",

                    color = CFMuted,

                    fontSize = 11.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // ==========================================
            // INPUT NAMA KATEGORI
            // ==========================================

            OutlinedTextField(
                value = categoryName,

                onValueChange = {

                    categoryName = it

                    nameError = null
                    localMessage = null
                },

                modifier = Modifier.fillMaxWidth(),

                enabled = formEnabled,

                singleLine = true,

                isError = nameError != null,

                shape = RoundedCornerShape(14.dp),

                label = {

                    Text(
                        text = "Nama Kategori",
                        fontSize = 13.sp
                    )
                },

                placeholder = {

                    Text(
                        text = if (
                            selectedType == "income"
                        ) {
                            "Contoh: Gaji"
                        } else {
                            "Contoh: Makan & Minum"
                        },

                        color = CFMuted,

                        fontSize = 13.sp
                    )
                },

                leadingIcon = {

                    PlanMenuIcon(
                        type = "category",
                        color = CFCyan,
                        modifier = Modifier.size(23.dp)
                    )
                },

                keyboardOptions = KeyboardOptions(
                    capitalization =
                        KeyboardCapitalization.Sentences,

                    imeAction = ImeAction.Done
                ),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    errorTextColor = Color.White,

                    focusedContainerColor = CFCard,
                    unfocusedContainerColor = CFCard,
                    errorContainerColor = CFCard,
                    disabledContainerColor = CFCard,

                    focusedBorderColor = CFCyan,
                    unfocusedBorderColor = CFBorder,
                    errorBorderColor = CFError,

                    focusedLabelColor = CFCyan,
                    unfocusedLabelColor = CFMuted,
                    errorLabelColor = CFError,

                    cursorColor = CFCyan
                )
            )

            Text(
                text = nameError
                    ?: "Gunakan nama kategori yang mudah dikenali.",

                color = if (nameError != null) {
                    CFError
                } else {
                    CFMuted
                },

                fontSize = 11.sp,

                lineHeight = 17.sp,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 5.dp,
                        top = 7.dp
                    )
            )


            // ==========================================
            // PESAN ERROR
            // ==========================================

            val displayedMessage =
                localMessage ?: errorMessage

            if (displayedMessage != null) {

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                Text(
                    text = displayedMessage,

                    color = CFError,

                    fontSize = 12.sp,

                    lineHeight = 19.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            CFError.copy(alpha = 0.08f)
                        )
                        .border(
                            1.dp,
                            CFError.copy(alpha = 0.3f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(13.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(34.dp)
            )


            // ==========================================
            // TOMBOL SIMPAN
            // ==========================================

            PremiumGradientButton(
                text = if (initialCategory == null) {
                    "Simpan Kategori"
                } else {
                    "Simpan Perubahan"
                },

                isLoading = isSaving || isLoading,

                onClick = {
                    submitCategory()
                }
            )

            Spacer(
                modifier = Modifier.height(22.dp)
            )
        }
    }
}


// ======================================================
// HEADER FORM KATEGORI
// ======================================================

@Composable
private fun CategoryFormHeader(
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
// TOMBOL PILIH JENIS KATEGORI
// ======================================================

@Composable
private fun CategoryFormTypeButton(
    label: String,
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
                    CFCard
                }
            )
            .border(
                width = if (selected) {
                    1.5.dp
                } else {
                    1.dp
                },

                color = if (selected) {
                    accent
                } else {
                    CFBorder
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
                CFMuted
            },

            modifier = Modifier.size(20.dp)
        )

        Spacer(
            modifier = Modifier.width(6.dp)
        )

        Text(
            text = label,

            color = if (selected) {
                accent
            } else {
                CFMuted
            },

            fontSize = 12.sp,

            fontWeight = FontWeight.SemiBold
        )
    }
}


// ======================================================
// PREVIEW TAMBAH KATEGORI
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TambahKategoriScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CFBlue,
            background = CFBackground,
            surface = CFCard
        )
    ) {

        TambahKategoriScreen(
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
                )
            )
        )
    }
}
