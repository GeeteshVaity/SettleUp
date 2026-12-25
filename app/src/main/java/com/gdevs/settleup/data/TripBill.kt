package com.gdevs.settleup.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Locale

data class BillPayment(
    val payer: String,
    val description: String,
    val amount: Double,
    val participants: List<String> = emptyList()
)

data class BillTransfer(
    val from: String,
    val to: String,
    val amountPaise: Long,
    val reason: String,
    val carriedFromDay: Int? = null,
    val carriedFromDate: String? = null
)

data class ReceiptPayment(
    val payer: String,
    val description: String,
    val amount: Double,
    val participants: List<String> = emptyList()
)

data class ReceiptDay(
    val dayNumber: Int,
    val dateLabel: String,
    val payments: List<ReceiptPayment>
) {
    val total: Double
        get() = payments.sumOf { it.amount }
}

fun formatBillAmount(amount: Double): String =
    "₹" + String.format(Locale.US, "%.2f", amount)

fun formatBillAmount(amountPaise: Long): String =
    formatBillAmount(amountPaise / 100.0)

fun tripClosingText(groupName: String): String =
    "That's a wrap on $groupName! Every meal, ticket, and ride is counted, day by day. " +
        "Open the final settlement to see who pays whom, and clear each payment as it is done. " +
        "Until the next trip, travel safe and settle up fair."

private fun participantsNote(participants: List<String>): String? =
    participants.takeIf { it.isNotEmpty() }?.let { "For: ${it.joinToString(", ")}" }

fun buildDayBillText(
    groupName: String,
    dayNumber: Int,
    dateLabel: String,
    payments: List<BillPayment>,
    transfers: List<BillTransfer>
): String {
    val total = payments.sumOf { it.amount }
    return buildString {
        appendLine("SETTLE UP - DAY BILL")
        appendLine(groupName)
        appendLine("Day $dayNumber · $dateLabel")
        appendLine()
        appendLine("WHO PAID FOR WHAT")
        if (payments.isEmpty()) {
            appendLine("No payments recorded for this day.")
        } else {
            payments.forEachIndexed { index, payment ->
                val who = participantsNote(payment.participants)?.let { " ($it)" } ?: ""
                appendLine(
                    "${index + 1}. ${payment.payer} paid " +
                        "${formatBillAmount(payment.amount)} for ${payment.description}$who"
                )
            }
        }
        appendLine()
        appendLine("TOTAL PAID: ${formatBillAmount(total)}")
        appendLine()
        appendLine("PAYMENTS TO MAKE (PENDING)")
        if (transfers.isEmpty()) {
            appendLine("All settled for this day.")
        } else {
            transfers.forEach { transfer ->
                appendLine(
                    "- ${transfer.from} pays ${transfer.to} " +
                        "${formatBillAmount(transfer.amountPaise)} for ${transfer.reason}"
                )
                if (transfer.carriedFromDay != null) {
                    appendLine(
                        "  Carried from Day ${transfer.carriedFromDay}" +
                            (transfer.carriedFromDate?.takeIf { it.isNotBlank() }
                                ?.let { " ($it)" } ?: "")
                    )
                }
            }
        }
    }.trimEnd()
}

fun buildTripReceiptText(
    groupName: String,
    startDateLabel: String,
    endDateLabel: String,
    days: List<ReceiptDay>,
    closingText: String
): String {
    val grandTotal = days.sumOf { it.total }
    return buildString {
        appendLine("SETTLE UP - TRIP RECEIPT")
        appendLine(groupName)
        appendLine("$startDateLabel to $endDateLabel")
        appendLine("${days.size} ${if (days.size == 1) "day" else "days"} · Trip ended")
        appendLine()
        appendLine("DAY WISE TOTAL EXPENSES")
        days.forEach { day ->
            appendLine("Day ${day.dayNumber} · ${day.dateLabel}: ${formatBillAmount(day.total)}")
        }
        appendLine("TOTAL TRIP EXPENSES: ${formatBillAmount(grandTotal)}")
        appendLine()
        appendLine("WHO PAID WHAT, FOR WHOM")
        days.forEach { day ->
            appendLine("Day ${day.dayNumber} · ${day.dateLabel}")
            if (day.payments.isEmpty()) {
                appendLine("  No payments recorded.")
            } else {
                day.payments.forEachIndexed { index, payment ->
                    val who = participantsNote(payment.participants)?.let { " ($it)" } ?: ""
                    appendLine(
                        "  ${index + 1}. ${payment.payer} paid " +
                            "${formatBillAmount(payment.amount)} for ${payment.description}$who"
                    )
                }
            }
        }
        appendLine()
        appendLine(closingText)
    }.trimEnd()
}

