package com.example.mytugasakhir.view

import android.util.Patterns
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val BackgroundColor = Color(0xFF070D19)
private val NavyColor = Color(0xFF0B1E3D)
private val CardColor = Color(0xFF12243D)
private val PrimaryBlue = Color(0xFF2563EB)
private val CyanColor = Color(0xFF00BFFF)
private val PurpleColor = Color(0xFF8B5CF6)
private val SecondaryText = Color(0xFFA6B8D0)
private val BorderColor = Color(0xFF344B69)
private val ErrorColor = Color(0xFFFF7474)


// ======================================================
// HALAMAN LOGIN
// ======================================================

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit = { _, _ -> },
    onRegisterClick: () -> Unit = {},
    isLoading: Boolean = false,
    backendReady: Boolean = false,
    serverError: String? = null
) {

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var emailError by remember {
        mutableStateOf<String?>(null)
    }

    var passwordError by remember {
        mutableStateOf<String?>(null)
    }

    var loginMessage by remember {
        mutableStateOf<String?>(null)
    }

    val focusManager = LocalFocusManager.current

    // Validasi ketika tombol Masuk ditekan
    fun submitLogin() {

        if (isLoading) return

        focusManager.clearFocus()

        loginMessage = null

        val cleanEmail = email.trim()
            .lowercase(Locale.ROOT)

        emailError = when {

            cleanEmail.isBlank() ->
                "Email wajib diisi."

            !Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail)
                .matches() ->
                "Format email tidak valid."

            else -> null
        }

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

        if (
            emailError == null &&
            passwordError == null
        ) {

            if (backendReady) {

                onLogin(cleanEmail, password)

            } else {

                loginMessage =
                    "Server belum terhubung. " +
                            "Login belum dapat dilakukan."
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {

        // Background gelombang neon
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
                    .padding(
                        horizontal = 26.dp
                    ),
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
                        .padding(vertical = 28.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.Center
                ) {

                    // LOGO APLIKASI

                    FinanceLogo()

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Text(
                        text = "CatatanKeuanganKu",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )

                    Text(
                        text =
                            "Atur, Catat, dan Wujudkan " +
                                    "Tujuan Finansialmu",
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(44.dp)
                    )

                    // FORM LOGIN

                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text = "Masuk ke Akun",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(
                            text = "Lanjut kelola keuanganmu",
                            fontSize = 13.sp,
                            color = SecondaryText
                        )

                        Spacer(
                            modifier = Modifier.height(25.dp)
                        )

                        // INPUT EMAIL

                        PremiumLoginField(
                            value = email,
                            onValueChange = {

                                email = it

                                emailError = null
                                loginMessage = null
                            },
                            placeholder = "Email",
                            iconType = "email",
                            error = emailError,
                            enabled = !isLoading,
                            keyboardType =
                                KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            onKeyboardAction = {

                                focusManager.moveFocus(
                                    FocusDirection.Down
                                )
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        // INPUT PASSWORD

                        PremiumLoginField(
                            value = password,
                            onValueChange = {

                                password = it

                                passwordError = null
                                loginMessage = null
                            },
                            placeholder = "Kata Sandi",
                            iconType = "lock",
                            error = passwordError,
                            enabled = !isLoading,
                            keyboardType =
                                KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            isPassword = true,
                            passwordVisible =
                                passwordVisible,
                            onTogglePassword = {

                                passwordVisible =
                                    !passwordVisible
                            },
                            onKeyboardAction = {

                                submitLogin()
                            }
                        )

                        // PESAN ERROR SERVER

                        val displayedError =
                            loginMessage ?: serverError

                        if (displayedError != null) {

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        ErrorColor.copy(
                                            alpha = 0.08f
                                        ),
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .border(
                                        width = 1.dp,
                                        color =
                                            ErrorColor.copy(
                                                alpha = 0.3f
                                            ),
                                        shape =
                                            RoundedCornerShape(
                                                12.dp
                                            )
                                    )
                                    .padding(12.dp)
                            ) {

                                Text(
                                    text = displayedError,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = ErrorColor
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(28.dp)
                        )

                        // TOMBOL MASUK

                        PremiumGradientButton(
                            text = "Masuk",
                            isLoading = isLoading,
                            onClick = {

                                submitLogin()
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(25.dp)
                        )

                        // NAVIGASI REGISTER

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.Center,
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "Belum punya akun?",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )

                            TextButton(
                                enabled = !isLoading,
                                onClick = {

                                    focusManager.clearFocus()

                                    password = ""
                                    passwordVisible = false
                                    onRegisterClick()
                                },
                                contentPadding =
                                    PaddingValues(
                                        horizontal = 5.dp
                                    )
                            ) {

                                Text(
                                    text =
                                        "Daftar Sekarang",
                                    fontSize = 12.sp,
                                    fontWeight =
                                        FontWeight.Bold,
                                    color = CyanColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ======================================================
// BACKGROUND GELOMBANG NEON
// ======================================================

@Composable
internal fun MidnightWaveBackground(
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        // Background utama

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF030812),
                    BackgroundColor,
                    Color(0xFF081326),
                    BackgroundColor
                )
            )
        )

        // Cahaya biru bagian kanan atas

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0066FF).copy(
                        alpha = 0.30f
                    ),
                    Color.Transparent
                ),
                center = Offset(
                    w * 0.96f,
                    h * 0.15f
                ),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(
                w * 0.96f,
                h * 0.15f
            )
        )

        // Cahaya ungu bagian kiri

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    PurpleColor.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = Offset(
                    0f,
                    h * 0.30f
                ),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(
                0f,
                h * 0.30f
            )
        )

        // Gelombang utama

        val mainWave = Path().apply {

            moveTo(
                -w * 0.1f,
                h * 0.30f
            )

            cubicTo(
                w * 0.35f,
                h * 0.35f,
                w * 0.45f,
                h * 0.04f,
                w * 1.1f,
                h * 0.03f
            )

            lineTo(
                w * 1.1f,
                h * 0.17f
            )

            cubicTo(
                w * 0.65f,
                h * 0.12f,
                w * 0.40f,
                h * 0.39f,
                -w * 0.1f,
                h * 0.36f
            )

            close()
        }

        drawPath(
            path = mainWave,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF3526C9).copy(
                        alpha = 0.55f
                    ),
                    PrimaryBlue.copy(alpha = 0.75f),
                    CyanColor.copy(alpha = 0.85f)
                ),
                start = Offset(
                    0f,
                    h * 0.35f
                ),
                end = Offset(
                    w,
                    h * 0.02f
                )
            )
        )

        // Garis cahaya cyan

        val upperLight = Path().apply {

            moveTo(
                -w * 0.1f,
                h * 0.30f
            )

            cubicTo(
                w * 0.35f,
                h * 0.35f,
                w * 0.45f,
                h * 0.04f,
                w * 1.1f,
                h * 0.03f
            )
        }

        drawPath(
            path = upperLight,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    PurpleColor.copy(alpha = 0.65f),
                    CyanColor
                )
            ),
            style = Stroke(
                width = 1.5.dp.toPx()
            )
        )

        // Gelombang kedua

        val secondWave = Path().apply {

            moveTo(
                -w * 0.1f,
                h * 0.35f
            )

            cubicTo(
                w * 0.35f,
                h * 0.38f,
                w * 0.65f,
                h * 0.10f,
                w * 1.1f,
                h * 0.12f
            )
        }

        drawPath(
            path = secondWave,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    PurpleColor.copy(alpha = 0.5f),
                    PrimaryBlue.copy(alpha = 0.6f),
                    CyanColor.copy(alpha = 0.3f)
                )
            ),
            style = Stroke(
                width = 1.dp.toPx()
            )
        )

        // Gelombang bagian bawah

        val bottomWave = Path().apply {

            moveTo(
                -w * 0.1f,
                h * 0.97f
            )

            cubicTo(
                w * 0.30f,
                h * 0.78f,
                w * 0.64f,
                h * 1.03f,
                w * 1.1f,
                h * 0.85f
            )

            lineTo(
                w * 1.1f,
                h * 1.1f
            )

            lineTo(
                -w * 0.1f,
                h * 1.1f
            )

            close()
        }

        drawPath(
            path = bottomWave,
            brush = Brush.linearGradient(
                colors = listOf(
                    PurpleColor.copy(alpha = 0.4f),
                    PrimaryBlue.copy(alpha = 0.20f),
                    NavyColor,
                    BackgroundColor
                ),
                start = Offset(
                    0f,
                    h * 0.83f
                ),
                end = Offset(w, h)
            )
        )

        // Garis neon bawah

        val bottomLight = Path().apply {

            moveTo(
                -w * 0.1f,
                h * 0.97f
            )

            cubicTo(
                w * 0.30f,
                h * 0.78f,
                w * 0.64f,
                h * 1.03f,
                w * 1.1f,
                h * 0.85f
            )
        }

        drawPath(
            path = bottomLight,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    PurpleColor,
                    PrimaryBlue.copy(alpha = 0.55f),
                    CyanColor.copy(alpha = 0.3f)
                )
            ),
            style = Stroke(
                width = 1.dp.toPx()
            )
        )
    }
}


