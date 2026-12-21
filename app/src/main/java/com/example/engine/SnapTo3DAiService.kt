package com.example.engine

import android.graphics.Bitmap
import android.util.Log
import com.example.model.SimId
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SnapTo3DAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class SnapScanResult(
    val simId: SimId,
    val ncertRef: String,
    val conceptTitle: String,
    val explanationEn: String,
    val explanationHi: String,
    val params: Map<String, Float>,
    val source: String, // "Gemini AI" or "Offline Pattern Engine"
    val inputType: String = "Concept Page",
    val detectedLabels: List<String> = emptyList()
)

class SnapTo3DAiService {
    private val responseSchema = Schema.obj(
        properties = mapOf(
            "simId" to Schema.enumeration(
                values = SimId.entries.map { it.name },
                description = "Exact closest matching simulation ID from Vigyan 3D"
            ),
            "inputType" to Schema.enumeration(
                values = listOf("2D Diagram", "Formula", "Paragraph", "Numerical"),
                description = "Type of textbook content scanned without any QR code"
            ),
            "detectedLabels" to Schema.array(
                items = Schema.string(),
                description = "Up to 4 short labels, symbols, or terms detected on the page/diagram"
            ),
            "conceptTitle" to Schema.string(description = "Short concept title"),
            "ncertRef" to Schema.string(description = "NCERT Class, Subject and Chapter"),
            "explanationEn" to Schema.string(description = "Concise 2-sentence English explanation with formula"),
            "explanationHi" to Schema.string(description = "Concise 2-sentence Hindi explanation with English terms in brackets"),
            "parameters" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "key" to Schema.string(description = "Variable key like u, theta, mass, mu, q, r, m1, m2, acc, tbreak, omega, f, bp, lp, gc, adh, ca, temp, hr"),
                        "value" to Schema.double(description = "Extracted numerical value")
                    )
                ),
                description = "Extracted numerical parameters"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = this@SnapTo3DAiService.responseSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap): Bitmap {
        val maxDim = 1024
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        return Bitmap.createScaledBitmap(bitmap, (w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1), true)
    }

    suspend fun analyzeQuestion(textQuery: String, imageBitmap: Bitmap?): SnapScanResult {
        val promptText = """
            You are an upgraded QR-free DIKSHA-style NCERT Class 11 & 12 JEE/NEET 3D Scanner.
            Students do NOT need a printed QR code — they can scan ANY textbook paragraph, formula, flat 2D diagram, or numerical from NCERT or reference books.
            Identify the inputType ("2D Diagram", "Formula", "Paragraph", or "Numerical"), extract up to 4 short detectedLabels visible in the image/text, and map strictly to the single closest simId from the enum.
            Extract all numerical values using matching variable keys:
            - PROJECTILE: u (m/s), theta (deg)
            - INCLINED_PLANE: mass (kg), theta (deg), mu
            - PULLEY_SYSTEM: m1 (kg), m2 (kg)
            - ELECTRIC_DIPOLE: q (uC), sep (cm), r (cm)
            - MONKEY_ROPE: mass (kg), acc (m/s2), tbreak (N)
            - ROTATING_DISC: omega (rad/s), r (m), mu
            - RAY_OPTICS_3D: f (cm), u (cm positive magnitude)
            - SN2_MECHANISM: temp (K), sub (M), nuc (M)
            - VSEPR_SHAPES: bp, lp
            - PRECIPITATE_LAB: rxn (0=AgCl, 1=AgI, 2=Cu(OH)2, 3=PbI2, 4=Fe(OH)3, 5=Zn+H2), concA, concB
            - CHIRAL_RS: swap (0=R, 1=S)
            - CRYSTAL_FIELD: d (1-9), strong (0 or 1)
            - DNA_HELIX: bp, gc
            - ENZYME_DOCKING: substrate, temp, km
            - CARDIAC_CYCLE: hr (BPM)
            - SLIDING_FILAMENT: ca (%)
            - LAC_OPERON: lactose (0 or 1)
            - NEPHRON_COUNTER: adh (%)
            Provide exact NCERT Class/Chapter reference and crisp bilingual Hindi (with English brackets) & English explanations.
            Student input: ${textQuery.ifBlank { "Analyze the attached NCERT book page, formula, or flat 2D diagram without QR code." }}
        """.trimIndent()

        val payload = content {
            if (imageBitmap != null) {
                image(scaleBitmapIfNeeded(imageBitmap))
            }
            text(promptText)
        }

        val jsonStr = runWithFallback { model ->
            val buf = StringBuilder()
            model.generateContentStream(payload).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        if (jsonStr.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }

        val json = JSONObject(jsonStr)
        val simIdStr = json.optString("simId", SimId.PROJECTILE.name)
        val simId = runCatching { SimId.valueOf(simIdStr) }.getOrDefault(SimId.PROJECTILE)
        val params = mutableMapOf<String, Float>()
        val arr = json.optJSONArray("parameters")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val k = obj.optString("key")
                val v = obj.optDouble("value", Double.NaN)
                if (k.isNotBlank() && !v.isNaN()) params[k] = v.toFloat()
            }
        }
        val labels = mutableListOf<String>()
        val labelArr = json.optJSONArray("detectedLabels")
        if (labelArr != null) {
            for (i in 0 until labelArr.length()) {
                val lbl = labelArr.optString(i)
                if (lbl.isNotBlank()) labels.add(lbl)
            }
        }
        return SnapScanResult(
            simId = simId,
            ncertRef = json.optString("ncertRef", "NCERT Verified"),
            conceptTitle = json.optString("conceptTitle", NcertCatalog.byId(simId).titleHinglish),
            explanationEn = json.optString("explanationEn", ""),
            explanationHi = json.optString("explanationHi", ""),
            params = params,
            source = "Gemini AI",
            inputType = json.optString("inputType", "2D Diagram"),
            detectedLabels = labels.take(4)
        )
    }

    /**
     * Explicit Offline Pattern Matcher (zero network required) when user runs offline scan.
     */
    fun matchOffline(textQuery: String): SnapScanResult {
        val lower = textQuery.lowercase()
        val parsed = SciMathEngine.parseNumericalQuery(textQuery)
        val keywordSim = when {
            parsed != null -> parsed.simId
            "ray" in lower || "lens" in lower || "optics" in lower || "focal" in lower -> SimId.RAY_OPTICS_3D
            "sn2" in lower || "backside" in lower || "inversion" in lower || "walden" in lower -> SimId.SN2_MECHANISM
            "dna" in lower || "helix" in lower || "watson" in lower || "base pair" in lower -> SimId.DNA_HELIX
            "heart" in lower || "cardiac" in lower || "systole" in lower || "valve" in lower -> SimId.CARDIAC_CYCLE
            "chiral" in lower || "enantiomer" in lower || "r/s" in lower -> SimId.CHIRAL_RS
            "crystal" in lower || "cft" in lower || "octahedral" in lower || "t2g" in lower -> SimId.CRYSTAL_FIELD
            "operon" in lower || "lactose" in lower || "lac" in lower -> SimId.LAC_OPERON
            "nephron" in lower || "adh" in lower || "henle" in lower -> SimId.NEPHRON_COUNTER
            "actin" in lower || "myosin" in lower || "sarcomere" in lower -> SimId.SLIDING_FILAMENT
            "repose" in lower || "incline" in lower || "friction" in lower || "wedge" in lower -> SimId.INCLINED_PLANE
            "monkey" in lower || "rope" in lower || "tension" in lower -> SimId.MONKEY_ROPE
            "disc" in lower || "coin" in lower || "centripetal" in lower -> SimId.ROTATING_DISC
            "pulley" in lower || "atwood" in lower -> SimId.PULLEY_SYSTEM
            "dipole" in lower || "electric field" in lower -> SimId.ELECTRIC_DIPOLE
            "vsepr" in lower || "hybrid" in lower || "nh3" in lower || "sf4" in lower -> SimId.VSEPR_SHAPES
            "enzyme" in lower || "michaelis" in lower || "km" in lower -> SimId.ENZYME_DOCKING
            "ppt" in lower || "precipitate" in lower || "agno3" in lower || "pbi2" in lower -> SimId.PRECIPITATE_LAB
            "calculus" in lower || "surface" in lower || "volume" in lower || "integral" in lower -> SimId.CALC_SURFACE_3D
            "vector" in lower || "plane" in lower || "normal" in lower -> SimId.VECTOR_PLANES_3D
            "conic" in lower || "ellipse" in lower || "hyperbola" in lower || "eccentricity" in lower -> SimId.CONIC_LOCUS_3D
            "complex" in lower || "argand" in lower || "moivre" in lower -> SimId.COMPLEX_ARGAND_3D
            "rolling" in lower || "slip" in lower -> SimId.ROLLING_SLIPPING_3D
            "newman" in lower || "sawhorse" in lower || "conformer" in lower || "staggered" in lower || "eclipsed" in lower -> SimId.NEWMAN_CONFORMERS_3D
            else -> SimId.PROJECTILE
        }
        val detectedType = when {
            "diagram" in lower || "fig" in lower || "ray" in lower -> "2D Diagram"
            "formula" in lower || "=" in lower -> "Formula"
            "paragraph" in lower || textQuery.split(" ").size >= 10 -> "Paragraph"
            else -> "Numerical"
        }
        val meta = NcertCatalog.byId(keywordSim)
        return SnapScanResult(
            simId = keywordSim,
            ncertRef = "${meta.ncertClass} • ${meta.ncertPageRef}",
            conceptTitle = meta.titleHinglish,
            explanationEn = parsed?.summaryHinglish ?: "Matched QR-free concept to built-in 3D NCERT model: ${meta.titleHinglish}.",
            explanationHi = parsed?.summaryHindi ?: "बिना QR कोड के निकटतम NCERT 3D मॉडल लोड किया गया: ${meta.titleHindi}।",
            params = parsed?.params ?: NcertCatalog.defaultParams(keywordSim),
            source = "Offline Pattern Engine",
            inputType = detectedType,
            detectedLabels = listOf(meta.examTag, meta.subject.name, "QR-Free Match")
        )
    }
}