/** Blocks used to draw a receipt as a PNG image. */
sealed interface BillBlock {
    data class Brand(val left: String, val right: String) : BillBlock
    data class Title(val text: String) : BillBlock
    data class Subtitle(val text: String) : BillBlock
    data class Section(val text: String) : BillBlock
    data class Row(val left: String, val right: String, val big: Boolean = false) : BillBlock
    data class Note(val text: String) : BillBlock
    data object Rule : BillBlock
    data class Paragraph(val text: String, val bold: Boolean = false) : BillBlock
}

fun buildDayBillBlocks(
    groupName: String,
    dayNumber: Int,
    dateLabel: String,
    payments: List<BillPayment>,
    transfers: List<BillTransfer>
): List<BillBlock> = buildList {
    add(BillBlock.Brand("SETTLE UP", "DAY $dayNumber BILL"))
    add(BillBlock.Title(groupName))
    add(BillBlock.Subtitle("Day $dayNumber · $dateLabel"))
    add(BillBlock.Rule)
    add(BillBlock.Section("WHO PAID FOR WHAT"))
    if (payments.isEmpty()) {
        add(BillBlock.Note("No payments recorded for this day."))
    } else {
        payments.forEachIndexed { index, payment ->
            add(BillBlock.Row("${index + 1}. ${payment.payer}", formatBillAmount(payment.amount)))
            val who = participantsNote(payment.participants)?.let { " · $it" } ?: ""
            add(BillBlock.Note("for ${payment.description}$who"))
        }
    }
    add(BillBlock.Rule)
    add(BillBlock.Row("TOTAL PAID", formatBillAmount(payments.sumOf { it.amount }), big = true))
    add(BillBlock.Rule)
    add(BillBlock.Section("PAYMENTS TO MAKE (PENDING)"))
    if (transfers.isEmpty()) {
        add(BillBlock.Note("All settled for this day."))
    } else {
        transfers.forEach { transfer ->
            add(BillBlock.Row("${transfer.from} → ${transfer.to}", formatBillAmount(transfer.amountPaise)))
            add(BillBlock.Note("for ${transfer.reason}"))
            if (transfer.carriedFromDay != null) {
                val carriedText = "Carried from Day ${transfer.carriedFromDay}" +
                    (transfer.carriedFromDate?.takeIf { it.isNotBlank() }
                        ?.let { " · $it" } ?: "")
                add(BillBlock.Note(carriedText))
            }
        }
    }
    add(BillBlock.Rule)
}

fun buildTripReceiptBlocks(
    groupName: String,
    startDateLabel: String,
    endDateLabel: String,
    days: List<ReceiptDay>,
    closingText: String
): List<BillBlock> = buildList {
    add(BillBlock.Brand("SETTLE UP", "TRIP RECEIPT"))
    add(BillBlock.Title(groupName))
    add(
        BillBlock.Subtitle(
            "$startDateLabel to $endDateLabel · ${days.size} " +
                (if (days.size == 1) "day" else "days")
        )
    )
    add(BillBlock.Rule)
    add(BillBlock.Section("DAY WISE TOTAL EXPENSES"))
    if (days.isEmpty()) {
        add(BillBlock.Note("No trip days recorded."))
    } else {
        days.forEach { day ->
            add(
                BillBlock.Row(
                    "Day ${day.dayNumber} · ${day.dateLabel}",
                    formatBillAmount(day.total)
                )
            )
        }
    }
    add(BillBlock.Rule)
    add(
        BillBlock.Row(
            "TOTAL TRIP EXPENSES",
            formatBillAmount(days.sumOf { it.total }),
            big = true
        )
    )
    add(BillBlock.Rule)
    add(BillBlock.Section("WHO PAID WHAT, FOR WHOM"))
    days.forEach { day ->
        add(BillBlock.Subtitle("Day ${day.dayNumber} · ${day.dateLabel}"))
        if (day.payments.isEmpty()) {
            add(BillBlock.Note("No payments recorded."))
        } else {
            day.payments.forEachIndexed { index, payment ->
                add(
                    BillBlock.Row(
                        "${index + 1}. ${payment.payer}",
                        formatBillAmount(payment.amount)
                    )
                )
                val who = participantsNote(payment.participants)?.let { " · $it" } ?: ""
                add(BillBlock.Note("for ${payment.description}$who"))
            }
        }
        add(BillBlock.Note(""))
    }
    add(BillBlock.Rule)
    add(BillBlock.Paragraph("TRIP ENDED"))
    add(BillBlock.Paragraph(closingText))
}

