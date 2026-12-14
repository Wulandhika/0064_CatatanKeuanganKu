package com.example.mytugasakhir.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// ======================================================
// PALET MIDNIGHT BLUE
// ======================================================

private val RPBackground = Color(0xFF070D19)
private val RPNavy = Color(0xFF0B1E3D)
private val RPCard = Color(0xFF12243D)
private val RPBlue = Color(0xFF2563EB)
private val RPCyan = Color(0xFF00BFFF)
private val RPPurple = Color(0xFF8B5CF6)
private val RPGreen = Color(0xFF10B981)
private val RPRed = Color(0xFFEF4444)
private val RPMuted = Color(0xFFA6B8D0)
private val RPBorder = Color(0xFF344B69)

// ======================================================
// DATA TAMPILAN LAPORAN
// ======================================================

data class ReportUiData(
    val month: Int,
    val year: Int,
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val transactionCount: Int = 0
) {
    val balance: BigDecimal
        get() = totalIncome.subtract(totalExpense)
}

// ======================================================
// DATA FILE LAPORAN LOKAL
// ======================================================

data class LocalReportUiData(
    val fileName: String,
    val content: String
)

enum class ReportFileFormat(
    val extension: String
) {
    TXT("txt"),
    CSV("csv")
}

// ======================================================
// HALAMAN LAPORAN
// ======================================================

