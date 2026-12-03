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
 * Generator Lembar Tagihan (PDF vektor & PNG resolusi tinggi) bergaya minimalis bersih dan informatif.
 * Fokus pada keterbacaan angka, tipografi rapi, jarak lega, tanpa elemen dekoratif berlebihan.
 */
class BillingStatementExporter(private val context: Context) {

    companion object {
        private const val PAGE_W = 595f
        private const val MARGIN = 36f
        private const val CONTENT_W = PAGE_W - MARGIN * 2f
        private const val MIN_PDF_HEIGHT = 842f
        private const val PNG_SCALE = 2.5f

        private val COL_PAPER = Color.parseColor("#FFFFFF")
        private val COL_INK = Color.parseColor("#111827")
        private val COL_TEXT = Color.parseColor("#334155")
        private val COL_MUTED = Color.parseColor("#64748B")
        private val COL_RULE = Color.parseColor("#E2E8F0")
        private val COL_ROW_RULE = Color.parseColor("#F1F5F9")
        private val COL_TINT = Color.parseColor("#F8FAFC")
        private val COL_GREEN = Color.parseColor("#047857")
        private val COL_GREEN_BG = Color.parseColor("#ECFDF5")
        private val COL_AMBER = Color.parseColor("#B45309")
        private val COL_AMBER_BG = Color.parseColor("#FFFBEB")
    }

    private data class StatementTypefaces(
        val regular: Typeface,
        val semiBold: Typeface,
        val bold: Typeface
    )