private const val BILL_WIDTH = 1080
private const val MAX_BILL_BITMAP_HEIGHT = 10_000

private data class BillTextOp(val text: String, val x: Float, val baseline: Float, val paint: Paint)
private data class BillRuleOp(val top: Float, val height: Float)

fun renderDayBillBitmap(
    groupName: String,
    dayNumber: Int,
    dateLabel: String,
    payments: List<BillPayment>,
    transfers: List<BillTransfer>
): Bitmap = renderBillBitmap(
    buildDayBillBlocks(groupName, dayNumber, dateLabel, payments, transfers)
)

/** Draws receipt blocks as a PNG-ready bitmap in the app's neo-brutalist style. */
fun renderBillBitmap(blocks: List<BillBlock>): Bitmap {
    val ink = Color.parseColor("#141414")
    val muted = Color.parseColor("#5B5445")
    val cream = Color.parseColor("#FFFAF0")
    val yellow = Color.parseColor("#F3BB27")

    val width = BILL_WIDTH
    val margin = 56f
    val cardLeft = margin
    val cardRight = width - margin
    val cardTop = margin
    val pad = 46f
    val contentLeft = cardLeft + pad
    val contentRight = cardRight - pad
    val contentWidth = contentRight - contentLeft
    val shadow = 14f

    fun paint(size: Float, bold: Boolean, color: Int, medium: Boolean = false): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = when {
                bold -> Typeface.create("sans-serif", Typeface.BOLD)
                medium -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
                else -> Typeface.create("sans-serif", Typeface.NORMAL)
            }
        }

    val brandPaint = paint(30f, true, ink)
    val titlePaint = paint(54f, true, ink)
    val subtitlePaint = paint(32f, false, muted, medium = true)
    val sectionPaint = paint(28f, true, ink)
    val rowBold = paint(34f, true, ink)
    val rowBig = paint(42f, true, ink)
    val notePaint = paint(28f, false, muted, medium = true)
    val bigPaint = paint(46f, true, ink)
    val paragraphBold = paint(32f, true, ink)
    val paragraphPaint = paint(30f, false, ink, medium = true)
    val footerPaint = paint(24f, false, muted, medium = true)

    val texts = mutableListOf<BillTextOp>()
    val rules = mutableListOf<BillRuleOp>()
    var y = cardTop + pad

    fun ensureGap(gap: Float) {
        // Adds a small space before the next block when the previous block left none.
        y += gap
    }

    fun addWrapped(
        text: String,
        p: Paint,
        x: Float,
        maxWidth: Float,
        gap: Float = 10f
    ) {
        if (text.isEmpty()) {
            y += 14f
            return
        }
        val fm = p.fontMetrics
        val lineHeight = fm.descent - fm.ascent
        wrapText(text, p, maxWidth).forEach { line ->
            texts.add(BillTextOp(line, x, y - fm.ascent, p))
            y += lineHeight + gap
        }
    }

    fun addRow(leftText: String, rightText: String, big: Boolean) {
        val leftPaint = if (big) rowBig else rowBold
        val rightPaint = if (big) bigPaint else rowBold
        val rightWidth = rightPaint.measureText(rightText)
        val leftMax = contentWidth - rightWidth - 28f
        val lfm = leftPaint.fontMetrics
        val rfm = rightPaint.fontMetrics
        val lineHeight = maxOf(lfm.descent - lfm.ascent, rfm.descent - rfm.ascent)
        wrapText(leftText, leftPaint, leftMax).forEachIndexed { index, line ->
            texts.add(BillTextOp(line, contentLeft, y - lfm.ascent, leftPaint))
            if (index == 0) {
                texts.add(BillTextOp(rightText, contentRight - rightWidth, y - rfm.ascent, rightPaint))
            }
            y += lineHeight + 10f
        }
    }

    fun addRule() {
        y += 6f
        rules.add(BillRuleOp(y, 4f))
        y += 26f
    }

    var previousWasRule = false
    blocks.forEach { block ->
        when (block) {
            is BillBlock.Brand -> {
                if (!previousWasRule) ensureGap(0f)
                val lineHeight = brandPaint.fontMetrics.descent - brandPaint.fontMetrics.ascent
                texts.add(BillTextOp(block.left, contentLeft, y - brandPaint.fontMetrics.ascent, brandPaint))
                val rightWidth = brandPaint.measureText(block.right)
                texts.add(BillTextOp(block.right, contentRight - rightWidth, y - brandPaint.fontMetrics.ascent, brandPaint))
                y += lineHeight + 22f
                previousWasRule = false
            }
            is BillBlock.Title -> {
                addWrapped(block.text, titlePaint, contentLeft, contentWidth, gap = 8f)
                previousWasRule = false
            }
            is BillBlock.Subtitle -> {
                addWrapped(block.text, subtitlePaint, contentLeft, contentWidth, gap = 8f)
                previousWasRule = false
            }
            is BillBlock.Section -> {
                addWrapped(block.text, sectionPaint, contentLeft, contentWidth, gap = 14f)
                previousWasRule = false
            }
            is BillBlock.Row -> {
                addRow(block.left, block.right, block.big)
                previousWasRule = false
            }
            is BillBlock.Note -> {
                addWrapped(block.text, notePaint, contentLeft + 20f, contentWidth - 20f, gap = 12f)
                previousWasRule = false
            }
            BillBlock.Rule -> {
                addRule()
                previousWasRule = true
            }
            is BillBlock.Paragraph -> {
                addWrapped(
                    block.text,
                    if (block.bold) paragraphBold else paragraphPaint,
                    contentLeft,
                    contentWidth,
                    gap = 10f
                )
                previousWasRule = false
            }
        }
    }
    addWrapped("Generated by SettleUp", footerPaint, contentLeft, contentWidth, gap = 0f)

    val cardBottom = y + pad - 10f
    val height = (cardBottom + shadow + margin).toInt()
    // A very long bill can run out of memory as one image. Stop safely instead of crashing.
    require(height <= MAX_BILL_BITMAP_HEIGHT) { "Bill is too long for a PNG image" }

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(yellow)

    val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)
    val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ink
    }
    canvas.drawRoundRect(
        RectF(
            cardRect.left + shadow,
            cardRect.top + shadow,
            cardRect.right + shadow,
            cardRect.bottom + shadow
        ),
        36f,
        36f,
        framePaint
    )
    framePaint.color = cream
    canvas.drawRoundRect(cardRect, 36f, 36f, framePaint)
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = ink
    }
    canvas.drawRoundRect(cardRect, 36f, 36f, borderPaint)

    val rulePaint = Paint().apply { color = ink }
    rules.forEach { rule ->
        canvas.drawRect(contentLeft, rule.top, contentRight, rule.top + rule.height, rulePaint)
    }
    texts.forEach { op -> canvas.drawText(op.text, op.x, op.baseline, op.paint) }
    return bitmap
}

