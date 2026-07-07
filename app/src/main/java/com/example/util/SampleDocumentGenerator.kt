package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object SampleDocumentGenerator {

    fun generateSampleDocument(context: Context, docType: String): Uri? {
        val width = 800
        val height = 500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Background
        val bgPaint = Paint().apply {
            color = when (docType) {
                "AADHAAR" -> Color.parseColor("#F4FBF4") // Light green tint
                "PAN" -> Color.parseColor("#EBF5FB") // Light blue tint
                "ELECTRICITY_BILL" -> Color.parseColor("#FEF9E7") // Light yellow tint
                else -> Color.parseColor("#FDEDEC") // Light reddish/invalid tint
            }
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Border
        val borderColor = when (docType) {
            "AADHAAR" -> Color.parseColor("#27AE60") // Green
            "PAN" -> Color.parseColor("#2980B9") // Blue
            "ELECTRICITY_BILL" -> Color.parseColor("#F39C12") // Orange
            else -> Color.parseColor("#E74C3C") // Red for invalid
        }
        
        val borderPaint = Paint().apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = 16f
        }
        canvas.drawRect(8f, 8f, width - 8f, height - 8f, borderPaint)

        // Header Background
        val headerPaint = Paint().apply {
            color = borderColor
            style = Paint.Style.FILL
        }
        canvas.drawRect(16f, 16f, width - 16f, 100f, headerPaint)

        // Header Text
        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 26f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val headerText = when (docType) {
            "AADHAAR" -> "GOVERNMENT OF INDIA - UNIQUE IDENTIFICATION AUTHORITY"
            "PAN" -> "INCOME TAX DEPARTMENT - GOVT. OF INDIA"
            "ELECTRICITY_BILL" -> "STATE POWER DISTRIBUTION CORP LTD"
            else -> "SIMULATED INVALID DOCUMENT SAMPLE"
        }
        canvas.drawText(headerText, 30f, 65f, headerTextPaint)

        // Text Paints
        val labelPaint = Paint().apply {
            color = Color.parseColor("#566573")
            textSize = 18f
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = Color.parseColor("#1C2833")
            textSize = 24f
            isFakeBoldText = true
            isAntiAlias = true
        }

        when (docType) {
            "AADHAAR" -> {
                // Photo Area
                val photoPaint = Paint().apply {
                    color = Color.parseColor("#BDC3C7")
                    style = Paint.Style.FILL
                }
                canvas.drawRect(40f, 140f, 200f, 340f, photoPaint)
                canvas.drawText("PHOTO", 80f, 240f, labelPaint)

                // Details
                canvas.drawText("Name / नाम", 230f, 150f, labelPaint)
                canvas.drawText("Rajesh Kumar Sharma", 230f, 185f, textPaint)
                
                canvas.drawText("DOB / जन्म तिथि", 230f, 235f, labelPaint)
                canvas.drawText("15/08/1989", 230f, 270f, textPaint)

                canvas.drawText("Gender / लिंग", 230f, 320f, labelPaint)
                canvas.drawText("MALE / पुरुष", 230f, 355f, textPaint)

                // Aadhaar ID
                val idPaint = Paint().apply {
                    color = Color.parseColor("#78281F")
                    textSize = 42f
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                canvas.drawText("5429 8104 3912", 210f, 440f, idPaint)
            }
            "PAN" -> {
                // Photo
                val photoPaint = Paint().apply {
                    color = Color.parseColor("#BDC3C7")
                    style = Paint.Style.FILL
                }
                canvas.drawRect(40f, 140f, 180f, 310f, photoPaint)
                
                // Signature card
                val sigPaint = Paint().apply {
                    color = Color.WHITE
                    style = Paint.Style.FILL
                }
                canvas.drawRect(40f, 330f, 180f, 390f, sigPaint)
                canvas.drawText("Signature", 70f, 365f, labelPaint)

                // Details
                canvas.drawText("Name / नाम", 210f, 150f, labelPaint)
                canvas.drawText("PRIYA SEN", 210f, 185f, textPaint)

                canvas.drawText("Father's Name / पिता का नाम", 210f, 235f, labelPaint)
                canvas.drawText("ALOK SEN", 210f, 270f, textPaint)

                canvas.drawText("Date of Birth / जन्म तिथि", 210f, 320f, labelPaint)
                canvas.drawText("22/11/1993", 210f, 355f, textPaint)

                // PAN Number
                val panPaint = Paint().apply {
                    color = Color.parseColor("#1B4F72")
                    textSize = 40f
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                canvas.drawText("Permanent Account Number (PAN)", 210f, 415f, labelPaint)
                canvas.drawText("BPKPS8472M", 210f, 455f, panPaint)
            }
            "ELECTRICITY_BILL" -> {
                // Bill items
                canvas.drawText("Account Holder Name / उपभोक्ता:", 40f, 150f, labelPaint)
                canvas.drawText("VIKRAM JETHALAL GADA", 40f, 185f, textPaint)

                canvas.drawText("Consumer Number / सीए संख्या:", 40f, 235f, labelPaint)
                canvas.drawText("948271038", 40f, 270f, textPaint)

                canvas.drawText("Due Date / भुगतान नियत तिथि:", 40f, 320f, labelPaint)
                canvas.drawText("2026-07-28", 40f, 355f, textPaint)

                // Total Bill
                val billAmtPaint = Paint().apply {
                    color = Color.parseColor("#7E5109")
                    textSize = 48f
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                canvas.drawText("TOTAL AMOUNT DUE:", 40f, 420f, labelPaint)
                canvas.drawText("₹1240.50", 40f, 465f, billAmtPaint)

                // Seal
                val sealPaint = Paint().apply {
                    color = borderColor
                    style = Paint.Style.STROKE
                    strokeWidth = 4f
                }
                canvas.drawCircle(640f, 270f, 75f, sealPaint)
                val sealTextPaint = Paint().apply {
                    color = borderColor
                    textSize = 18f
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                canvas.drawText("SPDCL", 610f, 255f, sealTextPaint)
                canvas.drawText("COLLECT", 600f, 280f, sealTextPaint)
                canvas.drawText("SEAL", 618f, 305f, sealTextPaint)
            }
            else -> {
                // Programmatic bad doc
                val badPaint = Paint().apply {
                    color = Color.parseColor("#C0392B")
                    textSize = 30f
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                canvas.drawText("ILLEGIBLE CARD DOCUMENT", 100f, 200f, badPaint)
                
                val subTextPaint = Paint().apply {
                    color = Color.parseColor("#7F8C8D")
                    textSize = 22f
                    isAntiAlias = true
                }
                canvas.drawText("This image is heavily blurred and out of focus.", 100f, 250f, subTextPaint)
                canvas.drawText("It simulates a quality check failure.", 100f, 290f, subTextPaint)
            }
        }

        // Save to cache dir
        return try {
            val file = File(context.cacheDir, "sample_${docType}_${UUID.randomUUID()}.jpg")
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.flush()
            outputStream.close()
            Uri.fromFile(file)
        } catch (e: Exception) {
            null
        }
    }
}
