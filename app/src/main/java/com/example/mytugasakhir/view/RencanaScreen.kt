package com.example.mytugasakhir.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ======================================================
// PALET WARNA MIDNIGHT BLUE
// ======================================================

private val PlanBackground = Color(0xFF070D19)
private val PlanNavy = Color(0xFF0B1E3D)
private val PlanCard = Color(0xFF12243D)
private val PlanBlue = Color(0xFF2563EB)
private val PlanCyan = Color(0xFF00BFFF)
private val PlanPurple = Color(0xFF8B5CF6)
private val PlanMuted = Color(0xFFA6B8D0)
private val PlanBorder = Color(0xFF344B69)


// ======================================================
// HALAMAN RENCANA
// ======================================================

@Composable
fun RencanaScreen(
    onSavingsClick: () -> Unit = {},
    onBudgetClick: () -> Unit = {},
    onBillsClick: () -> Unit = {},
    onCategoryClick: () -> Unit = {},
    onReportClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onTransactionsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    Scaffold(

        containerColor = PlanBackground,

        bottomBar = {

            FinanceBottomBar(
                selectedIndex = 2,

                onHomeClick = onHomeClick,

                onTransactionsClick =
                    onTransactionsClick,

                onPlanClick = {},

                onProfileClick = onProfileClick
            )
        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PlanNavy,
                            PlanBackground,
                            PlanBackground
                        )
                    )
                )
                .padding(innerPadding)
        ) {

            PlanBackgroundDecoration(
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal = 18.dp,
                        vertical = 20.dp
                    )
            ) {

                // ======================================
                // HEADER HALAMAN
                // ======================================

                Text(
                    text = "Rencana",

                    color = Color.White,

                    fontSize = 29.sp,

                    fontWeight = FontWeight.Bold,

                    letterSpacing = (-0.5).sp
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text =
                        "Rencanakan, atur, dan wujudkan\n" +
                                "tujuan finansialmu",

                    color = PlanMuted,

                    fontSize = 14.sp,

                    lineHeight = 21.sp
                )

                Spacer(
                    modifier = Modifier.height(28.dp)
                )


                // ======================================
                // MENU TARGET TABUNGAN
                // ======================================

                PlanMenuCard(
                    title = "Target Tabungan",

                    description =
                        "Buat dan kelola target tabungan",

                    iconType = "target",

                    onClick = onSavingsClick
                )

                Spacer(
                    modifier = Modifier.height(13.dp)
                )


                // ======================================
                // MENU ANGGARAN BULANAN
                // ======================================

                PlanMenuCard(
                    title = "Anggaran Bulanan",

                    description =
                        "Atur batas pengeluaran bulanan",

                    iconType = "budget",

                    onClick = onBudgetClick
                )

                Spacer(
                    modifier = Modifier.height(13.dp)
                )


                // ======================================
                // MENU TAGIHAN
                // ======================================

                PlanMenuCard(
                    title = "Tagihan",

                    description =
                        "Catat dan kelola tagihan rutin",

                    iconType = "bill",

                    onClick = onBillsClick
                )

                Spacer(
                    modifier = Modifier.height(13.dp)
                )


                // ======================================
                // MENU KATEGORI
                // ======================================

                PlanMenuCard(
                    title = "Kategori",

                    description =
                        "Kelola kategori pemasukan " +
                                "dan pengeluaran",

                    iconType = "category",

                    onClick = onCategoryClick
                )

                Spacer(
                    modifier = Modifier.height(13.dp)
                )


                // ======================================
                // MENU LAPORAN LOKAL
                // ======================================

                PlanMenuCard(
                    title = "Laporan (TXT / CSV)",

                    description =
                        "Ekspor dan baca laporan " +
                                "keuangan lokal",

                    iconType = "report",

                    onClick = onReportClick
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )
            }
        }
    }
}


// ======================================================
// KARTU MENU RENCANA REUSABLE
// ======================================================

@Composable
private fun PlanMenuCard(
    title: String,
    description: String,
    iconType: String,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF172E4D),
                        PlanCard,
                        Color(0xFF101C32)
                    )
                )
            )
            .border(
                width = 1.dp,

                brush = Brush.linearGradient(
                    colors = listOf(
                        PlanBlue.copy(alpha = 0.45f),
                        PlanBorder,
                        PlanPurple.copy(alpha = 0.22f)
                    )
                ),

                shape = shape
            )
            .clickable(
                role = Role.Button,

                onClick = onClick
            )
            .padding(
                horizontal = 13.dp,
                vertical = 15.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        // KONTAINER IKON

        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF164779),
                            PlanNavy,
                            Color(0xFF142448)
                        )
                    )
                )
                .border(
                    width = 1.dp,

                    color = PlanCyan.copy(
                        alpha = 0.20f
                    ),

                    shape = RoundedCornerShape(14.dp)
                ),

            contentAlignment = Alignment.Center
        ) {

            PlanMenuIcon(
                type = iconType,

                color = PlanCyan,

                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(
            modifier = Modifier.width(13.dp)
        )


        // JUDUL DAN DESKRIPSI

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,

                color = Color.White,

                fontSize = 16.sp,

                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = description,

                color = PlanMuted,

                fontSize = 11.sp,

                lineHeight = 17.sp
            )
        }

        Spacer(
            modifier = Modifier.width(7.dp)
        )


        // IKON PANAH MENU

        FinanceIcon(
            type = "chevron",

            color = PlanCyan,

            modifier = Modifier.size(20.dp)
        )
    }
}


// ======================================================
// DEKORASI BACKGROUND
// ======================================================

