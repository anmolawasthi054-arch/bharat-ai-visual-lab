package com.example.engine

import android.content.Context
import com.example.model.SimId
import java.util.Calendar

data class RankInfo(
    val level: Int,
    val titleEn: String,
    val titleHi: String,
    val minXp: Int,
    val nextXp: Int
)

data class DailyChallenge(
    val id: String,
    val simId: SimId,
    val titleEn: String,
    val titleHi: String,
    val promptEn: String,
    val promptHi: String,
    val hintEn: String,
    val hintHi: String,
    val targetParams: Map<String, Float>,
    val rewardXp: Int = 100
)

data class GamificationState(
    val xp: Int = 0,
    val streakDays: Int = 1,
    val dailySolvedToday: Boolean = false,
    val scratchClaimedToday: Boolean = false,
    val simsCompleted: Int = 0,
    val rank: RankInfo = GamificationManager.rankForXp(0)
)

class GamificationManager(context: Context) {
    private val prefs = context.getSharedPreferences("vigyan_gamification", Context.MODE_PRIVATE)

    private fun todayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    fun loadState(): GamificationState {
        val today = todayKey()
        val lastDay = prefs.getInt("last_active_day", 0)
        var streak = prefs.getInt("streak_days", 0)
        if (lastDay == 0) {
            streak = 1
            prefs.edit().putInt("last_active_day", today).putInt("streak_days", 1).apply()
        } else if (today > lastDay) {
            streak = if (today - lastDay == 1) streak + 1 else 1
            prefs.edit().putInt("last_active_day", today).putInt("streak_days", streak).apply()
        }
        val xp = prefs.getInt("xp", 0)
        val solvedDay = prefs.getInt("daily_solved_day", 0)
        val scratchDay = prefs.getInt("scratch_claimed_day", 0)
        val completed = prefs.getInt("sims_completed", 0)
        return GamificationState(
            xp = xp,
            streakDays = streak.coerceAtLeast(1),
            dailySolvedToday = solvedDay == today,
            scratchClaimedToday = scratchDay == today,
            simsCompleted = completed,
            rank = rankForXp(xp)
        )
    }

    fun awardXp(points: Int, countAsSim: Boolean = false): GamificationState {
        val current = loadState()
        val newXp = current.xp + points
        val newCount = if (countAsSim) current.simsCompleted + 1 else current.simsCompleted
        prefs.edit()
            .putInt("xp", newXp)
            .putInt("sims_completed", newCount)
            .apply()
        return current.copy(xp = newXp, simsCompleted = newCount, rank = rankForXp(newXp))
    }

    fun markDailyChallengeSolved(): GamificationState {
        val current = loadState()
        if (current.dailySolvedToday) return current
        val today = todayKey()
        val newXp = current.xp + currentDailyChallenge().rewardXp
        prefs.edit()
            .putInt("xp", newXp)
            .putInt("daily_solved_day", today)
            .apply()
        return current.copy(xp = newXp, dailySolvedToday = true, rank = rankForXp(newXp))
    }

    fun claimDailyScratchReward(bonusXp: Int = 30): GamificationState {
        val current = loadState()
        if (current.scratchClaimedToday) return current
        val today = todayKey()
        val newXp = current.xp + bonusXp
        prefs.edit()
            .putInt("xp", newXp)
            .putInt("scratch_claimed_day", today)
            .apply()
        return current.copy(xp = newXp, scratchClaimedToday = true, rank = rankForXp(newXp))
    }

    fun currentDailyTip(isHindi: Boolean): String {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val tips = if (isHindi) dailyTipsHi else dailyTipsEn
        return tips[day % tips.size]
    }

    fun currentDailyChallenge(): DailyChallenge {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return challenges[day % challenges.size]
    }

