package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CosmosDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DeepSpaceVoid,
    primaryContainer = CyanDeep,
    onPrimaryContainer = StarlightWhite,
    secondary = SolarGold,
    onSecondary = DeepSpaceVoid,
    secondaryContainer = AmberGlow,
    onSecondaryContainer = DeepSpaceVoid,
    tertiary = WormholeViolet,
    onTertiary = StarlightWhite,
    tertiaryContainer = DeepViolet,
    onTertiaryContainer = StarlightWhite,
    background = DeepSpaceVoid,
    onBackground = StarlightText,
    surface = NebulaPanel,
    onSurface = StarlightText,
    surfaceVariant = ObservatoryCard,
    onSurfaceVariant = MutedNebula,
    surfaceContainerHigh = ElevatedHudSurface,
    outline = SubtleGlassBorder,
    outlineVariant = DimOutline,
    error = CrimsonSupernova,
    onError = StarlightWhite
)

@Composable
fun CosmosTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmosDarkColorScheme,
        typography = CosmosTypography,
        content = content
    )
}
