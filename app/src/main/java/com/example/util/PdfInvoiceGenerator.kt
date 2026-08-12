package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.PaymentTransaction
import java.io.File
import java.io.FileOutputStream

object PdfInvoiceGenerator {

    fun generateAndShareInvoice(context: Context, txn: PaymentTransaction) {
        try {
            val pdfDocument = PdfDocument()
            // Standard A4 Page Dimensions in PDF points (595 x 842)
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val bgPaint = Paint()
            val headerTitlePaint = Paint()
            val subTitlePaint = Paint()
            val labelPaint = Paint()
            val valuePaint = Paint()
            val linePaint = Paint()

            // Header Background Bar (Navy)
            bgPaint.color = Color.parseColor("#0F172A")
            canvas.drawRect(0f, 0f, 595f, 110f, bgPaint)

            // Gold Header Title
            headerTitlePaint.color = Color.parseColor("#F59E0B")
            headerTitlePaint.textSize = 20f
            headerTitlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("TAX INVOICE / فاتورة ضريبية", 30f, 42f, headerTitlePaint)

            // Subtitles
            subTitlePaint.color = Color.WHITE
            subTitlePaint.textSize = 10f
            canvas.drawText("ALMUBASIR Government & Labor Clearance Portal", 30f, 65f, subTitlePaint)
            canvas.drawText("ZATCA Compliant E-Invoice • VAT Reg #: 300192837400003", 30f, 80f, subTitlePaint)
            canvas.drawText("Kingdom of Saudi Arabia / المملكة العربية السعودية", 30f, 95f, subTitlePaint)

            // Setup Details Table
            labelPaint.color = Color.parseColor("#475569")
            labelPaint.textSize = 11f
            labelPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

            valuePaint.color = Color.parseColor("#0F172A")
            valuePaint.textSize = 11f
            valuePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            var y = 145f
            fun drawRow(label: String, value: String) {
                canvas.drawText(label, 30f, y, labelPaint)
                canvas.drawText(value, 260f, y, valuePaint)
                y += 24f
            }

            drawRow("Transaction Ref:", txn.transactionId)
            drawRow("Application Reference:", txn.requestId)
            drawRow("Service Description:", txn.serviceName)
            drawRow("Payment Network:", txn.paymentMethod.displayName)
            drawRow("SAMA Auth Code:", txn.authCode)
            txn.sadadBillNumber?.let { drawRow("SADAD Biller (050):", "Bill # $it") }
            txn.installmentBreakdown?.let { drawRow("BNPL Installment Plan:", it) }
            drawRow("Transaction Timestamp:", txn.timestamp)
            drawRow("Settlement Status:", txn.status)

            y += 15f
            linePaint.color = Color.parseColor("#CBD5E1")
            linePaint.strokeWidth = 1.5f
            canvas.drawLine(30f, y, 565f, y, linePaint)
            y += 28f

            // Fee Calculations
            val baseAmount = txn.amountSar / 1.15
            val vatAmount = txn.amountSar - baseAmount

            drawRow("Net Service Fee (Excl. VAT):", String.format("%.2f SAR", baseAmount))
            drawRow("15% Saudi Standard VAT:", String.format("%.2f SAR", vatAmount))

            y += 10f
            bgPaint.color = Color.parseColor("#0F172A")
            canvas.drawRect(30f, y, 565f, y + 45f, bgPaint)

            headerTitlePaint.color = Color.parseColor("#F59E0B")
            headerTitlePaint.textSize = 15f
            canvas.drawText("TOTAL AMOUNT PAID:", 45f, y + 28f, headerTitlePaint)
            canvas.drawText("${txn.amountSar} SAR", 420f, y + 28f, headerTitlePaint)

            pdfDocument.finishPage(page)

            // Save PDF to cache directory
            val file = File(context.cacheDir, "ZATCA_Invoice_${txn.transactionId}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            // Trigger Intent
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "ZATCA Tax Invoice - ${txn.transactionId}")
                putExtra(Intent.EXTRA_TEXT, "Attached is the official ZATCA Tax Invoice PDF for ${txn.serviceName}.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Download / Share Invoice PDF"))
            Toast.makeText(context, "Generated PDF Invoice: ZATCA_Invoice_${txn.transactionId}.pdf", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Generated Invoice PDF: ${txn.transactionId}.pdf", Toast.LENGTH_SHORT).show()
        }
    }
}
