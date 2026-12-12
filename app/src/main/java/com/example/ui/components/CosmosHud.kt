package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cyclone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LabelOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CosmicRegion
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NebulaPanel
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.SubtleGlassBorder
import com.example.ui.theme.TelemetryEmerald
import com.example.ui.theme.WormholeViolet
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CosmosTopHud(
    currentRegion: CosmicRegion,
    onSelectRegion: (CosmicRegion) -> Unit,
    onOpenLiveFeed: () -> Unit,
    onResetCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "live_dot")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Brand Badge + Action Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // COSMOS 3D Live Brand Badge
            Surface(
                shape = CircleShape,
                color = NebulaPanel.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, SubtleGlassBorder),
                modifier = Modifier.testTag("brand_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(TelemetryEmerald.copy(alpha = pulseAlpha))
                    )
                    Text(
                        text = stringResource(R.string.brand_badge_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = StarlightWhite
                    )
                }
            }

            // Right Action Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudPillButton(
                    icon = Icons.Rounded.SatelliteAlt,
                    label = stringResource(R.string.action_live_feed),
                    contentDescription = stringResource(R.string.cd_live_feed_button),
                    isActive = false,
                    accentColor = ElectricCyan,
                    onClick = onOpenLiveFeed,
                    modifier = Modifier.testTag("live_feed_button")
                )
                HudPillButton(
                    icon = Icons.Rounded.Refresh,
                    label = stringResource(R.string.action_reset_camera),
                    contentDescription = stringResource(R.string.cd_reset_camera_button),
                    isActive = false,
                    accentColor = ElectricCyan,
                    onClick = onResetCamera,
                    modifier = Modifier.testTag("reset_camera_button")
                )
            }
        }

        // Row 2: Cosmic Region Switcher Bar
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("region_selector_bar"),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CosmicRegion.entries, key = { it.name }) { region ->
                val active = region == currentRegion
                val icon = regionIcon(region)
                val accent = when (region) {
                    CosmicRegion.SOLAR -> SolarGold
                    CosmicRegion.WORMHOLE -> WormholeViolet
                    else -> ElectricCyan
                }
                HudPillButton(
                    icon = icon,
                    label = stringResource(region.labelRes),
                    contentDescription = stringResource(region.labelRes),
                    isActive = active,
                    accentColor = accent,
                    onClick = { onSelectRegion(region) },
                    modifier = Modifier.testTag("region_chip_${region.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun CosmosBottomControls(
    isPlaying: Boolean,
    simSpeed: Float,
    showOrbits: Boolean,
    showLabels: Boolean,
    showOrbitsOption: Boolean,
    onTogglePlayPause: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleOrbits: () -> Unit,
    onToggleLabels: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Subtle Gesture Guidance Chip
        Surface(
            shape = CircleShape,
            color = NebulaPanel.copy(alpha = 0.62f),
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Text(
                text = stringResource(R.string.hint_tap_object),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        // Main Control Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Speed & Play/Pause Pill
            Surface(
                shape = CircleShape,
                color = NebulaPanel.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, SubtleGlassBorder),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan.copy(alpha = 0.18f))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.5f), CircleShape)
                            .clickable(onClick = onTogglePlayPause)
                            .testTag("play_pause_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause_button),
                            tint = StarlightWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = String.format(Locale.US, "%.1fx", simSpeed),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )

                    Slider(
                        value = simSpeed,
                        onValueChange = onSpeedChange,
                        valueRange = 0f..5f,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricCyan,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                        ),
                        modifier = Modifier
                            .width(96.dp)
                            .height(32.dp)
                            .testTag("speed_slider")
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Toggle Pills (Labels + Orbits)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (showLabels) ElectricCyan.copy(alpha = 0.22f)
                            else NebulaPanel.copy(alpha = 0.84f)
                        )
                        .border(
                            1.dp,
                            if (showLabels) ElectricCyan else SubtleGlassBorder,
                            CircleShape
                        )
                        .clickable(onClick = onToggleLabels)
                        .testTag("toggle_labels_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (showLabels) Icons.Rounded.Label else Icons.Rounded.LabelOff,
                        contentDescription = stringResource(R.string.cd_toggle_labels),
                        tint = if (showLabels) StarlightWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (showOrbitsOption) {
                    HudPillButton(
                        icon = Icons.Rounded.TrackChanges,
                        label = stringResource(
                            if (showOrbits) R.string.control_orbits_on else R.string.control_orbits_off
                        ),
                        contentDescription = stringResource(
                            if (showOrbits) R.string.control_orbits_on else R.string.control_orbits_off
                        ),
                        isActive = showOrbits,
                        accentColor = ElectricCyan,
                        onClick = onToggleOrbits,
                        modifier = Modifier.testTag("toggle_orbits_button")
                    )
                }
            }
        }
    }
}

@Composable
fun WarpJumpOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "warp_streaks")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420),
            repeatMode = RepeatMode.Restart
        ),
        label = "warp_phase"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(220)),
        exit = fadeOut(animationSpec = tween(320)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("warp_jump_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val maxR = maxOf(size.width, size.height) * 0.85f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.25f),
                            WormholeViolet.copy(alpha = 0.65f),
                            ElectricCyan.copy(alpha = 0.92f)
                        ),
                        center = center,
                        radius = maxR
                    )
                )
                val rays = 44
                for (i in 0 until rays) {
                    val angle = (i.toFloat() / rays) * (2f * PI.toFloat())
                    val inner = (40f + ((i * 29 + phase * 320f) % 240f))
                    val outer = inner + 190f
                    drawLine(
                        color = if (i % 2 == 0) Color.White.copy(alpha = 0.85f) else ElectricCyan.copy(alpha = 0.9f),
                        start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                        end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
                        strokeWidth = 3f
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NebulaPanel.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, ElectricCyan)
            ) {
                Text(
                    text = stringResource(R.string.warp_overlay_status),
                    style = MaterialTheme.typography.labelMedium,
                    color = StarlightWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun HudPillButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    isActive: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isActive) {
        accentColor.copy(alpha = 0.24f)
    } else {
        NebulaPanel.copy(alpha = 0.84f)
    }
    val borderColor = if (isActive) accentColor else SubtleGlassBorder
    val contentColor = if (isActive) StarlightWhite else MaterialTheme.colorScheme.onSurface

    Surface(
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) accentColor else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

private fun regionIcon(region: CosmicRegion): ImageVector = when (region) {
    CosmicRegion.SOLAR -> Icons.Rounded.WbSunny
    CosmicRegion.EXOPLANETS -> Icons.Rounded.Public
    CosmicRegion.EXOTIC -> Icons.Rounded.Explore
    CosmicRegion.WORMHOLE -> Icons.Rounded.Cyclone
    CosmicRegion.UNIVERSE -> Icons.Rounded.AutoAwesome
}
