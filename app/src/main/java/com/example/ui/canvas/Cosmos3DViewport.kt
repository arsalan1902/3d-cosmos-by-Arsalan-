package com.example.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.CosmosGeometryBank
import com.example.engine.OrbitCamera
import com.example.engine.ProjectedPoint
import com.example.model.CelestialObject
import com.example.model.CelestialVisualKind
import com.example.model.CosmicRegion
import com.example.model.CosmosCatalog
import com.example.model.Vec3
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.WormholeViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private data class ScreenHitTarget(
    val obj: CelestialObject,
    val center: Offset,
    val screenRadius: Float,
    val depth: Float
)

@Composable
fun Cosmos3DViewport(
    region: CosmicRegion,
    isPlaying: Boolean,
    simSpeed: Float,
    showOrbits: Boolean,
    showLabels: Boolean,
    selectedObject: CelestialObject?,
    cameraResetTrigger: Int,
    onObjectSelected: (CelestialObject) -> Unit,
    modifier: Modifier = Modifier
) {
    val camera = remember { OrbitCamera() }
    var simTime by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableLongStateOf(0L) }
    val hitTargets = remember { mutableListOf<ScreenHitTarget>() }

    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestSimSpeed by rememberUpdatedState(simSpeed)
    val latestSelected by rememberUpdatedState(selectedObject)
    val latestRegion by rememberUpdatedState(region)
    val latestOnSelected by rememberUpdatedState(onObjectSelected)

    val density = LocalDensity.current
    val minTapRadiusPx = with(density) { 28.dp.toPx() }
    val labelTextSizePx = with(density) { 11.dp.toPx() }
    val labelPaint = remember(labelTextSizePx) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(225, 226, 232, 240)
            textSize = labelTextSizePx
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.MONOSPACE,
                android.graphics.Typeface.BOLD
            )
            setShadowLayer(6f, 0f, 1f, android.graphics.Color.argb(230, 3, 5, 10))
        }
    }

    LaunchedEffect(region) {
        camera.applyRegionPreset(region, immediate = false)
    }

    LaunchedEffect(cameraResetTrigger) {
        if (cameraResetTrigger > 0) {
            camera.applyRegionPreset(latestRegion, immediate = false)
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now

            if (latestIsPlaying) {
                simTime += dt * latestSimSpeed
            }

            val tracked = latestSelected
            if (tracked != null && tracked.region == latestRegion) {
                camera.desiredTarget = CosmosGeometryBank.computeObjectPosition(tracked, simTime)
            }

            camera.stepDamping(dt)
            frameTick = now
        }
    }

    val regionObjects = remember(region) { CosmosCatalog.objectsFor(region) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("cosmos_3d_viewport")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downPos = down.position
                    var moved = false
                    var totalDrag = 0f

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break

                        if (pressed.size >= 2) {
                            val zoom = event.calculateZoom()
                            if (abs(zoom - 1f) > 0.002f) {
                                camera.zoomBy(zoom)
                                moved = true
                            }
                            val pan = event.calculatePan()
                            if (pan.getDistance() > 0.5f && event.calculateCentroidSize() > 1f) {
                                camera.rotateBy(pan.x * 0.4f, pan.y * 0.4f)
                                moved = true
                            }
                            pressed.forEach { it.consume() }
                        } else {
                            val pan = event.calculatePan()
                            val dist = pan.getDistance()
                            if (dist > 0.5f) {
                                totalDrag += dist
                                if (totalDrag > 9f) {
                                    moved = true
                                    camera.rotateBy(pan.x, pan.y)
                                }
                                pressed.forEach { it.consume() }
                            }
                        }
                    }

                    if (!moved && totalDrag <= 12f) {
                        val hit = hitTargets
                            .sortedBy { it.depth }
                            .firstOrNull { target ->
                                val r = maxOf(target.screenRadius * 1.35f, minTapRadiusPx)
                                CosmosGeometryBank.distance2D(
                                    downPos.x,
                                    downPos.y,
                                    target.center.x,
                                    target.center.y
                                ) <= r
                            }
                        if (hit != null) {
                            latestOnSelected(hit.obj)
                        }
                    }
                }
            }
    ) {
        // Read frameTick so Compose invalidates draw phase every frame cleanly
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick
        val w = size.width
        val h = size.height

        // 1. Deep space void + subtle regional nebula radial backdrop
        drawRect(color = DeepSpaceVoid)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    region.ambientTint.copy(alpha = 0.45f),
                    DeepSpaceVoid
                ),
                center = Offset(w * 0.5f, h * 0.46f),
                radius = maxOf(w, h) * 0.78f
            )
        )

        // 2. Deep 3D Starfield
        drawStarfield(camera, w, h, simTime)

        // 3. Region-specific non-object geometry (Orbits / Wormhole tunnel)
        if (region == CosmicRegion.SOLAR && showOrbits) {
            drawSolarOrbits(camera, regionObjects, w, h)
        }
        if (region == CosmicRegion.WORMHOLE) {
            drawWormholeTunnel(camera, w, h, simTime)
        }

        // 4. Project and depth-sort interactive celestial bodies (far -> near)
        hitTargets.clear()
        val renderList = regionObjects.mapNotNull { obj ->
            val worldPos = CosmosGeometryBank.computeObjectPosition(obj, simTime)
            val proj = camera.project(worldPos, w, h)
            if (!proj.visible) null else Triple(obj, worldPos, proj)
        }.sortedByDescending { it.third.depth }

        for ((obj, worldPos, proj) in renderList) {
            val screenR = (obj.radius * proj.scale).coerceIn(4f, minOf(w, h) * 0.48f)
            val center = Offset(proj.x, proj.y)
            val hitRadius = when (obj.visualKind) {
                CelestialVisualKind.GALAXY -> screenR * 0.75f
                CelestialVisualKind.BLACK_HOLE -> screenR * 1.9f
                else -> screenR
            }
            hitTargets.add(ScreenHitTarget(obj, center, hitRadius, proj.depth))

            when (obj.visualKind) {
                CelestialVisualKind.SUN -> drawSun(center, screenR, simTime)
                CelestialVisualKind.RED_SUPERGIANT -> drawRadiantStar(center, screenR, obj, simTime, spikes = false)
                CelestialVisualKind.BRIGHT_STAR -> drawRadiantStar(center, screenR, obj, simTime, spikes = true)
                CelestialVisualKind.RINGED_PLANET -> drawRingedPlanet(camera, worldPos, center, screenR, obj, w, h)
                CelestialVisualKind.BLACK_HOLE -> drawBlackHole(camera, worldPos, center, screenR, obj, w, h, simTime)
                CelestialVisualKind.PULSAR -> drawPulsar(camera, worldPos, center, screenR, obj, w, h, simTime)
                CelestialVisualKind.WORMHOLE_PORTAL -> drawWormholeCore(center, screenR, simTime)
                CelestialVisualKind.GALAXY -> drawSpiralGalaxy(camera, worldPos, obj, w, h, simTime)
                else -> drawLitSphere(camera, worldPos, center, screenR, obj, simTime, region == CosmicRegion.SOLAR)
            }

            // Selection Reticle
            if (selectedObject?.id == obj.id) {
                drawSelectionReticle(center, maxOf(hitRadius + 10f, 26f), simTime)
            }

            // Crisp Telemetry Label
            if (showLabels && proj.depth < 280f) {
                val labelOffset = when (obj.visualKind) {
                    CelestialVisualKind.GALAXY -> screenR * 0.55f + 22f
                    CelestialVisualKind.BLACK_HOLE -> screenR * 1.65f + 20f
                    CelestialVisualKind.RINGED_PLANET -> screenR * 1.35f + 18f
                    else -> screenR + 18f
                }
                drawContext.canvas.nativeCanvas.drawText(
                    obj.name,
                    center.x,
                    center.y + labelOffset,
                    labelPaint
                )
            }
        }
    }
}

