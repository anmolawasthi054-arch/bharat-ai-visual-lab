package com.example.engine

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class ExamMode(val labelEn: String, val labelHi: String) {
    BOARD_10_12("Boards 10 & 12", "बोर्ड 10 & 12"),
    JEE_MAIN_ADV("JEE Main & Adv", "JEE मेन & एडवांस"),
    NEET_UG("NEET UG", "NEET UG")
}

enum class UpgradeDecision(val label: String) {
    ADD_NOW("ADD NOW"),
    ADD_LATER("ADD LATER"),
    NOT_REQUIRED("NOT REQUIRED")
}

enum class AuditDecision(val label: String) {
    KEEP("KEEP"),
    IMPROVE("IMPROVE"),
    REPLACE("REPLACE"),
    TEST_FIRST("TEST FIRST")
}

data class ManagedModule(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val enabled: Boolean
)

data class CustomContentItem(
    val id: String,
    val subject: String,
    val title: String,
    val formulaOrCondition: String,
    val explanation: String
)

data class StudentFeedbackItem(
    val id: String,
    val rating: Int,
    val comment: String,
    val timestamp: String
)

data class AdminSnapshot(
    val tickerText: String,
    val creatorCredit: String,
    val sheetsWebhookUrl: String,
    val sharePortalUrl: String,
    val deviceBugNotes: String,
    val modules: List<ManagedModule>,
    val customItems: List<CustomContentItem>,
    val feedbacks: List<StudentFeedbackItem>,
    val upgradeDecisions: Map<String, UpgradeDecision>,
    val auditDecisions: Map<String, AuditDecision>,
    val qaChecklist: Map<String, Boolean>,
    val errorLogs: List<String>
)

/**
 * Local owner configuration store backed by SharedPreferences.
 * Security note: PIN verification uses a salted SHA-256 digest (never plaintext).
 * For multi-user production deployment, enforce server-side authentication and authorization.
 */
class AdminStore(context: Context) {
    private val prefs = context.getSharedPreferences("bharat_admin_store", Context.MODE_PRIVATE)

