package com.danzyyy.moneytracker.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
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

class BillingStatementExporter(private val context: Context) {

    // Base design coordinate width = 595f (exact A4 width in points)
    // Scaled 2x for crisp 1190px PNG output, 1x for vector A4 PDF!
    companion object {
        private const val PAGE_W = 595f
        private const val MARGIN = 32f
        private const val CONTENT_W = PAGE_W - MARGIN * 2f
        private const val MIN_PDF_HEIGHT = 842f
        private const val PNG_SCALE = 2.0f

        // Bank Statement Palette (Executive Onyx + Champagne Gold + Clean Paper)
        private val COL_PAPER = Color.parseColor("#FFFFFF")
        private val COL_HEADER_BG = Color.parseColor("#14171C")
        private val COL_HEADER_CARD = Color.parseColor("#1F242C")
        private val COL_HEADER_BORDER = Color.parseColor("#323945")
        private val COL_GOLD = Color.parseColor("#E5B54F")
        private val COL_GOLD_BG = Color.parseColor("#FBF5E6")
        private val COL_GOLD_BORDER = Color.parseColor("#E8D29B")
        private val COL_SURFACE = Color.parseColor("#F6F7F9")
        private val COL_ZEBRA = Color.parseColor("#FAFBFD")
        private val COL_BORDER = Color.parseColor("#E3E6EC")
        private val COL_TABLE_HEAD = Color.parseColor("#EEF1F5")
        private val COL_INK = Color.parseColor("#14171C")
        private val COL_MUTED = Color.parseColor("#5C6470")
        private val COL_WHITE = Color.parseColor("#FFFFFF")
        private val COL_HEADER_MUTED = Color.parseColor("#AEB6C2")
        private val COL_GREEN = Color.parseColor("#0D7A56")
        private val COL_GREEN_BG = Color.parseColor("#E6F5EF")
        private val COL_AMBER_TEXT = Color.parseColor("#9A6500")
    }

