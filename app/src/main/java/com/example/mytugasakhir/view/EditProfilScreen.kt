package com.example.mytugasakhir.view

import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ======================================================
// PALET MIDNIGHT BLUE
// ======================================================

private val EPBackground = Color(0xFF070D19)
private val EPNavy = Color(0xFF0B1E3D)
private val EPCard = Color(0xFF12243D)
private val EPBlue = Color(0xFF2563EB)
private val EPCyan = Color(0xFF00BFFF)
private val EPMuted = Color(0xFFA6B8D0)
private val EPBorder = Color(0xFF344B69)
private val EPError = Color(0xFFFF7474)

// ======================================================
// DATA FORM EDIT PROFIL
// ======================================================

data class ProfileFormData(
    val name: String,
    val email: String,
    val photoUri: String? = null,
    val removeExistingPhoto: Boolean = false
)

// ======================================================
// HALAMAN EDIT PROFIL
// ======================================================

@Composable
fun EditProfilScreen(
    profile: ProfileUiData? = null,
    existingPhoto: Painter? = null,
    isLoading: Boolean = false,
    isSaving: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    photoProvider: @Composable (String) -> Painter? = {
        null
    },
    onBackClick: () -> Unit = {},
    onSaveClick: (ProfileFormData) -> Unit = {},
    onRetry: () -> Unit = {}
) {

    Scaffold(
        containerColor = EPBackground,

        topBar = {

            CategoryPageHeader(
                title = "Edit Profil",
                enabled = !isSaving,
                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            when {

                isLoading -> {

                    ProfileStatusContent(
                        title = "Memuat profil...",
                        message = "Sedang mengambil informasi akun.",
                        isLoading = true
                    )
                }

                profile == null -> {

                    ProfileStatusContent(
                        title = "Profil belum tersedia",

                        message = errorMessage
                            ?: "Informasi akun belum dapat dimuat.",

                        buttonText = "Coba Lagi",

                        onButtonClick = onRetry
                    )
                }

                else -> {

                    key(profile.id) {

                        EditProfileForm(
                            profile = profile,
                            existingPhoto = existingPhoto,
                            isSaving = isSaving,
                            backendReady = backendReady,
                            errorMessage = errorMessage,
                            photoProvider = photoProvider,
                            onSaveClick = onSaveClick
                        )
                    }
                }
            }
        }
    }
}

// ======================================================
// FORM EDIT PROFIL
// ======================================================

@Composable
private fun EditProfileForm(
    profile: ProfileUiData,
    existingPhoto: Painter?,
    isSaving: Boolean,
    backendReady: Boolean,
    errorMessage: String?,
    photoProvider: @Composable (String) -> Painter?,
    onSaveClick: (ProfileFormData) -> Unit
) {

    var name by rememberSaveable(profile.id) {
        mutableStateOf(profile.name)
    }

    var email by rememberSaveable(profile.id) {
        mutableStateOf(profile.email)
    }

    var photoUri by rememberSaveable(profile.id) {
        mutableStateOf<String?>(null)
    }

    var removeExistingPhoto by rememberSaveable(profile.id) {
        mutableStateOf(false)
    }

    var nameError by remember(profile.id) {
        mutableStateOf<String?>(null)
    }

    var emailError by remember(profile.id) {
        mutableStateOf<String?>(null)
    }

    var localMessage by remember(profile.id) {
        mutableStateOf<String?>(null)
    }

    val focusManager = LocalFocusManager.current

    val formEnabled = !isSaving

    // ==================================================
    // PEMILIHAN FOTO PROFIL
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

    val selectedPhoto = when {

        photoUri != null -> {
            photoProvider(photoUri!!)
        }

        removeExistingPhoto -> {
            null
        }

        else -> {
            existingPhoto
        }
    }

    val hasPhoto = photoUri != null ||
            (existingPhoto != null && !removeExistingPhoto)

    // ==================================================
    // VALIDASI DAN SIMPAN PROFIL
    // ==================================================

    fun submitProfile() {

        if (!formEnabled) return

        focusManager.clearFocus()

        localMessage = null

        val cleanName = name.trim()
            .replace(Regex("\\s+"), " ")

        val cleanEmail = email.trim()
            .lowercase(Locale.ROOT)

        val validName = Regex(
            """[\p{L}\p{M}]+(?:[ .'\u2019-]+[\p{L}\p{M}]+)*\.?"""
        )

        nameError = when {

            cleanName.isBlank() ->
                "Nama lengkap wajib diisi."

            !validName.matches(cleanName) ->
                "Nama tidak boleh mengandung angka atau simbol tidak valid."

            else -> null
        }

        emailError = when {

            cleanEmail.isBlank() ->
                "Email wajib diisi."

            !Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail)
                .matches() ->

                "Format email tidak valid."

            else -> null
        }

        if (
            nameError != null ||
            emailError != null
        ) {
            return
        }

        // CEK PERUBAHAN DATA

        val hasChanges =
            cleanName != profile.name ||
                    cleanEmail != profile.email
                .trim()
                .lowercase(Locale.ROOT) ||
                    photoUri != null ||
                    removeExistingPhoto

        if (!hasChanges) {

            localMessage =
                "Belum ada perubahan pada profil."

            return
        }

        // SERVER BELUM TERHUBUNG

        if (!backendReady) {

            localMessage =
                "Server belum terhubung. " +
                        "Perubahan profil belum dapat disimpan."

            return
        }

        // KIRIM DATA KE VIEWMODEL

        onSaveClick(
            ProfileFormData(
                name = cleanName,
                email = cleanEmail,
                photoUri = photoUri,
                removeExistingPhoto = removeExistingPhoto
            )
        )
    }

    // ==================================================
    // TAMPILAN FORM
    // ==================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 22.dp,
                vertical = 20.dp
            ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        // ==============================================
        // FOTO PROFIL
        // ==============================================

        Box(
            modifier = Modifier.size(120.dp)
        ) {

            ProfileAvatar(
                name = name,

                photo = selectedPhoto,

                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(EPBlue)
                    .border(
                        2.dp,
                        EPBackground,
                        CircleShape
                    )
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
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Ubah Foto Profil",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(7.dp))

        Text(
            text = if (photoUri != null) {
                "Foto telah dipilih"
            } else {
                "Pilih foto dari galeri"
            },

            color = EPMuted,
            fontSize = 12.sp
        )

        if (hasPhoto) {

            TextButton(
                enabled = formEnabled,

                onClick = {

                    photoUri = null

                    removeExistingPhoto =
                        existingPhoto != null

                    localMessage = null
                }
            ) {

                Text(
                    text = "Hapus Foto",
                    color = EPError,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        // ==============================================
        // NAMA LENGKAP
        // ==============================================

        ProfileEditField(
            label = "Nama Lengkap",
            value = name,
            placeholder = "Masukkan nama lengkap",
            isEmail = false,
            enabled = formEnabled,
            error = nameError,

            onValueChange = {

                name = it

                nameError = null

                localMessage = null
            }
        )

        Spacer(Modifier.height(22.dp))

        // ==============================================
        // EMAIL
        // ==============================================

        ProfileEditField(
            label = "Email",
            value = email,
            placeholder = "Masukkan email",
            isEmail = true,
            enabled = formEnabled,
            error = emailError,

            onValueChange = {

                email = it

                emailError = null

                localMessage = null
            }
        )

        Spacer(Modifier.height(25.dp))

        // ==============================================
        // INFORMASI PENYIMPANAN FOTO
        // ==============================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(EPNavy)
                .border(
                    width = 1.dp,

                    color = EPCyan.copy(alpha = 0.2f),

                    shape = RoundedCornerShape(13.dp)
                )
                .padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "ⓘ",
                color = EPCyan,
                fontSize = 24.sp
            )

            Spacer(Modifier.width(12.dp))

            Text(
                text =
                    "Foto profil disimpan pada perangkat " +
                            "dan terpisah untuk setiap akun.",

                color = EPMuted,

                fontSize = 12.sp,

                lineHeight = 19.sp,

                modifier = Modifier.weight(1f)
            )
        }

        // ==============================================
        // PESAN ERROR
        // ==============================================

        val message = localMessage ?: errorMessage

        if (message != null) {

            Spacer(Modifier.height(16.dp))

            Text(
                text = message,
                color = EPError,
                fontSize = 12.sp,
                lineHeight = 19.sp,

                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        EPError.copy(alpha = 0.08f)
                    )
                    .padding(13.dp)
            )
        }

        Spacer(Modifier.height(30.dp))

        // ==============================================
        // TOMBOL SIMPAN
        // ==============================================

        PremiumGradientButton(
            text = "Simpan Perubahan",

            isLoading = isSaving,

            onClick = {
                submitProfile()
            }
        )

        Spacer(Modifier.height(25.dp))
    }
}

// ======================================================
// INPUT EDIT PROFIL
// ======================================================

@Composable
private fun ProfileEditField(
    label: String,
    value: String,
    placeholder: String,
    isEmail: Boolean,
    enabled: Boolean,
    error: String?,
    onValueChange: (String) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,
            color = EPMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(9.dp))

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
                    color = EPMuted,
                    fontSize = 13.sp
                )
            },

            leadingIcon = {

                if (isEmail) {

                    Text(
                        text = "@",
                        color = EPCyan,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                } else {

                    FinanceIcon(
                        type = "profile",
                        color = EPCyan,
                        modifier = Modifier.size(23.dp)
                    )
                }
            },

            keyboardOptions = if (isEmail) {

                KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )

            } else {

                KeyboardOptions(
                    capitalization =
                        KeyboardCapitalization.Words
                )
            },

            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                disabledTextColor = EPMuted,
                errorTextColor = Color.White,

                focusedContainerColor = EPCard,
                unfocusedContainerColor = EPCard,
                disabledContainerColor = EPCard,
                errorContainerColor = EPCard,

                focusedBorderColor = EPCyan,
                unfocusedBorderColor = EPBorder,
                disabledBorderColor = EPBorder,
                errorBorderColor = EPError,

                cursorColor = EPCyan
            )
        )

        if (error != null) {

            Text(
                text = error,

                color = EPError,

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
// PREVIEW EDIT PROFIL
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun EditProfilPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EPBlue,
            background = EPBackground,
            surface = EPCard
        )
    ) {

        EditProfilScreen(
            profile = ProfileUiData(
                id = 1,
                name = "Wulandhika Kurnaliawati",
                email = "wulan@example.com"
            )
        )
    }
}
