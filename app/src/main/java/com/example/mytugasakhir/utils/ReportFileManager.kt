package com.example.mytugasakhir.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.mytugasakhir.view.LocalReportUiData
import com.example.mytugasakhir.view.ReportFileFormat
import com.example.mytugasakhir.view.TransactionUiItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class ReportFileManager(context: Context) {

    private val resolver =
        context.applicationContext.contentResolver

    companion object {
        private const val MAX_FILE_SIZE = 5 * 1024 * 1024

        private val INDONESIAN_LOCALE =
            Locale.forLanguageTag("id-ID")
    }

    // =========================================
    // EKSPOR LAPORAN
    // =========================================

    suspend fun exportReport(
        uri: Uri,
        format: ReportFileFormat,
        month: Int,
        year: Int,
        transactions: List<TransactionUiItem>
    ) = withContext(Dispatchers.IO) {

        val period = YearMonth.of(year, month)

        val filteredTransactions = transactions
            .filter { transaction ->
                val date = runCatching {
                    LocalDate.parse(transaction.date)
                }.getOrNull()

                date != null &&
                        YearMonth.from(date) == period
            }
            .sortedBy { it.date }

        require(filteredTransactions.isNotEmpty()) {
            "Tidak ada transaksi pada periode yang dipilih."
        }

        val content = when (format) {
            ReportFileFormat.TXT -> createTxtReport(
                period,
                filteredTransactions
            )

            ReportFileFormat.CSV -> createCsvReport(
                filteredTransactions
            )
        }

        val bytes = content.toByteArray(Charsets.UTF_8)

        require(bytes.size <= MAX_FILE_SIZE) {
            "Ukuran laporan melebihi batas 5 MB."
        }

        val outputStream = resolver.openOutputStream(uri, "wt")
            ?: throw IOException(
                "File laporan tidak dapat dibuka."
            )

        outputStream.use { stream ->
            stream.write(bytes)
            stream.flush()
        }
    }

    // =========================================
    // MEMBUAT LAPORAN TXT
    // =========================================

    private fun createTxtReport(
        period: YearMonth,
        transactions: List<TransactionUiItem>
    ): String {

        val totalIncome = transactions
            .filter { it.type == "income" }
            .fold(BigDecimal.ZERO) { total, transaction ->
                total.add(transaction.amount)
            }

        val totalExpense = transactions
            .filter { it.type == "expense" }
            .fold(BigDecimal.ZERO) { total, transaction ->
                total.add(transaction.amount)
            }

        val balance = totalIncome.subtract(totalExpense)

        val periodName = period.format(
            DateTimeFormatter.ofPattern(
                "MMMM yyyy",
                INDONESIAN_LOCALE
            )
        )

        return buildString {

            appendLine("========================================")
            appendLine("          CATATANKEUANGANKU")
            appendLine("         LAPORAN TRANSAKSI")
            appendLine("========================================")
            appendLine()

            appendLine("Periode: $periodName")
            appendLine("Jumlah transaksi: ${transactions.size}")
            appendLine()

            appendLine("RINGKASAN KEUANGAN")
            appendLine("----------------------------------------")
            appendLine(
                "Total pemasukan   : ${formatRupiah(totalIncome)}"
            )
            appendLine(
                "Total pengeluaran : ${formatRupiah(totalExpense)}"
            )
            appendLine(
                "Selisih           : ${formatRupiah(balance)}"
            )

            appendLine()
            appendLine("DETAIL TRANSAKSI")
            appendLine("----------------------------------------")

            transactions.forEachIndexed { index, transaction ->

                appendLine(
                    "${index + 1}. ${transaction.categoryName}"
                )

                appendLine(
                    "Tanggal    : ${formatDate(transaction.date)}"
                )

                appendLine(
                    "Jenis      : ${formatType(transaction.type)}"
                )

                appendLine(
                    "Nominal    : ${formatRupiah(transaction.amount)}"
                )

                appendLine(
                    "Keterangan : ${
                        transaction.description.ifBlank { "-" }
                    }"
                )

                appendLine("----------------------------------------")
            }

            appendLine()
            appendLine("Laporan dibuat melalui CatatanKeuanganKu.")
        }
    }

    // =========================================
    // MEMBUAT LAPORAN CSV
    // =========================================

    private fun createCsvReport(
        transactions: List<TransactionUiItem>
    ): String {

        return buildString {

            // UTF-8 BOM untuk membantu kompatibilitas
            // dengan aplikasi spreadsheet.
            append('\uFEFF')

            appendLine(
                "No,Tanggal,Kategori,Jenis,Nominal,Keterangan"
            )

            transactions.forEachIndexed { index, transaction ->

                val row = listOf(
                    (index + 1).toString(),
                    escapeCsv(transaction.date),
                    escapeCsv(transaction.categoryName),
                    escapeCsv(formatType(transaction.type)),
                    transaction.amount.toPlainString(),
                    escapeCsv(transaction.description)
                )

                appendLine(row.joinToString(","))
            }
        }
    }

    // =========================================
    // MEMBACA LAPORAN LOKAL
    // =========================================

    suspend fun readReport(
        uri: Uri
    ): LocalReportUiData = withContext(Dispatchers.IO) {

        val fileName = getFileName(uri)

        val extension = fileName
            .substringAfterLast('.', "")
            .lowercase(Locale.ROOT)

        require(extension == "txt" || extension == "csv") {
            "Format file harus TXT atau CSV."
        }

        val inputStream = resolver.openInputStream(uri)
            ?: throw IOException(
                "File laporan tidak dapat dibaca."
            )

        val bytes = inputStream.use { stream ->

            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)

            var totalBytes = 0

            while (true) {

                val bytesRead = stream.read(buffer)

                if (bytesRead == -1) break

                totalBytes += bytesRead

                if (totalBytes > MAX_FILE_SIZE) {
                    throw IOException(
                        "Ukuran file melebihi batas 5 MB."
                    )
                }

                output.write(buffer, 0, bytesRead)
            }

            output.toByteArray()
        }

        val content = Charsets.UTF_8
            .newDecoder()
            .decode(java.nio.ByteBuffer.wrap(bytes))
            .toString()
            .removePrefix("\uFEFF")

        require(content.isNotBlank()) {
            "File laporan kosong."
        }

        LocalReportUiData(
            fileName = fileName,
            content = content
        )
    }

    // =========================================
    // MENGAMBIL NAMA FILE
    // =========================================

    private fun getFileName(uri: Uri): String {

        resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->

            val columnIndex = cursor.getColumnIndex(
                OpenableColumns.DISPLAY_NAME
            )

            if (cursor.moveToFirst() && columnIndex >= 0) {

                val name = cursor.getString(columnIndex)

                if (!name.isNullOrBlank()) {
                    return name
                }
            }
        }

        return uri.lastPathSegment
            ?.substringAfterLast('/')
            ?: "laporan"
    }

    // =========================================
    // FORMAT RUPIAH
    // =========================================

    private fun formatRupiah(
        amount: BigDecimal
    ): String {

        return NumberFormat
            .getCurrencyInstance(INDONESIAN_LOCALE)
            .apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 2
            }
            .format(amount)
    }

    // =========================================
    // FORMAT TANGGAL
    // =========================================

    private fun formatDate(date: String): String {

        return runCatching {

            LocalDate.parse(date).format(
                DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy",
                    INDONESIAN_LOCALE
                )
            )

        }.getOrDefault(date)
    }

    // =========================================
    // FORMAT JENIS TRANSAKSI
    // =========================================

    private fun formatType(type: String): String {

        return when (type) {
            "income" -> "Pemasukan"
            "expense" -> "Pengeluaran"
            else -> type
        }
    }

    // =========================================
    // PENGAMANAN FORMAT CSV
    // =========================================

    private fun escapeCsv(value: String): String {

        val firstCharacter = value
            .trimStart()
            .firstOrNull()

        val potentiallyUnsafe =
            firstCharacter in listOf('=', '+', '-', '@') ||
                    value.startsWith("\t") ||
                    value.startsWith("\r") ||
                    value.startsWith("\n")

        val safeValue = if (potentiallyUnsafe) {
            "'$value"
        } else {
            value
        }

        return "\"" +
                safeValue.replace("\"", "\"\"") +
                "\""
    }
}
