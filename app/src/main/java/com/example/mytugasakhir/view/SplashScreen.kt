
package com.example.mytugasakhir.view

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val SplashBackground = Color(0xFF070D19)
private val SplashNavy = Color(0xFF0B1E3D)
private val SplashBlue = Color(0xFF2563EB)
private val SplashCyan = Color(0xFF00BFFF)
private val SplashPurple = Color(0xFF8B5CF6)
private val SplashText = Color(0xFFA6B8D0)


// ======================================================
// HALAMAN SPLASH SCREEN
// ======================================================

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit = {},
    isSessionChecking: Boolean = false
) {

    val isPreview = LocalInspectionMode.current

    // Menyimpan callback terbaru
    val currentOnFinished by rememberUpdatedState(
        onSplashFinished
    )

    // Animasi transparansi
    val alphaAnimation = remember {
        Animatable(
            if (isPreview) 1f else 0f
        )
    }

    // Animasi ukuran logo
    val scaleAnimation = remember {
        Animatable(
            if (isPreview) 1f else 0.85f
        )
    }

    // Animasi progress bar
    val progressAnimation = remember {
        Animatable(
            if (isPreview) 0.75f else 0f
        )
    }

    var animationFinished by remember {
        mutableStateOf(false)
    }


    // ==================================================
    // PROSES ANIMASI SPLASH
    // ==================================================

    LaunchedEffect(Unit) {

        if (!isPreview) {

            launch {

                alphaAnimation.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 650,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            launch {

                scaleAnimation.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 750,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            progressAnimation.animateTo(
                targetValue = 0.85f,
                animationSpec = tween(
                    durationMillis = 1600,
                    easing = FastOutSlowInEasing
                )
            )

            animationFinished = true
        }
    }


    // ==================================================
    // MENUNGGU PEMERIKSAAN SESI
    // ==================================================

    LaunchedEffect(
        animationFinished,
        isSessionChecking
    ) {

        if (
            !isPreview &&
            animationFinished &&
            !isSessionChecking
        ) {

            progressAnimation.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 300
                )
            )

            delay(200)

            currentOnFinished()
        }
    }


    // ==================================================
    // TAMPILAN SPLASH SCREEN
    // ==================================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBackground)
    ) {

        // Menggunakan background yang sama
        // dengan Login dan Register.

        MidnightWaveBackground(
            modifier = Modifier.matchParentSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {

            val availableHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(horizontal = 24.dp),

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

                    // ==============================
                    // LOGO APLIKASI
                    // ==============================

                    Box(
                        modifier = Modifier.graphicsLayer {

                            alpha = alphaAnimation.value

                            scaleX = scaleAnimation.value

                            scaleY = scaleAnimation.value
                        },

                        contentAlignment =
                            Alignment.Center
                    ) {

                        FinanceLogo()
                    }

                    Spacer(
                        modifier = Modifier.height(26.dp)
                    )


                    // ==============================
                    // NAMA APLIKASI
                    // ==============================

                    Text(
                        text = "CatatanKeuanganKu",

                        color = Color.White,

                        fontSize = 27.sp,

                        fontWeight = FontWeight.Bold,

                        letterSpacing = (-0.8).sp,

                        textAlign = TextAlign.Center,

                        modifier = Modifier.graphicsLayer {
                            alpha = alphaAnimation.value
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )


                    // ==============================
                    // TAGLINE APLIKASI
                    // ==============================

                    Text(
                        text =
                            "Atur, Catat, dan Wujudkan\n" +
                                    "Tujuan Finansialmu",

                        color = Color(0xFFCBD5E1),

                        fontSize = 15.sp,

                        lineHeight = 24.sp,

                        textAlign = TextAlign.Center,

                        modifier = Modifier.graphicsLayer {
                            alpha = alphaAnimation.value
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(42.dp)
                    )


                    // ==============================
                    // PROGRESS BAR
                    // ==============================

                    SplashProgressBar(
                        progress = progressAnimation.value
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )


                    // ==============================
                    // INFORMASI LOADING
                    // ==============================

                    Text(
                        text = if (isSessionChecking) {
                            "Memeriksa sesi pengguna..."
                        } else {
                            "Menyiapkan aplikasi..."
                        },

                        color = SplashText,

                        fontSize = 11.sp,

                        textAlign = TextAlign.Center,

                        modifier = Modifier.graphicsLayer {
                            alpha = alphaAnimation.value
                        }
                    )
                }
            }
        }
    }
}


// ======================================================
// PROGRESS BAR MIDNIGHT BLUE
// ======================================================

@Composable
private fun SplashProgressBar(
    progress: Float
) {

    val shape = RoundedCornerShape(50)

    Box(
        modifier = Modifier
            .width(140.dp)
            .height(5.dp)
            .clip(shape)
            .background(SplashNavy)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(
                    progress.coerceIn(0f, 1f)
                )
                .fillMaxHeight()
                .clip(shape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            SplashPurple,
                            SplashBlue,
                            SplashCyan,
                            Color(0xFF91EFFF)
                        )
                    )
                )
        )
    }
}


// ======================================================
// PREVIEW ANDROID STUDIO
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SplashScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SplashBlue,
            background = SplashBackground,
            surface = SplashNavy
        )
    ) {

        SplashScreen()
    }
}
