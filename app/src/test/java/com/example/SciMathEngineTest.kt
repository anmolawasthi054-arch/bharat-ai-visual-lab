package com.example

import com.example.engine.SciMathEngine
import com.example.engine.VoiceDirector
import com.example.model.SimId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SciMathEngineTest {
    @Test
    fun projectile_45deg_matchesExactNcertFormula() {
        val result = SciMathEngine.compute(
            SimId.PROJECTILE,
            mapOf("u" to 20f, "theta" to 45f),
            gravity = 10.0
        )
        // R = u^2 * sin(90) / g = 400 / 10 = 40.00 m
        assertEquals("40.00 m", result.headlineValue)
        // H = u^2 * sin^2(45) / 2g = 400 * 0.5 / 20 = 10.00 m
        assertEquals("10.00", result.metrics.first { it.labelHinglish.contains("Height") }.value)
    }

    @Test
    fun inclinedPlane_staticEquilibriumWhenTanBelowMu() {
        val result = SciMathEngine.compute(
            SimId.INCLINED_PLANE,
            mapOf("mass" to 5f, "theta" to 20f, "mu" to 0.5f),
            gravity = 9.8
        )
        // tan(20 deg) ≈ 0.364 < 0.5 => static equilibrium
        assertEquals("0.00 m/s²", result.headlineValue)
        assertTrue(result.statusHinglish.contains("rest"))
    }

    @Test
    fun vsepr_h2oAndNh3_matchExactNcertShapes() {
        val h2o = SciMathEngine.getVseprInfo(2, 2)
        assertEquals("sp³", h2o.hybridization)
        assertEquals("104.5°", h2o.bondAngle)
        val nh3 = SciMathEngine.getVseprInfo(3, 1)
        assertEquals("Trigonal Pyramidal", nh3.shapeHinglish)
        assertEquals("107°", nh3.bondAngle)
    }

    @Test
    fun dna_chargaffAndHBonds_exact() {
        val dna = SciMathEngine.compute(SimId.DNA_HELIX, mapOf("bp" to 10f, "gc" to 60f))
        // 6 GC (3 H each = 18) + 4 AT (2 H each = 8) = 26 H-bonds
        assertEquals("26 H-bonds", dna.headlineValue)
        assertEquals("3.40", dna.metrics.first { it.labelHinglish.contains("Length") }.value)
    }

    @Test
    fun numericalParser_extractsParametersCorrectly() {
        val parsed = SciMathEngine.parseNumericalQuery("u=35 angle=60 projectile")
        assertNotNull(parsed)
        assertEquals(SimId.PROJECTILE, parsed!!.simId)
        assertEquals(35f, parsed.params["u"])
        assertEquals(60f, parsed.params["theta"])
    }

    @Test
    fun voiceSanitizer_stripsMarkdownAndEmojis() {
        val raw = "**Formula:** `R = u²` *test* 🚀🔥 ✓ → AgCl↓"
        val clean = VoiceDirector.cleanForSpeech(raw)
        assertTrue(!clean.contains("*"))
        assertTrue(!clean.contains("`"))
        assertTrue(!clean.contains("🚀"))
        assertTrue(!clean.contains("✓"))
        assertTrue(clean.contains("gives"))
        assertTrue(clean.contains("precipitate"))
    }

    @Test
    fun pulley_and_monkeyRope_exactNewtonianMath() {
        val pulley = SciMathEngine.compute(SimId.PULLEY_SYSTEM, mapOf("m1" to 2f, "m2" to 6f), gravity = 10.0)
        // a = (6-2)*10/(6+2) = 5.00 m/s^2, T = 2*2*6*10/8 = 30.00 N
        assertEquals("5.00 m/s²", pulley.headlineValue)
        assertEquals("30.00", pulley.metrics.first { it.labelHinglish.contains("Tension") }.value)

        val monkey = SciMathEngine.compute(SimId.MONKEY_ROPE, mapOf("mass" to 40f, "acc" to 6f, "tbreak" to 600f), gravity = 10.0)
        // T = 40 * (10 + 6) = 640.0 N > 600 N => snaps!
        assertEquals("640.0 N", monkey.headlineValue)
        assertTrue(monkey.statusHinglish.contains("SNAPS"))
    }

    @Test
    fun crystalField_d6StrongVsWeak_exactCfse() {
        val strong = SciMathEngine.compute(SimId.CRYSTAL_FIELD, mapOf("d" to 6f, "strong" to 1f))
        assertEquals("-2.4 Δ₀", strong.headlineValue)
        assertEquals("0", strong.metrics.first { it.labelHinglish.contains("Unpaired") }.value)

        val weak = SciMathEngine.compute(SimId.CRYSTAL_FIELD, mapOf("d" to 6f, "strong" to 0f))
        assertEquals("-0.4 Δ₀", weak.headlineValue)
        assertEquals("4", weak.metrics.first { it.labelHinglish.contains("Unpaired") }.value)
    }

    @Test
    fun rayOptics_at2f_formsEqualRealImage() {
        val res = SciMathEngine.compute(SimId.RAY_OPTICS_3D, mapOf("f" to 15f, "u" to 30f))
        assertEquals("30.0 cm", res.headlineValue)
        assertEquals("Real & Inverted", res.statusHinglish)
    }

    @Test
    fun rankProgression_matchesZeroRattaTiers() {
        assertEquals(1, com.example.engine.GamificationManager.rankForXp(0).level)
        assertEquals(2, com.example.engine.GamificationManager.rankForXp(150).level)
        assertEquals(3, com.example.engine.GamificationManager.rankForXp(400).level)
        assertEquals(4, com.example.engine.GamificationManager.rankForXp(850).level)
        assertEquals("Zero-Ratta AIR Topper", com.example.engine.GamificationManager.rankForXp(850).titleEn)
    }

    @Test
    fun careerLinks_coverAllSimsAndExperiments() {
        SimId.entries.forEach { simId ->
            val link = com.example.engine.CareerInnovationCatalog.forSimulation(simId)
            assertTrue(link.missionTag.isNotBlank())
            assertTrue(link.titleHi.isNotBlank())
        }
        com.example.engine.OLabsExperiment.entries.forEach { exp ->
            val link = com.example.engine.CareerInnovationCatalog.forExperiment(exp)
            assertTrue(link.careerRoleEn.isNotBlank())
        }
    }

    @Test
    fun offlineViva_and_qrFreeDiagramMatcher_workDeterministically() {
        val viva = com.example.engine.VivaAiService().offlineVivaForExperiment(com.example.engine.OLabsExperiment.TITRATION)
        assertEquals(5, viva.questions.size)
        assertTrue(viva.questions.all { it.optionsEn.size == 4 && it.correctIndex in 0..3 })

        val scan = com.example.engine.SnapTo3DAiService().matchOffline("Convex lens flat ray diagram f=15 u=30")
        assertEquals(SimId.RAY_OPTICS_3D, scan.simId)
        assertEquals("2D Diagram", scan.inputType)
    }

    @Test
    fun pcmbAdvancedMath_conicComplexRollingNewman_exactDeterministic() {
        // Conic classification by eccentricity e
        assertTrue(SciMathEngine.compute(SimId.CONIC_LOCUS_3D, mapOf("ecc" to 0.0f)).headlineValue.contains("Circle"))
        assertTrue(SciMathEngine.compute(SimId.CONIC_LOCUS_3D, mapOf("ecc" to 0.7f)).headlineValue.contains("Ellipse"))
        assertTrue(SciMathEngine.compute(SimId.CONIC_LOCUS_3D, mapOf("ecc" to 1.0f)).headlineValue.contains("Parabola"))
        assertTrue(SciMathEngine.compute(SimId.CONIC_LOCUS_3D, mapOf("ecc" to 1.5f)).headlineValue.contains("Hyperbola"))

        // De Moivre: r=1, theta=45, n=4 => 1 ∠ 180° = -1.00 + 0.00i
        val complex = SciMathEngine.compute(SimId.COMPLEX_ARGAND_3D, mapOf("r" to 1.0f, "theta" to 45f, "n" to 4f))
        assertEquals("-1.00 + 0.00i", complex.headlineValue)

        // Solid disc rolling + slipping: v_pure = (v0 + 0.5*w0R) / 1.5 => (12 + 0.5*6) / 1.5 = 10.00 m/s
        val rolling = SciMathEngine.compute(SimId.ROLLING_SLIPPING_3D, mapOf("v0" to 12f, "w0R" to 6f, "mu" to 0.3f), gravity = 10.0)
        assertEquals("10.00 m/s", rolling.headlineValue)

        // Newman conformer strain: 0 deg eclipsed (12.50 kJ/mol), 180 deg anti (0.00 kJ/mol)
        assertEquals("12.50 kJ/mol", SciMathEngine.compute(SimId.NEWMAN_CONFORMERS_3D, mapOf("dihedral" to 0f)).headlineValue)
        assertEquals("0.00 kJ/mol", SciMathEngine.compute(SimId.NEWMAN_CONFORMERS_3D, mapOf("dihedral" to 180f)).headlineValue)
    }

    @Test
    fun cinemaDirector_providesCompleteThreeModeGuidesForAllSims() {
        assertEquals(24, SimId.entries.size)
        SimId.entries.forEach { id ->
            val g = com.example.engine.CinemaDirectorEngine.guideFor(id)
            assertTrue(g.gurujiWhyEn.isNotBlank())
            assertTrue(g.gurujiWhyHi.isNotBlank())
            assertTrue(g.roughSheetTrickEn.isNotEmpty())
            assertTrue(g.roughSheetTrickHi.isNotEmpty())
            assertTrue(g.visualTakeawayEn.isNotBlank())
            assertTrue(g.trapAlertEn.isNotBlank())
            assertTrue(g.desiAnalogEn.isNotBlank())
            assertTrue(g.desiAnalogHi.isNotBlank())
            assertTrue(g.audioDescEn.isNotBlank())
            assertTrue(g.audioDescHi.isNotBlank())
        }
    }

    @Test
    fun unitCinema_nameReactions_and_adminPinHash_workCleanly() {
        val sagas = com.example.engine.UnitCinemaCatalog.sagas
        assertEquals(11, sagas.size)
        assertTrue(sagas.all { it.chapters.isNotEmpty() })
        assertTrue(sagas.all { it.flowChain.isNotBlank() && it.examWeightageEn.isNotBlank() && it.examWeightageHi.isNotBlank() })
        assertTrue(sagas.all { it.shortNotesEn.isNotEmpty() && it.shortNotesHi.isNotEmpty() })
        assertTrue(sagas.all { saga -> saga.chapters.all { it.weightageTag.isNotBlank() } })
        assertEquals(12, com.example.engine.NameReactionCatalog.reactions.size)
        assertTrue(com.example.engine.NameReactionCatalog.boardBlueprints.size >= 4)

        val h1 = com.example.engine.AdminStore.sha256Salted("2027")
        val h2 = com.example.engine.AdminStore.sha256Salted("2027")
        val h3 = com.example.engine.AdminStore.sha256Salted("9999")
        assertEquals(h1, h2)
        assertTrue(h1 != h3 && h1.length == 64)
    }

    @Test
    fun qrStudyPoster_and_microQaChecklist_verifyCleanly() {
        val qr = com.example.engine.StudyPosterExporter.buildQrMatrix("https://github.com/anmolawasthi054-arch/bharat-ai-visual-lab", 128)
        assertEquals(128, qr.size)
        assertEquals(128, qr[0].size)
        val hasDark = qr.any { row -> row.any { it } }
        val hasLight = qr.any { row -> row.any { !it } }
        assertTrue(hasDark && hasLight)

        assertEquals("v0.2.0-lab-beta", com.example.engine.AdminStore.APP_VERSION_TAG)
        assertEquals(6, com.example.engine.AdminStore.microQaItems.size)
        assertEquals(
            com.example.engine.GamificationManager.dailyTipsEn.size,
            com.example.engine.GamificationManager.dailyTipsHi.size
        )
        assertTrue(com.example.engine.GamificationManager.dailyTipsEn.isNotEmpty())
    }
}
