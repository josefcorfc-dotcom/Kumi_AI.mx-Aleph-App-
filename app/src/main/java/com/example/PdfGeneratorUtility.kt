package com.example

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGeneratorUtility {
    private const val TAG = "PdfGeneratorUtility"

    fun generateTelemetryPdf(
        context: Context,
        title: String,
        contentLines: List<String>,
        pilotDevice: PilotDeviceConfig = PilotDeviceConfig.DEFAULT
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size: 595 x 842 px at 72 DPI
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        val titlePaint = Paint().apply {
            color = Color.rgb(33, 150, 243)
            textSize = 18f
            isFakeBoldText = true
        }

        val subtitlePaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 10f
        }

        val borderPaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        var yPos = 50f
        val leftMargin = 40f
        val rightMargin = 555f

        // Header Title
        canvas.drawText("NEUROBIN AI CENTRAL NETWORK - DIGEST", leftMargin, yPos, titlePaint)
        yPos += 20f

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        canvas.drawText("Generated: ${dateFormat.format(Date())} | Node: MX-SQ-3000", leftMargin, yPos, subtitlePaint)
        yPos += 15f
        canvas.drawText("Operator: José Francisco Cantoriano Leyva (RFC: CALF8712186T5)", leftMargin, yPos, subtitlePaint)
        yPos += 14f
        canvas.drawText(
            "Pilot: ${pilotDevice.brand} ${pilotDevice.model} (${pilotDevice.deviceCode}) | ${pilotDevice.os} API ${pilotDevice.androidApi} | ${pilotDevice.abiExpected}",
            leftMargin,
            yPos,
            subtitlePaint
        )
        yPos += 10f

        canvas.drawLine(leftMargin, yPos, rightMargin, yPos, borderPaint)
        yPos += 25f

        // Document Title
        canvas.drawText(title, leftMargin, yPos, Paint(titlePaint).apply { textSize = 14f; color = Color.BLACK })
        yPos += 25f

        // Content Lines (Top Stories & Telemetry)
        paint.textSize = 11f
        for (line in contentLines) {
            if (yPos > 780f) {
                break
            }
            canvas.drawText("• $line", leftMargin, yPos, paint)
            yPos += 20f
        }

        yPos += 20f
        canvas.drawLine(leftMargin, yPos, rightMargin, yPos, borderPaint)
        yPos += 20f

        val footerPaint = Paint().apply {
            color = Color.GRAY
            textSize = 9f
        }
        canvas.drawText("Recursión de Cantor: ∞(H = 0.9998) - n(ε = 0.9940) = NeuroBin (∞)", leftMargin, yPos, footerPaint)
        yPos += 14f
        canvas.drawText("Storage Bucket: gs://kumi-ghost-alef-g6-000155 | Post-Quantum ML-KEM-1024", leftMargin, yPos, footerPaint)
        yPos += 14f
        canvas.drawText(
            "Variant: ${pilotDevice.apkVariant} | Native: ${pilotDevice.nativeEnabled} | NDK: ${pilotDevice.ndkVersion}",
            leftMargin,
            yPos,
            footerPaint
        )

        pdfDocument.finishPage(page)

        val documentsDir = context.getExternalFilesDirs(Environment.DIRECTORY_DOCUMENTS).firstOrNull() 
            ?: context.filesDir
        val file = File(documentsDir, "NeuroBin_Digest_${System.currentTimeMillis()}.pdf")

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Log.d(TAG, "PDF generated successfully at: ${file.absolutePath}")
        } catch (e: IOException) {
            Log.e(TAG, "Error generating PDF", e)
            pdfDocument.close()
            return null
        }

        pdfDocument.close()
        return file
    }
}
