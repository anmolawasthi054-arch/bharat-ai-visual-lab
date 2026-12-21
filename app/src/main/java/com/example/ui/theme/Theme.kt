package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ObsidianGoldColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = VoidObsidian,
    primaryContainer = GoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = ChemistryEmerald,
    onSecondary = VoidObsidian,
    secondaryContainer = ChemistryEmeraldContainer,
    onSecondaryContainer = ChemistryEmerald,
    tertiary = PhysicsCyan,
    onTertiary = VoidObsidian,
    tertiaryContainer = PhysicsCyanContainer,
    onTertiaryContainer = PhysicsCyan,
    background = VoidObsidian,
    onBackground = TextPrimary,
    surface = DeepNavy,
    onSurface = TextPrimary,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = CardSlate,
    surfaceContainerHigh = ElevatedSlate,
    surfaceContainerHighest = SurfaceStroke,
    outline = SurfaceStroke,
    outlineVariant = ElevatedSlate,
    error = DangerRed,
    onError = VoidObsidian
)

private val VigyanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Vigyan3DTheme(
    isHindi: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ObsidianGoldColorScheme,
        typography = buildAppTypography(isHindi),
        shapes = VigyanShapes,
        content = content
    )
}
