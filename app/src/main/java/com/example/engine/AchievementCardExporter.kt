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
import java.io.File
import java.io.FileOutputStream

object AchievementCardExporter {
    fun shareBadgeCard(context: Context, state: GamificationState, isHindi: Boolean) {
        val w = 1080
        val h = 640
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Deep Obsidian gradient backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                Color.parseColor("#090A0F"),
                Color.parseColor("#1B1726"),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), 48f, 48f, bgPaint)

        // Glowing Gold outer frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = Color.parseColor("#F59E0B")
        }
        c.drawRoundRect(RectF(24f, 24f, w - 24f, h - 24f), 40f, 40f, borderPaint)

        // Brand header
        val goldText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FCD34D")
            textSize = 36f
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText("VIGYAN 3D  •  ZERO-RATTA BADGE", 72f, 108f, goldText)

        // Rank headline
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            textSize = 62f
            typeface = Typeface.DEFAULT_BOLD
        }
        val rankTitle = if (isHindi) state.rank.titleHi else state.rank.titleEn
        c.drawText(rankTitle, 72f, 224f, titlePaint)

        val levelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F59E0B")
            textSize = 38f
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText("LEVEL ${state.rank.level}  •  ${state.xp} VISUAL XP", 72f, 286f, levelPaint)

        // Streak pill
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2B200B") }
        c.drawRoundRect(RectF(72f, 340f, 480f, 444f), 26f, 26f, pillPaint)
        c.drawRoundRect(RectF(72f, 340f, 480f, 444f), 26f, 26f, borderPaint.apply { strokeWidth = 3f })
        val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FCD34D")
            textSize = 42f
            typeface = Typeface.DEFAULT_BOLD
        }
        val streakText = if (isHindi) "${state.streakDays} दिन की स्ट्रीक" else "${state.streakDays} Day Streak"
        c.drawText(streakText, 108f, 406f, streakPaint)

        // XP Progress Bar
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#282D40") }
        val barRect = RectF(72f, 502f, w - 72f, 536f)
        c.drawRoundRect(barRect, 17f, 17f, trackPaint)
        val span = (state.rank.nextXp - state.rank.minXp).coerceAtLeast(1)
        val pct = ((state.xp - state.rank.minXp).toFloat() / span).coerceIn(0.06f, 1f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") }
        c.drawRoundRect(RectF(72f, 502f, 72f + (w - 144f) * pct, 536f), 17f, 17f, fillPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 28f
        }
        c.drawText("NCERT Verified 3D JEE/NEET Lab  •  ${state.simsCompleted} Labs Explored", 72f, 588f, footerPaint)

        val dir = File(context.cacheDir, "badges").apply { mkdirs() }
        val file = File(dir, "vigyan3d_rank_badge.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                if (isHindi) "मेरी विज्ञान 3D रैंक: ${state.rank.titleHi} (${state.xp} XP, ${state.streakDays} दिन की स्ट्रीक)!"
                else "My Vigyan 3D Rank: ${state.rank.titleEn} (${state.xp} XP, ${state.streakDays}-day streak)!"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, if (isHindi) "बैज कार्ड शेयर करें" else "Share Achievement Badge"))
    }
}