    private fun loadTypefaces(): StatementTypefaces {
        val regular = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_regular)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val semiBold = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_semibold)
        }.getOrNull() ?: Typeface.create(regular, Typeface.BOLD)
        val bold = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold)
        }.getOrNull() ?: Typeface.create(regular, Typeface.BOLD)
        return StatementTypefaces(regular, semiBold, bold)
    }

    private fun safeFileName(statement: PersonBillingStatement, ext: String): String {
        val cleanOwner = statement.personName
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "tagihan" }
        return "MoneyTracker-Tagihan-${statement.periodYearMonth}-$cleanOwner.$ext"
    }

    private fun computePaymentLines(statement: PersonBillingStatement): List<String> {
        return statement.paymentInstructions
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(4)
    }

    private fun computeDocumentHeight(statement: PersonBillingStatement): Float {
        val headerH = 60f
        val heroH = 82f
        val tableHeaderH = 28f
        val itemCount = max(1, statement.items.size)
        val rowsH = itemCount * 36f
        val summaryH = if (statement.totalPaidThisMonth > 0L) 92f else 62f
        val payLines = computePaymentLines(statement)
        val paymentBlockH = if (payLines.isEmpty()) 0f else (34f + payLines.size * 15f + 18f)
        val footerH = 44f
        return MARGIN + headerH + heroH + tableHeaderH + rowsH + summaryH + paymentBlockH + footerH + 24f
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
            fontFeatureSettings = "tnum"
        }

        // Latar kertas putih bersih
        fill.color = COL_PAPER
        canvas.drawRect(0f, 0f, PAGE_W, totalHeight, fill)

        var y = MARGIN

        // 1. Header Bersih: Judul & Periode di kiri, Status Pill & Tanggal Cetak di kanan
        canvas.drawText(
            "Tagihan Cicilan",
            MARGIN,
            y + 18f,
            tp(18f, COL_INK, tf.bold)
        )
        canvas.drawText(
            "Periode ${statement.periodLabel}",
            MARGIN,
            y + 34f,
            tp(10.5f, COL_MUTED, tf.regular)
        )

        val statusText = when {
            statement.items.isEmpty() -> "TIDAK ADA TAGIHAN"
            statement.isFullySettledThisMonth -> "LUNAS"
            else -> "BELUM LUNAS"
        }
        val statusBg = when {
            statement.items.isEmpty() -> COL_TINT
            statement.isFullySettledThisMonth -> COL_GREEN_BG
            else -> COL_AMBER_BG
        }
        val statusFg = when {
            statement.items.isEmpty() -> COL_MUTED
            statement.isFullySettledThisMonth -> COL_GREEN
            else -> COL_AMBER
        }
        val statusPaint = tp(8.2f, statusFg, tf.bold, Paint.Align.CENTER)
        val pillW = statusPaint.measureText(statusText) + 20f
        val pillRect = RectF(PAGE_W - MARGIN - pillW, y + 2f, PAGE_W - MARGIN, y + 21f)
        fill.color = statusBg
        canvas.drawRoundRect(pillRect, 10f, 10f, fill)
        canvas.drawText(statusText, pillRect.centerX(), pillRect.top + 13f, statusPaint)

        canvas.drawText(
            "Dicetak ${statement.generatedDateLabel}",
            PAGE_W - MARGIN,
            y + 34f,
            tp(8.4f, COL_MUTED, tf.regular, Paint.Align.RIGHT)
        )

        y += 48f
        stroke.color = COL_RULE
        stroke.strokeWidth = 1f
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, stroke)

        y += 20f

        // 2. Blok Informasi Utama: Penerima (Kiri) & Total Tagihan Utama (Kanan)
        var leftY = y
        canvas.drawText(
            if (statement.isAllPeople) "CAKUPAN LAPORAN" else "TAGIHAN UNTUK",
            MARGIN,
            leftY,
            tp(7.6f, COL_MUTED, tf.semiBold)
        )
        leftY += 17f
        canvas.drawText(
            ellipsize(statement.personName, 30),
            MARGIN,
            leftY,
            tp(13.5f, COL_INK, tf.bold)
        )

        val contactMeta = buildList {
            statement.contact?.phone?.takeIf { it.isNotBlank() }?.let { add("WA $it") }
            statement.contact?.email?.takeIf { it.isNotBlank() }?.let { add(it) }
            statement.contact?.note?.takeIf { it.isNotBlank() }?.let { add(ellipsize(it, 36)) }
        }
        if (contactMeta.isNotEmpty()) {
            leftY += 14f
            canvas.drawText(
                ellipsize(contactMeta.take(2).joinToString(" · "), 42),
                MARGIN,
                leftY,
                tp(8.8f, COL_TEXT, tf.regular)
            )
        } else {
            leftY += 14f
            canvas.drawText(
                "${statement.activeCount} item aktif periode ${statement.periodLabel}",
                MARGIN,
                leftY,
                tp(8.8f, COL_MUTED, tf.regular)
            )
        }

        // Kanan: Total Hero
        val heroLabel = if (statement.totalPaidThisMonth > 0L && statement.totalUnpaidThisMonth > 0L) {
            "SISA TAGIHAN BULAN INI"
        } else {
            "TOTAL TAGIHAN BULAN INI"
        }
        val heroAmount = if (statement.totalPaidThisMonth > 0L && statement.totalUnpaidThisMonth > 0L) {
            statement.totalUnpaidThisMonth
        } else {
            statement.totalDueThisMonth
        }
        canvas.drawText(
            heroLabel,
            PAGE_W - MARGIN,
            y,
            tp(7.6f, COL_MUTED, tf.semiBold, Paint.Align.RIGHT)
        )
        canvas.drawText(
            MoneyCalculator.formatMoney(heroAmount, currencySymbol),
            PAGE_W - MARGIN,
            y + 22f,
            tp(20f, COL_INK, tf.bold, Paint.Align.RIGHT)
        )
        val dueSummary = statement.dueDateSummaryLine?.trim().orEmpty()
        if (dueSummary.isNotEmpty()) {
            canvas.drawText(
                ellipsize(dueSummary, 40),
                PAGE_W - MARGIN,
                y + 36f,
                tp(
                    8.8f,
                    if (statement.isFullySettledThisMonth) COL_GREEN else COL_AMBER,
                    tf.semiBold,
                    Paint.Align.RIGHT
                )
            )
        }

        y += 58f

        // 3. Tabel Rincian Minimalis (Header lembut, tanpa kotak berat)
        val tableHeaderH = 26f
        fill.color = COL_TINT
        canvas.drawRect(MARGIN, y, PAGE_W - MARGIN, y + tableHeaderH, fill)
        stroke.color = COL_RULE
        stroke.strokeWidth = 0.8f
        canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, stroke)
        canvas.drawLine(MARGIN, y + tableHeaderH, PAGE_W - MARGIN, y + tableHeaderH, stroke)

        val colNoX = MARGIN + 8f
        val colDescX = MARGIN + 32f
        val colTermX = MARGIN + 382f
        val colAmtX = PAGE_W - MARGIN - 8f

        val headerTextY = y + 16.5f
        canvas.drawText("NO", colNoX, headerTextY, tp(7.8f, COL_MUTED, tf.bold))
        canvas.drawText("ITEM & KARTU", colDescX, headerTextY, tp(7.8f, COL_MUTED, tf.bold))
        canvas.drawText("TENOR", colTermX, headerTextY, tp(7.8f, COL_MUTED, tf.bold, Paint.Align.CENTER))
        canvas.drawText("NOMINAL", colAmtX, headerTextY, tp(7.8f, COL_MUTED, tf.bold, Paint.Align.RIGHT))

        y += tableHeaderH

        if (statement.items.isEmpty()) {
            canvas.drawText(
                "Tidak ada tagihan cicilan aktif pada periode ${statement.periodLabel}.",
                PAGE_W / 2f,
                y + 22f,
                tp(9.5f, COL_MUTED, tf.regular, Paint.Align.CENTER)
            )
            y += 36f
        } else {
            statement.items.forEachIndexed { idx, item ->
                val rowH = 36f
                val rowTop = y
                val titlePrefix = if (statement.isAllPeople) "${item.ownerName} · " else ""
                val termLabel = when {
                    item.tenorMonths <= 1 -> "1x"
                    item.isUpcoming -> "Baru"
                    else -> "${item.installmentNumber}/${item.tenorMonths}"
                }
                val itemStatusText = when {
                    item.isSettledThisMonth -> "Lunas"
                    item.isUpcoming -> "Terjadwal"
                    else -> "Tempo ${item.dueDateLabel}"
                }

                // Nomor urut
                canvas.drawText(
                    "${idx + 1}",
                    colNoX,
                    rowTop + 16f,
                    tp(8.8f, COL_MUTED, tf.semiBold)
                )

                // Baris 1: Nama item, Baris 2: Kartu + tempo/status
                canvas.drawText(
                    ellipsize("$titlePrefix${item.title}", 44),
                    colDescX,
                    rowTop + 15.5f,
                    tp(9.8f, COL_INK, tf.semiBold)
                )
                canvas.drawText(
                    ellipsize("${item.facilityName} · $itemStatusText", 50),
                    colDescX,
                    rowTop + 28.5f,
                    tp(8.1f, if (item.isSettledThisMonth) COL_GREEN else COL_MUTED, tf.regular)
                )

                // Tenor
                canvas.drawText(
                    termLabel,
                    colTermX,
                    rowTop + 21f,
                    tp(8.8f, COL_TEXT, tf.semiBold, Paint.Align.CENTER)
                )

                // Nominal kanan
                canvas.drawText(
                    MoneyCalculator.formatMoney(item.currentMonthAmount, currencySymbol),
                    colAmtX,
                    rowTop + 21f,
                    tp(
                        9.8f,
                        if (item.isSettledThisMonth) COL_GREEN else COL_INK,
                        tf.bold,
                        Paint.Align.RIGHT
                    )
                )

                y += rowH
                stroke.color = if (idx == statement.items.lastIndex) COL_RULE else COL_ROW_RULE
                stroke.strokeWidth = if (idx == statement.items.lastIndex) 1f else 0.75f
                canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, stroke)
            }
        }

        // 4. Ringkasan Total (Rapi, rata kanan, tanpa kotak duplikat)
        y += 18f
        val sumLabelX = MARGIN + 230f

        canvas.drawText(
            "Total Tagihan ${statement.periodLabel} (${statement.activeCount} item)",
            sumLabelX,
            y,
            tp(9.2f, COL_TEXT, tf.regular)
        )
        canvas.drawText(
            MoneyCalculator.formatMoney(statement.totalDueThisMonth, currencySymbol),
            colAmtX,
            y,
            tp(10.5f, COL_INK, tf.bold, Paint.Align.RIGHT)
        )

        if (statement.totalPaidThisMonth > 0L) {
            y += 16f
            canvas.drawText(
                "Sudah Dibayar",
                sumLabelX,
                y,
                tp(9.2f, COL_GREEN, tf.regular)
            )
            canvas.drawText(
                "- ${MoneyCalculator.formatMoney(statement.totalPaidThisMonth, currencySymbol)}",
                colAmtX,
                y,
                tp(9.6f, COL_GREEN, tf.semiBold, Paint.Align.RIGHT)
            )

            y += 18f
            canvas.drawText(
                "Sisa yang Harus Dibayar",
                sumLabelX,
                y,
                tp(9.8f, COL_INK, tf.bold)
            )
            canvas.drawText(
                MoneyCalculator.formatMoney(statement.totalUnpaidThisMonth, currencySymbol),
                colAmtX,
                y,
                tp(11.5f, if (statement.totalUnpaidThisMonth > 0L) COL_AMBER else COL_GREEN, tf.bold, Paint.Align.RIGHT)
            )
        }

        y += 17f
        canvas.drawText(
            "Total sisa seluruh tenor s/d lunas: ${MoneyCalculator.formatMoney(statement.totalRemainingObligation, currencySymbol)}",
            colAmtX,
            y,
            tp(8.2f, COL_MUTED, tf.regular, Paint.Align.RIGHT)
        )

        // 5. Strip Informasi Pembayaran (Hanya tampil jika ada instruksi rekening)
        val payLines = computePaymentLines(statement)
        if (payLines.isNotEmpty()) {
            y += 18f
            val boxH = 26f + payLines.size * 15f
            val boxRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + boxH)
            fill.color = COL_TINT
            canvas.drawRoundRect(boxRect, 8f, 8f, fill)

            // Garis aksen kiri tipis minimalis (3pt)
            fill.color = COL_INK
            canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + 3f, y + boxH), 2f, 2f, fill)

            var py = y + 16f
            canvas.drawText(
                "Pembayaran ke",
                MARGIN + 14f,
                py,
                tp(8.4f, COL_INK, tf.bold)
            )
            payLines.forEach { line ->
                py += 14.5f
                canvas.drawText(
                    ellipsize(line, 68),
                    MARGIN + 14f,
                    py,
                    tp(8.6f, COL_TEXT, tf.regular)
                )
            }
            y += boxH
        }

        // 6. Footer Minimalis 1 Baris
        val footerY = max(y + 26f, totalHeight - 22f)
        stroke.color = COL_RULE
        stroke.strokeWidth = 0.75f
        canvas.drawLine(MARGIN, footerY - 12f, PAGE_W - MARGIN, footerY - 12f, stroke)

        canvas.drawText(
            "MoneyTracker · Dicatat oleh ${statement.issuerName.ifBlank { "Pengguna" }}",
            MARGIN,
            footerY,
            tp(7.8f, COL_MUTED, tf.regular)
        )
        canvas.drawText(
            "Ref ${statement.statementRefNo}",
            PAGE_W - MARGIN,
            footerY,
            tp(7.8f, COL_MUTED, tf.semiBold, Paint.Align.RIGHT)
        )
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
