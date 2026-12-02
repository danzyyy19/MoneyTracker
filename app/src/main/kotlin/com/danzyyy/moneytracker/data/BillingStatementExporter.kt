package com.danzyyy.moneytracker.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.danzyyy.moneytracker.BuildConfig
import com.danzyyy.moneytracker.R
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PersonBillingStatement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil
import kotlin.math.max

sealed interface StatementExportResult {
    data class SharedFile(
        val uri: Uri,
        val mimeType: String,
        val fileName: String
    ) : StatementExportResult

    data class SavedToDevice(
        val displayLocation: String,
        val fileName: String
    ) : StatementExportResult

    data class Failure(val message: String) : StatementExportResult
}

/**
 * Generator Lembar Penagihan (PDF A4 vektor & PNG resolusi tinggi) bergaya resmi perbankan Indonesia.
 * Kertas putih bersih, grid kotak metrik berbingkai, barcode referensi vektor, tabel monospaced/tabular.
 */
class BillingStatementExporter(private val context: Context) {

    companion object {
        private const val PAGE_W = 595f
        private const val MARGIN = 28f
        private const val CONTENT_W = PAGE_W - MARGIN * 2f
        private const val MIN_PDF_HEIGHT = 842f
        private const val PNG_SCALE = 2.0f

        // Authentic Indonesian Banking Statement Palette (Crisp White Paper + Deep Navy + Slate Rules)
        private val COL_PAPER = Color.parseColor("#FFFFFF")
        private val COL_NAVY = Color.parseColor("#102A43")
        private val COL_ACCENT = Color.parseColor("#1D4E89")
        private val COL_INK = Color.parseColor("#111827")
        private val COL_MUTED = Color.parseColor("#4B5563")
        private val COL_SUBTLE = Color.parseColor("#6B7280")
        private val COL_BOX_BORDER = Color.parseColor("#334155")
        private val COL_RULE_LIGHT = Color.parseColor("#CBD5E1")
        private val COL_HEADER_TINT = Color.parseColor("#F1F5F9")
        private val COL_NOTICE_BG = Color.parseColor("#F8FAFC")
        private val COL_GREEN = Color.parseColor("#0B6E4F")
        private val COL_AMBER = Color.parseColor("#9A5B00")
        private val COL_STRIP_1 = Color.parseColor("#102A43")
        private val COL_STRIP_2 = Color.parseColor("#0F766E")
        private val COL_STRIP_3 = Color.parseColor("#B45309")
    }

