package com.example.engine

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
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MasteryCertificate(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val ncertRef: String,
    val score: Int,
    val total: Int,
    val dateLabel: String,
    val source: String // "Gemini AI Viva" or "Offline Viva"
)

class CertificateManager(context: Context) {
    private val prefs = context.getSharedPreferences("vigyan_certificates", Context.MODE_PRIVATE)

    fun loadAll(): List<MasteryCertificate> {
        val raw = prefs.getString("items_json", "[]") ?: "[]"
        val out = mutableListOf<MasteryCertificate>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                out.add(
                    MasteryCertificate(
                        id = obj.getString("id"),
                        titleEn = obj.getString("titleEn"),
                        titleHi = obj.getString("titleHi"),
                        ncertRef = obj.getString("ncertRef"),
                        score = obj.getInt("score"),
                        total = obj.getInt("total"),
                        dateLabel = obj.getString("dateLabel"),
                        source = obj.optString("source", "Vigyan 3D Viva")
                    )
                )
            }
        }
        return out
    }

    fun saveCertificate(
        titleEn: String,
        titleHi: String,
        ncertRef: String,
        score: Int,
        total: Int,
        source: String
    ): MasteryCertificate {
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val cert = MasteryCertificate(
            id = "V3D-${System.currentTimeMillis() % 1000000}",
            titleEn = titleEn,
            titleHi = titleHi,
            ncertRef = ncertRef,
            score = score,
            total = total,
            dateLabel = dateStr,
            source = source
        )
        val updated = listOf(cert) + loadAll().take(24)
        val arr = JSONArray()
        updated.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("titleEn", it.titleEn)
                    .put("titleHi", it.titleHi)
                    .put("ncertRef", it.ncertRef)
                    .put("score", it.score)
                    .put("total", it.total)
                    .put("dateLabel", it.dateLabel)
                    .put("source", it.source)
            )
        }
        prefs.edit().putString("items_json", arr.toString()).apply()
        return cert
    }

    fun deleteCertificate(id: String): List<MasteryCertificate> {
        val remaining = loadAll().filterNot { it.id == id }
        val arr = JSONArray()
        remaining.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("titleEn", it.titleEn)
                    .put("titleHi", it.titleHi)
                    .put("ncertRef", it.ncertRef)
                    .put("score", it.score)
                    .put("total", it.total)
                    .put("dateLabel", it.dateLabel)
                    .put("source", it.source)
            )
        }
        prefs.edit().putString("items_json", arr.toString()).apply()
        return remaining
    }

    companion object {
        fun shareCertificatePng(context: Context, cert: MasteryCertificate, isHindi: Boolean) {
            val w = 1080
            val h = 680
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    Color.parseColor("#090A0F"),
                    Color.parseColor("#181C2E"),
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), 44f, 44f, bgPaint)

            // Double Obsidian & Gold border
            val goldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 8f
                color = Color.parseColor("#F59E0B")
            }
            c.drawRoundRect(RectF(22f, 22f, w - 22f, h - 22f), 36f, 36f, goldStroke)
            goldStroke.strokeWidth = 2.5f
            goldStroke.color = Color.parseColor("#FCD34D")
            c.drawRoundRect(RectF(40f, 40f, w - 40f, h - 40f), 28f, 28f, goldStroke)

            val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FCD34D")
                textSize = 30f
                typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText("VIGYAN 3D  •  NEP 2020 EXPERIENTIAL LAB", 76f, 108f, tagPaint)

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F8FAFC")
                textSize = 48f
                typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText(
                if (isHindi) "सत्यापित 3D प्रैक्टिकल मास्टरी प्रमाण-पत्र" else "Verified 3D Practical Mastery Certificate",
                76f, 184f, headerPaint
            )

            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F59E0B")
                strokeWidth = 3f
            }
            c.drawLine(76f, 212f, w - 76f, 212f, linePaint)

            val expPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#38BDF8")
                textSize = 54f
                typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText(if (isHindi) cert.titleHi else cert.titleEn, 76f, 304f, expPaint)

            val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 30f
            }
            c.drawText("NCERT Verified: ${cert.ncertRef}", 76f, 360f, refPaint)

            // Score Seal Pill
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#064E3B") }
            c.drawRoundRect(RectF(76f, 412f, 490f, 520f), 26f, 26f, pillPaint)
            val mintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#34D399")
                textSize = 44f
                typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText("VIVA SCORE: ${cert.score} / ${cert.total}", 112f, 482f, mintPaint)

            // Gold Circular Verified Seal on right
            val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") }
            c.drawCircle(w - 175f, 466f, 78f, sealPaint)
            val innerSeal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#090A0F") }
            c.drawCircle(w - 175f, 466f, 66f, innerSeal)
            val sealText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FCD34D")
                textSize = 24f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText("VERIFIED", w - 175f, 460f, sealText)
            c.drawText("3D VIVA", w - 175f, 492f, sealText)

            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                textSize = 26f
            }
            c.drawText("Cert ID: ${cert.id}  •  ${cert.dateLabel}  •  ${cert.source}", 76f, 594f, metaPaint)

            val dir = File(context.cacheDir, "badges").apply { mkdirs() }
            val file = File(dir, "vigyan3d_cert_${cert.id}.png")
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    if (isHindi) "मैंने Vigyan 3D पर '${cert.titleHi}' में ${cert.score}/${cert.total} स्कोर के साथ 3D प्रैक्टिकल मास्टरी प्रमाण-पत्र अर्जित किया!"
                    else "I earned a Verified 3D Practical Mastery Certificate in '${cert.titleEn}' (${cert.score}/${cert.total}) on Vigyan 3D!"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, if (isHindi) "प्रमाण-पत्र शेयर करें" else "Share Mastery Certificate"))
        }
    }
}
