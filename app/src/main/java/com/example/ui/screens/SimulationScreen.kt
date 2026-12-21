package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.CareerInnovationCatalog
import com.example.engine.CinemaDirectorEngine
import com.example.engine.NcertCatalog
import com.example.engine.SciMathEngine
import com.example.model.AppLanguage
import com.example.model.LabReaction
import com.example.model.SimId
import com.example.model.ViewMode
import com.example.ui.UiState
import com.example.ui.canvas3d.Camera3D
import com.example.ui.canvas3d.drawCardiac2D
import com.example.ui.canvas3d.drawCardiac3D
import com.example.ui.canvas3d.drawDnaHelix2D
import com.example.ui.canvas3d.drawDnaHelix3D
import com.example.ui.canvas3d.drawElectricDipole2D
import com.example.ui.canvas3d.drawElectricDipole3D
import com.example.ui.canvas3d.drawEnzyme2D
import com.example.ui.canvas3d.drawEnzyme3D
import com.example.ui.canvas3d.drawExtraSimulation
import com.example.ui.canvas3d.drawInclinedPlane2D
import com.example.ui.canvas3d.drawInclinedPlane3D
import com.example.ui.canvas3d.drawPcmbAdvancedScene
import com.example.ui.canvas3d.drawPrecipitateLab2D
import com.example.ui.canvas3d.drawPrecipitateLab3D
import com.example.ui.canvas3d.drawProjectile2D
import com.example.ui.canvas3d.drawProjectile3D
import com.example.ui.canvas3d.drawSn22D
import com.example.ui.canvas3d.drawSn23D
import com.example.ui.canvas3d.drawVsepr2D
import com.example.ui.canvas3d.drawVsepr3D
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.LiteGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian
import kotlin.math.roundToInt

private enum class SolutionTab { CINEMA, GURUJI, TRICK }

