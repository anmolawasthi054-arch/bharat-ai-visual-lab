package com.example.engine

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
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "VivaAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val VIVA_TRANSIENT_HTTP = Regex("\\b(?:429|503|504)\\b")
private val VIVA_NON_TRANSIENT_HTTP = Regex("\\b(?:400|401|403)\\b")
private val VIVA_TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class VivaQuestion(
    val questionEn: String,
    val questionHi: String,
    val highlightTarget: String,
    val optionsEn: List<String>,
    val optionsHi: List<String>,
    val correctIndex: Int,
    val feedbackEn: String,
    val feedbackHi: String
)

data class VivaSessionData(
    val titleEn: String,
    val titleHi: String,
    val ncertRef: String,
    val source: String, // "Gemini AI Viva" or "Offline Viva Bank"
    val questions: List<VivaQuestion>,
    val simId: SimId? = null,
    val experiment: OLabsExperiment? = null
)

class VivaAiService {
    private val vivaSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionEn" to Schema.string(description = "JEE/NEET conceptual viva question in crisp Hinglish/English"),
                        "questionHi" to Schema.string(description = "Same viva question in natural Hindi with English scientific terms in brackets"),
                        "highlightTarget" to Schema.string(description = "Short 2-3 word 3D model part to highlight on screen"),
                        "optionsEn" to Schema.array(items = Schema.string(), description = "Exactly 4 short answer options in English"),
                        "optionsHi" to Schema.array(items = Schema.string(), description = "Exactly 4 matching answer options in Hindi"),
                        "correctIndex" to Schema.integer(description = "0-based index (0..3) of the single correct option"),
                        "feedbackEn" to Schema.string(description = "1-2 sentence encouraging NCERT explanation in Hinglish/English"),
                        "feedbackHi" to Schema.string(description = "1-2 sentence encouraging NCERT explanation in Hindi")
                    )
                ),
                description = "Exactly 5 progressive JEE/NEET viva-voce questions"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = vivaSchema
        maxOutputTokens = 8192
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
            if ("app check" in msg || VIVA_NON_TRANSIENT_HTTP.containsMatchIn(msg)) return false
            return VIVA_TRANSIENT_HTTP.containsMatchIn(msg) || VIVA_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Viva model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary Viva model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateViva(
        titleEn: String,
        titleHi: String,
        ncertRef: String,
        simId: SimId? = null,
        experiment: OLabsExperiment? = null
    ): VivaSessionData {
        val prompt = """
            You are a warm yet rigorous Indian JEE/NEET Practical Viva-Voce Examiner.
            Generate EXACTLY 5 adaptive, NCERT-verified conceptual viva questions for the 3D lab/experiment:
            Topic: $titleEn ($ncertRef).
            Progress from basic apparatus/observation (Q1) to mistake/safety physics (Q3) to tricky JEE/NEET application (Q5).
            Keep each option under 45 characters and provide clear bilingual English/Hinglish and Hindi feedback.
            Highlight a real visible 3D part name in highlightTarget (e.g., "Velocity Vector", "Burette Tip", "Chiral Carbon", "Focal Point").
        """.trimIndent()

        val jsonStr = runWithFallback { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        if (jsonStr.isBlank()) throw IllegalStateException("Gemini returned an empty viva response.")

        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("questions")
        val list = mutableListOf<VivaQuestion>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val optsEnArr = obj.getJSONArray("optionsEn")
            val optsHiArr = obj.getJSONArray("optionsHi")
            val optsEn = (0 until optsEnArr.length()).map { optsEnArr.getString(it) }.take(4)
            val optsHi = (0 until optsHiArr.length()).map { optsHiArr.getString(it) }.take(4)
            if (optsEn.size >= 2) {
                list.add(
                    VivaQuestion(
                        questionEn = obj.getString("questionEn"),
                        questionHi = obj.getString("questionHi"),
                        highlightTarget = obj.optString("highlightTarget", "3D Model Core"),
                        optionsEn = optsEn,
                        optionsHi = if (optsHi.size == optsEn.size) optsHi else optsEn,
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, optsEn.lastIndex),
                        feedbackEn = obj.optString("feedbackEn", "NCERT concept verified!"),
                        feedbackHi = obj.optString("feedbackHi", "सटीक NCERT अवधारणा!")
                    )
                )
            }
        }
        if (list.isEmpty()) throw IllegalStateException("Could not parse viva questions.")
        return VivaSessionData(
            titleEn = titleEn,
            titleHi = titleHi,
            ncertRef = ncertRef,
            source = "Gemini AI Viva",
            questions = list.take(5),
            simId = simId,
            experiment = experiment
        )
    }

    /**
     * Explicit Offline Viva Bank (5 curated JEE/NEET questions) when user chooses Offline mode.
     */
    fun offlineVivaForSim(simId: SimId): VivaSessionData {
        val meta = NcertCatalog.byId(simId)
        val qs = listOf(
            VivaQuestion(
                questionEn = "Which NCERT law or core equation governs ${meta.titleHinglish}?",
                questionHi = "${meta.titleHindi} किस मुख्य NCERT सूत्र द्वारा नियंत्रित होता है?",
                highlightTarget = "Primary Formula Zone",
                optionsEn = listOf(meta.primaryFormula.take(28), "PV = nRT", "E = mc²", "F = qvB"),
                optionsHi = listOf(meta.primaryFormula.take(28), "PV = nRT", "E = mc²", "F = qvB"),
                correctIndex = 0,
                feedbackEn = "Spot on! That exact equation anchors every NCERT & JEE/NEET calculation here.",
                feedbackHi = "बिल्कुल सही! यही मुख्य NCERT सूत्र इस पूरे मॉडल को संचालित करता है।"
            ),
            VivaQuestion(
                questionEn = "What happens when you double a key driving parameter while inspecting the 3D vectors?",
                questionHi = "3D वेक्टर देखते समय मुख्य पैरामीटर को दोगुना करने पर क्या प्रभाव पड़ेगा?",
                highlightTarget = "Live 3D Vector",
                optionsEn = listOf("Zero change", "Output responds nonlinearly/directly", "Model becomes undefined", "Sign always reverses"),
                optionsHi = listOf("कोई बदलाव नहीं", "परिणाम सीधे या गैर-रैखिक रूप से बदलता है", "मान अपरिभाषित होता है", "चिह्न हमेशा उलट जाता है"),
                correctIndex = 1,
                feedbackEn = "Correct! Observing 3D vector scaling helps prevent silly proportionality mistakes in exams.",
                feedbackHi = "सही उत्तर! 3D स्केलिंग देखने से परीक्षा में अनुपात संबंधी गलतियाँ नहीं होतीं।"
            ),
            VivaQuestion(
                questionEn = "Why must we verify boundary limits (e.g., friction, focus, saturation) first?",
                questionHi = "गणना से पहले सीमा स्थितियों (घर्षण, फोकस, संतृप्ति) की जाँच क्यों आवश्यक है?",
                highlightTarget = "Boundary Limit Halo",
                optionsEn = listOf("To avoid invalid regimes", "To ignore NCERT units", "Only for decoration", "To skip vector direction"),
                optionsHi = listOf("अमान्य स्थितियों से बचने हेतु", "मात्रक छोड़ने हेतु", "केवल सजावट हेतु", "दिशा नज़रअंदाज़ करने हेतु"),
                correctIndex = 0,
                feedbackEn = "Great examiner mindset! Checking critical limits catches classic JEE trap questions.",
                feedbackHi = "शाबाश! सीमा की जाँच करने से JEE/NEET के ट्रिक प्रश्न आसानी से हल होते हैं।"
            ),
            VivaQuestion(
                questionEn = "Which NCERT textbook chapter verifies this 3D model?",
                questionHi = "यह 3D मॉडल NCERT के किस अध्याय से सत्यापित है?",
                highlightTarget = "NCERT Badge",
                optionsEn = listOf(meta.ncertChapterHinglish.take(30), "Class 9 Sound", "Class 8 Force", "Out of Syllabus"),
                optionsHi = listOf(meta.ncertChapterHindi.take(30), "कक्षा 9 ध्वनि", "कक्षा 8 बल", "सिलेबस से बाहर"),
                correctIndex = 0,
                feedbackEn = "Verified ✓ — ${meta.ncertClass} (${meta.ncertPageRef}).",
                feedbackHi = "सत्यापित ✓ — ${meta.ncertClass} (${meta.ncertPageRef})।"
            ),
            VivaQuestion(
                questionEn = "Which real-world Indian science mission directly applies this concept?",
                questionHi = "कौन-सा भारतीय विज्ञान मिशन इस अवधारणा का प्रत्यक्ष उपयोग करता है?",
                highlightTarget = "Career Innovation Link",
                optionsEn = listOf(
                    CareerInnovationCatalog.forSimulation(simId).missionTag,
                    "None of these",
                    "Only historical tools",
                    "Fiction only"
                ),
                optionsHi = listOf(
                    CareerInnovationCatalog.forSimulation(simId).missionTag,
                    "इनमें से कोई नहीं",
                    "केवल प्राचीन उपकरण",
                    "केवल काल्पनिक"
                ),
                correctIndex = 0,
                feedbackEn = "Excellent! Connecting NCERT theory to Indian labs builds true NEP 2020 mastery.",
                feedbackHi = "उत्कृष्ट! NCERT सिद्धांत को भारतीय विज्ञान मिशनों से जोड़ना ही सच्ची समझ है।"
            )
        )
        return VivaSessionData(
            titleEn = meta.titleHinglish,
            titleHi = meta.titleHindi,
            ncertRef = "${meta.ncertClass} • ${meta.ncertPageRef}",
            source = "Offline Viva Bank",
            questions = qs,
            simId = simId
        )
    }

    fun offlineVivaForExperiment(exp: OLabsExperiment): VivaSessionData {
        val qs = listOf(
            VivaQuestion(
                questionEn = "In ${exp.titleEn}, what is the #1 mistake causing inaccurate readings?",
                questionHi = "${exp.titleHi} में गलत रीडिंग का सबसे बड़ा कारण क्या है?",
                highlightTarget = "Error Danger Zone",
                optionsEn = listOf(
                    "Ignoring end-point / calibration limits",
                    "Reading at eye level",
                    "Using standard NCERT apparatus",
                    "Recording observations promptly"
                ),
                optionsHi = listOf(
                    "अंतिम बिंदु / सुरक्षा सीमा की अनदेखी",
                    "आँख के स्तर पर पढ़ना",
                    "मानक NCERT उपकरण उपयोग",
                    "तुरंत मान लिखना"
                ),
                correctIndex = 0,
                feedbackEn = "Right! Always respect calibration, zero-error, and endpoint safety limits.",
                feedbackHi = "बिल्कुल सही! हमेशा शून्य-त्रुटि और सुरक्षा सीमाओं का पालन करें।"
            ),
            VivaQuestion(
                questionEn = "What visual consequence warns you immediately in this 3D practical?",
                questionHi = "इस 3D प्रैक्टिकल में गलती होने पर कौन-सा दृश्य संकेत तुरंत चेतावनी देता है?",
                highlightTarget = "Safety Alert Indicator",
                optionsEn = listOf(
                    "Fumes / deep magenta / red alert glow",
                    "No visual change ever",
                    "App closes immediately",
                    "Battery drains to zero"
                ),
                optionsHi = listOf(
                    "धुआँ / गहरा मैजेंटा / लाल चेतावनी चमक",
                    "कोई बदलाव नहीं",
                    "ऐप बंद हो जाता है",
                    "बैटरी शून्य हो जाती है"
                ),
                correctIndex = 0,
                feedbackEn = "Correct! Visual consequence training prevents real-lab accidents.",
                feedbackHi = "सही उत्तर! दृश्य चेतावनी असली लैब दुर्घटनाओं से बचाती है।"
            ),
            VivaQuestion(
                questionEn = "Which unit accuracy standard should you follow in board & NEET/JEE labs?",
                questionHi = "बोर्ड व NEET/JEE प्रैक्टिकल में कौन-सा मापन नियम अपनाना चाहिए?",
                highlightTarget = "Instrument Scale",
                optionsEn = listOf(
                    "Least count & significant figures",
                    "Guess whole integers only",
                    "Drop negative signs always",
                    "Skip repeated trials"
                ),
                optionsHi = listOf(
                    "अल्पतमांक (Least Count) व सार्थक अंक",
                    "केवल अनुमान लगाना",
                    "ऋण चिह्न छोड़ देना",
                    "दोबारा रीडिंग न लेना"
                ),
                correctIndex = 0,
                feedbackEn = "Exact! Take at least 3 concordant readings respecting least count.",
                feedbackHi = "एकदम सटीक! अल्पतमांक के साथ कम से कम 3 समान रीडिंग लें।"
            ),
            VivaQuestion(
                questionEn = "Which real Indian lab mission uses ${exp.titleEn} precision daily?",
                questionHi = "कौन-सा भारतीय विज्ञान मिशन ${exp.titleHi} का प्रतिदिन उपयोग करता है?",
                highlightTarget = "Mission Seal",
                optionsEn = listOf(
                    CareerInnovationCatalog.forExperiment(exp).missionTag,
                    "No real-world use",
                    "Only movie sets",
                    "Purely fictional"
                ),
                optionsHi = listOf(
                    CareerInnovationCatalog.forExperiment(exp).missionTag,
                    "कोई वास्तविक उपयोग नहीं",
                    "केवल फिल्मों में",
                    "पूर्णतः काल्पनिक"
                ),
                correctIndex = 0,
                feedbackEn = "Brilliant! Hands-on lab mastery prepares you for India's top research labs.",
                feedbackHi = "शानदार! प्रैक्टिकल में दक्षता आपको भारत के शीर्ष शोध संस्थानों हेतु तैयार करती है।"
            ),
            VivaQuestion(
                questionEn = "Before ending ${exp.titleEn}, what is the essential lab safety check?",
                questionHi = "${exp.titleHi} समाप्त करने से पहले सबसे ज़रूरी सुरक्षा कदम क्या है?",
                highlightTarget = "Workbench Base",
                optionsEn = listOf(
                    "Reset flame/power & clean apparatus",
                    "Leave chemicals open overnight",
                    "Keep high voltage switched on",
                    "Discard zero error record"
                ),
                optionsHi = listOf(
                    "ज्वाला/पावर बंद कर उपकरण साफ़ करें",
                    "रसायन खुला छोड़ दें",
                    "उच्च वोल्टेज चालू रखें",
                    "त्रुटि रिकॉर्ड मिटा दें"
                ),
                correctIndex = 0,
                feedbackEn = "Full marks for lab ethics! You are ready for your Verified 3D Practical Certificate.",
                feedbackHi = "उत्कृष्ट प्रयोगशाला अनुशासन! आप प्रमाण-पत्र के लिए पूरी तरह तैयार हैं।"
            )
        )
        return VivaSessionData(
            titleEn = exp.titleEn,
            titleHi = exp.titleHi,
            ncertRef = exp.ncertRef,
            source = "Offline Viva Bank",
            questions = qs,
            experiment = exp
        )
    }
}