/**
 * Draws the day bill PNG and opens the share sheet. The work runs off the main thread.
 */
suspend fun shareDayBillPng(
    context: Context,
    groupName: String,
    dayNumber: Int,
    dateLabel: String,
    payments: List<BillPayment>,
    transfers: List<BillTransfer>,
    fileName: String
): Boolean {
    val file = withContext(Dispatchers.Default) {
        runCatching {
            val bitmap = renderDayBillBitmap(groupName, dayNumber, dateLabel, payments, transfers)
            try {
                writeShareFile(context, fileName) { output ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                        error("Could not write PNG")
                    }
                }
            } finally {
                bitmap.recycle()
            }
        }.getOrNull()
    } ?: return false
    return shareFile(context, file, "image/png", "SettleUp day bill", "Share bill PNG")
}

/**
 * Writes the trip receipt as a multi-page A4 PDF and opens the share sheet.
 * Long trips continue on new pages, so no content is cut off.
 * The work runs off the main thread.
 */
suspend fun shareTripReceiptPdf(
    context: Context,
    blocks: List<BillBlock>,
    fileName: String
): Boolean {
    val file = withContext(Dispatchers.Default) {
        runCatching {
            writeShareFile(context, fileName) { output -> writeBillPdf(blocks, output) }
        }.getOrNull()
    } ?: return false
    return shareFile(
        context,
        file,
        "application/pdf",
        "SettleUp trip receipt",
        "Share trip receipt PDF"
    )
}