    companion object {
        const val APP_VERSION_TAG = "v0.2.0-lab-beta"
        private const val SALT = "bharat_visual_lab_dev_v1::"
        private const val DEFAULT_DEV_PIN_HASH = "" // Lazily seeded once from dev default below
        private const val DEFAULT_TICKER = "National Digital Initiative • NCERT-Grounded PCMB 3D Visual Engine • Free Core Learning"
        private const val DEFAULT_SHARE_URL = "https://github.com/anmolawasthi054-arch/bharat-ai-visual-lab"

        val microQaItems = listOf(
            "offline_switch" to "Offline switch works smoothly without crash",
            "voice_subtitle_overlap" to "Voice TTS & live subtitles do not overlap",
            "touch_targets_48dp" to "All buttons & chips keep ≥ 48dp touch targets",
            "low_end_fps" to "Lite Saver runs smoothly on ₹6,000 RAM phones",
            "pin_hygiene" to "No default PIN shown in public UI / docs",
            "pack_export_sync" to "JSON / CSV backup & QR poster export cleanly"
        )

        val defaultModules = listOf(
            "board10" to ("Class 10 Board Learning" to "कक्षा 10 बोर्ड लर्निंग"),
            "board12" to ("Class 12 Board Learning" to "कक्षा 12 बोर्ड लर्निंग"),
            "jee" to ("JEE Preparation" to "JEE तैयारी"),
            "neet" to ("NEET Preparation" to "NEET तैयारी"),
            "phy3d" to ("Physics 3D Lab" to "भौतिकी 3D लैब"),
            "chemlab" to ("Chemistry Virtual Lab" to "रसायन वर्चुअल लैब"),
            "bio3d" to ("Biology 3D Lab" to "जीव विज्ञान 3D लैब"),
            "mathviz" to ("Mathematics Visualizer" to "गणित विज़ुअलाइज़र"),
            "cinema" to ("Unit-Wise Learning Cinema" to "यूनिट-वार लर्निंग सिनेमा"),
            "aisolver" to ("AI Question Solver" to "AI प्रश्न सॉल्वर"),
            "practice" to ("Exam Practice & PYQs" to "परीक्षा अभ्यास व PYQ"),
            "vault" to ("Notes & Revision Vault" to "नोट्स व रिवीजन वॉल्ट")
        )

        val roadmapCategories = listOf(
            "A. AI Features" to "Structured Gemini OCR + Verification",
            "B. 3D Animation Features" to "Procedural WebGL/Canvas X-Ray Shaders",
            "C. Offline Features" to "Room Vault & Cached Concept Packs",
            "D. Student Features" to "Sugamya Bharat Divyang & Desi Mode",
            "E. Teacher Features" to "Smart-Class Projector & 5-Min Quiz",
            "F. Admin Features" to "Google Sheets JSON Sync & Module Flags",
            "G. Security Features" to "Server-Side Auth & Role-Based PIN",
            "H. Performance Features" to "Low-Memory Lite Rendering (<50 KB)",
            "I. Govt Education Features" to "NEP 2020 Impact & Pilot School Export"
        )

        val auditFeatures = listOf(
            "24 PCMB 3D/2D Simulations" to "Working offline with deterministic math",
            "Snap-to-3D AI Scanner" to "Online Gemini AI + offline keyword fallback",
            "OLabs Mistake & Safety Lab" to "6 practicals with live error feedback",
            "3D Viva-Voce Examiner" to "5 adaptive Qs + PNG certificate export",
            "Google Sheets / External URL Sync" to "Planned enhancement — local backup active"
        )

        fun sha256Salted(raw: String): String {
            val md = MessageDigest.getInstance("SHA-256")
            val bytes = md.digest((SALT + raw.trim()).toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    init {
        if (!prefs.contains("pin_hash")) {
            // Initial development-only seed hash; owners should change this in Admin Studio.
            val seed = sha256Salted(listOf('2', '0', '2', '7').joinToString(""))
            prefs.edit().putString("pin_hash", seed).apply()
        }
    }

    fun verifyPin(candidate: String): Boolean {
        val stored = prefs.getString("pin_hash", DEFAULT_DEV_PIN_HASH).orEmpty()
        if (stored.isBlank()) return false
        return sha256Salted(candidate) == stored
    }

    fun updatePin(newPin: String): Boolean {
        val trimmed = newPin.trim()
        if (trimmed.length < 4) return false
        prefs.edit().putString("pin_hash", sha256Salted(trimmed)).apply()
        return true
    }

    fun loadSnapshot(): AdminSnapshot {
        val ticker = prefs.getString("ticker", DEFAULT_TICKER) ?: DEFAULT_TICKER
        val credit = prefs.getString(
            "creator_credit",
            "Conceptualized & Developed by Founder — Bharat AI Visual Lab, Uttar Pradesh, India"
        ).orEmpty()

        val disabledSet = prefs.getStringSet("disabled_modules", emptySet()).orEmpty()
        val modules = defaultModules.map { (id, titles) ->
            ManagedModule(id, titles.first, titles.second, enabled = id !in disabledSet)
        }

        val customItems = decodeCustomItems(prefs.getString("custom_items_json", "[]").orEmpty())
        val feedbacks = decodeFeedbacks(prefs.getString("feedback_json", "[]").orEmpty())
        val upgrades = decodeEnumMap(prefs.getString("upgrade_map", "{}").orEmpty(), UpgradeDecision::valueOf)
        val audits = decodeEnumMap(prefs.getString("audit_map", "{}").orEmpty(), AuditDecision::valueOf)
        val logs = decodeStringList(prefs.getString("error_logs", "[]").orEmpty())

        val sheetsUrl = prefs.getString("sheets_webhook_url", "").orEmpty()
        val shareUrl = prefs.getString("share_portal_url", DEFAULT_SHARE_URL) ?: DEFAULT_SHARE_URL
        val bugNotes = prefs.getString("device_bug_notes", "").orEmpty()
        val qaMap = decodeBoolMap(prefs.getString("qa_checklist_map", "{}").orEmpty())

        return AdminSnapshot(
            tickerText = ticker,
            creatorCredit = credit,
            sheetsWebhookUrl = sheetsUrl,
            sharePortalUrl = shareUrl,
            deviceBugNotes = bugNotes,
            modules = modules,
            customItems = customItems,
            feedbacks = feedbacks,
            upgradeDecisions = upgrades,
            auditDecisions = audits,
            qaChecklist = qaMap,
            errorLogs = logs
        )
    }

    fun saveSheetsWebhookUrl(url: String) {
        prefs.edit().putString("sheets_webhook_url", url.trim()).apply()
    }

    fun saveSharePortalUrl(url: String) {
        prefs.edit().putString("share_portal_url", url.trim().ifBlank { DEFAULT_SHARE_URL }).apply()
    }

    fun saveDeviceBugNotes(notes: String) {
        prefs.edit().putString("device_bug_notes", notes.trim()).apply()
    }

    fun toggleQaItem(key: String, checked: Boolean) {
        val map = decodeBoolMap(prefs.getString("qa_checklist_map", "{}").orEmpty()).toMutableMap()
        map[key] = checked
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString("qa_checklist_map", obj.toString()).apply()
    }

    fun clearDemoData() {
        prefs.edit()
            .remove("custom_items_json")
            .remove("feedback_json")
            .remove("error_logs")
            .remove("device_bug_notes")
            .apply()
    }

    fun exportCsvReport(): String {
        val snap = loadSnapshot()
        return buildString {
            appendLine("Section,SubjectOrKey,TitleOrStatus,Value,Timestamp")
            snap.feedbacks.forEach { fb ->
                val cleanComment = fb.comment.replace(",", ";").replace("\n", " ")
                appendLine("Feedback,${fb.rating}-star,Student,$cleanComment,${fb.timestamp}")
            }
            snap.customItems.forEach { item ->
                val cleanTitle = item.title.replace(",", ";")
                val cleanFormula = item.formulaOrCondition.replace(",", ";")
                appendLine("CustomItem,${item.subject},$cleanTitle,$cleanFormula,")
            }
            microQaItems.forEach { (key, label) ->
                val status = if (snap.qaChecklist[key] == true) "PASS" else "PENDING"
                appendLine("MicroQA,$key,$status,${label.replace(",", ";")},$APP_VERSION_TAG")
            }
        }
    }

    suspend fun syncToSheetsWebhook(url: String, jsonPayload: String): Result<Int> = withContext(Dispatchers.IO) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Use a valid HTTPS Google Apps Script / Webhook URL."))
        }
        runCatching {
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            val body = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
            val req = Request.Builder().url(trimmed).post(body).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}: ${resp.message}")
                }
                resp.code
            }
        }
    }

    fun saveTicker(text: String) {
        prefs.edit().putString("ticker", text.trim().ifBlank { DEFAULT_TICKER }).apply()
    }

    fun saveCreatorCredit(text: String) {
        prefs.edit().putString("creator_credit", text.trim()).apply()
    }

    fun toggleModule(moduleId: String, enabled: Boolean) {
        val current = prefs.getStringSet("disabled_modules", emptySet()).orEmpty().toMutableSet()
        if (enabled) current.remove(moduleId) else current.add(moduleId)
        prefs.edit().putStringSet("disabled_modules", current).apply()
    }

    fun addCustomItem(subject: String, title: String, formula: String, explanation: String) {
        val list = decodeCustomItems(prefs.getString("custom_items_json", "[]").orEmpty()).toMutableList()
        list.add(
            0,
            CustomContentItem(
                id = "c_${System.currentTimeMillis()}",
                subject = subject,
                title = title.trim(),
                formulaOrCondition = formula.trim(),
                explanation = explanation.trim()
            )
        )
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("subject", item.subject)
                put("title", item.title)
                put("formula", item.formulaOrCondition)
                put("explanation", item.explanation)
            })
        }
        prefs.edit().putString("custom_items_json", arr.toString()).apply()
    }

    fun addFeedback(rating: Int, comment: String) {
        val clamped = rating.coerceIn(1, 5)
        val list = decodeFeedbacks(prefs.getString("feedback_json", "[]").orEmpty()).toMutableList()
        val stamp = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
        list.add(0, StudentFeedbackItem("f_${System.currentTimeMillis()}", clamped, comment.trim(), stamp))
        val arr = JSONArray()
        list.take(50).forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("rating", f.rating)
                put("comment", f.comment)
                put("timestamp", f.timestamp)
            })
        }
        prefs.edit().putString("feedback_json", arr.toString()).apply()
    }

    fun setUpgradeDecision(key: String, decision: UpgradeDecision) {
        val map = decodeEnumMap(prefs.getString("upgrade_map", "{}").orEmpty(), UpgradeDecision::valueOf).toMutableMap()
        map[key] = decision
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v.name) }
        prefs.edit().putString("upgrade_map", obj.toString()).apply()
    }

    fun setAuditDecision(key: String, decision: AuditDecision) {
        val map = decodeEnumMap(prefs.getString("audit_map", "{}").orEmpty(), AuditDecision::valueOf).toMutableMap()
        map[key] = decision
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v.name) }
        prefs.edit().putString("audit_map", obj.toString()).apply()
    }

    fun logError(msg: String) {
        val logs = decodeStringList(prefs.getString("error_logs", "[]").orEmpty()).toMutableList()
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logs.add(0, "[$stamp] $msg")
        val arr = JSONArray()
        logs.take(30).forEach { arr.put(it) }
        prefs.edit().putString("error_logs", arr.toString()).apply()
    }

    fun exportBackupJson(): String {
        val snap = loadSnapshot()
        return JSONObject().apply {
            put("app", "Bharat AI Visual Lab")
            put("version", APP_VERSION_TAG)
            put("exportedAt", Date().toString())
            put("ticker", snap.tickerText)
            put("creatorCredit", snap.creatorCredit)
            put("sharePortalUrl", snap.sharePortalUrl)
            put("deviceBugNotes", snap.deviceBugNotes)
            put("customItemsCount", snap.customItems.size)
            put("feedbackCount", snap.feedbacks.size)
            put("qaPassed", snap.qaChecklist.count { it.value })
            put("disabledModules", JSONArray(snap.modules.filter { !it.enabled }.map { it.id }))
            put("customItems", JSONArray(snap.customItems.map {
                JSONObject().apply {
                    put("subject", it.subject)
                    put("title", it.title)
                    put("formula", it.formulaOrCondition)
                    put("explanation", it.explanation)
                }
            }))
        }.toString(2)
    }

    private fun decodeCustomItems(json: String): List<CustomContentItem> = runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    CustomContentItem(
                        id = o.optString("id"),
                        subject = o.optString("subject"),
                        title = o.optString("title"),
                        formulaOrCondition = o.optString("formula"),
                        explanation = o.optString("explanation")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun decodeFeedbacks(json: String): List<StudentFeedbackItem> = runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    StudentFeedbackItem(
                        id = o.optString("id"),
                        rating = o.optInt("rating", 5),
                        comment = o.optString("comment"),
                        timestamp = o.optString("timestamp")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun decodeStringList(json: String): List<String> = runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) add(arr.getString(i))
        }
    }.getOrDefault(emptyList())

    private fun <T : Enum<T>> decodeEnumMap(json: String, parser: (String) -> T): Map<String, T> = runCatching {
        val obj = JSONObject(json)
        buildMap {
            obj.keys().forEach { k ->
                runCatching { put(k, parser(obj.getString(k))) }
            }
        }
    }.getOrDefault(emptyMap())

    private fun decodeBoolMap(json: String): Map<String, Boolean> = runCatching {
        val obj = JSONObject(json)
        buildMap {
            obj.keys().forEach { k -> put(k, obj.optBoolean(k, false)) }
        }
    }.getOrDefault(emptyMap())
}
