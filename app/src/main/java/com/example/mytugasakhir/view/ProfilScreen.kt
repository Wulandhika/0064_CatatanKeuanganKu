package com.example.mytugasakhir.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ======================================================
// PALET MIDNIGHT BLUE
// ======================================================

private val PFBackground = Color(0xFF070D19)
private val PFNavy = Color(0xFF0B1E3D)
private val PFCard = Color(0xFF12243D)
private val PFBlue = Color(0xFF2563EB)
private val PFCyan = Color(0xFF00BFFF)
private val PFPurple = Color(0xFF8B5CF6)
private val PFMuted = Color(0xFFA6B8D0)
private val PFBorder = Color(0xFF344B69)
private val PFRed = Color(0xFFEF4444)

// ======================================================
// DATA TAMPILAN PROFIL
// ======================================================

data class ProfileUiData(
    val id: Long,
    val name: String,
    val email: String
)

// ======================================================
// HALAMAN PROFIL
// ======================================================

@Composable
fun ProfilScreen(
    profile: ProfileUiData? = null,
    photo: Painter? = null,
    isLoading: Boolean = false,
    isLoggingOut: Boolean = false,
    errorMessage: String? = null,
    onEditClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onTransactionsClick: () -> Unit = {},
    onPlanClick: () -> Unit = {},
    onRetry: () -> Unit = {}
) {

    var showLogoutDialog by remember(profile?.id) {
        mutableStateOf(false)
    }

    // ==================================================
    // KONFIRMASI LOGOUT
    // ==================================================

    if (showLogoutDialog && profile != null) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            containerColor = PFCard,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Keluar Akun?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text =
                        "Apakah kamu yakin ingin keluar? " +
                                "Kamu perlu masuk kembali untuk " +
                                "mengakses data keuanganmu.",
                    color = PFMuted,
                    fontSize = 13.sp,
                    lineHeight = 21.sp
                )
            },
            confirmButton = {
                Button(
                    enabled = !isLoggingOut,
                    onClick = {
                        showLogoutDialog = false
                        if (!isLoggingOut) {
                            onLogoutClick()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PFRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Batal", color = PFCyan)
                }
            }
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = PFBackground,

        topBar = {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(vertical = 20.dp),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "Profil Saya",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },

        bottomBar = {

            FinanceBottomBar(
                selectedIndex = 3,

                onHomeClick = {
                    if (!isLoggingOut) onHomeClick()
                },

                onTransactionsClick = {
                    if (!isLoggingOut) onTransactionsClick()
                },

                onPlanClick = {
                    if (!isLoggingOut) onPlanClick()
                },

                onProfileClick = {}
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

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(
                                rememberScrollState()
                            )
                            .padding(
                                horizontal = 20.dp,
                                vertical = 10.dp
                            )
                    ) {

                        ProfileHeroCard(
                            profile = profile,
                            photo = photo,
                            enabled = !isLoggingOut,
                            onEditClick = onEditClick
                        )

                        Spacer(Modifier.height(25.dp))

                        Text(
                            text = "Informasi Akun",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        ProfileInformationCard(
                            profile = profile
                        )

                        if (errorMessage != null) {

                            Spacer(Modifier.height(16.dp))

                            Text(
                                text = errorMessage,
                                color = Color(0xFFFF7474),
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(12.dp)
                                    )
                                    .background(
                                        PFRed.copy(alpha = 0.08f)
                                    )
                                    .padding(14.dp)
                            )
                        }

                        Spacer(Modifier.height(26.dp))

                        // TOMBOL LOGOUT

                        OutlinedButton(
                            enabled = !isLoggingOut,

                            onClick = {
                                showLogoutDialog = true
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),

                            shape = RoundedCornerShape(15.dp),

                            border = BorderStroke(
                                1.dp,
                                PFRed
                            ),

                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor =
                                        PFRed.copy(alpha = 0.06f),

                                    contentColor =
                                        Color(0xFFFF7474)
                                )
                        ) {

                            if (isLoggingOut) {

                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = PFRed,
                                    strokeWidth = 2.dp
                                )

                                Spacer(Modifier.width(12.dp))
                            }

                            Text(
                                text = if (isLoggingOut) {
                                    "Sedang keluar..."
                                } else {
                                    "Keluar Akun"
                                },

                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(30.dp))

                        Text(
                            text = "CatatanKeuanganKu",
                            color = PFMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "Version 1.0",
                            color = PFMuted.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ======================================================
// KARTU UTAMA PROFIL
// ======================================================

@Composable
private fun ProfileHeroCard(
    profile: ProfileUiData,
    photo: Painter?,
    enabled: Boolean,
    onEditClick: () -> Unit
) {

    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF153B70),
                        PFNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                width = 1.dp,

                brush = Brush.linearGradient(
                    listOf(
                        PFCyan.copy(alpha = 0.6f),
                        PFBlue.copy(alpha = 0.3f),
                        PFPurple.copy(alpha = 0.5f)
                    )
                ),

                shape = shape
            )
            .padding(25.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        ProfileAvatar(
            name = profile.name,
            photo = photo,
            modifier = Modifier.size(108.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = profile.name,
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = profile.email,
            color = PFMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(23.dp))

        Button(
            enabled = enabled,
            onClick = onEditClick,
            shape = RoundedCornerShape(25.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = PFBlue,
                contentColor = Color.White
            ),

            contentPadding = PaddingValues(
                horizontal = 30.dp,
                vertical = 13.dp
            )
        ) {

            Text(
                text = "Edit Profil",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ======================================================
// FOTO PROFIL REUSABLE
// ======================================================

@Composable
internal fun ProfileAvatar(
    name: String,
    photo: Painter?,
    modifier: Modifier = Modifier
) {

    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull() }
        .joinToString("")
        .uppercase(Locale.ROOT)
        .ifBlank { "U" }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .border(
                width = 2.dp,

                brush = Brush.linearGradient(
                    listOf(
                        PFCyan,
                        PFBlue,
                        PFPurple
                    )
                ),

                shape = CircleShape
            )
            .padding(4.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        PFBlue,
                        PFPurple
                    )
                )
            ),

        contentAlignment = Alignment.Center
    ) {

        if (photo != null) {

            Image(
                painter = photo,
                contentDescription = "Foto profil pengguna",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

        } else {

            Text(
                text = initials,
                color = Color.White,
                fontSize = 33.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ======================================================
// INFORMASI AKUN
// ======================================================

@Composable
private fun ProfileInformationCard(
    profile: ProfileUiData
) {

    val shape = RoundedCornerShape(17.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PFCard)
            .border(1.dp, PFBorder, shape)
            .padding(horizontal = 16.dp)
    ) {

        ProfileInfoRow(
            label = "Nama Lengkap",
            value = profile.name,
            iconType = "profile"
        )

        HorizontalDivider(color = PFBorder)

        ProfileInfoRow(
            label = "Email",
            value = profile.email,
            iconType = "email"
        )
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String,
    iconType: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PFCyan.copy(alpha = 0.09f)),

            contentAlignment = Alignment.Center
        ) {

            if (iconType == "email") {

                Text(
                    text = "@",
                    color = PFCyan,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

            } else {

                FinanceIcon(
                    type = "profile",
                    color = PFCyan,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = label,
                color = PFMuted,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = value,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ======================================================
// STATUS LOADING DAN ERROR
// ======================================================

@Composable
internal fun ProfileStatusContent(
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
                color = PFCyan
            )

        } else {

            ProfileAvatar(
                name = "",
                photo = null,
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
            color = PFMuted,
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
// PREVIEW PROFIL
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ProfilScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PFBlue,
            background = PFBackground,
            surface = PFCard
        )
    ) {

        ProfilScreen(
            profile = ProfileUiData(
                id = 1,
                name = "Wulandhika Kurnaliawati",
                email = "wulan@example.com"
            )
        )
    }
}