private fun DrawScope.drawStarfield(camera: OrbitCamera, w: Float, h: Float, simTime: Float) {
    val stars = CosmosGeometryBank.deepStarfield
    for (star in stars) {
        val p = camera.project(star.position, w, h)
        if (!p.visible || p.x < -8f || p.x > w + 8f || p.y < -8f || p.y > h + 8f) continue
        val twinkle = 0.62f + 0.38f * sin(simTime * 1.4f + star.twinklePhase)
        val radius = (star.size * (900f / p.depth).coerceIn(0.45f, 1.4f)).coerceIn(0.6f, 2.8f)
        drawCircle(
            color = star.color.copy(alpha = (0.85f * twinkle).coerceIn(0.2f, 0.95f)),
            radius = radius,
            center = Offset(p.x, p.y)
        )
    }
}

private fun DrawScope.drawSolarOrbits(
    camera: OrbitCamera,
    objects: List<CelestialObject>,
    w: Float,
    h: Float
) {
    val segments = 72
    val orbitColor = ElectricCyan.copy(alpha = 0.24f)
    for (obj in objects) {
        if (obj.orbitRadius <= 0f) continue
        val path = Path()
        var started = false
        for (i in 0..segments) {
            val theta = (i.toFloat() / segments) * (2f * PI.toFloat())
            val pt = Vec3(cos(theta) * obj.orbitRadius, 0f, sin(theta) * obj.orbitRadius)
            val proj = camera.project(pt, w, h)
            if (proj.visible) {
                if (!started) {
                    path.moveTo(proj.x, proj.y)
                    started = true
                } else {
                    path.lineTo(proj.x, proj.y)
                }
            } else {
                started = false
            }
        }
        drawPath(
            path = path,
            color = orbitColor,
            style = Stroke(width = 1.4f)
        )
    }
}

