package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.model.CelestialObject
import com.example.model.CosmicRegion
import com.example.model.Vec3
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float,
    val visible: Boolean
)

data class StarParticle(
    val position: Vec3,
    val color: Color,
    val size: Float,
    val twinklePhase: Float
)

data class GalaxyStar(
    val localX: Float,
    val localY: Float,
    val localZ: Float,
    val color: Color,
    val size: Float
)

class OrbitCamera(
    var yaw: Float = CosmicRegion.SOLAR.defaultYaw,
    var pitch: Float = CosmicRegion.SOLAR.defaultPitch,
    var distance: Float = CosmicRegion.SOLAR.defaultDistance,
    var target: Vec3 = CosmicRegion.SOLAR.defaultTarget
) {
    var desiredYaw: Float = yaw
    var desiredPitch: Float = pitch
    var desiredDistance: Float = distance
    var desiredTarget: Vec3 = target

    private var eye: Vec3 = Vec3()
    private var forward: Vec3 = Vec3(0f, 0f, -1f)
    private var right: Vec3 = Vec3(1f, 0f, 0f)
    private var up: Vec3 = Vec3(0f, 1f, 0f)

    fun applyRegionPreset(region: CosmicRegion, immediate: Boolean = false) {
        desiredYaw = region.defaultYaw
        desiredPitch = region.defaultPitch
        desiredDistance = region.defaultDistance
        desiredTarget = region.defaultTarget
        if (immediate) {
            yaw = desiredYaw
            pitch = desiredPitch
            distance = desiredDistance
            target = desiredTarget
        }
        updateBasis()
    }

    fun rotateBy(deltaX: Float, deltaY: Float) {
        desiredYaw -= deltaX * 0.0075f
        desiredPitch = (desiredPitch + deltaY * 0.0075f).coerceIn(-1.38f, 1.38f)
    }

    fun zoomBy(zoomFactor: Float) {
        if (zoomFactor > 0.01f) {
            desiredDistance = (desiredDistance / zoomFactor).coerceIn(14f, 290f)
        }
    }

    fun stepDamping(dtSeconds: Float) {
        val factor = (1f - kotlin.math.exp(-7.5f * dtSeconds)).coerceIn(0.05f, 0.45f)
        yaw += (desiredYaw - yaw) * factor
        pitch += (desiredPitch - pitch) * factor
        distance += (desiredDistance - distance) * factor
        target = target.lerp(desiredTarget, factor)
        updateBasis()
    }

    fun updateBasis() {
        val cosPitch = cos(pitch)
        val sinPitch = sin(pitch)
        val sinYaw = sin(yaw)
        val cosYaw = cos(yaw)

        eye = Vec3(
            x = target.x + distance * cosPitch * sinYaw,
            y = target.y + distance * sinPitch,
            z = target.z + distance * cosPitch * cosYaw
        )
        forward = (target - eye).normalized()
        val worldUp = Vec3(0f, 1f, 0f)
        right = forward.cross(worldUp).normalized()
        up = right.cross(forward).normalized()
    }

    fun eyePosition(): Vec3 = eye
    fun rightVector(): Vec3 = right
    fun upVector(): Vec3 = up

    fun project(world: Vec3, width: Float, height: Float): ProjectedPoint {
        val rel = world - eye
        val z = rel.dot(forward)
        if (z <= 1.2f) {
            return ProjectedPoint(0f, 0f, z, 0f, false)
        }
        val xCam = rel.dot(right)
        val yCam = rel.dot(up)
        val focal = minOf(width, height) * 0.92f
        val scale = focal / z
        return ProjectedPoint(
            x = width * 0.5f + xCam * scale,
            y = height * 0.5f - yCam * scale,
            depth = z,
            scale = scale,
            visible = true
        )
    }
}

object CosmosGeometryBank {