@Composable
fun SimulationScreen(
    uiState: UiState,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSetViewMode: (ViewMode) -> Unit,
    onUpdateParam: (String, Float) -> Unit,
    onSaveVault: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onTakeViva: () -> Unit = {},
    onToggleProjectorMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val meta = remember(uiState.activeSimId) { NcertCatalog.byId(uiState.activeSimId) }
    val isHindi = uiState.language == AppLanguage.HINDI
    val accent = subjectColor(meta.subject)
    val computed = remember(uiState.activeSimId, uiState.params, uiState.gravity) {
        SciMathEngine.compute(uiState.activeSimId, uiState.params, uiState.gravity)
    }

    var camera by remember(uiState.activeSimId) {
        mutableStateOf(
            when (uiState.activeSimId) {
                SimId.PROJECTILE -> Camera3D(yaw = 0.25f, pitch = 0.22f, zoom = 1.0f)
                SimId.INCLINED_PLANE -> Camera3D(yaw = 0.42f, pitch = 0.26f, zoom = 1.0f)
                SimId.DNA_HELIX -> Camera3D(yaw = 0.35f, pitch = 0.14f, zoom = 1.0f)
                SimId.SN2_MECHANISM -> Camera3D(yaw = 0.28f, pitch = 0.20f, zoom = 1.0f)
                else -> Camera3D(yaw = 0.45f, pitch = 0.28f, zoom = 1.0f)
            }
        )
    }

    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var progress by remember(uiState.activeSimId) { mutableFloatStateOf(0.0f) }
    var showDerivation by remember { mutableStateOf(true) }
    var autoDirector by remember { mutableStateOf(true) }
    var autoNarrate by remember { mutableStateOf(false) }
    var xrayVision by remember { mutableStateOf(false) }
    var showDesiAnalog by remember { mutableStateOf(false) }
    var activeTab by remember(uiState.activeSimId) { mutableStateOf(SolutionTab.CINEMA) }
    var lastSpokenScene by remember(uiState.activeSimId) { mutableStateOf(-1) }

    val guide = remember(uiState.activeSimId) { CinemaDirectorEngine.guideFor(uiState.activeSimId) }
    val sceneIdx = when {
        progress < 0.34f -> 0
        progress < 0.67f -> 1
        else -> 2
    }

    // Continuous 60fps simulation clock + Auto-Camera Director transitions
    LaunchedEffect(isPlaying, speed, uiState.activeSimId, uiState.params, autoDirector, uiState.viewMode) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        val cycleSec = when (uiState.activeSimId) {
            SimId.CARDIAC_CYCLE -> (60f / (uiState.params["hr"] ?: 75f)).coerceIn(0.4f, 1.5f) * 2.2f
            SimId.DNA_HELIX -> 10.0f
            SimId.PROJECTILE -> 4.2f
            else -> 6.0f
        }
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    progress = (progress + (dt * speed / cycleSec)) % 1f
                    if (autoDirector && uiState.viewMode == ViewMode.VIEW_3D) {
                        val (tYaw, tPitch, tZoom) = when {
                            progress < 0.34f -> Triple(0.28f, 0.22f, 0.96f)
                            progress < 0.67f -> Triple(0.62f, 0.34f, 1.14f)
                            else -> Triple(-0.22f, 0.18f, 1.05f)
                        }
                        val k = (dt * 1.6f).coerceIn(0f, 0.08f)
                        camera = camera.copy(
                            yaw = camera.yaw + (tYaw - camera.yaw) * k,
                            pitch = camera.pitch + (tPitch - camera.pitch) * k,
                            zoom = camera.zoom + (tZoom - camera.zoom) * k
                        )
                    }
                }
                lastNanos = now
            }
        }
    }

    val currentPhase = meta.phases.firstOrNull { progress >= it.startProgress && progress <= it.endProgress }
        ?: meta.phases.first()

    LaunchedEffect(sceneIdx, autoNarrate, isPlaying, isHindi) {
        if (autoNarrate && isPlaying && sceneIdx != lastSpokenScene) {
            lastSpokenScene = sceneIdx
            onSpeak(if (isHindi) currentPhase.scriptHindi else currentPhase.scriptHinglish)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("sim_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    text = if (isHindi) meta.titleHindi else meta.titleHinglish,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isHindi) "${meta.ncertClass} • ${meta.ncertChapterHindi}" else "${meta.ncertClass} • ${meta.ncertChapterHinglish}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleLanguage,
                modifier = Modifier.testTag("sim_language_toggle")
            ) {
                Icon(Icons.Default.Translate, contentDescription = "Switch Hindi/Hinglish", tint = PhysicsCyan)
            }
            IconButton(
                onClick = onSaveVault,
                modifier = Modifier.testTag("save_to_vault_button")
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = "Save to Vault", tint = BiologyAmber)
            }
        }

        // Strict NCERT Grounded Badge + Projector & 2D/3D Toggle
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = ChemistryEmeraldContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = VerifiedMint, modifier = Modifier.size(14.dp))
                    Text(
                        text = "NCERT • ${meta.ncertPageRef}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VerifiedMint,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            // Sarkari Teacher Smart-Class Projector Mode toggle
            Surface(
                onClick = onToggleProjectorMode,
                shape = RoundedCornerShape(12.dp),
                color = if (uiState.projectorMode) GoldContainer else ElevatedSlate,
                border = BorderStroke(1.dp, if (uiState.projectorMode) LuxuryGold else SurfaceStroke),
                modifier = Modifier.testTag("projector_mode_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.School, null, tint = if (uiState.projectorMode) LuxuryGold else TextSecondary, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (uiState.projectorMode) (if (isHindi) "प्रोजेक्टर: ON" else "Projector: ON") else (if (isHindi) "शिक्षक मोड" else "Teacher Mode"),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.projectorMode) ChampagneGold else TextSecondary
                    )
                }
            }
            // Seamless 3D / 2D Switch
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    ViewModeChip(
                        active = uiState.viewMode == ViewMode.VIEW_3D,
                        label = "3D",
                        accent = accent,
                        icon = Icons.Default.ViewInAr,
                        tag = "toggle_3d_view",
                        onClick = { onSetViewMode(ViewMode.VIEW_3D) }
                    )
                    ViewModeChip(
                        active = uiState.viewMode == ViewMode.VIEW_2D,
                        label = "2D",
                        accent = accent,
                        icon = Icons.Outlined.Analytics,
                        tag = "toggle_2d_view",
                        onClick = { onSetViewMode(ViewMode.VIEW_2D) }
                    )
                }
            }
        }

        // Interactive 3D / 2D Viewport Card (expands in Sarkari Teacher Projector Mode!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (uiState.projectorMode) 430.dp else 310.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(if (xrayVision) Color(0xFF0A2438) else Color(0xFF171B2B), VoidObsidian)
                    )
                )
                .pointerInput(uiState.viewMode, uiState.activeSimId) {
                    if (uiState.viewMode == ViewMode.VIEW_3D) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            camera = camera.copy(
                                yaw = camera.yaw + pan.x * 0.0085f,
                                pitch = (camera.pitch + pan.y * 0.0065f).coerceIn(-1.25f, 1.25f),
                                zoom = (camera.zoom * zoom).coerceIn(0.60f, 2.2f)
                            )
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val isPcmbNew = uiState.activeSimId == SimId.CALC_SURFACE_3D ||
                    uiState.activeSimId == SimId.VECTOR_PLANES_3D ||
                    uiState.activeSimId == SimId.CONIC_LOCUS_3D ||
                    uiState.activeSimId == SimId.COMPLEX_ARGAND_3D ||
                    uiState.activeSimId == SimId.ROLLING_SLIPPING_3D ||
                    uiState.activeSimId == SimId.NEWMAN_CONFORMERS_3D
                when (uiState.viewMode) {
                    ViewMode.VIEW_3D -> when (uiState.activeSimId) {
                        SimId.PROJECTILE -> drawProjectile3D(camera, uiState.params, progress, uiState.gravity)
                        SimId.INCLINED_PLANE -> drawInclinedPlane3D(camera, uiState.params, progress, uiState.gravity)
                        SimId.ELECTRIC_DIPOLE -> drawElectricDipole3D(camera, uiState.params, progress)
                        SimId.SN2_MECHANISM -> drawSn23D(camera, progress)
                        SimId.VSEPR_SHAPES -> drawVsepr3D(camera, uiState.params)
                        SimId.PRECIPITATE_LAB -> drawPrecipitateLab3D(camera, uiState.params, progress)
                        SimId.DNA_HELIX -> drawDnaHelix3D(camera, uiState.params, progress)
                        SimId.ENZYME_DOCKING -> drawEnzyme3D(camera, uiState.params, progress)
                        SimId.CARDIAC_CYCLE -> drawCardiac3D(camera, progress)
                        else -> if (isPcmbNew) {
                            drawPcmbAdvancedScene(uiState.activeSimId, camera, uiState.params, progress, isLiteMode = uiState.liteMode)
                        } else {
                            drawExtraSimulation(uiState.activeSimId, camera, uiState.params, progress, uiState.gravity)
                        }
                    }
                    ViewMode.VIEW_2D -> when (uiState.activeSimId) {
                        SimId.PROJECTILE -> drawProjectile2D(uiState.params, progress, uiState.gravity)
                        SimId.INCLINED_PLANE -> drawInclinedPlane2D(uiState.params, progress, uiState.gravity)
                        SimId.ELECTRIC_DIPOLE -> drawElectricDipole2D(uiState.params)
                        SimId.SN2_MECHANISM -> drawSn22D(progress)
                        SimId.VSEPR_SHAPES -> drawVsepr2D(uiState.params)
                        SimId.PRECIPITATE_LAB -> drawPrecipitateLab2D(uiState.params)
                        SimId.DNA_HELIX -> drawDnaHelix2D(uiState.params)
                        SimId.ENZYME_DOCKING -> drawEnzyme2D(uiState.params)
                        SimId.CARDIAC_CYCLE -> drawCardiac2D(uiState.params, progress)
                        else -> if (isPcmbNew) {
                            drawPcmbAdvancedScene(uiState.activeSimId, camera, uiState.params, progress, isLiteMode = uiState.liteMode)
                        } else {
                            drawExtraSimulation(uiState.activeSimId, camera, uiState.params, progress, uiState.gravity)
                        }
                    }
                }
                // X-Ray Cross-Section Wireframe Grid & Internal Vector Callout Overlay
                if (xrayVision) {
                    val step = 36f
                    val col = PhysicsCyan.copy(alpha = 0.24f)
                    var gx = 0f
                    while (gx < size.width) {
                        drawLine(col, androidx.compose.ui.geometry.Offset(gx, 0f), androidx.compose.ui.geometry.Offset(gx, size.height), 1f)
                        gx += step
                    }
                    var gy = 0f
                    while (gy < size.height) {
                        drawLine(col, androidx.compose.ui.geometry.Offset(0f, gy), androidx.compose.ui.geometry.Offset(size.width, gy), 1f)
                        gy += step
                    }
                    drawCircle(
                        color = LuxuryGold.copy(alpha = 0.7f),
                        radius = 22f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.5f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                    )
                }
            }

            // X-Ray HUD badge when active
            if (xrayVision) {
                Surface(
                    color = VoidObsidian.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PhysicsCyan),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
                ) {
                    Text(
                        text = "X-RAY: ${meta.primaryFormula} • ${computed.headlineValue}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = PhysicsCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Scene Pill Indicator (Top-Left) + Optional Gramin Lite Badge (Top-Right)
            Surface(
                color = VoidObsidian.copy(alpha = 0.78f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                val sceneLabel = when (sceneIdx) {
                    0 -> if (isHindi) "दृश्य 1/3 • परिचय" else "Scene 1/3 • Setup"
                    1 -> if (isHindi) "दृश्य 2/3 • क्रिया" else "Scene 2/3 • Action"
                    else -> if (isHindi) "दृश्य 3/3 • निष्कर्ष" else "Scene 3/3 • Climax"
                }
                Text(
                    text = sceneLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
            if (uiState.liteMode) {
                Surface(
                    color = LiteGreen.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, LiteGreen.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.DataSaverOn, null, tint = LiteGreen, modifier = Modifier.size(13.dp))
                        Text(
                            text = "<50 KB • 0 Video • 60fps",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiteGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Reset camera icon & gesture hint overlay in 3D mode
            if (uiState.viewMode == ViewMode.VIEW_3D) {
                Surface(
                    color = VoidObsidian.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "360° घुमाएँ • पिंच ज़ूम" else "Drag 360° • Pinch Zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = { camera = Camera3D(yaw = 0.35f, pitch = 0.24f, zoom = 1.0f) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .testTag("reset_camera_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(VoidObsidian.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "Reset 3D camera", tint = accent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Movie Playback + Scrub + Voice Director Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SurfaceStroke)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.testTag("play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = accent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        IconButton(
                            onClick = { progress = 0f },
                            modifier = Modifier.testTag("replay_button")
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Restart", tint = TextSecondary)
                        }
                        // Speed Cycle Pill
                        Surface(
                            onClick = {
                                speed = when (speed) {
                                    0.5f -> 1.0f
                                    1.0f -> 2.0f
                                    else -> 0.5f
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            modifier = Modifier.testTag("speed_toggle_button")
                        ) {
                            Text(
                                text = "${if (speed == 0.5f) "0.5x" else if (speed == 1.0f) "1x" else "2x"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BiologyAmber,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Hinglish / Hindi Voice Director Button
                    Button(
                        onClick = {
                            if (isSpeaking) onStopSpeak()
                            else onSpeak(if (isHindi) currentPhase.scriptHindi else currentPhase.scriptHinglish)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSpeaking) BiologyAmber else accent,
                            contentColor = VoidObsidian
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("voice_director_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Voice narration",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (isSpeaking) (if (isHindi) "रोकें" else "Stop") else (if (isHindi) "सुनें" else "Voice"),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Timeline Scrub Bar
                Slider(
                    value = progress,
                    onValueChange = {
                        isPlaying = false
                        progress = it
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = ElevatedSlate
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("timeline_slider")
                )

                // Cinema Auto-Director & Auto-Narrate Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = autoDirector,
                        onClick = { autoDirector = !autoDirector },
                        label = { Text(if (isHindi) "ऑटो-कैमरा: ${if (autoDirector) "ON" else "OFF"}" else "Auto-Director: ${if (autoDirector) "ON" else "OFF"}") },
                        leadingIcon = { Icon(Icons.Default.Videocam, null, Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = ChampagneGold,
                            selectedLeadingIconColor = LuxuryGold
                        ),
                        modifier = Modifier.testTag("auto_director_toggle")
                    )
                    FilterChip(
                        selected = autoNarrate,
                        onClick = { autoNarrate = !autoNarrate },
                        label = { Text(if (isHindi) "ऑटो-वॉइस: ${if (autoNarrate) "ON" else "OFF"}" else "Auto-Narrate: ${if (autoNarrate) "ON" else "OFF"}") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChemistryEmeraldContainer,
                            selectedLabelColor = VerifiedMint,
                            selectedLeadingIconColor = VerifiedMint
                        ),
                        modifier = Modifier.testTag("auto_narrate_toggle")
                    )
                    FilterChip(
                        selected = xrayVision,
                        onClick = { xrayVision = !xrayVision },
                        label = { Text(if (isHindi) "X-Ray दृश्य" else "X-Ray Vision") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF0A2A42),
                            selectedLabelColor = PhysicsCyan
                        ),
                        modifier = Modifier.testTag("xray_vision_toggle")
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            progress = 0f
                            isPlaying = true
                        },
                        label = { Text(if (isHindi) "री-शूट सीन" else "Re-Shoot Scene") },
                        leadingIcon = { Icon(Icons.Default.Replay, null, Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("reshoot_scene_button")
                    )
                    if (uiState.divyangMode) {
                        FilterChip(
                            selected = false,
                            onClick = { onSpeak(if (isHindi) guide.audioDescHi else guide.audioDescEn) },
                            label = { Text(if (isHindi) "ऑडियो विवरण सुनें" else "Audio-Describe 3D") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("divyang_describe_button")
                        )
                    }
                }

                // Current phase narrator script preview
                Surface(color = DeepNavy, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isHindi) currentPhase.titleHindi else currentPhase.titleHinglish,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        Text(
                            text = if (isHindi) currentPhase.scriptHindi else currentPhase.scriptHinglish,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // 3-Mode Switchable Solution Tabs (3D Cinema | Guruji Mode | Rough-Sheet Trick)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeTab == SolutionTab.CINEMA,
                onClick = { activeTab = SolutionTab.CINEMA },
                label = { Text(if (isHindi) "1. 3D सिनेमा" else "1. 3D Cinema") },
                leadingIcon = { Icon(Icons.Default.Movie, null, Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold, selectedLeadingIconColor = LuxuryGold),
                modifier = Modifier.testTag("tab_cinema")
            )
            FilterChip(
                selected = activeTab == SolutionTab.GURUJI,
                onClick = { activeTab = SolutionTab.GURUJI },
                label = { Text(if (isHindi) "2. गुरुजी मोड" else "2. Guruji Mode") },
                leadingIcon = { Icon(Icons.Default.School, null, Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold, selectedLeadingIconColor = LuxuryGold),
                modifier = Modifier.testTag("tab_guruji")
            )
            FilterChip(
                selected = activeTab == SolutionTab.TRICK,
                onClick = { activeTab = SolutionTab.TRICK },
                label = { Text(if (isHindi) "3. रफ़-शीट ट्रिक" else "3. Rough-Sheet Trick") },
                leadingIcon = { Icon(Icons.Default.Bolt, null, Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold, selectedLeadingIconColor = LuxuryGold),
                modifier = Modifier.testTag("tab_trick")
            )
        }

        if (activeTab == SolutionTab.GURUJI) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.School, null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
                            Text(
                                text = if (isHindi) "गुरुजी शिक्षक व्याख्या" else "Guruji Teacher Explanation",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                        }
                        IconButton(
                            onClick = {
                                val text = if (showDesiAnalog) {
                                    if (isHindi) guide.desiAnalogHi else guide.desiAnalogEn
                                } else {
                                    if (isHindi) guide.gurujiWhyHi else guide.gurujiWhyEn
                                }
                                onSpeak(text)
                            },
                            modifier = Modifier.testTag("guruji_speak_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read Guruji explanation", tint = LuxuryGold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showDesiAnalog,
                            onClick = { showDesiAnalog = false },
                            label = { Text(if (isHindi) "शिक्षक शैली" else "Teacher Style") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold)
                        )
                        FilterChip(
                            selected = showDesiAnalog,
                            onClick = { showDesiAnalog = true },
                            label = { Text(if (isHindi) "देसी / सरल बोलचाल" else "Desi / Bolchal") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChemistryEmeraldContainer, selectedLabelColor = VerifiedMint),
                            modifier = Modifier.testTag("desi_mode_toggle")
                        )
                    }
                    Text(
                        text = if (showDesiAnalog) {
                            if (isHindi) guide.desiAnalogHi else guide.desiAnalogEn
                        } else {
                            if (isHindi) guide.gurujiWhyHi else guide.gurujiWhyEn
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }
        }

        if (activeTab == SolutionTab.TRICK) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Bolt, null, tint = VerifiedMint, modifier = Modifier.size(22.dp))
                        Text(
                            text = if (isHindi) "परीक्षा-हॉल सेकंडों की रफ़-शीट ट्रिक" else "Exam-Hall Within-Second Rough-Sheet Trick",
                            style = MaterialTheme.typography.titleMedium,
                            color = VerifiedMint
                        )
                    }
                    val tricks = if (isHindi) guide.roughSheetTrickHi else guide.roughSheetTrickEn
                    tricks.forEach { t ->
                        Surface(color = VoidObsidian, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = t,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChampagneGold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sarkari Teacher 5-Minute Live Classroom Viva Quiz strip when Projector Mode is active
        if (uiState.projectorMode) {
            Card(
                colors = CardDefaults.cardColors(containerColor = GoldContainer),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, LuxuryGold)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isHindi) "शिक्षक स्मार्ट-क्लास • 5-मिनट लाइव प्रश्नोत्तरी" else "Teacher Smart-Class • 5-Min Live Classroom Quiz",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHindi) "छात्रों से पूछें: मुख्य सूत्र ${meta.primaryFormula} में स्लाइडर बढ़ाने पर परिणाम कैसे बदलता है?" else "Ask class: In ${meta.primaryFormula}, what happens to ${computed.headlineLabelHinglish} when you double the main slider?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isHindi) "त्वरित उत्तर जाँच: ${computed.headlineValue}" else "Live Answer Check: ${computed.headlineValue}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = VerifiedMint
                    )
                }
            }
        }

        // Flagship Take 3D Viva-Voce AI Examiner Button
        Button(
            onClick = onTakeViva,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
            modifier = Modifier.fillMaxWidth().testTag("sim_take_viva_button")
        ) {
            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = if (isHindi) "3D AI वाइवा दें व प्रमाण-पत्र जीतें (5 प्रश्न)" else "Take 3D Viva-Voce AI Examiner (5 Qs • Cert)",
                fontWeight = FontWeight.Bold
            )
        }

        // Exact Zero-Error Computed Headline & Metrics Grid
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) computed.headlineLabelHindi else computed.headlineLabelHinglish,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Text(
                            text = computed.headlineValue,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.headlineMedium,
                            color = accent
                        )
                    }
                    Surface(color = ElevatedSlate, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = if (isHindi) computed.statusHindi else computed.statusHinglish,
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedMint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // 2x2 Metrics Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    computed.metrics.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { m ->
                                Surface(
                                    color = VoidObsidian,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = if (isHindi) m.labelHindi else m.labelHinglish,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${m.value} ${m.unit}".trim(),
                                            fontFamily = MonoFontFamily,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reaction selector chips ONLY for Precipitate & Gas Lab
        if (uiState.activeSimId == SimId.PRECIPITATE_LAB) {
            val activeRxnIdx = (uiState.params["rxn"] ?: 0f).roundToInt()
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) "अभिक्रिया चुनें (NCERT रंग)" else "Select Reagent Mix (Exact NCERT Color)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LabReaction.entries.forEach { rxn ->
                            FilterChip(
                                selected = activeRxnIdx == rxn.id,
                                onClick = {
                                    onUpdateParam("rxn", rxn.id.toFloat())
                                    progress = 0f
                                    isPlaying = true
                                },
                                label = { Text("${rxn.reagentA} + ${rxn.reagentB}") },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(Color(rxn.pptColorHex))
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElevatedSlate,
                                    selectedLabelColor = ChemistryEmerald
                                )
                            )
                        }
                    }
                }
            }
        }

        // Live "What-If" Sliders Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SurfaceStroke)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isHindi) "लाइव 'क्या होगा अगर' स्लाइडर्स" else "Live What-If Controls",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                meta.sliders.forEach { spec ->
                    val currentVal = uiState.params[spec.key] ?: spec.defaultValue
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isHindi) spec.labelHindi else spec.labelHinglish,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = if (spec.step >= 1f || spec.unit == "°" || spec.unit == "K" || spec.unit == "BPM") {
                                    "${currentVal.roundToInt()} ${spec.unit}".trim()
                                } else {
                                    "${SciMathEngine.fmt(currentVal.toDouble(), 2)} ${spec.unit}".trim()
                                },
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                        }
                        Slider(
                            value = currentVal,
                            onValueChange = { raw ->
                                val stepped = if (spec.step >= 1f) raw.roundToInt().toFloat() else raw
                                onUpdateParam(spec.key, stepped)
                            },
                            valueRange = spec.min..spec.max,
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = ElevatedSlate
                            ),
                            modifier = Modifier.testTag("slider_${spec.key}")
                        )
                    }
                }
            }
        }

        // Expandable Step-by-Step Zero-Error Derivation + NCERT Exam Points
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SurfaceStroke)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "चरण-दर-चरण गणना व NCERT बिंदु" else "Step-by-Step Math & NCERT Notes",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    IconButton(onClick = { showDerivation = !showDerivation }) {
                        Icon(
                            if (showDerivation) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle derivation",
                            tint = TextSecondary
                        )
                    }
                }
                AnimatedVisibility(visible = showDerivation) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        computed.derivation.forEach { step ->
                            Surface(color = VoidObsidian, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(step.label, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                                    Text(step.expression, fontFamily = MonoFontFamily, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val notes = if (isHindi) meta.keyNotesHindi else meta.keyNotesHinglish
                        notes.forEach { note ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Text("•", color = VerifiedMint, fontWeight = FontWeight.Bold)
                                Text(note, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Unified Master Summary Card (अंतिम निचोड़)
        Card(
            colors = CardDefaults.cardColors(containerColor = GoldContainer),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.2.dp, LuxuryGold),
            modifier = Modifier.fillMaxWidth().testTag("master_summary_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isHindi) "अंतिम निचोड़ (Master Summary)" else "Unified Master Summary (अंतिम निचोड़)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "👁️ " + if (isHindi) guide.visualTakeawayHi else guide.visualTakeawayEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Surface(color = VoidObsidian, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = meta.primaryFormula,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VerifiedMint,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Warning, null, tint = DangerRed, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isHindi) guide.trapAlertHi else guide.trapAlertEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = DangerRed
                    )
                }
                Button(
                    onClick = onSaveVault,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                    modifier = Modifier.fillMaxWidth().testTag("master_summary_save_button")
                ) {
                    Icon(Icons.Default.BookmarkAdd, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (isHindi) "ऑफ़लाइन सेव करें (वॉल्ट)" else "Save Offline to Vault", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Concept-to-Career & NEP 2020 Real-World Linker Card
        val careerLink = remember(uiState.activeSimId) { CareerInnovationCatalog.forSimulation(uiState.activeSimId) }
        CareerInnovationCard(link = careerLink, isHindi = isHindi)
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ViewModeChip(
    active: Boolean,
    label: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (active) accent else Color.Transparent,
        modifier = Modifier.testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) VoidObsidian else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) VoidObsidian else TextSecondary
            )
        }
    }
}
