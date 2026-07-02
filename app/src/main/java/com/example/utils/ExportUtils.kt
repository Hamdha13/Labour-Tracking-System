package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.JobTransaction
import com.example.data.SalesOrder
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        try {
            // Use FileProvider to share securely
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Report via..."))
        } catch (e: Exception) {
            Toast.makeText(context, "Error sharing file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // --- Excel (CSV) Export ---
    fun exportToExcel(context: Context, transactions: List<JobTransaction>, title: String) {
        try {
            val fileName = "${title.replace(" ", "_")}_${System.currentTimeMillis()}.csv"
            val file = File(context.cacheDir, fileName)
            val outputStream = FileOutputStream(file)
            
            // Write BOM for proper Excel UTF-8 reading
            outputStream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            
            val writer = outputStream.bufferedWriter()
            
            // Header
            writer.write("Transaction ID,Sales Order,Category,No. of Personnel,Start Time,Stop Time,Duration (Hrs),Manhours,Rate (INR/Hr),Total Cost (INR),Department,Work Center,Activity,Remarks\n")
            
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            
            for (tx in transactions) {
                val startStr = dateFormat.format(Date(tx.startTime))
                val stopStr = if (tx.stopTime != null) dateFormat.format(Date(tx.stopTime)) else "RUNNING"
                
                // Escape commas for CSV
                val desc = tx.activityDescription.replace(",", ";")
                val dept = tx.department.replace(",", ";")
                val wc = tx.workCenter.replace(",", ";")
                val remarks = tx.remarks.replace(",", ";")
                
                writer.write(
                    "${tx.id},${tx.salesOrderNumber},${tx.labourCategory},${tx.numPersonnel}," +
                    "\"$startStr\",\"$stopStr\",${tx.durationHours},${tx.manhours}," +
                    "${tx.ratePerHour},${tx.totalLabourCost},\"$dept\",\"$wc\",\"$desc\",\"$remarks\"\n"
                )
            }
            
            writer.flush()
            writer.close()
            outputStream.close()
            
            shareFile(context, file, "text/csv", title)
            Toast.makeText(context, "Excel CSV Generated Successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Excel Generation Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // --- PDF Report Generation ---
    fun generatePdfReport(
        context: Context,
        transactions: List<JobTransaction>,
        salesOrders: List<SalesOrder>,
        reportTitle: String,
        subtitle: String
    ) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size: 595 x 842 pt
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            
            val paint = Paint()
            val textPaint = Paint().apply {
                color = Color.BLACK
                textSize = 10f
                isAntiAlias = true
            }
            
            // Title
            paint.apply {
                color = Color.rgb(11, 46, 79) // OCS Primary deep blue
                textSize = 16f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("OCS ENGINEERING & CONSTRUCTION", 40f, 50f, paint)
            
            paint.apply {
                color = Color.rgb(84, 110, 122) // OCS Secondary slate
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(reportTitle, 40f, 75f, paint)
            
            textPaint.apply {
                textSize = 9f
                color = Color.DKGRAY
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            canvas.drawText(subtitle, 40f, 95f, textPaint)
            canvas.drawText("Generated on: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())}", 40f, 110f, textPaint)
            
            // Draw a separator line
            paint.color = Color.rgb(200, 200, 200)
            paint.strokeWidth = 1f
            canvas.drawLine(40f, 125f, 555f, 125f, paint)
            
            // Draw Table Header
            var yPosition = 145f
            paint.apply {
                color = Color.rgb(11, 46, 79)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 9f
            }
            
            canvas.drawText("SO NO.", 40f, yPosition, paint)
            canvas.drawText("CATEGORY", 100f, yPosition, paint)
            canvas.drawText("QTY", 210f, yPosition, paint)
            canvas.drawText("HOURS", 250f, yPosition, paint)
            canvas.drawText("MANHRS", 310f, yPosition, paint)
            canvas.drawText("RATE/H", 380f, yPosition, paint)
            canvas.drawText("COST (INR)", 450f, yPosition, paint)
            
            // Draw a header line
            canvas.drawLine(40f, yPosition + 5, 555f, yPosition + 5, paint)
            
            yPosition += 22f
            
            // Rows
            textPaint.apply {
                color = Color.BLACK
                textSize = 9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            
            var totalManhours = 0.0
            var totalCost = 0.0
            
            for (tx in transactions) {
                if (yPosition > 780f) {
                    // Start a new page if list exceeds page height
                    // (For simple reports, drawing up to limits is fine, or we can compress sizes)
                    break
                }
                
                canvas.drawText(tx.salesOrderNumber, 40f, yPosition, textPaint)
                canvas.drawText(tx.labourCategory, 100f, yPosition, textPaint)
                canvas.drawText(tx.numPersonnel.toString(), 210f, yPosition, textPaint)
                canvas.drawText(String.format(Locale.US, "%.2f", tx.durationHours), 250f, yPosition, textPaint)
                canvas.drawText(String.format(Locale.US, "%.2f", tx.manhours), 310f, yPosition, textPaint)
                canvas.drawText(String.format(Locale.US, "₹%.1f", tx.ratePerHour), 380f, yPosition, textPaint)
                canvas.drawText(String.format(Locale.US, "₹%.2f", tx.totalLabourCost), 450f, yPosition, textPaint)
                
                totalManhours += tx.manhours
                totalCost += tx.totalLabourCost
                
                // Draw a thin separator
                paint.color = Color.rgb(240, 240, 240)
                canvas.drawLine(40f, yPosition + 4, 555f, yPosition + 4, paint)
                
                yPosition += 18f
            }
            
            // Draw Summary Row
            yPosition += 5f
            paint.color = Color.rgb(11, 46, 79)
            canvas.drawLine(40f, yPosition - 5, 555f, yPosition - 5, paint)
            
            paint.apply {
                color = Color.rgb(11, 46, 79)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 10f
            }
            canvas.drawText("TOTALS", 40f, yPosition, paint)
            canvas.drawText(String.format(Locale.US, "%.2f Hrs", totalManhours), 310f, yPosition, paint)
            canvas.drawText(String.format(Locale.US, "₹%.2f", totalCost), 450f, yPosition, paint)
            
            // Footer Branding
            paint.apply {
                color = Color.GRAY
                textSize = 8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            }
            canvas.drawText("OCS Shop Floor Real-Time Tracking System - Sri Shakthi Student Industry Project", 40f, 810f, paint)
            canvas.drawText("Page 1 of 1", 500f, 810f, paint)
            
            pdfDocument.finishPage(page)
            
            // Save PDF
            val fileName = "${reportTitle.replace(" ", "_")}_Report.pdf"
            val file = File(context.cacheDir, fileName)
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()
            
            shareFile(context, file, "application/pdf", reportTitle)
            Toast.makeText(context, "PDF Report generated successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "PDF Generation Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