// ======================================================
// LOGO CATATANKEUANGANKU
// ======================================================

@Composable
internal fun FinanceLogo() {

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .size(86.dp)
            .shadow(
                elevation = 12.dp,
                shape = shape
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF15466D),
                        NavyColor,
                        BackgroundColor
                    )
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF8AEAFF),
                        CyanColor,
                        PrimaryBlue,
                        PurpleColor
                    )
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.size(56.dp)
        ) {

            val w = size.width
            val h = size.height

            val barWidth = w * 0.17f

            val barHeights = listOf(
                h * 0.25f,
                h * 0.43f,
                h * 0.64f
            )

            barHeights.forEachIndexed {
                    index,
                    barHeight ->

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF87EFFF),
                            CyanColor,
                            PrimaryBlue
                        ),
                        startY = h - barHeight,
                        endY = h
                    ),
                    topLeft = Offset(
                        x = w * (
                                0.12f + index * 0.27f
                                ),
                        y = h - barHeight
                    ),
                    size = Size(
                        barWidth,
                        barHeight
                    ),
                    cornerRadius = CornerRadius(
                        w * 0.035f
                    )
                )
            }

            // Panah pertumbuhan keuangan

            val arrow = Path().apply {

                moveTo(
                    w * 0.10f,
                    h * 0.59f
                )

                quadraticBezierTo(
                    w * 0.50f,
                    h * 0.43f,
                    w * 0.86f,
                    h * 0.08f
                )
            }

            // Efek glow panah

            drawPath(
                path = arrow,
                color = CyanColor.copy(
                    alpha = 0.25f
                ),
                style = Stroke(
                    width = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            drawPath(
                path = arrow,
                color = Color(0xFF8CEEFF),
                style = Stroke(
                    width = 2.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            drawLine(
                color = Color(0xFF8CEEFF),
                start = Offset(
                    w * 0.63f,
                    h * 0.10f
                ),
                end = Offset(
                    w * 0.86f,
                    h * 0.08f
                ),
                strokeWidth = 2.8.dp.toPx(),
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFF8CEEFF),
                start = Offset(
                    w * 0.86f,
                    h * 0.08f
                ),
                end = Offset(
                    w * 0.84f,
                    h * 0.30f
                ),
                strokeWidth = 2.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}


// ======================================================
// INPUT FIELD PREMIUM
// ======================================================

@Composable
internal fun PremiumLoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    iconType: String,
    error: String?,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    enabled: Boolean = true,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {},
    onKeyboardAction: () -> Unit = {}
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,

            modifier = Modifier
                .fillMaxWidth(),

            enabled = enabled,

            singleLine = true,

            isError = error != null,

            shape = RoundedCornerShape(13.dp),

            label = {

                Text(
                    text = placeholder,
                    fontSize = 13.sp
                )
            },

            leadingIcon = {

                LoginIcon(
                    type = iconType,
                    color = Color(0xFF8DDEFF)
                )
            },

            trailingIcon = if (isPassword) {

                {

                    IconButton(
                        enabled = enabled,

                        onClick = onTogglePassword,

                        modifier = Modifier.semantics {

                            contentDescription =
                                if (passwordVisible) {

                                    "Sembunyikan kata sandi"

                                } else {

                                    "Tampilkan kata sandi"
                                }
                        }
                    ) {

                        LoginIcon(
                            type =
                                if (passwordVisible) {

                                    "eye"

                                } else {

                                    "eyeOff"
                                },
                            color = SecondaryText
                        )
                    }
                }

            } else {

                null
            },

            visualTransformation =
                if (
                    isPassword &&
                    !passwordVisible
                ) {

                    PasswordVisualTransformation()

                } else {

                    VisualTransformation.None
                },

            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
                autoCorrectEnabled = false
            ),

            keyboardActions = KeyboardActions(
                onNext = {

                    onKeyboardAction()
                },
                onDone = {

                    onKeyboardAction()
                }
            ),

            colors = OutlinedTextFieldDefaults.colors(

                focusedTextColor = Color.White,

                unfocusedTextColor = Color.White,

                errorTextColor = Color.White,

                disabledTextColor = SecondaryText,

                focusedContainerColor = CardColor,

                unfocusedContainerColor = CardColor,

                errorContainerColor = CardColor,

                disabledContainerColor = CardColor,

                focusedBorderColor = CyanColor,

                unfocusedBorderColor = BorderColor,

                errorBorderColor = ErrorColor,

                focusedLabelColor = CyanColor,

                unfocusedLabelColor = SecondaryText,

                errorLabelColor = ErrorColor,

                cursorColor = CyanColor,

                errorCursorColor = ErrorColor
            )
        )

        // Pesan validasi di bawah input

        if (error != null) {

            Text(
                text = error,
                color = ErrorColor,
                fontSize = 11.sp,
                modifier = Modifier.padding(
                    start = 5.dp,
                    top = 5.dp
                )
            )
        }
    }
}