    val deepStarfield: List<StarParticle> by lazy {
        val rng = Random(42077)
        val palette = listOf(
            Color(0xFFFFFFFF),
            Color(0xFF93C5FD),
            Color(0xFFFDE68A),
            Color(0xFFFCA5A5),
            Color(0xFFC4B5FD)
        )
        List(1100) {
            val r = 460f + rng.nextFloat() * 980f
            val theta = rng.nextFloat() * (2f * PI.toFloat())
            val phi = acos(2f * rng.nextFloat() - 1f)
            StarParticle(
                position = Vec3(
                    x = r * sin(phi) * cos(theta),
                    y = r * sin(phi) * sin(theta),
                    z = r * cos(phi)
                ),
                color = palette[rng.nextInt(palette.size)],
                size = 0.9f + rng.nextFloat() * 2.0f,
                twinklePhase = rng.nextFloat() * 6.28f
            )
        }
    }

    val milkyWayStars: List<GalaxyStar> by lazy {
        generateSpiralGalaxy(
            seed = 1001,
            armCount = 4,
            particleCount = 1350,
            radius = 25f,
            innerColor = Color(0xFFFEF08A),
            outerColor = Color(0xFF38BDF8)
        )
    }

    val andromedaStars: List<GalaxyStar> by lazy {
        generateSpiralGalaxy(
            seed = 2002,
            armCount = 4,
            particleCount = 1450,
            radius = 30f,
            innerColor = Color(0xFFFDE047),
            outerColor = Color(0xFFC084FC)
        )
    }

    private fun generateSpiralGalaxy(
        seed: Int,
        armCount: Int,
        particleCount: Int,
        radius: Float,
        innerColor: Color,
        outerColor: Color
    ): List<GalaxyStar> {
        val rng = Random(seed)
        return List(particleCount) { i ->
            val u = rng.nextFloat()
            val r = (u * u * 0.65f + u * 0.35f) * radius
            val spin = r * 0.25f
            val armAngle = ((i % armCount).toFloat() / armCount) * (2f * PI.toFloat())
            val scatter = (0.4f + (r / radius) * 2.2f)
            val offsetX = (rng.nextFloat() - 0.5f) * scatter
            val offsetZ = (rng.nextFloat() - 0.5f) * scatter
            val thickness = (2.0f - (r / radius) * 1.4f).coerceAtLeast(0.35f)
            val y = (rng.nextFloat() - 0.5f) * thickness
            val t = (r / radius).coerceIn(0f, 1f)
            val blended = Color(
                red = innerColor.red + (outerColor.red - innerColor.red) * t,
                green = innerColor.green + (outerColor.green - innerColor.green) * t,
                blue = innerColor.blue + (outerColor.blue - innerColor.blue) * t,
                alpha = (0.95f - t * 0.35f).coerceIn(0.35f, 0.95f)
            )
            GalaxyStar(
                localX = cos(spin + armAngle) * r + offsetX,
                localY = y,
                localZ = sin(spin + armAngle) * r + offsetZ,
                color = blended,
                size = if (r < radius * 0.18f) 2.2f else 1.25f + rng.nextFloat() * 1.1f
            )
        }
    }

    fun computeObjectPosition(obj: CelestialObject, simTime: Float): Vec3 {
        return if (obj.orbitRadius > 0f) {
            val angle = obj.initialAngle + simTime * obj.orbitSpeed
            Vec3(
                x = cos(angle) * obj.orbitRadius,
                y = 0f,
                z = sin(angle) * obj.orbitRadius
            )
        } else {
            obj.staticPosition
        }
    }

    fun rotateAroundXAndY(x: Float, y: Float, z: Float, spinY: Float, tiltX: Float): Vec3 {
        val cy = cos(spinY)
        val sy = sin(spinY)
        val rx = x * cy - z * sy
        val rz = x * sy + z * cy

        val cx = cos(tiltX)
        val sx = sin(tiltX)
        val ry = y * cx - rz * sx
        val fz = y * sx + rz * cx
        return Vec3(rx, ry, fz)
    }

    fun distance2D(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return sqrt(dx * dx + dy * dy)
    }
}
