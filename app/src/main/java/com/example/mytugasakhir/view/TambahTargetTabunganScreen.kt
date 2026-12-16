package com.example.mytugasakhir.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import java.math.BigDecimal

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val SFBackground = Color(0xFF070D19)
private val SFNavy = Color(0xFF0B1E3D)
private val SFCard = Color(0xFF12243D)
private val SFBlue = Color(0xFF2563EB)
private val SFCyan = Color(0xFF00BFFF)
private val SFMuted = Color(0xFFA6B8D0)
private val SFBorder = Color(0xFF344B69)
private val SFError = Color(0xFFFF7474)


// ======================================================
// DATA FORM TARGET TABUNGAN
// ======================================================

data class SavingsGoalFormData(
    val name: String,
    val targetAmount: BigDecimal,
    val savedAmount: BigDecimal,
    val photoUri: String? = null,
    val removeExistingPhoto: Boolean = false,
    val targetDate: String? = null
)


// ======================================================
// HALAMAN TAMBAH TARGET TABUNGAN
// ======================================================

@Composable
fun TambahTargetTabunganScreen(
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    photoProvider: @Composable (String) -> Painter? = { null },
    onBackClick: () -> Unit = {},
    onSaveClick: (SavingsGoalFormData) -> Unit = {}
) {

    SavingsGoalFormScreen(
        title = "Tambah Target Tabungan",
        isSaving = isSaving,
        backendReady = backendReady,
        errorMessage = errorMessage,
        photoProvider = photoProvider,
        onBackClick = onBackClick,
        onSaveClick = onSaveClick
    )
}


// ======================================================
// FORM REUSABLE TAMBAH DAN EDIT TARGET
// ======================================================

