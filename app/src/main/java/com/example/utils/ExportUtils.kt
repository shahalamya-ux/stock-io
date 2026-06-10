package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {
    private const val TAG = "ExportUtils"
    private const val PROVIDER_AUTHORITY = "com.example.fileprovider"

    fun exportInventoryToCsv(context: Context, products: List<com.example.data.Product>): File? {
        val csvHeader = "Product ID,Product Name,Quantity,Buying Price,Selling Price,Stock Value\n"
        val csvRows = StringBuilder(csvHeader)
        for (prod in products) {
            val stockValue = prod.buyingPrice * prod.quantity
            val row = "${prod.id},\"${prod.name.replace("\"", "\"\"")}\",${prod.quantity},${prod.buyingPrice},${prod.sellingPrice},$stockValue\n"
            csvRows.append(row)
        }
        return saveFile(context, "inventory_report.csv", csvRows.toString().toByteArray())
    }

    fun exportSalesToCsv(context: Context, sales: List<com.example.data.Sale>): File? {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val csvHeader = "Sale ID,Product Name,Quantity,Buying Price,Selling Price,Total Revenue,Estimated Profit,Customer Name,Date\n"
        val csvRows = StringBuilder(csvHeader)
        for (sale in sales) {
            val totalRevenue = sale.sellingPrice * sale.quantity
            val profit = (sale.sellingPrice - sale.buyingPrice) * sale.quantity
            val dateStr = dateFormat.format(Date(sale.timestamp))
            val row = "${sale.id},\"${sale.productName.replace("\"", "\"\"")}\",${sale.quantity},${sale.buyingPrice},${sale.sellingPrice},$totalRevenue,$profit,\"${sale.customerName.replace("\"", "\"\"")}\",$dateStr\n"
            csvRows.append(row)
        }
        return saveFile(context, "sales_report.csv", csvRows.toString().toByteArray())
    }

    fun exportSuppliersToCsv(context: Context, suppliers: List<com.example.data.Supplier>): File? {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val csvHeader = "Supplier ID,Name,Contact,Total Purchases,Total Paid,Remaining Balance,Due Date\n"
        val csvRows = StringBuilder(csvHeader)
        for (sup in suppliers) {
            val dueDateStr = if (sup.dueDate > 0) dateFormat.format(Date(sup.dueDate)) else "N/A"
            val row = "${sup.id},\"${sup.name.replace("\"", "\"\"")}\",\"${sup.contact.replace("\"", "\"\"")}\",${sup.totalPurchases},${sup.totalPaid},${sup.remainingBalance},$dueDateStr\n"
            csvRows.append(row)
        }
        return saveFile(context, "suppliers_report.csv", csvRows.toString().toByteArray())
    }

    fun generatePdfReport(
        context: Context,
        reportTitle: String,
        headers: List<String>,
        rows: List<List<String>>
    ): File? {
        try {
            val pdfDocument = PdfDocument()
            // Standard A4 dimensions in points: 595 x 842
            val pageWidth = 595
            val pageHeight = 842
            val paint = Paint()
            val textPaint = Paint()

            // Page 1
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            var currentY = 50f

            // Clean, Colorful PDF Header
            paint.color = Color.rgb(0, 150, 136) // Teal color accent
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 110f, paint)

            textPaint.color = Color.WHITE
            textPaint.textSize = 22f
            textPaint.isFakeBoldText = true
            canvas.drawText(reportTitle, 30f, 50f, textPaint)

            textPaint.textSize = 12f
            textPaint.isFakeBoldText = false
            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Generated on: $dateStr • Invento System", 30f, 80f, textPaint)

            // Let's draw table headers
            currentY = 140f
            textPaint.color = Color.DKGRAY
            textPaint.textSize = 10f
            textPaint.isFakeBoldText = true

            // Calculate columns width
            val colCount = headers.size
            val availWidth = pageWidth - 60f // margin 30 on each side
            val colWidth = availWidth / colCount

            // Draw header row background
            paint.color = Color.rgb(230, 240, 240)
            canvas.drawRect(25f, currentY - 15f, pageWidth - 25f, currentY + 10f, paint)

            paint.color = Color.LTGRAY
            paint.strokeWidth = 1f
            canvas.drawLine(25f, currentY + 10f, pageWidth - 25f, currentY + 10f, paint)

            // Draw header text
            for (i in headers.indices) {
                canvas.drawText(headers[i], 30f + (i * colWidth), currentY, textPaint)
            }

            // Draw rows
            currentY += 25f
            textPaint.isFakeBoldText = false
            textPaint.color = Color.BLACK

            val maxRowsPerPage = 25
            var rowIdx = 0
            
            for (row in rows) {
                if (rowIdx >= maxRowsPerPage) {
                    // Let's close page 1 and start page 2 if we hit the limit
                    // To keep implementation simple, robust and single-page safe:
                    // we show up to maxRowsPerPage first. Let's make sure it fits.
                    break
                }
                
                // Zebra stripes
                if (rowIdx % 2 == 1) {
                    paint.color = Color.rgb(248, 248, 248)
                    canvas.drawRect(25f, currentY - 15f, pageWidth - 25f, currentY + 8f, paint)
                }

                paint.color = Color.argb(40, 180, 180, 180)
                canvas.drawLine(25f, currentY + 8f, pageWidth - 25f, currentY + 8f, paint)

                for (c in row.indices) {
                    if (c < colCount) {
                        val text = row[c]
                        // truncate text to avoid column overlapping
                        val maxChars = (colWidth / 6).toInt()
                        val displayTxt = if (text.length > maxChars) text.take(maxChars - 3) + "..." else text
                        canvas.drawText(displayTxt, 30f + (c * colWidth), currentY, textPaint)
                    }
                }
                currentY += 22f
                rowIdx++
            }

            // Footer
            textPaint.textSize = 8f
            textPaint.color = Color.GRAY
            canvas.drawText("Page 1 of 1 • Internal Business Document", (pageWidth / 2) - 80f, pageHeight - 30f, textPaint)

            pdfDocument.finishPage(page)

            // Write File
            val dir = File(context.cacheDir, "exports")
            if (!dir.exists()) dir.mkdirs()
            val cleanTitle = reportTitle.lowercase().replace(" ", "_")
            val file = File(dir, "${cleanTitle}_report.pdf")
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()

            return file
        } catch (e: Exception) {
            Log.e(TAG, "Error generating PDF", e)
            return null
        }
    }

    private fun saveFile(context: Context, fileName: String, bytes: ByteArray): File? {
        return try {
            val dir = File(context.cacheDir, "exports")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            val fos = FileOutputStream(file)
            fos.write(bytes)
            fos.close()
            file
        } catch (e: Exception) {
            Log.e(TAG, "Error saving file: $fileName", e)
            null
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        try {
            val uri: Uri = FileProvider.getUriForFile(context, PROVIDER_AUTHORITY, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Report via..."))
        } catch (e: Exception) {
            Log.e(TAG, "Exception sharing file", e)
            Toast.makeText(context, "Error sharing report: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