    private fun loadTypefaces(): QuadTypeface {
        val regular = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_regular)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val semiBold = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_semibold)
        }.getOrNull() ?: Typeface.create(regular, Typeface.BOLD)
        val bold = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold)
        }.getOrNull() ?: Typeface.create(regular, Typeface.BOLD)
        val italic = Typeface.create(regular, Typeface.ITALIC)
        val mono = Typeface.MONOSPACE
        return QuadTypeface(regular, semiBold, bold, italic, mono)
    }

    private data class QuadTypeface(
        val regular: Typeface,
        val semiBold: Typeface,
        val bold: Typeface,
        val italic: Typeface,
        val mono: Typeface
    )

    private fun safeFileName(statement: PersonBillingStatement, ext: String): String {
        val cleanOwner = statement.personName
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "tagihan" }
        return "MoneyTracker-Tagihan-${statement.periodYearMonth}-$cleanOwner.$ext"
    }

    private fun computeDocumentHeight(statement: PersonBillingStatement): Float {
        val topHeaderH = 68f
        val kpiGridH = 92f
        val recipientBlockH = 98f
        val tableHeaderH = 44f
        val rowCount = max(1, statement.items.size)
        val rowsH = rowCount * 24f + 56f // items + subtotal + collectibility note
        val bottomSummaryH = 74f
        val footerH = 46f
        return topHeaderH + kpiGridH + recipientBlockH + tableHeaderH + rowsH + bottomSummaryH + footerH + 40f
    }

    private fun drawStatement(
        canvas: Canvas,
        statement: PersonBillingStatement,
        currencySymbol: String,
        totalHeight: Float
    ) {
        val tf = loadTypefaces()

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        fun tp(
            size: Float,
            color: Int,
            typeface: Typeface = tf.regular,
            align: Paint.Align = Paint.Align.LEFT
        ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            this.typeface = typeface
            textAlign = align
        }

        // 1. Kertas Putih Bersih A4
        fill.color = COL_PAPER
        canvas.drawRect(0f, 0f, PAGE_W, totalHeight, fill)

        var y = 24f

        // 2. Top Brand Row (ala kop bank resmi: brand kiri, dokumen kanan)
        canvas.drawText("MoneyTracker", MARGIN, y + 18f, tp(17f, COL_NAVY, tf.bold))
        canvas.drawText(
            "CATATAN KEUANGAN & CICILAN",
            MARGIN,
            y + 29f,
            tp(7.2f, COL_SUBTLE, tf.semiBold)
        )

        canvas.drawText(
            statement.issuerName.ifBlank { "Pengguna" },
            PAGE_W - MARGIN,
            y + 16f,
            tp(10.5f, COL_ACCENT, tf.bold, Paint.Align.RIGHT)
        )
        canvas.drawText(
            "Halaman: 1 / 1",
            PAGE_W - MARGIN,
            y + 28f,
            tp(7.8f, COL_MUTED, tf.regular, Paint.Align.RIGHT)
        )

        y += 38f
        // Bilingual Title: Lembar Penagihan / Billing Statement
        canvas.drawText("Lembar Penagihan", MARGIN, y + 12f, tp(13.5f, COL_INK, tf.bold))
        canvas.drawText("Billing Statement", MARGIN, y + 24f, tp(10.5f, COL_MUTED, tf.italic))

        // Status pill kanan sejajar judul
        val statusText = when {
            statement.items.isEmpty() -> "TIDAK ADA TAGIHAN"
            statement.isFullySettledThisMonth -> "LUNAS"
            else -> "BELUM LUNAS"
        }
        val statusColor = when {
            statement.items.isEmpty() -> COL_MUTED
            statement.isFullySettledThisMonth -> COL_GREEN
            else -> COL_AMBER
        }
        canvas.drawText(
            "Status: $statusText",
            PAGE_W - MARGIN,
            y + 22f,
            tp(9f, statusColor, tf.bold, Paint.Align.RIGHT)
        )

        y += 32f

        // 3. Row 1 Rounded Metric Boxes (5 kolom seperti lembar penagihan bank)
        val row1H = 40f
        val gap = 4f
        val col1W = (CONTENT_W - gap * 4f) / 5f
        val dueShort = statement.dueDateSummaryLine
            ?.replace("Jatuh tempo ", "", ignoreCase = true)
            ?.replace("Jatuh tempo: ", "", ignoreCase = true)
            ?.take(20)
            ?: "-"

        val row1Cells = listOf(
            Triple("No. Referensi", "Reference No.", ellipsize(statement.statementRefNo, 14)),
            Triple("Tanggal Dicetak", "Statement Date", ellipsize(statement.generatedDateLabel, 14)),
            Triple("Jatuh Tempo", "Payment Due Date", ellipsize(dueShort, 15)),
            Triple("Periode Tagihan", "Billing Period", ellipsize(statement.periodLabel, 14)),
            Triple("Jumlah Cicilan", "Active Items", "${statement.activeCount} item")
        )
        row1Cells.forEachIndexed { idx, (idLabel, enLabel, value) ->
            val left = MARGIN + idx * (col1W + gap)
            drawBankMetricCell(
                canvas = canvas,
                rect = RectF(left, y, left + col1W, y + row1H),
                idLabel = idLabel,
                enLabel = enLabel,
                value = value,
                valueColor = COL_INK,
                fill = fill,
                stroke = stroke,
                tf = tf
            )
        }

        y += row1H + 5f

        // 4. Row 2 Rounded Metric Boxes (4 kolom nominal utama)
        val row2H = 40f
        val col2W = (CONTENT_W - gap * 3f) / 4f
        val row2Cells = listOf(
            Triple(
                "Tagihan Bulan Ini",
                "New Balance (IDR)",
                MoneyCalculator.formatMoney(statement.totalDueThisMonth, currencySymbol)
            ),
            Triple(
                "Sudah Dibayar",
                "Payment / Credit",
                MoneyCalculator.formatMoney(statement.totalPaidThisMonth, currencySymbol)
            ),
            Triple(
                "Sisa Tagihan",
                "Remaining Due (IDR)",
                MoneyCalculator.formatMoney(statement.totalUnpaidThisMonth, currencySymbol)
            ),
            Triple(
                "Sisa Kewajiban Total",
                "Total Remaining",
                MoneyCalculator.formatMoney(statement.totalRemainingObligation, currencySymbol)
            )
        )
        row2Cells.forEachIndexed { idx, (idLabel, enLabel, value) ->
            val left = MARGIN + idx * (col2W + gap)
            val valColor = when (idx) {
                1 -> if (statement.totalPaidThisMonth > 0L) COL_GREEN else COL_INK
                2 -> if (statement.totalUnpaidThisMonth > 0L) COL_AMBER else COL_GREEN
                else -> COL_INK
            }
            drawBankMetricCell(
                canvas = canvas,
                rect = RectF(left, y, left + col2W, y + row2H),
                idLabel = idLabel,
                enLabel = enLabel,
                value = value,
                valueColor = valColor,
                fill = fill,
                stroke = stroke,
                tf = tf
            )
        }

        y += row2H + 12f

        // 5. Middle Split Block: Kiri (Kepada Yth + Barcode), Kanan (Kotak Cara Bayar)
        val midBlockH = 90f
        val leftW = CONTENT_W * 0.48f
        val rightLeft = MARGIN + leftW + 10f
        val rightRect = RectF(rightLeft, y, PAGE_W - MARGIN, y + midBlockH)

        // Kiri: Alamat/Penerima (sembunyikan field kosong!)
        var ly = y + 10f
        canvas.drawText("Yth. Bapak/Ibu", MARGIN + 2f, ly, tp(8.2f, COL_MUTED, tf.regular))
        ly += 13f
        canvas.drawText(
            ellipsize(statement.personName.uppercase(), 30),
            MARGIN + 2f,
            ly,
            tp(10.5f, COL_INK, tf.bold)
        )
        val contactLines = buildList {
            statement.contact?.phone?.takeIf { it.isNotBlank() }?.let { add("Telp / WA: $it") }
            statement.contact?.email?.takeIf { it.isNotBlank() }?.let { add("Email: $it") }
            statement.contact?.note?.takeIf { it.isNotBlank() }?.let { add(ellipsize(it, 36)) }
        }
        contactLines.take(2).forEach { line ->
            ly += 11f
            canvas.drawText(line, MARGIN + 2f, ly, tp(8f, COL_MUTED, tf.regular))
        }

        // Barcode Referensi Vektor deterministik di bagian bawah blok kiri
        val barcodeTop = y + midBlockH - 30f
        val barcodeBottom = y + midBlockH - 11f
        drawVectorBarcode(
            canvas = canvas,
            seed = "${statement.statementRefNo}-${statement.periodYearMonth}",
            left = MARGIN + 2f,
            top = barcodeTop,
            width = leftW - 24f,
            bottom = barcodeBottom,
            fill = fill
        )
        canvas.drawText(
            "${statement.statementRefNo}  /  ${statement.periodYearMonth}  /  MT-STMT",
            MARGIN + 2f,
            y + midBlockH - 2f,
            tp(6.8f, COL_SUBTLE, tf.mono)
        )

        // Kanan: Kotak Informasi Pembayaran / Cara Bayar
        fill.color = COL_NOTICE_BG
        canvas.drawRoundRect(rightRect, 8f, 8f, fill)
        stroke.color = COL_BOX_BORDER
        stroke.strokeWidth = 0.9f
        canvas.drawRoundRect(rightRect, 8f, 8f, stroke)

        var ry = rightRect.top + 14f
        canvas.drawText(
            "Informasi Pembayaran / Cara Bayar",
            rightRect.left + 10f,
            ry,
            tp(8.4f, COL_NAVY, tf.bold)
        )
        ry += 4f
        stroke.color = COL_RULE_LIGHT
        stroke.strokeWidth = 0.6f
        canvas.drawLine(rightRect.left + 10f, ry, rightRect.right - 10f, ry, stroke)
        ry += 12f

        val payLines = if (statement.paymentInstructions.isNotEmpty()) {
            statement.paymentInstructions.take(4)
        } else {
            listOf(
                "Silakan melakukan pembayaran sesuai nominal Tagihan Bulan Ini sebelum tanggal jatuh tempo.",
                "Konfirmasi bukti transfer kepada ${statement.issuerName.ifBlank { "pemilik kartu" }}."
            )
        }
        payLines.forEach { rawLine ->
            val maxChars = 42
            val trimmed = rawLine.trim()
            if (trimmed.length <= maxChars) {
                canvas.drawText(trimmed, rightRect.left + 10f, ry, tp(7.8f, COL_INK, tf.regular))
                ry += 12.5f
            } else {
                canvas.drawText(trimmed.take(maxChars), rightRect.left + 10f, ry, tp(7.8f, COL_INK, tf.regular))
                ry += 11f
                canvas.drawText(ellipsize(trimmed.drop(maxChars).trim(), maxChars), rightRect.left + 10f, ry, tp(7.8f, COL_INK, tf.regular))
                ry += 12f
            }
        }

        y += midBlockH + 14f

        // 6. Judul Tabel & Header Kolom Berbingkai Pill (ala Pemberitahuan Transaksi Bulanan)
        canvas.drawText(
            "Pemberitahuan Transaksi & Cicilan Bulanan",
            PAGE_W / 2f,
            y + 9f,
            tp(10f, COL_INK, tf.bold, Paint.Align.CENTER)
        )
        y += 15f

        val colHeaderH = 26f
        val colDefs = listOf(
            Triple(0f, 68f, "Jatuh Tempo" to "Due Date"),
            Triple(68f, 108f, "Kartu / PayLater" to "Card / Facility"),
            Triple(176f, 188f, "Keterangan" to "Description"),
            Triple(364f, 46f, "Tenor" to "Term"),
            Triple(410f, 65f, "Status" to "Status"),
            Triple(475f, CONTENT_W - 475f, "Jumlah (Rp)" to "Amount (IDR)")
        )

        colDefs.forEach { (offsetX, width, labels) ->
            val r = RectF(MARGIN + offsetX + 1f, y, MARGIN + offsetX + width - 1f, y + colHeaderH)
            fill.color = COL_HEADER_TINT
            canvas.drawRoundRect(r, 6f, 6f, fill)
            stroke.color = COL_BOX_BORDER
            stroke.strokeWidth = 0.85f
            canvas.drawRoundRect(r, 6f, 6f, stroke)

            val cx = (r.left + r.right) / 2f
            canvas.drawText(labels.first, cx, r.top + 10.5f, tp(7.3f, COL_INK, tf.bold, Paint.Align.CENTER))
            canvas.drawText(labels.second, cx, r.top + 20.5f, tp(6.6f, COL_MUTED, tf.italic, Paint.Align.CENTER))
        }

        y += colHeaderH + 4f

        // 7. Badan Tabel Transaksi Berbingkai Penuh
        val itemCount = max(1, statement.items.size)
        val tableBodyH = 18f + itemCount * 22f + 42f
        val tableRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + tableBodyH)
        fill.color = COL_PAPER
        canvas.drawRoundRect(tableRect, 6f, 6f, fill)
        stroke.color = COL_BOX_BORDER
        stroke.strokeWidth = 0.9f
        canvas.drawRoundRect(tableRect, 6f, 6f, stroke)

        var ty = y + 14f
        // Sub-header penanggung jawab di dalam kotak ledger (seperti baris kartu + nama di pernyataan bank)
        canvas.drawText(
            "${statement.statementRefNo}    ${statement.personName.uppercase()}",
            MARGIN + 10f,
            ty,
            tp(7.8f, COL_NAVY, tf.bold)
        )
        canvas.drawText(
            "Periode ${statement.periodLabel}",
            PAGE_W - MARGIN - 10f,
            ty,
            tp(7.5f, COL_SUBTLE, tf.regular, Paint.Align.RIGHT)
        )
        ty += 6f
        stroke.color = COL_RULE_LIGHT
        stroke.strokeWidth = 0.5f
        canvas.drawLine(MARGIN + 8f, ty, PAGE_W - MARGIN - 8f, ty, stroke)
        ty += 14f

        if (statement.items.isEmpty()) {
            canvas.drawText(
                "Tidak ada cicilan aktif pada periode ${statement.periodLabel}.",
                PAGE_W / 2f,
                ty + 4f,
                tp(8.5f, COL_MUTED, tf.regular, Paint.Align.CENTER)
            )
            ty += 22f
        } else {
            statement.items.forEach { item ->
                val tenorText = if (item.isUpcoming) "Baru" else "${item.installmentNumber}/${item.tenorMonths}"
                val statusItem = when {
                    item.isUpcoming -> "Terjadwal"
                    item.isSettledThisMonth -> "Lunas"
                    else -> "Tagihan"
                }
                val statusItemColor = when {
                    item.isSettledThisMonth -> COL_GREEN
                    item.isUpcoming -> COL_SUBTLE
                    else -> COL_INK
                }
                val descPrefix = if (statement.isAllPeople) "${item.ownerName} - " else ""
                val amountFormatted = MoneyCalculator.formatMoney(item.currentMonthAmount, "").trim() +
                    if (item.isSettledThisMonth && item.currentMonthAmount > 0L) " CR" else ""

                canvas.drawText(
                    ellipsize(item.dueDateLabel, 11),
                    MARGIN + 8f,
                    ty,
                    tp(7.8f, COL_MUTED, tf.mono)
                )
                canvas.drawText(
                    ellipsize(item.facilityName, 17),
                    MARGIN + 72f,
                    ty,
                    tp(7.8f, COL_INK, tf.regular)
                )
                canvas.drawText(
                    ellipsize("$descPrefix${item.title}", 30),
                    MARGIN + 180f,
                    ty,
                    tp(7.8f, COL_INK, tf.semiBold)
                )
                canvas.drawText(
                    tenorText,
                    MARGIN + 387f,
                    ty,
                    tp(7.8f, COL_MUTED, tf.mono, Paint.Align.CENTER)
                )
                canvas.drawText(
                    statusItem,
                    MARGIN + 442f,
                    ty,
                    tp(7.4f, statusItemColor, tf.semiBold, Paint.Align.CENTER)
                )
                canvas.drawText(
                    amountFormatted,
                    PAGE_W - MARGIN - 8f,
                    ty,
                    tp(8.2f, COL_INK, tf.mono, Paint.Align.RIGHT)
                )
                ty += 22f
            }
        }

        // Garis & Total Tagihan Bulan Ini (seperti baris Tagihan Bulan ini di lembar bank)
        val totalLineY = tableRect.bottom - 26f
        stroke.color = COL_RULE_LIGHT
        stroke.strokeWidth = 0.7f
        canvas.drawLine(MARGIN + 8f, totalLineY - 12f, PAGE_W - MARGIN - 8f, totalLineY - 12f, stroke)

        canvas.drawText(
            "Tagihan Bulan Ini (${statement.periodLabel})",
            MARGIN + 180f,
            totalLineY,
            tp(8.6f, COL_INK, tf.bold)
        )
        canvas.drawText(
            MoneyCalculator.formatMoney(statement.totalDueThisMonth, currencySymbol),
            PAGE_W - MARGIN - 8f,
            totalLineY,
            tp(9.2f, COL_NAVY, tf.bold, Paint.Align.RIGHT)
        )

        val collectibility = if (statement.isFullySettledThisMonth || statement.items.isEmpty()) "LANCAR · LUNAS" else "AKTIF · MENUNGGU PEMBAYARAN"
        canvas.drawText(
            "Status Pembayaran : $collectibility",
            MARGIN + 10f,
            tableRect.bottom - 8f,
            tp(7.2f, COL_MUTED, tf.regular)
        )

        y = tableRect.bottom + 14f

        // 8. Blok Bawah: Informasi Cicilan Anda (4 kotak ringkas berbingkai seperti Informasi Kredit Anda)
        canvas.drawText(
            "Informasi Ringkasan Cicilan",
            PAGE_W / 2f,
            y + 8f,
            tp(9.2f, COL_INK, tf.bold, Paint.Align.CENTER)
        )
        y += 14f

        val botBoxH = 38f
        val botW = (CONTENT_W - gap * 3f) / 4f
        val botCells = listOf(
            Triple("Total Item Aktif", "Active Plans", "${statement.activeCount} cicilan"),
            Triple("Sudah Dibayar", "Paid This Cycle", MoneyCalculator.formatMoney(statement.totalPaidThisMonth, currencySymbol)),
            Triple("Belum Dibayar", "Unpaid This Cycle", MoneyCalculator.formatMoney(statement.totalUnpaidThisMonth, currencySymbol)),
            Triple("Sisa s/d Lunas", "Remaining Obligation", MoneyCalculator.formatMoney(statement.totalRemainingObligation, currencySymbol))
        )
        botCells.forEachIndexed { idx, (idLabel, enLabel, value) ->
            val left = MARGIN + idx * (botW + gap)
            drawBankMetricCell(
                canvas = canvas,
                rect = RectF(left, y, left + botW, y + botBoxH),
                idLabel = idLabel,
                enLabel = enLabel,
                value = value,
                valueColor = COL_NAVY,
                fill = fill,
                stroke = stroke,
                tf = tf
            )
        }

        // 9. Footer Resmi & Pita Aksen Bawah Halus
        val footerY = totalHeight - 24f
        stroke.color = COL_RULE_LIGHT
        stroke.strokeWidth = 0.7f
        canvas.drawLine(MARGIN, footerY - 8f, PAGE_W - MARGIN, footerY - 8f, stroke)

        canvas.drawText(
            "Dokumen dicetak otomatis oleh MoneyTracker · ${statement.generatedDateLabel}",
            MARGIN,
            footerY + 4f,
            tp(7.4f, COL_SUBTLE, tf.regular)
        )
        canvas.drawText(
            "Data 100% lokal · Tanpa server pihak ketiga",
            PAGE_W - MARGIN,
            footerY + 4f,
            tp(7.4f, COL_SUBTLE, tf.semiBold, Paint.Align.RIGHT)
        )

        // Pita geometris 3-segmen sangat tipis di dasar kertas (3pt)
        val stripY = totalHeight - 5f
        fill.color = COL_STRIP_1
        canvas.drawRect(0f, stripY, PAGE_W * 0.55f, totalHeight, fill)
        fill.color = COL_STRIP_2
        canvas.drawRect(PAGE_W * 0.55f, stripY, PAGE_W * 0.82f, totalHeight, fill)
        fill.color = COL_STRIP_3
        canvas.drawRect(PAGE_W * 0.82f, stripY, PAGE_W, totalHeight, fill)
    }

    private fun drawBankMetricCell(
        canvas: Canvas,
        rect: RectF,
        idLabel: String,
        enLabel: String,
        value: String,
        valueColor: Int,
        fill: Paint,
        stroke: Paint,
        tf: QuadTypeface
    ) {
        val headerSplitY = rect.top + 22f
        fill.color = COL_HEADER_TINT
        canvas.drawRoundRect(RectF(rect.left, rect.top, rect.right, headerSplitY + 4f), 6f, 6f, fill)
        fill.color = COL_PAPER
        canvas.drawRect(rect.left + 1f, headerSplitY, rect.right - 1f, rect.bottom - 4f, fill)

        stroke.color = COL_BOX_BORDER
        stroke.strokeWidth = 0.85f
        canvas.drawRoundRect(rect, 6f, 6f, stroke)

        stroke.color = COL_RULE_LIGHT
        stroke.strokeWidth = 0.6f
        canvas.drawLine(rect.left, headerSplitY, rect.right, headerSplitY, stroke)

        val cx = (rect.left + rect.right) / 2f
        val idPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 7.0f
            color = COL_INK
            typeface = tf.bold
            textAlign = Paint.Align.CENTER
        }
        val enPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 6.2f
            color = COL_MUTED
            typeface = tf.italic
            textAlign = Paint.Align.CENTER
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 8.4f
            color = valueColor
            typeface = tf.bold
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(idLabel, cx, rect.top + 9.5f, idPaint)
        canvas.drawText(enLabel, cx, rect.top + 18.2f, enPaint)
        canvas.drawText(value, cx, rect.bottom - 5.5f, valPaint)
    }

    private fun drawVectorBarcode(
        canvas: Canvas,
        seed: String,
        left: Float,
        top: Float,
        width: Float,
        bottom: Float,
        fill: Paint
    ) {
        fill.color = COL_INK
        var x = left
        val maxX = left + width
        var hash = seed.hashCode()
        var idx = 0
        while (x < maxX - 3f) {
            val bit = ((hash ushr (idx % 24)) xor (seed.getOrElse(idx % seed.length.coerceAtLeast(1)) { 'A' }.code)) and 0x7
            val barW = when (bit % 3) {
                0 -> 1.1f
                1 -> 2.1f
                else -> 3.0f
            }
            val gapW = if (bit % 2 == 0) 1.3f else 2.2f
            if (x + barW <= maxX) {
                canvas.drawRect(x, top, x + barW, bottom, fill)
            }
            x += barW + gapW
            hash = hash * 31 + idx + 7
            idx++
        }
    }

    private fun ellipsize(text: String, maxChars: Int): String {
        val trimmed = text.trim()
        return if (trimmed.length <= maxChars) trimmed else trimmed.take(maxChars - 1).trimEnd() + "…"
    }

    private fun renderPdfBytes(statement: PersonBillingStatement, currencySymbol: String): ByteArray {
        val docHeight = max(MIN_PDF_HEIGHT, computeDocumentHeight(statement))
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(
            PAGE_W.toInt(),
            ceil(docHeight.toDouble()).toInt(),
            1
        ).create()
        val page = doc.startPage(pageInfo)
        drawStatement(page.canvas, statement, currencySymbol, docHeight)
        doc.finishPage(page)

        val baos = java.io.ByteArrayOutputStream()
        doc.writeTo(baos)
        doc.close()
        return baos.toByteArray()
    }

    private fun renderBitmap(statement: PersonBillingStatement, currencySymbol: String): Bitmap {
        val docHeight = computeDocumentHeight(statement)
        val bmpW = (PAGE_W * PNG_SCALE).toInt()
        val bmpH = ceil((docHeight * PNG_SCALE).toDouble()).toInt()
        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(PNG_SCALE, PNG_SCALE)
        drawStatement(canvas, statement, currencySymbol, docHeight)
        return bitmap
    }

    private fun prepareExportCacheDir(): File {
        return File(context.cacheDir, "exports").apply {
            if (!exists()) mkdirs()
            val cutoff = System.currentTimeMillis() - 3_600_000L
            listFiles()?.forEach { f ->
                if (f.isFile && f.lastModified() < cutoff) f.delete()
            }
        }
    }

    suspend fun createShareablePdf(
        statement: PersonBillingStatement,
        currencySymbol: String
    ): StatementExportResult = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = safeFileName(statement, "pdf")
            val outFile = File(prepareExportCacheDir(), fileName)
            val bytes = renderPdfBytes(statement, currencySymbol)
            FileOutputStream(outFile).use { it.write(bytes) }
            val uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                outFile
            )
            StatementExportResult.SharedFile(uri, "application/pdf", fileName)
        }.getOrElse { e ->
            StatementExportResult.Failure("Gagal membuat PDF: ${e.message ?: "kesalahan sistem"}")
        }
    }

    suspend fun createShareableImage(
        statement: PersonBillingStatement,
        currencySymbol: String
    ): StatementExportResult = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = safeFileName(statement, "png")
            val outFile = File(prepareExportCacheDir(), fileName)
            val bitmap = renderBitmap(statement, currencySymbol)
            try {
                FileOutputStream(outFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                }
            } finally {
                bitmap.recycle()
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                outFile
            )
            StatementExportResult.SharedFile(uri, "image/png", fileName)
        }.getOrElse { e ->
            StatementExportResult.Failure("Gagal membuat gambar tagihan: ${e.message ?: "kesalahan sistem"}")
        }
    }

    suspend fun savePdfToDownloads(
        statement: PersonBillingStatement,
        currencySymbol: String
    ): StatementExportResult = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = safeFileName(statement, "pdf")
            val bytes = renderPdfBytes(statement, currencySymbol)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/MoneyTracker")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Tidak bisa membuat file di folder Download.")
                resolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: error("Tidak bisa menulis file PDF.")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                StatementExportResult.SavedToDevice("Download/MoneyTracker/$fileName", fileName)
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir,
                    "MoneyTracker"
                ).apply { if (!exists()) mkdirs() }
                val outFile = File(dir, fileName)
                FileOutputStream(outFile).use { it.write(bytes) }
                StatementExportResult.SavedToDevice("Dokumen/MoneyTracker/$fileName", fileName)
            }
        }.getOrElse { e ->
            StatementExportResult.Failure("Gagal menyimpan PDF: ${e.message ?: "kesalahan sistem"}")
        }
    }

    suspend fun saveImageToGallery(
        statement: PersonBillingStatement,
        currencySymbol: String
    ): StatementExportResult = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = safeFileName(statement, "png")
            val bitmap = renderBitmap(statement, currencySymbol)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MoneyTracker")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Tidak bisa menyimpan gambar ke Galeri.")
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                        out.flush()
                    } ?: error("Tidak bisa menulis file gambar.")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    StatementExportResult.SavedToDevice("Galeri / Pictures/MoneyTracker", fileName)
                } else {
                    val dir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir,
                        "MoneyTracker"
                    ).apply { if (!exists()) mkdirs() }
                    val outFile = File(dir, fileName)
                    FileOutputStream(outFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                        out.flush()
                    }
                    StatementExportResult.SavedToDevice("Pictures/MoneyTracker/$fileName", fileName)
                }
            } finally {
                bitmap.recycle()
            }
        }.getOrElse { e ->
            StatementExportResult.Failure("Gagal menyimpan gambar: ${e.message ?: "kesalahan sistem"}")
        }
    }
}
