package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.data.model.ReportCardData
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates a high-resolution (1080x1350) shareable visual PNG report card locally
 * and opens the Android share sheet via FileProvider (zero storage permissions required).
 */
object ReportCardGenerator {

    fun generateAndShare(context: Context, data: ReportCardData): Result<Unit> = runCatching {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#0D111C"), Color.parseColor("#171C2E"), Color.parseColor("#2A1328")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle accent orb top right
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 255, 77, 109)
        }
        canvas.drawCircle(920f, 180f, 260f, orbPaint)

        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            typeface = Typeface.DEFAULT
        }

        // Brand badge
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 255, 77, 109)
        }
        canvas.drawRoundRect(RectF(72f, 76f, 410f, 134f), 999f, 999f, pillPaint)
        whiteBold.textSize = 30f
        canvas.drawText("TakipAnaliz v3.0", 112f, 115f, whiteBold)

        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("tr-TR")).format(Date())
        mutedText.textSize = 28f
        canvas.drawText(dateStr, 810f, 114f, mutedText)

        // Title & Profile
        whiteBold.textSize = 68f
        canvas.drawText("Aylık Özet Rapor", 72f, 250f, whiteBold)
        mutedText.textSize = 36f
        canvas.drawText("${data.profileName} · @${data.handle}", 72f, 308f, mutedText)

        // 2x2 KPI Cards
        drawMetricCard(canvas, RectF(72f, 380f, 518f, 650f), "30 Gün Beğeni", data.likes30Days.toString(), Color.parseColor("#FF4D6D"))
        drawMetricCard(canvas, RectF(562f, 380f, 1008f, 650f), "30 Gün Takip", data.follows30Days.toString(), Color.parseColor("#34D399"))
        drawMetricCard(canvas, RectF(72f, 692f, 518f, 962f), "Aktif Seri", "${data.streakDays} gün", Color.parseColor("#60A5FA"))
        drawMetricCard(canvas, RectF(562f, 692f, 1008f, 962f), "Takip Etmeyen", data.latestUnfollowers.toString(), Color.parseColor("#F59E0B"))

        // Safety & Peak Hour Bar
        val barRect = RectF(72f, 1010f, 1008f, 1175f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(35, 255, 255, 255)
        }
        canvas.drawRoundRect(barRect, 34f, 34f, cardPaint)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(65, 255, 255, 255)
        }
        canvas.drawRoundRect(barRect, 34f, 34f, borderPaint)

        whiteBold.textSize = 36f
        canvas.drawText("Hesap Güvenlik Skoru: ${data.safetyScore} / 100", 112f, 1082f, whiteBold)
        val peakText = if (data.peakHour != null) {
            "Zirve Aktivite Saati: ${String.format(Locale.US, "%02d:00", data.peakHour)}"
        } else {
            "Zirve Aktivite Saati: Veri bekleniyor"
        }
        mutedText.textSize = 32f
        canvas.drawText(peakText, 112f, 1134f, mutedText)

        // Footer
        mutedText.textSize = 28f
        canvas.drawText("TakipAnaliz · Reklamsız · Şifre Saklamayan Yerel Analiz", 72f, 1275f, mutedText)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "takipanaliz_rapor_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "TakipAnaliz Aylık Özet Raporu")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Görsel Rapor Kartını Paylaş"))
    }

    private fun drawMetricCard(canvas: Canvas, rect: RectF, label: String, value: String, accent: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(38, 255, 255, 255)
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(60, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, 34f, 34f, fill)
        canvas.drawRoundRect(rect, 34f, 34f, stroke)

        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 84f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 32f
        }
        canvas.drawText(value, rect.left + 38f, rect.top + 135f, valPaint)
        canvas.drawText(label, rect.left + 38f, rect.top + 205f, lblPaint)
    }
}