    private fun loadTypefaces(): Triple<Typeface, Typeface, Typeface> {
        val regular = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_regular)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val semiBold = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_semibold)
        }.getOrNull() ?: Typeface.create(regular, Typeface.BOLD)
        val bold = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold)
        }.getOrNull() ?: Typeface.create(regular, Typeface.BOLD)
        return Triple(regular, semiBold, bold)
    }

    private fun safeFileName(statement: PersonBillingStatement, ext: String): String {
        val cleanOwner = statement.personName
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "tagihan" }
        return "MoneyTracker-Tagihan-${statement.periodYearMonth}-$cleanOwner.$ext"
    }

    private fun computePaymentBlockHeight(statement: PersonBillingStatement): Float {
        if (statement.paymentInstructions.isEmpty()) return 0f
        return 30f + (statement.paymentInstructions.size * 15f) + 14f
    }

    private fun computeDocumentHeight(statement: PersonBillingStatement): Float {
        val headerH = 122f
        val infoCardH = 98f
        val kpiH = 74f
        val tableHeaderH = 32f
        val rowCount = max(1, statement.items.size)
        val rowsH = rowCount * 48f
        val totalRowH = 44f
        val payBlockH = computePaymentBlockHeight(statement)
        val footerH = 78f
        val gaps = 16f + 14f + 18f + 16f + 26f
        return headerH + infoCardH + kpiH + tableHeaderH + rowsH + totalRowH + payBlockH + footerH + gaps
    }

    private fun drawStatement(
        canvas: Canvas,
        statement: PersonBillingStatement,
        currencySymbol: String,
        totalHeight: Float
    ) {
        val (tfRegular, tfSemi, tfBold) = loadTypefaces()

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        fun textPaint(
            size: Float,
            color: Int,
            tf: Typeface = tfRegular,
            align: Paint.Align = Paint.Align.LEFT
        ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = tf
            textAlign = align
        }

        // 1. Crisp white paper background
        fillPaint.color = COL_PAPER
        canvas.drawRect(0f, 0f, PAGE_W, totalHeight, fillPaint)

        // 2. Executive Dark Bank Header Band
        val headerH = 122f
        fillPaint.color = COL_HEADER_BG
        canvas.drawRect(0f, 0f, PAGE_W, headerH, fillPaint)

        // Gold accent top strip
        fillPaint.color = COL_GOLD
        canvas.drawRect(0f, 0f, PAGE_W, 4f, fillPaint)

        // Subtle watermark rings on top-right
        strokePaint.color = Color.argb(30, 229, 181, 79)
        strokePaint.strokeWidth = 1.2f
        canvas.drawCircle(PAGE_W - 44f, 24f, 52f, strokePaint)
        strokePaint.color = Color.argb(18, 255, 255, 255)
        canvas.drawCircle(PAGE_W - 44f, 24f, 88f, strokePaint)

        // Brand Logo Badge (36x36)
        val badgeRect = RectF(MARGIN, 28f, MARGIN + 40f, 68f)
        fillPaint.color = COL_HEADER_CARD
        canvas.drawRoundRect(badgeRect, 10f, 10f, fillPaint)
        strokePaint.color = COL_HEADER_BORDER
        strokePaint.strokeWidth = 1.1f
        canvas.drawRoundRect(badgeRect, 10f, 10f, strokePaint)

        // Wallet + Gold Peek Card + Rising Wealth Mark inside badge
        fillPaint.color = COL_GOLD
        canvas.drawRoundRect(RectF(MARGIN + 11.5f, 34.5f, MARGIN + 28.5f, 42f), 3f, 3f, fillPaint)

        fillPaint.color = COL_WHITE
        canvas.drawRoundRect(RectF(MARGIN + 8.5f, 39.5f, MARGIN + 31.5f, 58f), 4f, 4f, fillPaint)

        fillPaint.color = COL_HEADER_BG
        canvas.drawRoundRect(RectF(MARGIN + 24.5f, 45.8f, MARGIN + 33f, 51.8f), 3f, 3f, fillPaint)
        fillPaint.color = COL_GOLD
        canvas.drawCircle(MARGIN + 27.6f, 48.8f, 1.6f, fillPaint)

        val trendPath = Path().apply {
            moveTo(MARGIN + 12.2f, 52.8f)
            lineTo(MARGIN + 15.6f, 48.4f)
            lineTo(MARGIN + 18.4f, 50.6f)
            lineTo(MARGIN + 22.2f, 45.0f)
        }
        val mStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = COL_HEADER_BG
            strokeWidth = 2.0f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(trendPath, mStroke)
        val tipPath = Path().apply {
            moveTo(MARGIN + 19.6f, 44.8f)
            lineTo(MARGIN + 22.6f, 44.6f)
            lineTo(MARGIN + 22.3f, 47.6f)
        }
        mStroke.color = COL_GREEN
        mStroke.strokeWidth = 1.9f
        canvas.drawPath(tipPath, mStroke)

        // App Title & Statement Subtitle
        canvas.drawText("MoneyTracker", MARGIN + 50f, 46f, textPaint(17f, COL_WHITE, tfBold))
        canvas.drawText("LEMBAR TAGIHAN BULANAN", MARGIN + 50f, 63f, textPaint(9.5f, COL_GOLD, tfSemi))
        canvas.drawText(
            "Ringkasan Cicilan & Pinjaman Terpadu",
            MARGIN,
            96f,
            textPaint(10f, COL_HEADER_MUTED, tfRegular)
        )

        // Right-side Statement Period & Reference Pill
        val periodBoxW = 196f
        val periodRect = RectF(PAGE_W - MARGIN - periodBoxW, 26f, PAGE_W - MARGIN, 96f)
        fillPaint.color = COL_HEADER_CARD
        canvas.drawRoundRect(periodRect, 10f, 10f, fillPaint)
        strokePaint.color = COL_HEADER_BORDER
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(periodRect, 10f, 10f, strokePaint)

        canvas.drawText(
            "PERIODE TAGIHAN",
            periodRect.left + 12f,
            periodRect.top + 18f,
            textPaint(8f, COL_HEADER_MUTED, tfSemi)
        )
        canvas.drawText(
            statement.periodLabel.uppercase(),
            periodRect.left + 12f,
            periodRect.top + 36f,
            textPaint(12.5f, COL_GOLD, tfBold)
        )
        canvas.drawText(
            "No. ${statement.statementRefNo}",
            periodRect.left + 12f,
            periodRect.top + 51f,
            textPaint(8.5f, COL_WHITE, tfSemi)
        )
        canvas.drawText(
            "Cetak: ${statement.generatedDateLabel}",
            periodRect.left + 12f,
            periodRect.top + 63f,
            textPaint(8f, COL_HEADER_MUTED, tfRegular)
        )

        var y = headerH + 16f

        // 3. Recipient & Status Information Box
        val infoH = 92f
        val infoRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + infoH)
        fillPaint.color = COL_SURFACE
        canvas.drawRoundRect(infoRect, 10f, 10f, fillPaint)
        strokePaint.color = COL_BORDER
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(infoRect, 10f, 10f, strokePaint)

        // Vertical divider inside info box
        val midX = MARGIN + CONTENT_W * 0.56f
        canvas.drawLine(midX, y + 14f, midX, y + infoH - 14f, strokePaint)

        // Left: Recipient (sembunyikan field kosong; tampilkan baris jatuh tempo bila ada)
        canvas.drawText("DITUJUKAN KEPADA", MARGIN + 14f, y + 20f, textPaint(8f, COL_MUTED, tfSemi))
        canvas.drawText(
            ellipsize(statement.personName, 28),
            MARGIN + 14f,
            y + 40f,
            textPaint(14.5f, COL_INK, tfBold)
        )
        val contactLine = listOfNotNull(
            statement.contact?.phone?.takeIf { it.isNotBlank() }?.let { "HP: $it" },
            statement.contact?.email?.takeIf { it.isNotBlank() }?.let { ellipsize(it, 28) }
        ).joinToString(" · ")
        val leftMetaLines = buildList {
            if (contactLine.isNotEmpty()) {
                add(ellipsize(contactLine, 44) to false)
            } else if (statement.isAllPeople) {
                add("Seluruh penanggung jawab cicilan" to false)
            }
            statement.dueDateSummaryLine?.let { add(it to true) }
            if (size < 2) {
                statement.contact?.note?.takeIf { it.isNotBlank() }?.let {
                    add(ellipsize(it, 40) to false)
                }
            }
        }

        leftMetaLines.forEachIndexed { idx, (line, isDue) ->
            canvas.drawText(
                line,
                MARGIN + 14f,
                y + 58f + (idx * 15f),
                textPaint(
                    if (idx == 0) 9f else 8.5f,
                    if (isDue) COL_INK else COL_MUTED,
                    if (isDue) tfSemi else tfRegular
                )
            )
        }

        // Right: Status & Issuer
        val rightColX = midX + 14f
        canvas.drawText("STATUS BULAN INI", rightColX, y + 20f, textPaint(8f, COL_MUTED, tfSemi))

        val (statusText, statusBg, statusFg) = when {
            statement.totalDueThisMonth <= 0L -> Triple("TIDAK ADA TAGIHAN", COL_TABLE_HEAD, COL_MUTED)
            statement.isFullySettledThisMonth -> Triple("SUDAH LUNAS", COL_GREEN_BG, COL_GREEN)
            statement.totalPaidThisMonth > 0L -> Triple("SEBAGIAN LUNAS", COL_GOLD_BG, COL_AMBER_TEXT)
            else -> Triple("BELUM LUNAS", COL_GOLD_BG, COL_AMBER_TEXT)
        }
        val pillW = textPaint(8.5f, statusFg, tfBold).measureText(statusText) + 18f
        val pillRect = RectF(rightColX, y + 27f, rightColX + pillW, y + 45f)
        fillPaint.color = statusBg
        canvas.drawRoundRect(pillRect, 6f, 6f, fillPaint)
        canvas.drawText(statusText, rightColX + 9f, y + 39f, textPaint(8.5f, statusFg, tfBold))

        canvas.drawText(
            "Pengelola: ${ellipsize(statement.issuerName, 24)}",
            rightColX,
            y + 62f,
            textPaint(9f, COL_INK, tfSemi)
        )
        canvas.drawText(
            "Jumlah cicilan tercatat: ${statement.activeCount} item",
            rightColX,
            y + 76f,
            textPaint(8.5f, COL_MUTED, tfRegular)
        )

        y += infoH + 14f

        // 4. 3-Column Executive KPI Summary Cards
        val kpiH = 68f
        val kpiGap = 10f
        val kpiW = (CONTENT_W - kpiGap * 2f) / 3f

        // Card 1: Tagihan Bulan Ini (Highlighted)
        val kpi1 = RectF(MARGIN, y, MARGIN + kpiW, y + kpiH)
        fillPaint.color = COL_HEADER_BG
        canvas.drawRoundRect(kpi1, 10f, 10f, fillPaint)
        fillPaint.color = COL_GOLD
        canvas.drawRoundRect(RectF(kpi1.left, kpi1.top + 12f, kpi1.left + 4f, kpi1.bottom - 12f), 2f, 2f, fillPaint)
        canvas.drawText("TAGIHAN BULAN INI", kpi1.left + 12f, kpi1.top + 21f, textPaint(8f, COL_HEADER_MUTED, tfSemi))
        canvas.drawText(
            MoneyCalculator.formatMoney(statement.totalDueThisMonth, currencySymbol),
            kpi1.left + 12f,
            kpi1.top + 44f,
            textPaint(14f, COL_GOLD, tfBold)
        )
        canvas.drawText(
            statement.periodLabel,
            kpi1.left + 12f,
            kpi1.top + 58f,
            textPaint(8f, COL_HEADER_MUTED, tfRegular)
        )

        // Card 2: Total Sisa Cicilan s/d Lunas
        val kpi2 = RectF(kpi1.right + kpiGap, y, kpi1.right + kpiGap + kpiW, y + kpiH)
        fillPaint.color = COL_SURFACE
        canvas.drawRoundRect(kpi2, 10f, 10f, fillPaint)
        strokePaint.color = COL_BORDER
        canvas.drawRoundRect(kpi2, 10f, 10f, strokePaint)
        canvas.drawText("TOTAL SISA CICILAN", kpi2.left + 12f, kpi2.top + 21f, textPaint(8f, COL_MUTED, tfSemi))
        canvas.drawText(
            MoneyCalculator.formatMoney(statement.totalRemainingObligation, currencySymbol),
            kpi2.left + 12f,
            kpi2.top + 44f,
            textPaint(14f, COL_INK, tfBold)
        )
        canvas.drawText(
            "Estimasi sampai semua lunas",
            kpi2.left + 12f,
            kpi2.top + 58f,
            textPaint(8f, COL_MUTED, tfRegular)
        )

        // Card 3: Belum Dibayar Bulan Ini
        val kpi3 = RectF(kpi2.right + kpiGap, y, PAGE_W - MARGIN, y + kpiH)
        fillPaint.color = COL_SURFACE
        canvas.drawRoundRect(kpi3, 10f, 10f, fillPaint)
        strokePaint.color = COL_BORDER
        canvas.drawRoundRect(kpi3, 10f, 10f, strokePaint)
        canvas.drawText("BELUM DIBAYAR", kpi3.left + 12f, kpi3.top + 21f, textPaint(8f, COL_MUTED, tfSemi))
        canvas.drawText(
            MoneyCalculator.formatMoney(statement.totalUnpaidThisMonth, currencySymbol),
            kpi3.left + 12f,
            kpi3.top + 44f,
            textPaint(14f, if (statement.totalUnpaidThisMonth == 0L) COL_GREEN else COL_INK, tfBold)
        )
        canvas.drawText(
            if (statement.totalPaidThisMonth > 0L) {
                "Terbayar ${MoneyCalculator.formatMoney(statement.totalPaidThisMonth, currencySymbol)}"
            } else {
                "${statement.activeCount} cicilan aktif"
            },
            kpi3.left + 12f,
            kpi3.top + 58f,
            textPaint(8f, COL_MUTED, tfRegular)
        )

        y += kpiH + 18f

        // 5. Section Title
        canvas.drawText(
            "RINCIAN CICILAN (${statement.items.size} ITEM)",
            MARGIN,
            y + 10f,
            textPaint(9.5f, COL_INK, tfBold)
        )
        y += 18f

        // 6. Bank Ledger Table Header
        val tableTop = y
        val colTitleX = MARGIN + 10f
        val colKeX = MARGIN + CONTENT_W * 0.50f
        val colDueRightX = MARGIN + CONTENT_W * 0.76f
        val colRemRightX = PAGE_W - MARGIN - 10f

        val headH = 30f
        fillPaint.color = COL_TABLE_HEAD
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + headH), 8f, 8f, fillPaint)
        canvas.drawText("BARANG / PINJAMAN", colTitleX, y + 19f, textPaint(8f, COL_MUTED, tfBold))
        canvas.drawText("CICILAN KE", colKeX, y + 19f, textPaint(8f, COL_MUTED, tfBold))
        canvas.drawText("BULAN INI", colDueRightX, y + 19f, textPaint(8f, COL_MUTED, tfBold, Paint.Align.RIGHT))
        canvas.drawText("SISA TOTAL", colRemRightX, y + 19f, textPaint(8f, COL_MUTED, tfBold, Paint.Align.RIGHT))
        y += headH

        // 7. Table Rows
        val rowH = 48f
        if (statement.items.isEmpty()) {
            fillPaint.color = COL_PAPER
            canvas.drawRect(MARGIN, y, PAGE_W - MARGIN, y + rowH, fillPaint)
            canvas.drawText(
                "Tidak ada cicilan aktif pada periode ${statement.periodLabel}.",
                colTitleX,
                y + 28f,
                textPaint(10f, COL_MUTED, tfRegular)
            )
            y += rowH
        } else {
            statement.items.forEachIndexed { idx, item ->
                fillPaint.color = if (idx % 2 == 0) COL_PAPER else COL_ZEBRA
                canvas.drawRect(MARGIN, y, PAGE_W - MARGIN, y + rowH, fillPaint)

                // Bottom row hairline
                strokePaint.color = COL_BORDER
                strokePaint.strokeWidth = 0.75f
                canvas.drawLine(MARGIN, y + rowH, PAGE_W - MARGIN, y + rowH, strokePaint)

                // Col 1: Title + card/owner/due subtitle
                val displayTitle = ellipsize(item.title, 34)
                canvas.drawText(displayTitle, colTitleX, y + 20f, textPaint(10.5f, COL_INK, tfSemi))

                val metaSub = buildString {
                    if (statement.isAllPeople) append("${item.ownerName} • ")
                    append(item.facilityName)
                    append(" • Tempo ${item.dueDateLabel}")
                    if (item.isSettledThisMonth) append(" • Lunas")
                }
                canvas.drawText(
                    ellipsize(metaSub, 44),
                    colTitleX,
                    y + 35f,
                    textPaint(8f, if (item.isSettledThisMonth) COL_GREEN else COL_MUTED, tfRegular)
                )

                // Col 2: Installment progress pill
                val keLabel = when {
                    item.isUpcoming -> "Belum mulai"
                    item.currentMonthAmount <= 0L -> "Selesai"
                    else -> "Ke-${item.installmentNumber} / ${item.tenorMonths}"
                }
                val kePillW = textPaint(8.5f, COL_INK, tfSemi).measureText(keLabel) + 14f
                fillPaint.color = if (item.isSettledThisMonth) COL_GREEN_BG else COL_TABLE_HEAD
                canvas.drawRoundRect(
                    RectF(colKeX, y + 14f, colKeX + kePillW, y + 32f),
                    6f,
                    6f,
                    fillPaint
                )
                canvas.drawText(
                    keLabel,
                    colKeX + 7f,
                    y + 26f,
                    textPaint(8.5f, if (item.isSettledThisMonth) COL_GREEN else COL_INK, tfSemi)
                )

                // Col 3: Current Month Due
                val dueStr = if (item.currentMonthAmount > 0L) {
                    MoneyCalculator.formatMoney(item.currentMonthAmount, currencySymbol)
                } else {
                    "-"
                }
                canvas.drawText(
                    dueStr,
                    colDueRightX,
                    y + 24f,
                    textPaint(10f, if (item.isSettledThisMonth) COL_GREEN else COL_INK, tfBold, Paint.Align.RIGHT)
                )
                if (item.isSettledThisMonth) {
                    canvas.drawText(
                        "Sudah dibayar",
                        colDueRightX,
                        y + 36f,
                        textPaint(7.5f, COL_GREEN, tfRegular, Paint.Align.RIGHT)
                    )
                }

                // Col 4: Remaining Amount & Count
                canvas.drawText(
                    MoneyCalculator.formatMoney(item.remainingTotalAmount, currencySymbol),
                    colRemRightX,
                    y + 22f,
                    textPaint(10f, COL_INK, tfSemi, Paint.Align.RIGHT)
                )
                canvas.drawText(
                    if (item.remainingInstallmentsCount > 0) "Sisa ${item.remainingInstallmentsCount}x lagi" else "Lunas",
                    colRemRightX,
                    y + 35f,
                    textPaint(8f, COL_MUTED, tfRegular, Paint.Align.RIGHT)
                )

                y += rowH
            }
        }

        // 8. Grand Total Footer Bar
        val totalH = 44f
        val totalRect = RectF(MARGIN, y + 4f, PAGE_W - MARGIN, y + 4f + totalH)
        fillPaint.color = COL_GOLD_BG
        canvas.drawRoundRect(totalRect, 8f, 8f, fillPaint)
        strokePaint.color = COL_GOLD_BORDER
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(totalRect, 8f, 8f, strokePaint)

        canvas.drawText(
            "TOTAL TAGIHAN ${statement.periodLabel.uppercase()}",
            colTitleX,
            totalRect.top + 26f,
            textPaint(9.5f, COL_INK, tfBold)
        )
        canvas.drawText(
            MoneyCalculator.formatMoney(statement.totalDueThisMonth, currencySymbol),
            colDueRightX,
            totalRect.top + 26f,
            textPaint(11f, COL_INK, tfBold, Paint.Align.RIGHT)
        )
        canvas.drawText(
            MoneyCalculator.formatMoney(statement.totalRemainingObligation, currencySymbol),
            colRemRightX,
            totalRect.top + 22f,
            textPaint(10.5f, COL_AMBER_TEXT, tfBold, Paint.Align.RIGHT)
        )
        canvas.drawText(
            "Total sisa s/d lunas",
            colRemRightX,
            totalRect.top + 34f,
            textPaint(7.5f, COL_MUTED, tfRegular, Paint.Align.RIGHT)
        )

        // Outer subtle border around table section
        strokePaint.color = COL_BORDER
        strokePaint.strokeWidth = 0.8f
        canvas.drawRoundRect(RectF(MARGIN, tableTop, PAGE_W - MARGIN, y), 8f, 8f, strokePaint)

        // 8b. Compact "Cara bayar" Block (Transfer Destinations)
        var afterTotalBottom = totalRect.bottom
        if (statement.paymentInstructions.isNotEmpty()) {
            val payTop = totalRect.bottom + 12f
            val payH = 26f + (statement.paymentInstructions.size * 15f)
            val payRect = RectF(MARGIN, payTop, PAGE_W - MARGIN, payTop + payH)
            fillPaint.color = COL_SURFACE
            canvas.drawRoundRect(payRect, 8f, 8f, fillPaint)
            strokePaint.color = COL_BORDER
            strokePaint.strokeWidth = 0.8f
            canvas.drawRoundRect(payRect, 8f, 8f, strokePaint)

            canvas.drawText(
                "CARA BAYAR · REKENING TUJUAN",
                payRect.left + 12f,
                payRect.top + 16f,
                textPaint(8f, COL_MUTED, tfBold)
            )
            statement.paymentInstructions.forEachIndexed { idx, accLine ->
                canvas.drawText(
                    "• ${ellipsize(accLine, 68)}",
                    payRect.left + 12f,
                    payRect.top + 31f + (idx * 15f),
                    textPaint(9f, COL_INK, tfSemi)
                )
            }
            afterTotalBottom = payRect.bottom
        }

        // 9. Bank-Style Document Footer
        val footerY = max(afterTotalBottom + 24f, totalHeight - 46f)
        strokePaint.color = COL_BORDER
        strokePaint.strokeWidth = 0.8f
        canvas.drawLine(MARGIN, footerY, PAGE_W - MARGIN, footerY, strokePaint)

        canvas.drawText(
            "Dibuat otomatis oleh aplikasi MoneyTracker • Catatan Keuangan & Cicilan Pribadi",
            MARGIN,
            footerY + 16f,
            textPaint(8f, COL_MUTED, tfRegular)
        )
        canvas.drawText(
            "Ref ${statement.statementRefNo} • ${statement.generatedDateLabel}",
            PAGE_W - MARGIN,
            footerY + 16f,
            textPaint(8f, COL_MUTED, tfSemi, Paint.Align.RIGHT)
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
            // Clean stale temp exports older than 1 hour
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
