package com.example.mytugasakhir.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MidnightBlueColors {
    val Background = Color(0xFF070D19)
    val Navy = Color(0xFF0B1E3D)
    val Card = Color(0xFF12243D)

    val Primary = Color(0xFF2563EB)
    val Cyan = Color(0xFF00BFFF)
    val Purple = Color(0xFF8B5CF6)

    val Income = Color(0xFF10B981)
    val Expense = Color(0xFFEF4444)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9FB3CC)
}

private val MidnightColorScheme = darkColorScheme(
    primary = MidnightBlueColors.Primary,
    onPrimary = Color.White,

    secondary = MidnightBlueColors.Cyan,
    onSecondary = MidnightBlueColors.Background,

    tertiary = MidnightBlueColors.Purple,

    background = MidnightBlueColors.Background,
    onBackground = MidnightBlueColors.TextPrimary,

    surface = MidnightBlueColors.Navy,
    onSurface = MidnightBlueColors.TextPrimary,

    surfaceVariant = MidnightBlueColors.Card,
    onSurfaceVariant = MidnightBlueColors.TextSecondary,

    error = MidnightBlueColors.Expense,
    onError = Color.White
)

@Composable
fun CatatanKeuanganKuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MidnightColorScheme,
        typography = Typography(),
        content = content
    )
}