    companion object {
        val ranks = listOf(
            RankInfo(1, "Concept Explorer", "कॉन्सेप्ट खोजकर्ता", 0, 150),
            RankInfo(2, "Visual Thinker", "विज़ुअल थिंकर", 150, 400),
            RankInfo(3, "3D Formula Master", "3D फॉर्मूला मास्टर", 400, 800),
            RankInfo(4, "Zero-Ratta AIR Topper", "ज़ीरो-रट्टा टॉपर", 800, 2000)
        )

        fun rankForXp(xp: Int): RankInfo = ranks.lastOrNull { xp >= it.minXp } ?: ranks.first()

        val dailyTipsEn = listOf(
            "Projectile tip: Complementary angles (θ and 90°−θ) always give the exact same horizontal range R!",
            "SN2 rule: Rate = k[Substrate][Nu⁻]; polar aprotic solvents boost speed & give 100% Walden inversion.",
            "DNA Chargaff rule: Always count 3 H-bonds per GC pair and 2 H-bonds per AT pair.",
            "Crystal Field trick: CN⁻/CO (Strong Field) pairs electrons in t₂g first for low-spin d⁶ complexes."
        )

        val dailyTipsHi = listOf(
            "प्रक्षेप्य ट्रिक: पूरक कोण (θ व 90°−θ) हमेशा समान क्षैतिज परास R देते हैं!",
            "SN2 नियम: गति = k[Substrate][Nu⁻]; 100% वाल्डेन व्युत्क्रमण होता है।",
            "DNA चारगॉफ नियम: प्रत्येक GC में 3 और प्रत्येक AT में 2 H-बंध गिनें।",
            "CFT ट्रिक: प्रबल लिगैंड (CN⁻/CO) पहले t₂g में इलेक्ट्रॉन युग्मित करते हैं।"
        )

        val challenges = listOf(
            DailyChallenge(
                id = "dc_incline",
                simId = SimId.INCLINED_PLANE,
                titleEn = "Angle of Repose Puzzle",
                titleHi = "विराम कोण (Angle of Repose) पहेली",
                promptEn = "Adjust incline angle θ so a block on μ = 0.58 just begins to slide!",
                promptHi = "कोण θ समायोजित करें ताकि μ = 0.58 पर ब्लॉक ठीक फिसलने लगे!",
                hintEn = "Set θ = tan⁻¹(0.58) ≈ 30°",
                hintHi = "संकेत: θ = tan⁻¹(0.58) ≈ 30°",
                targetParams = mapOf("mass" to 5f, "mu" to 0.58f, "theta" to 30f)
            ),
            DailyChallenge(
                id = "dc_proj",
                simId = SimId.PROJECTILE,
                titleEn = "Maximum Range Challenge",
                titleHi = "अधिकतम परास चुनौती",
                promptEn = "For u = 30 m/s, find the angle θ that gives the maximum horizontal range R!",
                promptHi = "u = 30 m/s के लिए अधिकतम क्षैतिज परास R वाला कोण θ खोजें!",
                hintEn = "sin(2θ) = 1 ⇒ θ = 45°",
                hintHi = "संकेत: sin(2θ) = 1 ⇒ θ = 45°",
                targetParams = mapOf("u" to 30f, "theta" to 45f)
            ),
            DailyChallenge(
                id = "dc_cft",
                simId = SimId.CRYSTAL_FIELD,
                titleEn = "Zero Unpaired Electrons",
                titleHi = "शून्य अयुग्मित इलेक्ट्रॉन",
                promptEn = "Make d⁶ octahedral complex diamagnetic by selecting Strong Field ligand!",
                promptHi = "प्रबल क्षेत्र लिगैंड चुनकर d⁶ संकुल को प्रतिचुंबकीय बनाएँ!",
                hintEn = "Strong Field (CN⁻) pairs all 6 in t₂g.",
                hintHi = "संकेत: प्रबल क्षेत्र में सभी 6 इलेक्ट्रॉन t₂g में युग्मित होते हैं।",
                targetParams = mapOf("d" to 6f, "strong" to 1f)
            ),
            DailyChallenge(
                id = "dc_monkey",
                simId = SimId.MONKEY_ROPE,
                titleEn = "Save the Rope!",
                titleHi = "रस्सी टूटने से बचाएँ!",
                promptEn = "A 40 kg monkey climbs a 600 N rope. Keep acceleration below the snap limit!",
                promptHi = "40 kg बंदर को 600 N रस्सी टूटने से बचाने हेतु सुरक्षित त्वरण चुनें!",
                hintEn = "a_max = (600/40) − 9.8 ≈ 5.2 m/s²",
                hintHi = "संकेत: a_max = (600/40) − 9.8 ≈ 5.2 m/s²",
                targetParams = mapOf("mass" to 40f, "acc" to 4f, "tbreak" to 600f)
            )
        )
    }
}
