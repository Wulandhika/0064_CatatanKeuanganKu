
package com.example.mytugasakhir.view

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ======================================================
// PALET WARNA REGISTER MIDNIGHT BLUE
// ======================================================

private val RegisterBackground = Color(0xFF070D19)
private val RegisterCard = Color(0xFF12243D)
private val RegisterBlue = Color(0xFF2563EB)
private val RegisterCyan = Color(0xFF00BFFF)
private val RegisterSecondary = Color(0xFFA6B8D0)
private val RegisterError = Color(0xFFFF7474)

// Huruf, spasi, titik, apostrof, dan tanda hubung.
private val NamePattern =
    Regex("""[\p{L}\p{M}]+(?:[ .'\u2019-]+[\p{L}\p{M}]+)*\.?""" )


// ======================================================
// HALAMAN REGISTER
// ======================================================

@Composable
fun RegisterScreen(
    onRegister: (String, String, String) -> Unit =
        { _, _, _ -> },
    onLoginClick: () -> Unit = {},
    isLoading: Boolean = false,
    backendReady: Boolean = false,
    serverError: String? = null
) {

    // STATE INPUT

    var fullName by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    // STATE VALIDASI

    var nameError by remember {
        mutableStateOf<String?>(null)
    }

    var emailError by remember {
        mutableStateOf<String?>(null)
    }

    var passwordError by remember {
        mutableStateOf<String?>(null)
    }

    var registerMessage by remember {
        mutableStateOf<String?>(null)
    }

    val focusManager = LocalFocusManager.current


    // ==================================================
    // VALIDASI REGISTER
    // ==================================================

    fun submitRegister() {

        if (isLoading) return

        focusManager.clearFocus()

        registerMessage = null

        val cleanName = fullName
            .trim()
            .replace(Regex("\\s+"), " ")

        val cleanEmail = email
            .trim()
            .lowercase(Locale.ROOT)


        // VALIDASI NAMA LENGKAP

        nameError = when {

            cleanName.isBlank() ->
                "Nama lengkap wajib diisi."

            cleanName.any { it.isDigit() } ->
                "Nama tidak boleh mengandung angka."

            !NamePattern.matches(cleanName) ->
                "Nama mengandung karakter yang tidak valid."

            else -> null
        }


        // VALIDASI EMAIL

        emailError = when {

            cleanEmail.isBlank() ->
                "Email wajib diisi."

            !Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail)
                .matches() ->
                "Format email tidak valid."

            else -> null
        }


        // VALIDASI PASSWORD

        passwordError = when {

            password.isBlank() ->
                "Kata sandi wajib diisi."

            password.length < 8 ->
                "Kata sandi minimal 8 karakter."

            password.toByteArray(
                Charsets.UTF_8
            ).size > 72 ->
                "Kata sandi maksimal 72 byte."

            else -> null
        }


        // PERIKSA SELURUH INPUT

        val isValid =
            nameError == null &&
                    emailError == null &&
                    passwordError == null

        if (!isValid) return


        // PENDAFTARAN MELALUI BACKEND

        if (backendReady) {

            onRegister(
                cleanName,
                cleanEmail,
                password
            )

        } else {

            registerMessage =
                "Server belum terhubung. " +
                        "Pendaftaran belum dapat dilakukan."
        }
    }


    // ==================================================
    // TAMPILAN REGISTER
    // ==================================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RegisterBackground)
    ) {

        // BACKGROUND GELOMBANG MIDNIGHT BLUE

        MidnightWaveBackground(
            modifier = Modifier.matchParentSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
        ) {

            val availableHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(horizontal = 26.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .heightIn(
                            min = availableHeight
                        )
                        .padding(vertical = 24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.Center
                ) {

                    // ==================================
                    // LOGO APLIKASI
                    // ==================================

                    FinanceLogo()

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )


                    // ==================================
                    // JUDUL REGISTER
                    // ==================================

                    Text(
                        text = "Buat Akun Baru",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text =
                            "Daftar dan mulai atur keuanganmu",
                        color = RegisterSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(34.dp)
                    )


                    // ==================================
                    // INPUT NAMA LENGKAP
                    // ==================================

                    PremiumLoginField(
                        value = fullName,

                        onValueChange = {
                            fullName = it
                            nameError = null
                            registerMessage = null
                        },

                        placeholder = "Nama Lengkap",

                        iconType = "name",

                        error = nameError,

                        keyboardType = KeyboardType.Text,

                        imeAction = ImeAction.Next,

                        enabled = !isLoading,

                        onKeyboardAction = {
                            focusManager.moveFocus(
                                FocusDirection.Down
                            )
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )


                    // ==================================
                    // INPUT EMAIL
                    // ==================================

                    PremiumLoginField(
                        value = email,

                        onValueChange = {
                            email = it
                            emailError = null
                            registerMessage = null
                        },

                        placeholder = "Email",

                        iconType = "email",

                        error = emailError,

                        keyboardType =
                            KeyboardType.Email,

                        imeAction = ImeAction.Next,

                        enabled = !isLoading,

                        onKeyboardAction = {
                            focusManager.moveFocus(
                                FocusDirection.Down
                            )
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )


                    // ==================================
                    // INPUT PASSWORD
                    // ==================================

                    PremiumLoginField(
                        value = password,

                        onValueChange = {
                            password = it
                            passwordError = null
                            registerMessage = null
                        },

                        placeholder = "Kata Sandi",

                        iconType = "lock",

                        error = passwordError,

                        keyboardType =
                            KeyboardType.Password,

                        imeAction = ImeAction.Done,

                        enabled = !isLoading,

                        isPassword = true,

                        passwordVisible =
                            passwordVisible,

                        onTogglePassword = {
                            passwordVisible =
                                !passwordVisible
                        },

                        onKeyboardAction = {
                            submitRegister()
                        }
                    )

                    if (passwordError == null) {

                        Text(
                            text =
                                "Minimal 8 karakter",

                            color = RegisterSecondary,

                            fontSize = 11.sp,

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 5.dp,
                                    top = 7.dp
                                )
                        )
                    }


                    // ==================================
                    // PESAN ERROR SERVER
                    // ==================================

                    val displayedMessage =
                        registerMessage ?: serverError

                    if (displayedMessage != null) {

                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color =
                                        RegisterError.copy(
                                            alpha = 0.08f
                                        ),
                                    shape =
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                )
                                .border(
                                    width = 1.dp,
                                    color =
                                        RegisterError.copy(
                                            alpha = 0.30f
                                        ),
                                    shape =
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                )
                                .padding(12.dp)
                        ) {

                            Text(
                                text = displayedMessage,
                                color = RegisterError,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(28.dp)
                    )


                    // ==================================
                    // TOMBOL DAFTAR
                    // ==================================

                    PremiumGradientButton(
                        text = "Daftar",

                        isLoading = isLoading,

                        onClick = {
                            submitRegister()
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )


                    // ==================================
                    // KEMBALI KE LOGIN
                    // ==================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.Center,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Sudah punya akun?",

                            color = RegisterSecondary,

                            fontSize = 12.sp
                        )

                        TextButton(
                            enabled = !isLoading,

                            onClick = {

                                focusManager.clearFocus()

                                onLoginClick()
                            },

                            contentPadding =
                                PaddingValues(
                                    horizontal = 5.dp
                                )
                        ) {

                            Text(
                                text = "Masuk",

                                color = RegisterCyan,

                                fontSize = 12.sp,

                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )
                }
            }
        }
    }
}


// ======================================================
// PREVIEW REGISTER ANDROID STUDIO
// ======================================================

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun RegisterScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = RegisterBlue,
            background = RegisterBackground,
            surface = RegisterCard
        )
    ) {

        RegisterScreen()
    }
}