@Composable
private fun PlanBackgroundDecoration(
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        // Cahaya biru pada bagian kanan atas.

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    PlanBlue.copy(alpha = 0.18f),
                    Color.Transparent
                ),

                center = Offset(
                    w * 0.95f,
                    h * 0.04f
                ),

                radius = w * 0.75f
            ),

            radius = w * 0.75f,

            center = Offset(
                w * 0.95f,
                h * 0.04f
            )
        )


        // Ornamen gelombang tipis.

        val wave = Path().apply {

            moveTo(
                w * 0.35f,
                0f
            )

            cubicTo(
                w * 0.55f,
                h * 0.14f,
                w * 0.85f,
                h * 0.02f,
                w * 1.10f,
                h * 0.16f
            )

            lineTo(
                w * 1.10f,
                0f
            )

            close()
        }

        drawPath(
            path = wave,

            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    PlanPurple.copy(alpha = 0.10f),
                    PlanBlue.copy(alpha = 0.20f),
                    PlanCyan.copy(alpha = 0.12f)
                )
            )
        )
    }
}


// ======================================================
// CUSTOM ICON MENU RENCANA
// ======================================================

@Composable
internal fun PlanMenuIcon(
    type: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        val strokeWidth = 1.8.dp.toPx()

        fun point(
            x: Float,
            y: Float
        ): Offset {

            return Offset(
                w * x,
                h * y
            )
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

                strokeWidth = strokeWidth,

                cap = StrokeCap.Round
            )
        }


        when (type) {

            // ==========================================
            // IKON TARGET TABUNGAN
            // ==========================================

            "target" -> {

                drawCircle(
                    color = color,

                    radius = w * 0.39f,

                    center = point(
                        0.43f,
                        0.57f
                    ),

                    style = Stroke(strokeWidth)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.24f,

                    center = point(
                        0.43f,
                        0.57f
                    ),

                    style = Stroke(strokeWidth)
                )

                drawCircle(
                    color = color,

                    radius = w * 0.075f,

                    center = point(
                        0.43f,
                        0.57f
                    )
                )

                line(
                    0.43f, 0.57f,
                    0.92f, 0.08f
                )

                line(
                    0.92f, 0.08f,
                    0.92f, 0.32f
                )

                line(
                    0.92f, 0.08f,
                    0.68f, 0.08f
                )
            }


            // ==========================================
            // IKON ANGGARAN BULANAN
            // ==========================================

            "budget" -> {

                val heights = listOf(
                    0.32f,
                    0.57f,
                    0.82f
                )

                heights.forEachIndexed { index, bar ->

                    val x =
                        0.08f + index * 0.30f

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                color,
                                PlanBlue
                            ),

                            startY = h * (0.92f - bar),

                            endY = h * 0.92f
                        ),

                        topLeft = Offset(
                            w * x,
                            h * (0.92f - bar)
                        ),

                        size = Size(
                            w * 0.20f,
                            h * bar
                        ),

                        cornerRadius = CornerRadius(
                            w * 0.035f
                        )
                    )
                }
            }


            // ==========================================
            // IKON TAGIHAN
            // ==========================================

            "bill" -> {

                drawRoundRect(
                    color = color,

                    topLeft = point(
                        0.10f,
                        0.20f
                    ),

                    size = Size(
                        w * 0.80f,
                        h * 0.72f
                    ),

                    cornerRadius = CornerRadius(
                        w * 0.08f
                    ),

                    style = Stroke(strokeWidth)
                )

                line(
                    0.10f, 0.40f,
                    0.90f, 0.40f
                )

                line(
                    0.30f, 0.06f,
                    0.30f, 0.30f
                )

                line(
                    0.70f, 0.06f,
                    0.70f, 0.30f
                )

                for (row in 0..1) {

                    for (column in 0..2) {

                        drawRoundRect(
                            color = color,

                            topLeft = point(
                                0.23f + column * 0.21f,
                                0.52f + row * 0.19f
                            ),

                            size = Size(
                                w * 0.12f,
                                h * 0.10f
                            ),

                            cornerRadius = CornerRadius(
                                w * 0.025f
                            )
                        )
                    }
                }
            }


            // ==========================================
            // IKON KATEGORI
            // ==========================================

            "category" -> {

                for (row in 0..1) {

                    for (column in 0..1) {

                        drawRoundRect(
                            color = color,

                            topLeft = point(
                                0.08f + column * 0.48f,
                                0.08f + row * 0.48f
                            ),

                            size = Size(
                                w * 0.36f,
                                h * 0.36f
                            ),

                            cornerRadius = CornerRadius(
                                w * 0.07f
                            ),

                            style = Stroke(strokeWidth)
                        )
                    }
                }
            }


            // ==========================================
            // IKON LAPORAN
            // ==========================================

            "report" -> {

                line(
                    0.50f, 0.08f,
                    0.50f, 0.65f
                )

                line(
                    0.25f, 0.40f,
                    0.50f, 0.65f
                )

                line(
                    0.75f, 0.40f,
                    0.50f, 0.65f
                )

                val downloadTray = Path().apply {

                    moveTo(
                        w * 0.10f,
                        h * 0.63f
                    )

                    lineTo(
                        w * 0.10f,
                        h * 0.91f
                    )

                    lineTo(
                        w * 0.90f,
                        h * 0.91f
                    )

                    lineTo(
                        w * 0.90f,
                        h * 0.63f
                    )
                }

                drawPath(
                    path = downloadTray,

                    color = color,

                    style = Stroke(
                        width = strokeWidth,

                        cap = StrokeCap.Round
                    )
                )
            }
        }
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
private fun RencanaScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PlanBlue,
            background = PlanBackground,
            surface = PlanCard
        )
    ) {

        RencanaScreen()
    }
}
