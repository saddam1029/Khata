package com.example.khata.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.model.Sale
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val LINE_HEIGHT = 16f

    data class GeneratedPdf(
        val file: File,
        val uri: Uri
    )

    fun createSalesReport(
        context: Context,
        appName: String,
        sales: List<Sale>
    ): GeneratedPdf {
        val totalSales = sales.sumOf { it.sellingPrice }
        val totalCost = sales.sumOf { it.totalCost }
        val totalReceived = sales.sumOf { it.receivedAmount }
        val totalRemaining = sales.sumOf { it.remainingAmount }
        val totalProfit = sales.sumOf { it.profit }

        val document = PdfDocument()
        val titlePaint = titlePaint()
        val headingPaint = headingPaint()
        val bodyPaint = bodyPaint()
        val smallPaint = smallPaint()

        var pageNumber = 1
        var page = document.startPage(pageInfo(pageNumber))
        var canvas = page.canvas
        var y = MARGIN

        fun newPage() {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(pageInfo(pageNumber))
            canvas = page.canvas
            y = MARGIN
            canvas.drawText("$appName – Sales Report (cont.)", MARGIN, y, headingPaint)
            y += LINE_HEIGHT * 1.5f
            drawSalesTableHeader(canvas, y, smallPaint)
            y += LINE_HEIGHT * 1.4f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_HEIGHT - MARGIN - 24f) {
                canvas.drawText("Page $pageNumber", PAGE_WIDTH - MARGIN - 50f, PAGE_HEIGHT - 18f, smallPaint)
                newPage()
            }
        }

        canvas.drawText("$appName – Sales Report", MARGIN, y, titlePaint)
        y += LINE_HEIGHT * 1.4f
        canvas.drawText("Generated: ${DateFormatUtils.format(System.currentTimeMillis())}", MARGIN, y, smallPaint)
        y += LINE_HEIGHT * 1.8f

        canvas.drawText("Summary", MARGIN, y, headingPaint)
        y += LINE_HEIGHT * 1.3f
        listOf(
            "Total Sales: ${MoneyFormat.rs(totalSales)}",
            "Total Cost: ${MoneyFormat.rs(totalCost)}",
            "Total Received: ${MoneyFormat.rs(totalReceived)}",
            "Total Remaining: ${MoneyFormat.rs(totalRemaining)}",
            "Total Profit: ${MoneyFormat.rs(totalProfit)}",
            "Records: ${sales.size}"
        ).forEach {
            canvas.drawText(it, MARGIN, y, bodyPaint)
            y += LINE_HEIGHT
        }
        y += LINE_HEIGHT

        canvas.drawText("Sale Records", MARGIN, y, headingPaint)
        y += LINE_HEIGHT * 1.3f
        drawSalesTableHeader(canvas, y, smallPaint)
        y += LINE_HEIGHT * 1.4f

        sales.forEach { sale ->
            ensureSpace(LINE_HEIGHT * 2.2f)
            val customer = truncate(sale.customerName, 18)
            val date = DateFormatUtils.format(sale.createdAt)
            canvas.drawText(customer, MARGIN, y, smallPaint)
            canvas.drawText(date, MARGIN + 110f, y, smallPaint)
            canvas.drawText(MoneyFormat.rs(sale.sellingPrice), MARGIN + 210f, y, smallPaint)
            canvas.drawText(MoneyFormat.rs(sale.receivedAmount), MARGIN + 300f, y, smallPaint)
            canvas.drawText(MoneyFormat.rs(sale.remainingAmount), MARGIN + 390f, y, smallPaint)
            canvas.drawText(MoneyFormat.rs(sale.profit), MARGIN + 480f, y, smallPaint)
            y += LINE_HEIGHT
            val detail = truncate(sale.itemsDescription.replace("\n", " "), 70)
            canvas.drawText(detail, MARGIN, y, smallPaint)
            y += LINE_HEIGHT * 1.2f
        }

        canvas.drawText("Page $pageNumber", PAGE_WIDTH - MARGIN - 50f, PAGE_HEIGHT - 18f, smallPaint)
        document.finishPage(page)
        return writeDocument(context, document, "khata_sales_report")
    }

    fun createPurchasesReport(
        context: Context,
        appName: String,
        purchases: List<Purchase>
    ): GeneratedPdf {
        val totalPurchases = purchases.sumOf { it.totalAmount }
        val totalItems = purchases.sumOf { it.itemCount }
        val totalQty = purchases.sumOf { it.totalQuantity }

        val document = PdfDocument()
        val titlePaint = titlePaint()
        val headingPaint = headingPaint()
        val bodyPaint = bodyPaint()
        val smallPaint = smallPaint()

        var pageNumber = 1
        var page = document.startPage(pageInfo(pageNumber))
        var canvas = page.canvas
        var y = MARGIN

        fun newPage() {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(pageInfo(pageNumber))
            canvas = page.canvas
            y = MARGIN
            canvas.drawText("$appName – Purchases Report (cont.)", MARGIN, y, headingPaint)
            y += LINE_HEIGHT * 1.8f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_HEIGHT - MARGIN - 24f) {
                canvas.drawText("Page $pageNumber", PAGE_WIDTH - MARGIN - 50f, PAGE_HEIGHT - 18f, smallPaint)
                newPage()
            }
        }

        canvas.drawText("$appName – Purchases Report", MARGIN, y, titlePaint)
        y += LINE_HEIGHT * 1.4f
        canvas.drawText("Generated: ${DateFormatUtils.format(System.currentTimeMillis())}", MARGIN, y, smallPaint)
        y += LINE_HEIGHT * 1.8f

        canvas.drawText("Summary", MARGIN, y, headingPaint)
        y += LINE_HEIGHT * 1.3f
        listOf(
            "Total Purchases: ${MoneyFormat.rs(totalPurchases)}",
            "Purchase Records: ${purchases.size}",
            "Total Items: $totalItems",
            "Total Quantity: $totalQty"
        ).forEach {
            canvas.drawText(it, MARGIN, y, bodyPaint)
            y += LINE_HEIGHT
        }
        y += LINE_HEIGHT

        purchases.forEach { purchase ->
            ensureSpace(LINE_HEIGHT * (3 + purchase.items.size))
            canvas.drawText(purchase.title, MARGIN, y, headingPaint)
            y += LINE_HEIGHT
            canvas.drawText(
                "Date: ${DateFormatUtils.format(purchase.createdAt)}  |  Total: ${MoneyFormat.rs(purchase.totalAmount)}",
                MARGIN,
                y,
                bodyPaint
            )
            y += LINE_HEIGHT * 1.1f
            purchase.items.forEach { item ->
                ensureSpace(LINE_HEIGHT * 1.2f)
                canvas.drawText(
                    "• ${truncate(item.name, 28)}  |  Qty: ${item.quantity}  |  ${MoneyFormat.rs(item.totalPrice)}",
                    MARGIN + 8f,
                    y,
                    smallPaint
                )
                y += LINE_HEIGHT
            }
            y += LINE_HEIGHT * 0.8f
        }

        canvas.drawText("Page $pageNumber", PAGE_WIDTH - MARGIN - 50f, PAGE_HEIGHT - 18f, smallPaint)
        document.finishPage(page)
        return writeDocument(context, document, "khata_purchases_report")
    }

    private fun drawSalesTableHeader(canvas: Canvas, y: Float, paint: Paint) {
        canvas.drawText("Customer", MARGIN, y, paint)
        canvas.drawText("Date", MARGIN + 110f, y, paint)
        canvas.drawText("Selling", MARGIN + 210f, y, paint)
        canvas.drawText("Received", MARGIN + 300f, y, paint)
        canvas.drawText("Remaining", MARGIN + 390f, y, paint)
        canvas.drawText("Profit", MARGIN + 480f, y, paint)
    }

    private fun writeDocument(context: Context, document: PdfDocument, prefix: String): GeneratedPdf {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return GeneratedPdf(file, uri)
    }

    private fun pageInfo(number: Int) =
        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, number).create()

    private fun titlePaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 18f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private fun headingPaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 13f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private fun bodyPaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        textSize = 11f
    }

    private fun smallPaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 9.5f
    }

    private fun truncate(value: String, max: Int): String =
        if (value.length <= max) value else value.take(max - 1) + "…"
}