// ======================================================
// TOMBOL GRADASI BIRU - CYAN - UNGU
// ======================================================

@Composable
internal fun PremiumGradientButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(30.dp)

    Button(
        onClick = onClick,

        enabled = !isLoading,

        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape
            ),

        shape = shape,

        contentPadding = PaddingValues(0.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        )
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF00D5FF),
                            Color(0xFF007BFF),
                            PrimaryBlue,
                            Color(0xFF5637EF),
                            PurpleColor
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(
                                alpha = 0.7f
                            ),
                            Color.White.copy(
                                alpha = 0.08f
                            )
                        )
                    ),
                    shape = shape
                ),

            contentAlignment = Alignment.Center
        ) {

            // Efek pantulan cahaya tombol

            Canvas(
                modifier = Modifier.matchParentSize()
            ) {

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(
                                alpha = 0.23f
                            ),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.60f
                    ),
                    size = Size(
                        size.width,
                        size.height * 0.60f
                    ),
                    cornerRadius = CornerRadius(
                        size.height / 2f
                    )
                )
            }

            if (isLoading) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.Center
                ) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Text(
                        text = "Memproses...",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

            } else {

                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


// ======================================================
// IKON CUSTOM TANPA DEPENDENCY TAMBAHAN
// ======================================================

@Composable
private fun LoginIcon(
    type: String,
    color: Color
) {

    Canvas(
        modifier = Modifier.size(21.dp)
    ) {

        val w = size.width
        val h = size.height

        val lineWidth = 1.5.dp.toPx()

        when (type) {
            // IKON NAMA PENGGUNA UNTUK REGISTER
            "name" -> {
                drawCircle(
                    color = color,
                    radius = w * 0.19f,
                    center = Offset(w * 0.50f, h * 0.27f),
                    style = Stroke(lineWidth)
                )

                val person = Path().apply {
                    moveTo(w * 0.12f, h * 0.90f)
                    cubicTo(
                        w * 0.12f, h * 0.48f,
                        w * 0.88f, h * 0.48f,
                        w * 0.88f, h * 0.90f
                    )
                    close()
                }

                drawPath(
                    path = person,
                    color = color,
                    style = Stroke(
                        width = lineWidth,
                        cap = StrokeCap.Round
                    )
                )
            }


            // IKON EMAIL

            "email" -> {

                drawRoundRect(
                    color = color,

                    topLeft = Offset(
                        w * 0.08f,
                        h * 0.18f
                    ),

                    size = Size(
                        w * 0.84f,
                        h * 0.64f
                    ),

                    cornerRadius = CornerRadius(
                        w * 0.10f
                    ),

                    style = Stroke(lineWidth)
                )

                val envelope = Path().apply {

                    moveTo(
                        w * 0.10f,
                        h * 0.23f
                    )

                    lineTo(
                        w * 0.50f,
                        h * 0.53f
                    )

                    lineTo(
                        w * 0.90f,
                        h * 0.23f
                    )
                }

                drawPath(
                    path = envelope,
                    color = color,
                    style = Stroke(
                        width = lineWidth,
                        cap = StrokeCap.Round
                    )
                )
            }

            // IKON GEMBOK

            "lock" -> {

                drawRoundRect(
                    color = color,

                    topLeft = Offset(
                        w * 0.15f,
                        h * 0.42f
                    ),

                    size = Size(
                        w * 0.70f,
                        h * 0.48f
                    ),

                    cornerRadius = CornerRadius(
                        w * 0.09f
                    ),

                    style = Stroke(lineWidth)
                )

                val lockHandle = Path().apply {

                    moveTo(
                        w * 0.30f,
                        h * 0.42f
                    )

                    cubicTo(
                        w * 0.23f,
                        -h * 0.02f,
                        w * 0.77f,
                        -h * 0.02f,
                        w * 0.70f,
                        h * 0.42f
                    )
                }

                drawPath(
                    path = lockHandle,
                    color = color,
                    style = Stroke(lineWidth)
                )

                drawCircle(
                    color = color,
                    radius = w * 0.055f,
                    center = Offset(
                        w * 0.50f,
                        h * 0.63f
                    )
                )

                drawLine(
                    color = color,
                    start = Offset(
                        w * 0.50f,
                        h * 0.63f
                    ),
                    end = Offset(
                        w * 0.50f,
                        h * 0.74f
                    ),
                    strokeWidth = lineWidth,
                    cap = StrokeCap.Round
                )
            }

            // IKON MATA PASSWORD

            "eye", "eyeOff" -> {

                val eye = Path().apply {

                    moveTo(
                        w * 0.05f,
                        h * 0.50f
                    )

                    quadraticBezierTo(
                        w * 0.50f,
                        -h * 0.10f,
                        w * 0.95f,
                        h * 0.50f
                    )

                    quadraticBezierTo(
                        w * 0.50f,
                        h * 1.10f,
                        w * 0.05f,
                        h * 0.50f
                    )

                    close()
                }

                drawPath(
                    path = eye,
                    color = color,
                    style = Stroke(lineWidth)
                )

                drawCircle(
                    color = color,
                    radius = w * 0.14f,
                    center = Offset(
                        w * 0.50f,
                        h * 0.50f
                    ),
                    style = Stroke(lineWidth)
                )

                if (type == "eyeOff") {

                    drawLine(
                        color = color,
                        start = Offset(
                            w * 0.10f,
                            h * 0.10f
                        ),
                        end = Offset(
                            w * 0.90f,
                            h * 0.90f
                        ),
                        strokeWidth = lineWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}


// ======================================================
// PREVIEW ANDROID STUDIO
// ======================================================

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LoginScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PrimaryBlue,
            background = BackgroundColor,
            surface = CardColor
        )
    ) {

        LoginScreen()
    }
}