private fun DrawScope.drawSun(center: Offset, radius: Float, simTime: Float) {
    val pulse = 1f + 0.045f * sin(simTime * 2.2f)
    // Outer corona
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFF59E0B).copy(alpha = 0.55f),
                Color(0xFFEA580C).copy(alpha = 0.18f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 3.1f * pulse
        ),
        radius = radius * 3.1f * pulse,
        center = center
    )
    // Solar photosphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFBEB),
                Color(0xFFFDE047),
                Color(0xFFF59E0B),
                Color(0xFFEA580C)
            ),
            center = Offset(center.x - radius * 0.22f, center.y - radius * 0.22f),
            radius = radius * 1.15f
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawRadiantStar(
    center: Offset,
    radius: Float,
    obj: CelestialObject,
    simTime: Float,
    spikes: Boolean
) {
    val pulse = 1f + 0.05f * sin(simTime * 2.5f + obj.radius)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                obj.glowColor.copy(alpha = 0.62f),
                obj.secondaryColor.copy(alpha = 0.20f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 2.9f * pulse
        ),
        radius = radius * 2.9f * pulse,
        center = center
    )
    if (spikes) {
        val spikeLen = radius * 3.4f * pulse
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, obj.primaryColor.copy(alpha = 0.85f), Color.Transparent),
                startX = center.x - spikeLen,
                endX = center.x + spikeLen
            ),
            start = Offset(center.x - spikeLen, center.y),
            end = Offset(center.x + spikeLen, center.y),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
        drawLine(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, obj.primaryColor.copy(alpha = 0.85f), Color.Transparent),
                startY = center.y - spikeLen,
                endY = center.y + spikeLen
            ),
            start = Offset(center.x, center.y - spikeLen),
            end = Offset(center.x, center.y + spikeLen),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, obj.primaryColor, obj.secondaryColor),
            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
            radius = radius * 1.1f
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawLitSphere(
    camera: OrbitCamera,
    worldPos: Vec3,
    center: Offset,
    radius: Float,
    obj: CelestialObject,
    simTime: Float,
    litByOriginSun: Boolean
) {
    // Compute 3D light direction in camera screen plane
    val lightDirWorld = if (litByOriginSun) {
        (Vec3(0f, 0f, 0f) - worldPos).normalized()
    } else {
        Vec3(-0.6f, 0.5f, 0.6f).normalized()
    }
    val lx = lightDirWorld.dot(camera.rightVector())
    val ly = -lightDirWorld.dot(camera.upVector())
    val highlightCenter = Offset(
        x = center.x + lx * radius * 0.42f,
        y = center.y + ly * radius * 0.42f
    )

    // Subtle atmospheric halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(obj.glowColor.copy(alpha = 0.36f), Color.Transparent),
            center = center,
            radius = radius * 1.65f
        ),
        radius = radius * 1.65f,
        center = center
    )

    // Shaded planetary sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                obj.primaryColor,
                obj.secondaryColor,
                Color(0xFF050914)
            ),
            center = highlightCenter,
            radius = radius * 1.55f
        ),
        radius = radius,
        center = center
    )

    // Planet-specific surface accents
    when (obj.visualKind) {
        CelestialVisualKind.EARTH -> {
            // Subtle sunlit atmospheric rim + orbiting Luna
            drawCircle(
                color = Color(0xFF7DD3FC).copy(alpha = 0.4f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.6f)
            )
            val moonAngle = simTime * 2.4f
            val moonPos = Offset(
                center.x + cos(moonAngle) * radius * 1.95f,
                center.y + sin(moonAngle) * radius * 0.72f
            )
            drawCircle(
                color = Color(0xFFE2E8F0),
                radius = (radius * 0.24f).coerceAtLeast(2f),
                center = moonPos
            )
        }
        CelestialVisualKind.GAS_GIANT -> {
            // Subtle cloud bands & Great Red Spot
            val bandAlpha = 0.28f
            drawLine(
                color = Color(0xFFFEF3C7).copy(alpha = bandAlpha),
                start = Offset(center.x - radius * 0.88f, center.y - radius * 0.28f),
                end = Offset(center.x + radius * 0.88f, center.y - radius * 0.28f),
                strokeWidth = (radius * 0.22f).coerceAtLeast(1.5f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF92400E).copy(alpha = 0.35f),
                start = Offset(center.x - radius * 0.92f, center.y + radius * 0.16f),
                end = Offset(center.x + radius * 0.92f, center.y + radius * 0.16f),
                strokeWidth = (radius * 0.2f).coerceAtLeast(1.5f),
                cap = StrokeCap.Round
            )
            val spotX = center.x + sin(simTime * 0.8f) * radius * 0.45f
            drawOval(
                color = Color(0xFFDC2626).copy(alpha = 0.65f),
                topLeft = Offset(spotX - radius * 0.24f, center.y + radius * 0.15f),
                size = Size(radius * 0.48f, radius * 0.28f)
            )
        }
        CelestialVisualKind.HOT_JUPITER -> {
            // Molten crimson rim glow
            drawCircle(
                color = Color(0xFFFDA4AF).copy(alpha = 0.55f),
                radius = radius,
                center = center,
                style = Stroke(width = 2.2f)
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawRingedPlanet(
    camera: OrbitCamera,
    worldPos: Vec3,
    center: Offset,
    radius: Float,
    obj: CelestialObject,
    w: Float,
    h: Float
) {
    // Draw back half of rings, then planet sphere, then front half of rings for realistic 3D occlusion
    drawPlanetRingHalf(camera, worldPos, obj.radius, w, h, drawBackHalf = true)
    drawLitSphere(camera, worldPos, center, radius, obj, simTime = 0f, litByOriginSun = true)
    drawPlanetRingHalf(camera, worldPos, obj.radius, w, h, drawBackHalf = false)
}

private fun DrawScope.drawPlanetRingHalf(
    camera: OrbitCamera,
    worldPos: Vec3,
    planetRadius: Float,
    w: Float,
    h: Float,
    drawBackHalf: Boolean
) {
    val planetDepth = camera.project(worldPos, w, h).depth
    val ringRadii = listOf(1.42f, 1.68f, 1.98f, 2.24f)
    val ringColors = listOf(
        Color(0xFFFDE68A).copy(alpha = 0.45f),
        Color(0xFFE5E7EB).copy(alpha = 0.68f),
        Color(0xFFFCD34D).copy(alpha = 0.52f),
        Color(0xFFD1D5DB).copy(alpha = 0.34f)
    )
    val tilt = 0.42f
    val segments = 48

    ringRadii.forEachIndexed { idx, mult ->
        val r = planetRadius * mult
        val path = Path()
        var penDown = false
        for (i in 0..segments) {
            val angle = (i.toFloat() / segments) * (2f * PI.toFloat())
            val lx = cos(angle) * r
            val lz = sin(angle) * r
            val ry = lz * sin(tilt)
            val rz = lz * cos(tilt)
            val proj = camera.project(worldPos + Vec3(lx, ry, rz), w, h)
            val isBack = proj.depth > planetDepth
            if (proj.visible && isBack == drawBackHalf) {
                if (!penDown) {
                    path.moveTo(proj.x, proj.y)
                    penDown = true
                } else {
                    path.lineTo(proj.x, proj.y)
                }
            } else {
                penDown = false
            }
        }
        drawPath(
            path = path,
            color = ringColors[idx],
            style = Stroke(width = (planetRadius * 0.9f).coerceIn(2f, 5.5f), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawBlackHole(
    camera: OrbitCamera,
    worldPos: Vec3,
    center: Offset,
    radius: Float,
    obj: CelestialObject,
    w: Float,
    h: Float,
    simTime: Float
) {
    val bhDepth = camera.project(worldPos, w, h).depth

    // 1. Wide gravitational lensing aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFF97316).copy(alpha = 0.55f),
                Color(0xFFEA580C).copy(alpha = 0.18f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 3.2f
        ),
        radius = radius * 3.2f,
        center = center
    )

    // 2. Back half of accretion disk
    drawAccretionDiskHalf(camera, worldPos, obj.radius, bhDepth, w, h, simTime, backHalf = true)

    // 3. Gravitational lensing bent light halo (vertical ring curving over/under horizon)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFFFDBA74).copy(alpha = 0.55f),
                Color(0xFFF97316).copy(alpha = 0.35f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.85f
        ),
        radius = radius * 1.85f,
        center = center
    )

    // 4. Event Horizon (pure blackness)
    drawCircle(
        color = Color(0xFF000000),
        radius = radius,
        center = center
    )

    // 5. Razor-sharp Photon Ring
    drawCircle(
        color = Color(0xFFFEF08A).copy(alpha = 0.95f),
        radius = radius * 1.04f,
        center = center,
        style = Stroke(width = 2.4f)
    )

    // 6. Front half of accretion disk passing in front of the black hole shadow
    drawAccretionDiskHalf(camera, worldPos, obj.radius, bhDepth, w, h, simTime, backHalf = false)
}

private fun DrawScope.drawAccretionDiskHalf(
    camera: OrbitCamera,
    worldPos: Vec3,
    bhRadius: Float,
    bhDepth: Float,
    w: Float,
    h: Float,
    simTime: Float,
    backHalf: Boolean
) {
    val bands = 6
    val segments = 56
    val tilt = 0.28f

    for (b in 0 until bands) {
        val frac = b.toFloat() / (bands - 1)
        val r = bhRadius * (1.28f + frac * 1.85f)
        val color = Color(
            red = 1.0f,
            green = (0.92f - frac * 0.52f).coerceIn(0.25f, 1f),
            blue = (0.55f - frac * 0.45f).coerceIn(0.05f, 0.8f),
            alpha = (0.85f - frac * 0.42f).coerceIn(0.25f, 0.9f)
        )
        val path = Path()
        var penDown = false
        for (i in 0..segments) {
            val angle = (i.toFloat() / segments) * (2f * PI.toFloat()) + simTime * (1.4f - frac * 0.7f)
            val lx = cos(angle) * r
            val lz = sin(angle) * r
            val ry = lz * sin(tilt)
            val rz = lz * cos(tilt)
            val proj = camera.project(worldPos + Vec3(lx, ry, rz), w, h)
            val isBack = proj.depth > bhDepth
            if (proj.visible && isBack == backHalf) {
                if (!penDown) {
                    path.moveTo(proj.x, proj.y)
                    penDown = true
                } else {
                    path.lineTo(proj.x, proj.y)
                }
            } else {
                penDown = false
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = (bhRadius * 0.52f).coerceIn(2f, 5.5f), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawPulsar(
    camera: OrbitCamera,
    worldPos: Vec3,
    center: Offset,
    radius: Float,
    obj: CelestialObject,
    w: Float,
    h: Float,
    simTime: Float
) {
    // Rotating twin relativistic beams
    val spinAngle = simTime * 4.2f
    val beamTilt = 0.55f
    val beamLen = 30f

    val dir = Vec3(
        x = sin(beamTilt) * cos(spinAngle),
        y = cos(beamTilt),
        z = sin(beamTilt) * sin(spinAngle)
    ).normalized()

    val tip1 = camera.project(worldPos + dir * beamLen, w, h)
    val tip2 = camera.project(worldPos - dir * beamLen, w, h)

    fun drawBeam(tip: ProjectedPoint) {
        if (!tip.visible) return
        val dx = tip.x - center.x
        val dy = tip.y - center.y
        val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val perpX = -dy / len
        val perpY = dx / len
        val spread = radius * 1.45f

        val conePath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(tip.x + perpX * spread, tip.y + perpY * spread)
            lineTo(tip.x - perpX * spread, tip.y - perpY * spread)
            close()
        }
        drawPath(
            path = conePath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE0F2FE).copy(alpha = 0.85f),
                    ElectricCyan.copy(alpha = 0.45f),
                    Color.Transparent
                ),
                start = center,
                end = Offset(tip.x, tip.y)
            )
        )
    }

    drawBeam(tip1)
    drawBeam(tip2)

    // Neutron star glow & blinding core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White,
                ElectricCyan.copy(alpha = 0.72f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 2.8f
        ),
        radius = radius * 2.8f,
        center = center
    )
    drawCircle(
        color = Color(0xFFF0F9FF),
        radius = radius * 0.78f,
        center = center
    )
}

private fun DrawScope.drawWormholeTunnel(
    camera: OrbitCamera,
    w: Float,
    h: Float,
    simTime: Float
) {
    val ringsCount = 24
    val segments = 36

    for (i in ringsCount - 1 downTo 0) {
        val z = -i * 4.0f
        val throatFactor = abs(i - ringsCount / 2f) / 4.2f
        val ringRadius = 7.8f + throatFactor.pow(2f) * 1.35f
        val spin = simTime * (if (i % 2 == 0) 0.75f else -0.75f)
        val ringColor = if (i % 2 == 0) WormholeViolet else ElectricCyan
        val alpha = (0.82f - abs(i - ringsCount / 2f) / ringsCount * 0.45f).coerceIn(0.22f, 0.85f)

        val path = Path()
        var started = false
        for (s in 0..segments) {
            val theta = (s.toFloat() / segments) * (2f * PI.toFloat()) + spin
            val pt = Vec3(cos(theta) * ringRadius, sin(theta) * ringRadius, z)
            val proj = camera.project(pt, w, h)
            if (proj.visible) {
                if (!started) {
                    path.moveTo(proj.x, proj.y)
                    started = true
                } else {
                    path.lineTo(proj.x, proj.y)
                }
            } else {
                started = false
            }
        }
        drawPath(
            path = path,
            color = ringColor.copy(alpha = alpha),
            style = Stroke(width = 2.1f)
        )
    }
}

private fun DrawScope.drawWormholeCore(center: Offset, radius: Float, simTime: Float) {
    val pulse = 1f + 0.08f * sin(simTime * 3.0f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.9f),
                ElectricCyan.copy(alpha = 0.75f),
                WormholeViolet.copy(alpha = 0.55f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.9f * pulse
        ),
        radius = radius * 1.9f * pulse,
        center = center
    )
    // Wireframe energy rings on the portal sphere
    for (k in 0..2) {
        val phase = simTime * 1.2f + k * 1.05f
        val wRatio = (0.35f + 0.65f * abs(cos(phase)))
        drawOval(
            color = if (k % 2 == 0) ElectricCyan.copy(alpha = 0.8f) else WormholeViolet.copy(alpha = 0.85f),
            topLeft = Offset(center.x - radius * wRatio, center.y - radius),
            size = Size(radius * 2f * wRatio, radius * 2f),
            style = Stroke(width = 1.8f)
        )
    }
}

private fun DrawScope.drawSpiralGalaxy(
    camera: OrbitCamera,
    worldPos: Vec3,
    obj: CelestialObject,
    w: Float,
    h: Float,
    simTime: Float
) {
    val isMilkyWay = obj.id == "milky_way"
    val stars = if (isMilkyWay) CosmosGeometryBank.milkyWayStars else CosmosGeometryBank.andromedaStars
    val tiltX = if (isMilkyWay) 0.52f else -0.58f
    val spinY = simTime * obj.rotationSpeed

    // Soft galactic core luminescence
    val coreProj = camera.project(worldPos, w, h)
    if (coreProj.visible) {
        val coreGlowRadius = (obj.radius * 0.45f * coreProj.scale).coerceIn(14f, 120f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    obj.primaryColor.copy(alpha = 0.68f),
                    obj.secondaryColor.copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = Offset(coreProj.x, coreProj.y),
                radius = coreGlowRadius
            ),
            radius = coreGlowRadius,
            center = Offset(coreProj.x, coreProj.y)
        )
    }

    for (star in stars) {
        val rotated = CosmosGeometryBank.rotateAroundXAndY(
            x = star.localX,
            y = star.localY,
            z = star.localZ,
            spinY = spinY,
            tiltX = tiltX
        )
        val proj = camera.project(worldPos + rotated, w, h)
        if (!proj.visible) continue
        val dotR = (star.size * (95f / proj.depth).coerceIn(0.4f, 1.8f)).coerceIn(0.8f, 3.2f)
        drawCircle(
            color = star.color,
            radius = dotR,
            center = Offset(proj.x, proj.y)
        )
    }
}

private fun DrawScope.drawSelectionReticle(center: Offset, radius: Float, simTime: Float) {
    val startAngle = (simTime * 55f) % 360f
    val stroke = Stroke(width = 2.2f, cap = StrokeCap.Round)
    val arcSize = Size(radius * 2f, radius * 2f)
    val topLeft = Offset(center.x - radius, center.y - radius)
    for (quad in 0..3) {
        drawArc(
            color = ElectricCyan.copy(alpha = 0.9f),
            startAngle = startAngle + quad * 90f,
            sweepAngle = 42f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
    }
    drawCircle(
        color = SolarGold.copy(alpha = 0.35f),
        radius = radius * 1.12f,
        center = center,
        style = Stroke(width = 1f)
    )
}