@Composable
internal fun SavingsGoalFormScreen(
    title: String,
    initialGoal: SavingsGoalUiItem? = null,
    existingPhoto: Painter? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    photoProvider: @Composable (String) -> Painter? = { null },
    onBackClick: () -> Unit = {},
    onSaveClick: (SavingsGoalFormData) -> Unit = {}
) {

    val goalKey = initialGoal?.id

    var name by rememberSaveable(goalKey) {

        mutableStateOf(
            initialGoal?.name ?: ""
        )
    }

    var targetAmount by rememberSaveable(goalKey) {

        mutableStateOf(
            initialGoal?.targetAmount
                ?.stripTrailingZeros()
                ?.toPlainString()
                ?.replace('.', ',')
                ?: ""
        )
    }

    var savedAmount by rememberSaveable(goalKey) {

        mutableStateOf(
            initialGoal?.savedAmount
                ?.stripTrailingZeros()
                ?.toPlainString()
                ?.replace('.', ',')
                ?: "0"
        )
    }

    var targetDate by rememberSaveable(goalKey) { mutableStateOf(initialGoal?.targetDate.orEmpty()) }

    var photoUri by rememberSaveable(goalKey) {

        mutableStateOf<String?>(null)
    }

    var removeExistingPhoto by rememberSaveable(goalKey) {

        mutableStateOf(false)
    }

    var nameError by remember(goalKey) {
        mutableStateOf<String?>(null)
    }

    var targetError by remember(goalKey) {
        mutableStateOf<String?>(null)
    }

    var savedError by remember(goalKey) {
        mutableStateOf<String?>(null)
    }

    var localMessage by remember(goalKey) {
        mutableStateOf<String?>(null)
    }

    val focusManager = LocalFocusManager.current

    val formEnabled = !isLoading && !isSaving

    val isEditing = initialGoal != null


    // ==================================================
    // PEMILIHAN FOTO DARI PENYIMPANAN
    // ==================================================

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        if (uri != null) {

            photoUri = uri.toString()

            removeExistingPhoto = false

            localMessage = null
        }
    }

    val selectedPhoto = if (photoUri != null) {

        photoProvider(photoUri!!)

    } else if (!removeExistingPhoto) {

        existingPhoto

    } else {

        null
    }


    // ==================================================
    // VALIDASI DAN SIMPAN TARGET
    // ==================================================

    fun submitGoal() {

        if (!formEnabled) return

        focusManager.clearFocus()

        localMessage = null

        val cleanName = name
            .trim()
            .replace(Regex("\\s+"), " ")

        val parsedTarget =
            parseSavingsFormAmount(targetAmount)

        val parsedSaved = if (isEditing) {

            parseSavingsFormAmount(savedAmount)

        } else {

            BigDecimal.ZERO
        }

        // VALIDASI NAMA

        nameError = when {

            cleanName.isBlank() ->
                "Nama target wajib diisi."

            else -> null
        }

        // VALIDASI NOMINAL TARGET

        targetError = when {

            targetAmount.isBlank() ->
                "Nominal target wajib diisi."

            parsedTarget == null ->
                "Masukkan nominal yang valid."

            parsedTarget.signum() <= 0 ->
                "Nominal target harus lebih dari Rp 0."

            else -> null
        }

        // VALIDASI NOMINAL TERKUMPUL

        savedError = when {

            !isEditing -> null

            savedAmount.isBlank() ->
                "Nominal terkumpul wajib diisi."

            parsedSaved == null ->
                "Masukkan nominal yang valid."

            parsedSaved.signum() < 0 ->
                "Nominal terkumpul tidak boleh negatif."

            else -> null
        }

        if (
            nameError != null ||
            targetError != null ||
            savedError != null
        ) {
            return
        }

        val finalTarget = parsedTarget ?: return

        val finalSaved = parsedSaved ?: return

        // BELUM TERHUBUNG BACKEND

        if (!backendReady) {

            localMessage =
                "Server belum terhubung. " +
                        "Target tabungan belum dapat disimpan."

            return
        }

        // KIRIM DATA KE VIEWMODEL

        onSaveClick(
            SavingsGoalFormData(
                name = cleanName,
                targetAmount = finalTarget,
                savedAmount = finalSaved,
                photoUri = photoUri,
                removeExistingPhoto = removeExistingPhoto,
                targetDate = targetDate.trim().takeIf { it.isNotEmpty() }
            )
        )
    }


    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = SFBackground,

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
            // FOTO TARGET TABUNGAN
            // ==========================================

            Box(
                modifier = Modifier.size(112.dp)
            ) {

                SavingsGoalPhoto(
                    photo = selectedPhoto,

                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 1.dp,
                            color = SFCyan,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable(
                            enabled = formEnabled
                        ) {

                            focusManager.clearFocus()

                            photoLauncher.launch("image/*")
                        }
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SFBlue)
                        .clickable(
                            enabled = formEnabled
                        ) {
                            photoLauncher.launch("image/*")
                        },

                    contentAlignment = Alignment.Center
                ) {

                    FinanceIcon(
                        type = "add",
                        color = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Text(
                text = if (
                    photoUri != null ||
                    (existingPhoto != null &&
                            !removeExistingPhoto)
                ) {
                    "Ubah Foto Target"
                } else {
                    "Tambah Foto Target"
                },

                color = Color.White,

                fontSize = 15.sp,

                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = if (photoUri != null) {
                    "Foto telah dipilih"
                } else {
                    "Opsional"
                },

                color = SFMuted,

                fontSize = 11.sp
            )

            if (
                photoUri != null ||
                (existingPhoto != null &&
                        !removeExistingPhoto)
            ) {

                TextButton(
                    enabled = formEnabled,

                    onClick = {

                        photoUri = null

                        removeExistingPhoto = true
                    }
                ) {

                    Text(
                        text = "Hapus Foto",
                        color = SFError,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(26.dp))


            // ==========================================
            // LOADING DATA
            // ==========================================

            if (isLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = SFCyan,
                    trackColor = SFCard
                )

                Spacer(Modifier.height(18.dp))
            }


            // ==========================================
            // NAMA TARGET TABUNGAN
            // ==========================================

            SavingsFormField(
                value = name,

                onValueChange = {

                    name = it

                    nameError = null

                    localMessage = null
                },

                label = "Nama Target",

                placeholder = "Contoh: Laptop Baru",

                enabled = formEnabled,

                error = nameError
            )

            Spacer(Modifier.height(20.dp))


            // ==========================================
            // NOMINAL TARGET
            // ==========================================

            SavingsFormField(
                value = targetAmount,

                onValueChange = { value ->

                    if (isSavingsAmountInput(value)) {

                        targetAmount = value

                        targetError = null

                        localMessage = null
                    }
                },

                label = "Nominal Target",

                placeholder = "0",

                isMoney = true,

                enabled = formEnabled,

                error = targetError
            )

            Spacer(Modifier.height(20.dp))


            OutlinedTextField(
                value = targetDate,
                onValueChange = { if (it.length <= 10) targetDate = it },
                label = { Text("Tanggal Target (Opsional)") },
                placeholder = { Text("YYYY-MM-DD") },
                enabled = formEnabled,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))

            // ==========================================
            // NOMINAL TERKUMPUL
            // Target baru selalu dimulai dari Rp 0.
            // ==========================================

            SavingsFormField(
                value = if (isEditing) {
                    savedAmount
                } else {
                    "0"
                },

                onValueChange = { value ->

                    if (
                        isEditing &&
                        isSavingsAmountInput(value)
                    ) {

                        savedAmount = value

                        savedError = null

                        localMessage = null
                    }
                },

                label = "Nominal Terkumpul",

                placeholder = "0",

                isMoney = true,

                enabled = formEnabled && isEditing,

                error = savedError
            )

            if (!isEditing) {

                Text(
                    text =
                        "Target baru dimulai dari Rp 0. " +
                                "Progres dapat diperbarui setelah target dibuat.",

                    color = SFMuted,

                    fontSize = 11.sp,

                    lineHeight = 17.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 4.dp,
                            top = 7.dp
                        )
                )
            }


            // ==========================================
            // PREVIEW PROGRES SAAT EDIT
            // ==========================================

            if (isEditing) {

                val previewTarget =
                    parseSavingsFormAmount(targetAmount)

                val previewSaved =
                    parseSavingsFormAmount(savedAmount)

                if (
                    previewTarget != null &&
                    previewSaved != null &&
                    previewTarget.signum() > 0
                ) {

                    val previewGoal = SavingsGoalUiItem(
                        id = initialGoal?.id ?: 0L,
                        name = name,
                        targetAmount = previewTarget,
                        savedAmount = previewSaved
                    )

                    Spacer(Modifier.height(20.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SFCard)
                            .border(
                                1.dp,
                                SFBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(16.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = "Progres Tabungan",

                                color = Color.White,

                                fontSize = 13.sp,

                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text =
                                    "${previewGoal.percentage}%",

                                color = SFCyan,

                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        SavingsProgressBar(
                            progress = previewGoal.progress,
                            completed = previewGoal.isCompleted
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text =
                                "Sisa target: " +
                                        savingsRupiah(
                                            previewGoal.remainingAmount
                                        ),

                            color = SFMuted,

                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))


            // ==========================================
            // INFORMASI TABUNGAN MANUAL
            // ==========================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(SFNavy)
                    .border(
                        width = 1.dp,
                        color = SFCyan.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(13.dp)
                    )
                    .padding(14.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(25.dp)
                        .border(
                            1.dp,
                            SFCyan,
                            RoundedCornerShape(50)
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = "i",
                        color = SFCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text =
                        "Progres tabungan diperbarui secara " +
                                "manual dan tidak otomatis mengurangi " +
                                "saldo transaksi.",

                    color = SFMuted,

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

                    color = SFError,

                    fontSize = 12.sp,

                    lineHeight = 19.sp,

                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            SFError.copy(alpha = 0.08f)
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
                    "Simpan Target"
                },

                isLoading = isSaving || isLoading,

                onClick = {
                    submitGoal()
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
private fun SavingsFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    enabled: Boolean,
    isMoney: Boolean = false,
    error: String? = null
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,

            color = SFMuted,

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
                    color = SFMuted,
                    fontSize = 13.sp
                )
            },

            leadingIcon = {

                if (isMoney) {

                    Text(
                        text = "Rp",

                        color = SFCyan,

                        fontSize = 14.sp,

                        fontWeight = FontWeight.Bold
                    )

                } else {

                    PlanMenuIcon(
                        type = "target",
                        color = SFCyan,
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
                disabledTextColor = SFMuted,
                errorTextColor = Color.White,

                focusedContainerColor = SFCard,
                unfocusedContainerColor = SFCard,
                disabledContainerColor = SFCard,
                errorContainerColor = SFCard,

                focusedBorderColor = SFCyan,
                unfocusedBorderColor = SFBorder,
                disabledBorderColor = SFBorder,
                errorBorderColor = SFError,

                cursorColor = SFCyan
            )
        )

        if (error != null) {

            Text(
                text = error,

                color = SFError,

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
// VALIDASI INPUT NOMINAL
// ======================================================

private fun isSavingsAmountInput(
    value: String
): Boolean {

    return Regex(
        """[0-9]*([.,][0-9]{0,2})?"""
    ).matches(value)
}


// ======================================================
// KONVERSI STRING KE BIGDECIMAL
// ======================================================

private fun parseSavingsFormAmount(
    value: String
): BigDecimal? {

    val normalized = value.trim()

    val valid = Regex(
        """[0-9]+([.,][0-9]{1,2})?"""
    ).matches(normalized)

    if (!valid) return null

    return normalized
        .replace(',', '.')
        .toBigDecimalOrNull()
}


// ======================================================
// PREVIEW TAMBAH TARGET TABUNGAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TambahTargetTabunganPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SFBlue,
            background = SFBackground,
            surface = SFCard
        )
    ) {

        TambahTargetTabunganScreen()
    }
}
