package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.engine.NcertCatalog
import com.example.engine.OLabsExperiment
import com.example.model.FlameSalt
import com.example.model.SimId
import com.example.ui.canvas3d.Camera3D
import com.example.ui.canvas3d.drawCardiac3D
import com.example.ui.canvas3d.drawDnaHelix3D
import com.example.ui.canvas3d.drawElectricDipole3D
import com.example.ui.canvas3d.drawEnzyme3D
import com.example.ui.canvas3d.drawExtraSimulation
import com.example.ui.canvas3d.drawHistologySlideLab
import com.example.ui.canvas3d.drawInclinedPlane3D
import com.example.ui.canvas3d.drawMetreBridgeLab
import com.example.ui.canvas3d.drawPcmbAdvancedScene
import com.example.ui.canvas3d.drawPrecipitateLab3D
import com.example.ui.canvas3d.drawProjectile3D
import com.example.ui.canvas3d.drawRayOpticsBenchLab
import com.example.ui.canvas3d.drawSaltAnalysisLab
import com.example.ui.canvas3d.drawScrewGaugeLab
import com.example.ui.canvas3d.drawSn23D
import com.example.ui.canvas3d.drawTitrationLab
import com.example.ui.canvas3d.drawVsepr3D
import com.example.ui.theme.VoidObsidian

/**
 * Crisp, zero-data procedural 3D apparatus preview thumbnail for all 24 PCMB simulations.
 * Gives the app an OLabs-inspired visual-first thumbnail grid with minimal text clutter.
 */
@Composable
fun SimPreviewThumbnail(
    simId: SimId,
    accent: Color,
    modifier: Modifier = Modifier,
    progress: Float = 0.42f
) {
    val params = remember(simId) { NcertCatalog.defaultParams(simId) }
    val cam = remember(simId) { Camera3D(yaw = 0.42f, pitch = 0.24f, zoom = 0.78f) }

    Box(
        modifier = modifier.background(
            Brush.radialGradient(
                listOf(accent.copy(alpha = 0.22f), Color(0xFF0E1A30), VoidObsidian)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            runCatching {
                when (simId) {
                    SimId.PROJECTILE -> drawProjectile3D(cam, params, progress, 9.8)
                    SimId.INCLINED_PLANE -> drawInclinedPlane3D(cam, params, progress, 9.8)
                    SimId.ELECTRIC_DIPOLE -> drawElectricDipole3D(cam, params, progress)
                    SimId.SN2_MECHANISM -> drawSn23D(cam, progress)
                    SimId.VSEPR_SHAPES -> drawVsepr3D(cam, params)
                    SimId.PRECIPITATE_LAB -> drawPrecipitateLab3D(cam, params, progress)
                    SimId.DNA_HELIX -> drawDnaHelix3D(cam, params, progress)
                    SimId.ENZYME_DOCKING -> drawEnzyme3D(cam, params, progress)
                    SimId.CARDIAC_CYCLE -> drawCardiac3D(cam, progress)
                    SimId.CALC_SURFACE_3D,
                    SimId.VECTOR_PLANES_3D,
                    SimId.CONIC_LOCUS_3D,
                    SimId.COMPLEX_ARGAND_3D,
                    SimId.ROLLING_SLIPPING_3D,
                    SimId.NEWMAN_CONFORMERS_3D -> drawPcmbAdvancedScene(simId, cam, params, progress, isLiteMode = true)
                    else -> drawExtraSimulation(simId, cam, params, progress, 9.8)
                }
            }
        }
    }
}

/**
 * Crisp apparatus preview thumbnail for all 6 OLabs practical experiments.
 */
@Composable
fun OLabsPreviewThumbnail(
    exp: OLabsExperiment,
    modifier: Modifier = Modifier,
    progress: Float = 0.35f
) {
    Box(
        modifier = modifier.background(
            Brush.radialGradient(listOf(Color(0xFF1A2942), VoidObsidian))
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            runCatching {
                when (exp) {
                    OLabsExperiment.TITRATION -> drawTitrationLab(19.5f, false, progress)
                    OLabsExperiment.SALT_ANALYSIS -> drawSaltAnalysisLab(FlameSalt.CU, 820f, false, progress)
                    OLabsExperiment.SCREW_GAUGE -> drawScrewGaugeLab(4.25f, false, progress)
                    OLabsExperiment.METRE_BRIDGE -> drawMetreBridgeLab(50f, false, progress)
                    OLabsExperiment.RAY_OPTICS_BENCH -> drawRayOpticsBenchLab(35f, false, progress)
                    OLabsExperiment.HISTOLOGY_SLIDE -> drawHistologySlideLab(0.65f, false, progress)
                }
            }
        }
    }
}