@Composable
fun LaporanScreen(
    report: ReportUiData? = null,
    localReport: LocalReportUiData? = null,
    initialMonth: Int = YearMonth.now().monthValue,
    initialYear: Int = YearMonth.now().year,
    isLoading: Boolean = false,
    isExporting: Boolean = false,
    isReading: Boolean = false,
    backendReady: Boolean = false,
    errorMessage: String? = null,
    successMessage: String? = null,
    onBackClick: () -> Unit = {},
    onPeriodChanged: (Int, Int) -> Unit = { _, _ -> },
    onExportFile: (Uri, ReportFileFormat, Int, Int) -> Unit =
        { _, _, _, _ -> },
    onReadFile: (Uri) -> Unit = {},
    onCloseReport: () -> Unit = {},
    onRetry: () -> Unit = {}
) {

    var selectedMonth by rememberSaveable {
        mutableStateOf(initialMonth.coerceIn(1, 12))
    }

    var selectedYear by rememberSaveable {
        mutableStateOf(initialYear)
    }

    var pendingMonth by rememberSaveable {
        mutableStateOf(initialMonth)
    }

    var pendingYear by rememberSaveable {
        mutableStateOf(initialYear)
    }

    var localMessage by remember {
        mutableStateOf<String?>(null)
    }

    val period = YearMonth.of(
        selectedYear,
        selectedMonth
    )

    val isBusy = isExporting || isReading

    // Hanya tampilkan laporan yang sesuai periode.

    val currentReport = report?.takeIf {
        it.month == selectedMonth &&
                it.year == selectedYear
    }

    // ==================================================
    // STORAGE ACCESS FRAMEWORK - EKSPOR TXT
    // ==================================================

    val txtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "text/plain"
        )
    ) { uri: Uri? ->

        if (uri != null) {

            onExportFile(
                uri,
                ReportFileFormat.TXT,
                pendingMonth,
                pendingYear
            )
        }
    }

    // ==================================================
    // STORAGE ACCESS FRAMEWORK - EKSPOR CSV
    // ==================================================

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "text/csv"
        )
    ) { uri: Uri? ->

        if (uri != null) {

            onExportFile(
                uri,
                ReportFileFormat.CSV,
                pendingMonth,
                pendingYear
            )
        }
    }

    // ==================================================
    // STORAGE ACCESS FRAMEWORK - BACA FILE
    // ==================================================

    val readLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->

        if (uri != null) {
            onReadFile(uri)
        }
    }

    // ==================================================
    // PERUBAHAN PERIODE
    // ==================================================

    fun changePeriod(offset: Long) {

        if (isBusy || isLoading) return

        val newPeriod = period.plusMonths(offset)

        selectedMonth = newPeriod.monthValue
        selectedYear = newPeriod.year

        localMessage = null

        onPeriodChanged(
            selectedMonth,
            selectedYear
        )
    }

    // ==================================================
    // MEMULAI EKSPOR
    // ==================================================

    fun exportReport(format: ReportFileFormat) {

        if (isBusy || isLoading) return

        localMessage = null

        if (!backendReady) {

            localMessage =
                "Server belum terhubung. " +
                        "Laporan belum dapat diekspor."

            return
        }

        if (currentReport == null) {

            localMessage =
                "Data laporan belum tersedia."

            return
        }

        if (currentReport.transactionCount == 0) {

            localMessage =
                "Belum ada transaksi pada periode ini."

            return
        }

        pendingMonth = selectedMonth
        pendingYear = selectedYear

        val fileName =
            "CatatanKeuanganKu_" +
                    "${selectedYear}_" +
                    "${selectedMonth.toString().padStart(2, '0')}" +
                    ".${format.extension}"

        when (format) {

            ReportFileFormat.TXT -> {
                txtLauncher.launch(fileName)
            }

            ReportFileFormat.CSV -> {
                csvLauncher.launch(fileName)
            }
        }
    }

    // ==================================================
    // DIALOG BACA LAPORAN LOKAL
    // ==================================================

    if (localReport != null) {

        LocalReportDialog(
            report = localReport,
            onClose = onCloseReport
        )
    }

    // ==================================================
    // TAMPILAN UTAMA
    // ==================================================

    Scaffold(
        containerColor = RPBackground,

        topBar = {

            CategoryPageHeader(
                title = "Laporan Keuangan",
                enabled = !isBusy,
                onBackClick = onBackClick
            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                )
        ) {

            // ==========================================
            // PERIODE LAPORAN
            // ==========================================

            Text(
                text = "Periode Laporan",
                color = RPMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(9.dp))

            ReportPeriodSelector(
                period = period,
                enabled = !isBusy && !isLoading,

                onPrevious = {
                    changePeriod(-1)
                },

                onNext = {
                    changePeriod(1)
                }
            )

            Spacer(Modifier.height(18.dp))

            // ==========================================
            // RINGKASAN LAPORAN
            // ==========================================

            when {

                isLoading -> {

                    ReportLoadingCard()
                }

                currentReport == null -> {

                    ReportUnavailableCard(
                        onRetry = onRetry
                    )
                }

                else -> {

                    ReportSummaryCard(
                        report = currentReport
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ==========================================
            // EKSPOR LAPORAN
            // ==========================================

            Text(
                text = "Ekspor Laporan",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(7.dp))

            Text(
                text =
                    "Simpan laporan keuangan sesuai " +
                            "periode yang dipilih.",

                color = RPMuted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(15.dp))

            ReportExportCard(
                title = "Laporan TXT",
                description = "Format teks yang mudah dibaca",
                format = "TXT",
                accent = RPCyan,
                enabled = !isBusy && !isLoading,

                onClick = {
                    exportReport(ReportFileFormat.TXT)
                }
            )

            Spacer(Modifier.height(12.dp))

            ReportExportCard(
                title = "Laporan CSV",
                description =
                    "Dapat dibuka dengan aplikasi spreadsheet",
                format = "CSV",
                accent = RPGreen,
                enabled = !isBusy && !isLoading,

                onClick = {
                    exportReport(ReportFileFormat.CSV)
                }
            )

            Spacer(Modifier.height(28.dp))

            // ==========================================
            // BACA LAPORAN LOKAL
            // ==========================================

            Text(
                text = "Laporan Lokal",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text =
                    "Buka kembali laporan TXT atau CSV " +
                            "yang telah tersimpan pada perangkat.",

                color = RPMuted,
                fontSize = 12.sp,
                lineHeight = 19.sp
            )

            Spacer(Modifier.height(18.dp))

            PremiumGradientButton(
                text = "Buka File Laporan",
                isLoading = isReading || isExporting,

                onClick = {

                    if (!isBusy) {

                        localMessage = null

                        readLauncher.launch(
                            arrayOf(
                                "text/plain",
                                "text/csv",
                                "text/comma-separated-values",
                                "application/csv"
                            )
                        )
                    }
                }
            )

            // ==========================================
            // INDIKATOR PROSES
            // ==========================================

            if (isBusy) {

                Spacer(Modifier.height(18.dp))

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = RPCyan,
                    trackColor = RPCard
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isExporting) {
                        "Menyimpan laporan..."
                    } else {
                        "Membaca laporan..."
                    },

                    color = RPMuted,
                    fontSize = 12.sp
                )
            }

            // ==========================================
            // PESAN ERROR
            // ==========================================

            val message = localMessage ?: errorMessage

            if (message != null) {

                Spacer(Modifier.height(16.dp))

                ReportMessage(
                    message = message,
                    color = RPRed
                )
            }

            // ==========================================
            // PESAN BERHASIL
            // ==========================================

            if (
                successMessage != null &&
                message == null
            ) {

                Spacer(Modifier.height(16.dp))

                ReportMessage(
                    message = successMessage,
                    color = RPGreen
                )
            }

            Spacer(Modifier.height(22.dp))

            // ==========================================
            // INFORMASI PENYIMPANAN
            // ==========================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(RPNavy)
                    .border(
                        1.dp,
                        RPCyan.copy(alpha = 0.2f),
                        RoundedCornerShape(13.dp)
                    )
                    .padding(14.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "ⓘ",
                    color = RPCyan,
                    fontSize = 24.sp
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text =
                        "Laporan disimpan di lokasi yang kamu pilih. " +
                                "Jaga kerahasiaan file karena berisi " +
                                "informasi keuangan pribadi.",

                    color = RPMuted,
                    fontSize = 11.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ======================================================
// PEMILIH PERIODE LAPORAN
// ======================================================

@Composable
private fun ReportPeriodSelector(
    period: YearMonth,
    enabled: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {

    val periodLabel = period.format(
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale("id", "ID")
        )
    )

    val shape = RoundedCornerShape(13.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RPCard)
            .border(1.dp, RPBorder, shape),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        IconButton(
            enabled = enabled,
            onClick = onPrevious
        ) {

            FinanceIcon(
                type = "back",
                color = RPCyan,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = periodLabel,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            enabled = enabled,
            onClick = onNext
        ) {

            FinanceIcon(
                type = "chevron",
                color = RPCyan,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ======================================================
// RINGKASAN LAPORAN KEUANGAN
// ======================================================

@Composable
private fun ReportSummaryCard(
    report: ReportUiData
) {

    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF153B70),
                        RPNavy,
                        Color(0xFF211D43)
                    )
                )
            )
            .border(
                1.dp,
                RPCyan.copy(alpha = 0.35f),
                shape
            )
            .padding(22.dp)
    ) {

        Text(
            text = "Saldo Bersih Periode",
            color = RPMuted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = savingsRupiah(report.balance),

            color = if (report.balance.signum() < 0) {
                RPRed
            } else {
                Color.White
            },

            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        HorizontalDivider(color = RPBorder)

        Spacer(Modifier.height(18.dp))

        ReportAmountRow(
            title = "Total Pemasukan",
            amount = report.totalIncome,
            iconType = "income",
            accent = RPGreen
        )

        Spacer(Modifier.height(18.dp))

        ReportAmountRow(
            title = "Total Pengeluaran",
            amount = report.totalExpense,
            iconType = "expense",
            accent = RPRed
        )

        Spacer(Modifier.height(20.dp))

        HorizontalDivider(color = RPBorder)

        Spacer(Modifier.height(12.dp))

        Text(
            text = "${report.transactionCount} transaksi tercatat",
            color = RPMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ReportAmountRow(
    title: String,
    amount: BigDecimal,
    iconType: String,
    accent: Color
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    accent.copy(alpha = 0.12f)
                ),

            contentAlignment = Alignment.Center
        ) {

            FinanceIcon(
                type = iconType,
                color = accent,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(13.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = RPMuted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = savingsRupiah(amount),
                color = accent,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ======================================================
// KARTU EKSPOR LAPORAN
// ======================================================

@Composable
private fun ReportExportCard(
    title: String,
    description: String,
    format: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RPCard)
            .border(1.dp, RPBorder, shape)
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(16.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    accent.copy(alpha = 0.12f)
                ),

            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                PlanMenuIcon(
                    type = "report",
                    color = accent,
                    modifier = Modifier.size(25.dp)
                )

                Text(
                    text = format,
                    color = accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.width(13.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = description,
                color = RPMuted,
                fontSize = 11.sp,
                lineHeight = 17.sp
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = "↓",
            color = accent,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ======================================================
// KONDISI LOADING
// ======================================================

@Composable
private fun ReportLoadingCard() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(RPCard)
            .padding(vertical = 50.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        CircularProgressIndicator(
            color = RPCyan
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Memuat laporan...",
            color = RPMuted,
            fontSize = 13.sp
        )
    }
}

// ======================================================
// LAPORAN BELUM TERSEDIA
// ======================================================

@Composable
private fun ReportUnavailableCard(
    onRetry: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(RPCard)
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        PlanMenuIcon(
            type = "report",
            color = RPCyan,
            modifier = Modifier.size(48.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Laporan belum tersedia",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Data laporan periode ini belum dimuat.",
            color = RPMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        TextButton(
            onClick = onRetry
        ) {
            Text("Coba Lagi", color = RPCyan)
        }
    }
}

// ======================================================
// PESAN STATUS
// ======================================================

@Composable
private fun ReportMessage(
    message: String,
    color: Color
) {

    Text(
        text = message,
        color = color,
        fontSize = 12.sp,
        lineHeight = 19.sp,

        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                color.copy(alpha = 0.08f)
            )
            .padding(14.dp)
    )
}

// ======================================================
// DIALOG BACA LAPORAN LOKAL
// ======================================================

@Composable
private fun LocalReportDialog(
    report: LocalReportUiData,
    onClose: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onClose,

        containerColor = RPCard,

        shape = RoundedCornerShape(20.dp),

        title = {

            Column {

                Text(
                    text = "Laporan Lokal",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = report.fileName,
                    color = RPCyan,
                    fontSize = 11.sp
                )
            }
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RPBackground)
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(14.dp)
            ) {

                Text(
                    text = report.content.ifBlank {
                        "File tidak memiliki isi."
                    },

                    color = Color.White,

                    fontSize = 11.sp,

                    lineHeight = 18.sp,

                    fontFamily = FontFamily.Monospace
                )
            }
        },

        confirmButton = {

            TextButton(
                onClick = onClose
            ) {

                Text(
                    text = "Tutup",
                    color = RPCyan
                )
            }
        }
    )
}

// ======================================================
// PREVIEW LAPORAN
// ======================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LaporanScreenPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = RPBlue,
            background = RPBackground,
            surface = RPCard
        )
    ) {

        LaporanScreen(
            initialMonth = 12,
            initialYear = 2026,

            report = ReportUiData(
                month = 12,
                year = 2026,
                totalIncome = BigDecimal("15000000"),
                totalExpense = BigDecimal("5250000"),
                transactionCount = 24
            )
        )
    }
}

// ======================================================
// PREVIEW LAPORAN KOSONG
// ======================================================

@Preview(
    showBackground = true,
    name = "Laporan Kosong"
)
@Composable
private fun EmptyReportPreview() {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = RPBlue,
            background = RPBackground,
            surface = RPCard
        )
    ) {

        LaporanScreen(
            report = ReportUiData(
                month = YearMonth.now().monthValue,
                year = YearMonth.now().year
            )
        )
    }
}