// Files stay in the cache folder. Old receipts are never deleted, so an open share stays valid.
private fun writeShareFile(
    context: Context,
    fileName: String,
    write: (OutputStream) -> Unit
): File {
    val directory = File(context.cacheDir, "bills").apply { mkdirs() }
    val file = File(directory, fileName)
    FileOutputStream(file).use { output -> write(output) }
    return file
}

private suspend fun shareFile(
    context: Context,
    file: File,
    mimeType: String,
    subject: String,
    chooserTitle: String
): Boolean = withContext(Dispatchers.Main) {
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            clipData = ClipData.newRawUri(subject, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }.isSuccess
}

private fun writeBillPdf(blocks: List<BillBlock>, output: OutputStream) {
    val ink = Color.parseColor("#141414")
    val muted = Color.parseColor("#5B5445")
    val cream = Color.parseColor("#FFFAF0")
    val yellow = Color.parseColor("#F8C81B")

    fun paint(size: Float, bold: Boolean, color: Int, medium: Boolean = false): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = when {
                bold -> Typeface.create("sans-serif", Typeface.BOLD)
                medium -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
                else -> Typeface.create("sans-serif", Typeface.NORMAL)
            }
        }

    val brandPaint = paint(12f, true, ink)
    val titlePaint = paint(24f, true, ink)
    val subtitlePaint = paint(12.5f, false, muted, medium = true)
    val sectionPaint = paint(12f, true, ink)
    val rowPaint = paint(13.5f, true, ink)
    val rowBigPaint = paint(16f, true, ink)
    val bigPaint = paint(19f, true, ink)
    val notePaint = paint(11.5f, false, muted, medium = true)
    val paragraphPaint = paint(12.5f, false, ink, medium = true)
    val paragraphBoldPaint = paint(13f, true, ink)
    val footerPaint = paint(9.5f, false, muted, medium = true)

    val pageWidth = 595
    val pageHeight = 842
    val margin = 34f
    val contentLeft = margin
    val contentRight = pageWidth - margin
    val contentWidth = contentRight - contentLeft
    val contentTop = 84f
    val contentBottom = pageHeight - 42f

    val brandRight = blocks.filterIsInstance<BillBlock.Brand>().firstOrNull()?.right
        ?: "TRIP RECEIPT"
    val flow = blocks.filterNot { it is BillBlock.Brand }
    val document = PdfDocument()
    var pageNumber = 0
    var page: PdfDocument.Page? = null
    var canvas: Canvas? = null
    var y = contentTop

    val bandFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = yellow
    }
    val bandBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        color = ink
    }
    val rulePaint = Paint().apply { color = ink }
    val softRulePaint = Paint().apply {
        color = ink
        alpha = 60
    }

    fun drawChrome(c: Canvas, number: Int) {
        c.drawColor(cream)
        val band = RectF(margin, 20f, contentRight, 58f)
        c.drawRoundRect(band, 10f, 10f, bandFill)
        c.drawRoundRect(band, 10f, 10f, bandBorder)
        val baseline = 45f
        c.drawText("SETTLE UP", contentLeft + 12f, baseline, brandPaint)
        c.drawText(brandRight, contentRight - 12f - brandPaint.measureText(brandRight), baseline, brandPaint)
        c.drawRect(contentLeft, pageHeight - 30f, contentRight, pageHeight - 29.2f, softRulePaint)
        c.drawText("Generated by SettleUp", contentLeft, pageHeight - 16f, footerPaint)
        val pageLabel = "Page $number"
        c.drawText(
            pageLabel,
            contentRight - footerPaint.measureText(pageLabel),
            pageHeight - 16f,
            footerPaint
        )
    }

    fun startPage() {
        page?.let { document.finishPage(it) }
        pageNumber += 1
        val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        val started = document.startPage(info)
        drawChrome(started.canvas, pageNumber)
        page = started
        canvas = started.canvas
        y = contentTop
    }

    fun ensure(height: Float) {
        if (y + height > contentBottom) startPage()
    }

    fun drawLines(lines: List<String>, p: Paint, x: Float, gap: Float) {
        val fm = p.fontMetrics
        val lineHeight = fm.descent - fm.ascent
        lines.forEach { line ->
            ensure(lineHeight + gap)
            canvas?.drawText(line, x, y - fm.ascent, p)
            y += lineHeight + gap
        }
    }

    fun drawWrapped(text: String, p: Paint, x: Float, maxWidth: Float, gap: Float = 5f) {
        if (text.isEmpty()) {
            y += 6f
            return
        }
        drawLines(wrapText(text, p, maxWidth), p, x, gap)
    }

    fun drawRow(leftText: String, rightText: String, big: Boolean) {
        val leftPaint = if (big) rowBigPaint else rowPaint
        val rightPaint = if (big) bigPaint else rowPaint
        val rightWidth = rightPaint.measureText(rightText)
        val leftMax = contentWidth - rightWidth - 18f
        val lfm = leftPaint.fontMetrics
        val rfm = rightPaint.fontMetrics
        val lineHeight = maxOf(lfm.descent - lfm.ascent, rfm.descent - rfm.ascent)
        wrapText(leftText, leftPaint, leftMax).forEachIndexed { index, line ->
            ensure(lineHeight + 6f)
            val c = canvas
            if (c != null) {
                c.drawText(line, contentLeft, y - lfm.ascent, leftPaint)
                if (index == 0) {
                    c.drawText(rightText, contentRight - rightWidth, y - rfm.ascent, rightPaint)
                }
            }
            y += lineHeight + 6f
        }
    }

    fun drawRule() {
        ensure(24f)
        canvas?.drawRect(contentLeft, y + 4f, contentRight, y + 5.6f, rulePaint)
        y += 18f
    }

    startPage()
    flow.forEach { block ->
        when (block) {
            is BillBlock.Brand -> Unit
            is BillBlock.Title -> {
                drawWrapped(block.text, titlePaint, contentLeft, contentWidth, gap = 6f)
                y += 2f
            }
            is BillBlock.Subtitle -> drawWrapped(block.text, subtitlePaint, contentLeft, contentWidth, gap = 4f)
            is BillBlock.Section -> {
                ensure(22f)
                y += 6f
                drawWrapped(block.text, sectionPaint, contentLeft, contentWidth, gap = 5f)
            }
            is BillBlock.Row -> drawRow(block.left, block.right, block.big)
            is BillBlock.Note -> drawWrapped(
                block.text,
                notePaint,
                contentLeft + 12f,
                contentWidth - 12f,
                gap = 6f
            )
            BillBlock.Rule -> drawRule()
            is BillBlock.Paragraph -> drawWrapped(
                block.text,
                if (block.bold) paragraphBoldPaint else paragraphPaint,
                contentLeft,
                contentWidth,
                gap = 5f
            )
        }
    }
    page?.let { document.finishPage(it) }
    document.writeTo(output)
    document.close()
}

private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
    val clean = text.trim()
    if (clean.isEmpty()) return listOf("")
    val lines = mutableListOf<String>()
    var current = StringBuilder()
    clean.split(Regex("\\s+")).forEach { word ->
        val candidate = if (current.isEmpty()) word else "$current $word"
        if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
            lines.add(current.toString())
            current = StringBuilder(word)
        } else {
            current = StringBuilder(candidate)
        }
    }
    if (current.isNotEmpty()) lines.add(current.toString())
    return lines
}
