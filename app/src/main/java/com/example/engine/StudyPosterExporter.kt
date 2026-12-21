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
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a real ZXing-powered scannable QR code and printable 760x1040 PNG Study Milestone Poster
 * for Bharat AI Visual Lab (educational upgrade of the QR poster pattern — zero retail/commerce).
 */
object StudyPosterExporter {

    /**
     * Pure JVM-safe QR matrix builder backed by ZXing Core.
     */
    fun buildQrMatrix(content: String, size: Int = 256): Array<BooleanArray> {
        val safeContent = content.trim().ifBlank { "https://github.com/anmolawasthi054-arch/bharat-ai-visual-lab" }
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(safeContent, BarcodeFormat.QR_CODE, size, size, hints)
        return Array(matrix.height) { y ->
            BooleanArray(matrix.width) { x -> matrix.get(x, y) }
        }
    }

    fun renderQrBitmap(content: String, sizePx: Int = 360): Bitmap {
        val bits = buildQrMatrix(content, sizePx)
        val h = bits.size
        val w = if (h > 0) bits[0].size else sizePx
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(w * h)
        val dark = Color.parseColor("#060D1A")
        val light = Color.WHITE
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                pixels[rowOffset + x] = if (bits[y][x]) dark else light
            }
        }
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp
    }

    fun renderStudyPosterBitmap(
        state: GamificationState,
        vaultCount: Int,
        certCount: Int,
        shareUrl: String,
        isHindi: Boolean
    ): Bitmap {
        val w = 760
        val h = 1040
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Deep Royal Navy + Obsidian backdrop
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                Color.parseColor("#060D1A"),
                Color.parseColor("#111B33"),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        // Imperial Saffron-Gold border frame
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#F59E0B")
        }
        c.drawRoundRect(RectF(26f, 26f, w - 26f, h - 26f), 30f, 30f, border)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#10B981")
        }
        c.drawRoundRect(RectF(42f, 42f, w - 42f, h - 42f), 22f, 22f, innerBorder)

        // Header badge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F2D24") }
        c.drawRoundRect(RectF(170f, 68f, w - 170f, 114f), 23f, 23f, badgePaint)
        val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#34D399")
            textSize = 21f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText("NEP 2020 • OFFLINE-FIRST • ${AdminStore.APP_VERSION_TAG}", w / 2f, 99f, badgeText)

        // Title
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FCD34D")
            textSize = 44f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText("BHARAT AI VISUAL LAB", w / 2f, 178f, title)

        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 23f
            textAlign = Paint.Align.CENTER
        }
        c.drawText(
            if (isHindi) "गोल्डन स्टडी माइलस्टोन एवं QR रिवीजन पोस्टर" else "Golden Study Milestone & QR Revision Poster",
            w / 2f, 218f, sub
        )

        // Stats Panel
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#121D34") }
        c.drawRoundRect(RectF(68f, 256f, w - 68f, 456f), 24f, 24f, cardFill)
        c.drawRoundRect(RectF(68f, 256f, w - 68f, 456f), 24f, 24f, border.apply { strokeWidth = 2.5f })

        val rankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        val rankName = if (isHindi) state.rank.titleHi else state.rank.titleEn
        c.drawText("LVL ${state.rank.level} • $rankName", w / 2f, 316f, rankPaint)

        val statsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FCD34D")
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.MONOSPACE
        }
        c.drawText("${state.xp} XP   |   ${state.streakDays}d Streak", w / 2f, 368f, statsPaint)

        val vaultPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#34D399")
            textSize = 22f
            textAlign = Paint.Align.CENTER
        }
        c.drawText(
            if (isHindi) "वॉल्ट नोट्स: $vaultCount   •   प्रमाण-पत्र: $certCount   •   लैब्स: ${state.simsCompleted}"
            else "Vault Notes: $vaultCount   •   Certificates: $certCount   •   Labs: ${state.simsCompleted}",
            w / 2f, 418f, vaultPaint
        )

        // Genuine ZXing Scannable QR Container
        val qrWhiteBox = RectF(w / 2f - 185f, 492f, w / 2f + 185f, 862f)
        val whiteFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        c.drawRoundRect(qrWhiteBox, 26f, 26f, whiteFill)
        c.drawRoundRect(qrWhiteBox, 26f, 26f, border.apply { strokeWidth = 4f })

        val qrPayload = shareUrl.trim().ifBlank { "https://github.com/anmolawasthi054-arch/bharat-ai-visual-lab" }
        val qrBmp = renderQrBitmap(qrPayload, 326)
        c.drawBitmap(qrBmp, w / 2f - 163f, 514f, null)

        // Footer Caption
        val cap = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FCD34D")
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText(
            if (isHindi) "स्कैन करें और अपना 3D साइंस लैब खोलें" else "Scan with any camera to open Bharat AI Visual Lab",
            w / 2f, 912f, cap
        )

        val foot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 19f
            textAlign = Paint.Align.CENTER
        }
        c.drawText("Verified Math Lock • Offline Safe Mode • PCMB", w / 2f, 954f, foot)
        c.drawText(qrPayload.take(46), w / 2f, 984f, foot)

        return bmp
    }

    fun shareStudyPoster(
        context: Context,
        state: GamificationState,
        vaultCount: Int,
        certCount: Int,
        shareUrl: String,
        isHindi: Boolean
    ) {
        val bmp = renderStudyPosterBitmap(state, vaultCount, certCount, shareUrl, isHindi)
        val dir = File(context.cacheDir, "posters").apply { mkdirs() }
        val file = File(dir, "bharat_lab_qr_poster.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                if (isHindi) {
                    "मेरा भारत AI विज़ुअल लैब गोल्डन स्टडी कार्ड (${state.xp} XP, ${state.streakDays} दिन की स्ट्रीक)!\n$shareUrl"
                } else {
                    "My Bharat AI Visual Lab Golden Study Milestone Card (${state.xp} XP, ${state.streakDays}-day streak)!\n$shareUrl"
                }
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(
                sendIntent,
                if (isHindi) "QR स्टडी पोस्टर शेयर करें" else "Share QR Study Poster"
            )
        )
    }
}
