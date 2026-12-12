package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class Vec3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z
    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )
    fun length(): Float = kotlin.math.sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-6f) Vec3(x / len, y / len, z / len) else Vec3(0f, 0f, 1f)
    }
    fun lerp(target: Vec3, t: Float): Vec3 = Vec3(
        x + (target.x - x) * t,
        y + (target.y - y) * t,
        z + (target.z - z) * t
    )
}

enum class CosmicRegion(
    @StringRes val labelRes: Int,
    val defaultYaw: Float,
    val defaultPitch: Float,
    val defaultDistance: Float,
    val defaultTarget: Vec3,
    val ambientTint: Color
) {
    SOLAR(
        labelRes = R.string.region_solar,
        defaultYaw = 0.2f,
        defaultPitch = 0.44f,
        defaultDistance = 128f,
        defaultTarget = Vec3(0f, 0f, 0f),
        ambientTint = Color(0xFF1E293B)
    ),
    EXOPLANETS(
        labelRes = R.string.region_exoplanets,
        defaultYaw = 0.12f,
        defaultPitch = 0.25f,
        defaultDistance = 92f,
        defaultTarget = Vec3(0f, 0f, 0f),
        ambientTint = Color(0xFF0F2942)
    ),
    EXOTIC(
        labelRes = R.string.region_exotic,
        defaultYaw = 0.08f,
        defaultPitch = 0.24f,
        defaultDistance = 82f,
        defaultTarget = Vec3(2f, 0f, 0f),
        ambientTint = Color(0xFF2E1025)
    ),
    WORMHOLE(
        labelRes = R.string.region_wormhole,
        defaultYaw = 0.15f,
        defaultPitch = 0.08f,
        defaultDistance = 76f,
        defaultTarget = Vec3(0f, 0f, -46f),
        ambientTint = Color(0xFF231144)
    ),
    UNIVERSE(
        labelRes = R.string.region_universe,
        defaultYaw = 0.14f,
        defaultPitch = 0.46f,
        defaultDistance = 104f,
        defaultTarget = Vec3(5f, 4f, -10f),
        ambientTint = Color(0xFF16133B)
    )
}

enum class CelestialVisualKind {
    SUN,
    TERRESTRIAL,
    EARTH,
    GAS_GIANT,
    RINGED_PLANET,
    ICE_GIANT,
    RED_SUPERGIANT,
    BRIGHT_STAR,
    EXOPLANET,
    HOT_JUPITER,
    BLACK_HOLE,
    PULSAR,
    WORMHOLE_PORTAL,
    GALAXY
}

data class CelestialStat(
    val label: String,
    val value: String
)

data class CelestialObject(
    val id: String,
    val name: String,
    val type: String,
    val description: String,
    val region: CosmicRegion,
    val visualKind: CelestialVisualKind,
    val radius: Float,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val orbitRadius: Float = 0f,
    val orbitSpeed: Float = 0f,
    val initialAngle: Float = 0f,
    val staticPosition: Vec3 = Vec3(),
    val rotationSpeed: Float = 0.4f,
    val stats: List<CelestialStat>,
    val suggestedQuestions: List<String>,
    val isWormhole: Boolean = false
)

object CosmosCatalog {

    val allObjects: List<CelestialObject> = listOf(
        // === REGION 1: SOLAR SYSTEM ===
        CelestialObject(
            id = "sun",
            name = "The Sun",
            type = "G-Type Main-Sequence Star",
            description = "The heart of our Solar System, containing 99.86% of its total mass and powering life on Earth via nuclear fusion.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.SUN,
            radius = 7.4f,
            primaryColor = Color(0xFFFDE047),
            secondaryColor = Color(0xFFF59E0B),
            glowColor = Color(0xFFFB923C),
            stats = listOf(
                CelestialStat("Diameter", "1.39 Million km"),
                CelestialStat("Surface Temp", "5,500 °C"),
                CelestialStat("Core Temp", "15 Million °C"),
                CelestialStat("Age", "4.6 Billion Yrs")
            ),
            suggestedQuestions = listOf(
                "How long until the Sun becomes a red giant?",
                "What did Parker Solar Probe discover recently?"
            )
        ),
        CelestialObject(
            id = "mercury",
            name = "Mercury",
            type = "Terrestrial Planet",
            description = "Smallest and innermost planet in our Solar System, experiencing dramatic temperature swings across its cratered surface.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.TERRESTRIAL,
            radius = 1.35f,
            primaryColor = Color(0xFFCBD5E1),
            secondaryColor = Color(0xFF64748B),
            glowColor = Color(0xFF94A3B8),
            orbitRadius = 15f,
            orbitSpeed = 0.72f,
            initialAngle = 0.4f,
            stats = listOf(
                CelestialStat("Distance", "0.39 AU"),
                CelestialStat("Day Length", "58.6 Earth days"),
                CelestialStat("Gravity", "3.7 m/s²"),
                CelestialStat("Moons", "0")
            ),
            suggestedQuestions = listOf(
                "Why does Mercury have ice at its poles?",
                "How fast does Mercury orbit the Sun?"
            )
        ),
        CelestialObject(
            id = "venus",
            name = "Venus",
            type = "Terrestrial Planet",
            description = "Shrouded in thick sulfuric acid clouds with a crushing runaway greenhouse effect, making it the hottest planet in the Solar System.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.TERRESTRIAL,
            radius = 1.95f,
            primaryColor = Color(0xFFFDE68A),
            secondaryColor = Color(0xFFD97706),
            glowColor = Color(0xFFFBBF24),
            orbitRadius = 21.5f,
            orbitSpeed = 0.54f,
            initialAngle = 1.7f,
            stats = listOf(
                CelestialStat("Distance", "0.72 AU"),
                CelestialStat("Surface Temp", "465 °C"),
                CelestialStat("Gravity", "8.87 m/s²"),
                CelestialStat("Moons", "0")
            ),
            suggestedQuestions = listOf(
                "Why does Venus spin backwards?",
                "Could microbes survive in Venus's upper clouds?"
            )
        ),
        CelestialObject(
            id = "earth",
            name = "Earth",
            type = "Oceanic World",
            description = "The only known astronomical object harboring life, protected by a dynamic magnetic field and covered by 71% liquid water.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.EARTH,
            radius = 2.2f,
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF10B981),
            glowColor = Color(0xFF60A5FA),
            orbitRadius = 29f,
            orbitSpeed = 0.40f,
            initialAngle = 2.9f,
            stats = listOf(
                CelestialStat("Distance", "1.00 AU"),
                CelestialStat("Surface Temp", "15 °C"),
                CelestialStat("Gravity", "9.8 m/s²"),
                CelestialStat("Moons", "1 (Luna)")
            ),
            suggestedQuestions = listOf(
                "How does Earth's magnetosphere shield us?",
                "How did Earth's oceans originally form?"
            )
        ),
        CelestialObject(
            id = "mars",
            name = "Mars",
            type = "Terrestrial Planet",
            description = "The rusty red world home to Olympus Mons, the tallest volcano in the Solar System, and ancient river deltas.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.TERRESTRIAL,
            radius = 1.65f,
            primaryColor = Color(0xFFF97316),
            secondaryColor = Color(0xFF991B1B),
            glowColor = Color(0xFFEF4444),
            orbitRadius = 37f,
            orbitSpeed = 0.31f,
            initialAngle = 4.2f,
            stats = listOf(
                CelestialStat("Distance", "1.52 AU"),
                CelestialStat("Surface Temp", "-65 °C"),
                CelestialStat("Gravity", "3.71 m/s²"),
                CelestialStat("Moons", "2 (Phobos, Deimos)")
            ),
            suggestedQuestions = listOf(
                "What has Perseverance rover found in Jezero Crater?",
                "How hard is it to terraform Mars?"
            )
        ),
        CelestialObject(
            id = "jupiter",
            name = "Jupiter",
            type = "Gas Giant",
            description = "Largest planet in our Solar System, sculpted by fierce jet streams and famous for its centuries-old Great Red Spot anticyclone.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.GAS_GIANT,
            radius = 4.6f,
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFB45309),
            glowColor = Color(0xFFFBBF24),
            orbitRadius = 51f,
            orbitSpeed = 0.19f,
            initialAngle = 0.95f,
            stats = listOf(
                CelestialStat("Distance", "5.20 AU"),
                CelestialStat("Mass", "318 Earths"),
                CelestialStat("Gravity", "24.79 m/s²"),
                CelestialStat("Moons", "95")
            ),
            suggestedQuestions = listOf(
                "Is Europa's subsurface ocean habitable?",
                "Why is the Great Red Spot shrinking?"
            )
        ),
        CelestialObject(
            id = "saturn",
            name = "Saturn",
            type = "Gas Giant",
            description = "Adorned with a dazzling system of icy rings spanning over 280,000 km yet averaging only tens of meters thick.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.RINGED_PLANET,
            radius = 3.9f,
            primaryColor = Color(0xFFFDE68A),
            secondaryColor = Color(0xFFCA8A04),
            glowColor = Color(0xFFFCD34D),
            orbitRadius = 67f,
            orbitSpeed = 0.135f,
            initialAngle = 3.65f,
            stats = listOf(
                CelestialStat("Distance", "9.58 AU"),
                CelestialStat("Mass", "95 Earths"),
                CelestialStat("Gravity", "10.44 m/s²"),
                CelestialStat("Moons", "146")
            ),
            suggestedQuestions = listOf(
                "How old are Saturn's rings?",
                "What makes Titan's methane lakes so unique?"
            )
        ),
        CelestialObject(
            id = "uranus",
            name = "Uranus",
            type = "Ice Giant",
            description = "An enigmatic pale-cyan ice giant that rolls around the Sun nearly on its side at an extreme 98-degree axial tilt.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.ICE_GIANT,
            radius = 2.8f,
            primaryColor = Color(0xFFA5F3FC),
            secondaryColor = Color(0xFF0891B2),
            glowColor = Color(0xFF67E8F9),
            orbitRadius = 81f,
            orbitSpeed = 0.095f,
            initialAngle = 5.4f,
            stats = listOf(
                CelestialStat("Distance", "19.2 AU"),
                CelestialStat("Surface Temp", "-224 °C"),
                CelestialStat("Gravity", "8.69 m/s²"),
                CelestialStat("Moons", "28")
            ),
            suggestedQuestions = listOf(
                "Why is Uranus tilted sideways?",
                "Does it really rain diamonds inside Uranus?"
            )
        ),
        CelestialObject(
            id = "neptune",
            name = "Neptune",
            type = "Ice Giant",
            description = "Supersonic winds whip methane clouds across this deep sapphire ice giant at the windswept frontier of our planetary system.",
            region = CosmicRegion.SOLAR,
            visualKind = CelestialVisualKind.ICE_GIANT,
            radius = 2.7f,
            primaryColor = Color(0xFF60A5FA),
            secondaryColor = Color(0xFF1D4ED8),
            glowColor = Color(0xFF3B82F6),
            orbitRadius = 94f,
            orbitSpeed = 0.072f,
            initialAngle = 2.15f,
            stats = listOf(
                CelestialStat("Distance", "30.1 AU"),
                CelestialStat("Wind Speed", "2,100 km/h"),
                CelestialStat("Gravity", "11.15 m/s²"),
                CelestialStat("Moons", "16")
            ),
            suggestedQuestions = listOf(
                "What powers Neptune's supersonic winds?",
                "Why does Triton orbit Neptune backwards?"
            )
        ),

        // === REGION 2: EXOPLANETS & GIANT STARS ===
        CelestialObject(
            id = "betelgeuse",
            name = "Betelgeuse",
            type = "Red Supergiant Star",
            description = "A colossal aging star in Orion nearing the end of its life; if placed at our Sun, its outer layers would engulf Jupiter's orbit.",
            region = CosmicRegion.EXOPLANETS,
            visualKind = CelestialVisualKind.RED_SUPERGIANT,
            radius = 9.5f,
            primaryColor = Color(0xFFFF6B35),
            secondaryColor = Color(0xFFDC2626),
            glowColor = Color(0xFFEF4444),
            staticPosition = Vec3(-34f, 8f, -14f),
            stats = listOf(
                CelestialStat("Distance", "642 Light Years"),
                CelestialStat("Radius", "~764 Suns"),
                CelestialStat("Temp", "3,500 K"),
                CelestialStat("Fate", "Type II Supernova")
            ),
            suggestedQuestions = listOf(
                "When will Betelgeuse go supernova?",
                "What caused Betelgeuse's Great Dimming?"
            )
        ),
        CelestialObject(
            id = "sirius_a",
            name = "Sirius A",
            type = "Binary Main-Sequence Star",
            description = "The brightest star in Earth's night sky, twice as massive as the Sun and blazing with 25 times its luminosity.",
            region = CosmicRegion.EXOPLANETS,
            visualKind = CelestialVisualKind.BRIGHT_STAR,
            radius = 5.0f,
            primaryColor = Color(0xFFE0F2FE),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF7DD3FC),
            staticPosition = Vec3(32f, 12f, -18f),
            stats = listOf(
                CelestialStat("Distance", "8.6 Light Years"),
                CelestialStat("Luminosity", "25.4 Suns"),
                CelestialStat("Surface Temp", "9,940 K"),
                CelestialStat("Constellation", "Canis Major")
            ),
            suggestedQuestions = listOf(
                "Tell me about Sirius B, its white dwarf companion.",
                "How bright is Sirius compared to the Sun?"
            )
        ),
        CelestialObject(
            id = "kepler_452b",
            name = "Kepler-452b",
            type = "Super-Earth Exoplanet",
            description = "Often called Earth's older cousin, orbiting inside the conservative habitable zone of a Sun-like G-type star.",
            region = CosmicRegion.EXOPLANETS,
            visualKind = CelestialVisualKind.EXOPLANET,
            radius = 3.1f,
            primaryColor = Color(0xFF34D399),
            secondaryColor = Color(0xFF065F46),
            glowColor = Color(0xFF10B981),
            staticPosition = Vec3(-14f, -6f, 18f),
            stats = listOf(
                CelestialStat("Distance", "1,402 Light Years"),
                CelestialStat("Orbital Period", "385 Days"),
                CelestialStat("Radius", "1.63 Earths"),
                CelestialStat("Zone", "Habitable")
            ),
            suggestedQuestions = listOf(
                "What would gravity feel like on Kepler-452b?",
                "Could Kepler-452b have liquid oceans?"
            )
        ),
        CelestialObject(
            id = "trappist_1e",
            name = "TRAPPIST-1e",
            type = "Rocky Habitable Exoplanet",
            description = "One of seven Earth-sized worlds tightly orbiting an ultra-cool red dwarf star—a premier target for James Webb spectroscopy.",
            region = CosmicRegion.EXOPLANETS,
            visualKind = CelestialVisualKind.EXOPLANET,
            radius = 2.4f,
            primaryColor = Color(0xFF22D3EE),
            secondaryColor = Color(0xFF155E75),
            glowColor = Color(0xFF06B6D4),
            staticPosition = Vec3(16f, -8f, 20f),
            stats = listOf(
                CelestialStat("Distance", "40 Light Years"),
                CelestialStat("Orbital Period", "6.1 Days"),
                CelestialStat("Composition", "Iron-rich Rocky"),
                CelestialStat("Atmosphere", "Studied by JWST")
            ),
            suggestedQuestions = listOf(
                "What has JWST revealed about TRAPPIST-1e?",
                "Is TRAPPIST-1e tidally locked to its star?"
            )
        ),
        CelestialObject(
            id = "wasp_12b",
            name = "WASP-12b",
            type = "Ultra-Hot Jupiter",
            description = "Orbiting blisteringly close to its host star, intense tidal forces stretch it into an egg shape while stripping away its superheated atmosphere.",
            region = CosmicRegion.EXOPLANETS,
            visualKind = CelestialVisualKind.HOT_JUPITER,
            radius = 4.1f,
            primaryColor = Color(0xFFFB7185),
            secondaryColor = Color(0xFF881337),
            glowColor = Color(0xFFF43F5E),
            staticPosition = Vec3(0f, 3f, -2f),
            stats = listOf(
                CelestialStat("Distance", "1,410 Light Years"),
                CelestialStat("Surface Temp", "2,250 °C"),
                CelestialStat("Orbital Period", "1.09 Days"),
                CelestialStat("Shape", "Tidally Distorted")
            ),
            suggestedQuestions = listOf(
                "How soon will WASP-12b spiral into its star?",
                "Why is WASP-12b darker than fresh asphalt?"
            )
        ),

        // === REGION 3: BLACK HOLE & PULSAR ===
        CelestialObject(
            id = "sagittarius_a",
            name = "Sagittarius A* / Gargantua",
            type = "Supermassive Black Hole",
            description = "A region of extreme spacetime curvature where gravity traps even light past the event horizon, surrounded by a relativistic accretion disk.",
            region = CosmicRegion.EXOTIC,
            visualKind = CelestialVisualKind.BLACK_HOLE,
            radius = 6.2f,
            primaryColor = Color(0xFFF97316),
            secondaryColor = Color(0xFFFEF08A),
            glowColor = Color(0xFFFB923C),
            staticPosition = Vec3(-21f, 0f, 0f),
            stats = listOf(
                CelestialStat("Mass", "4.3 Million Suns"),
                CelestialStat("Event Horizon", "12.7 Million km"),
                CelestialStat("Time Dilation", "Extreme near Photon Ring"),
                CelestialStat("Disk Temp", "Millions of °C")
            ),
            suggestedQuestions = listOf(
                "How severe is time dilation near the photon ring?",
                "What did the Event Horizon Telescope observe?"
            )
        ),
        CelestialObject(
            id = "crab_pulsar",
            name = "Crab Pulsar (PSR B0531+21)",
            type = "Millisecond Magnetized Neutron Star",
            description = "A city-sized collapsed stellar core spinning 30 times per second, sweeping twin beams of gamma and radio radiation like a cosmic lighthouse.",
            region = CosmicRegion.EXOTIC,
            visualKind = CelestialVisualKind.PULSAR,
            radius = 3.2f,
            primaryColor = Color(0xFFE0F2FE),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF38BDF8),
            staticPosition = Vec3(25f, 2f, -4f),
            stats = listOf(
                CelestialStat("Diameter", "~20 km"),
                CelestialStat("Spin Rate", "30.2 Rotations/sec"),
                CelestialStat("Magnetic Field", "10¹² Gauss"),
                CelestialStat("Density", "10¹⁷ kg/m³")
            ),
            suggestedQuestions = listOf(
                "How heavy is a teaspoon of neutron star matter?",
                "What supernova created the Crab Pulsar?"
            )
        ),

        // === REGION 4: TRAVERSABLE WORMHOLE ===
        CelestialObject(
            id = "wormhole_bridge",
            name = "Einstein-Rosen Bridge",
            type = "Traversable Spacetime Wormhole",
            description = "A theoretical topological shortcut linking two distant regions of spacetime, stabilized against collapse by exotic negative-energy matter.",
            region = CosmicRegion.WORMHOLE,
            visualKind = CelestialVisualKind.WORMHOLE_PORTAL,
            radius = 8.2f,
            primaryColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF7E22CE),
            staticPosition = Vec3(0f, 0f, -46f),
            stats = listOf(
                CelestialStat("Throat Radius", "7.5 Schwarzschild Units"),
                CelestialStat("Traversal Time", "Near-Instantaneous"),
                CelestialStat("Stability", "Exotic Matter Required"),
                CelestialStat("Destination", "Exoplanets Sector")
            ),
            suggestedQuestions = listOf(
                "Does general relativity allow traversable wormholes?",
                "What is exotic negative energy matter?"
            ),
            isWormhole = true
        ),

        // === REGION 5: GALAXIES & OBSERVABLE UNIVERSE ===
        CelestialObject(
            id = "milky_way",
            name = "Milky Way Galaxy",
            type = "Barred Spiral Galaxy",
            description = "Our home galaxy containing 100–400 billion stars, sweeping spiral arms of nebulae, and a supermassive black hole at its galactic center.",
            region = CosmicRegion.UNIVERSE,
            visualKind = CelestialVisualKind.GALAXY,
            radius = 24f,
            primaryColor = Color(0xFFFEF08A),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFF38BDF8),
            staticPosition = Vec3(-20f, -2f, 4f),
            rotationSpeed = 0.16f,
            stats = listOf(
                CelestialStat("Diameter", "105,700 Light Years"),
                CelestialStat("Stars", "~250 Billion"),
                CelestialStat("Age", "13.6 Billion Yrs"),
                CelestialStat("Local Group", "2nd Largest")
            ),
            suggestedQuestions = listOf(
                "Where is our Solar System located in the Milky Way?",
                "How much of the Milky Way is dark matter?"
            )
        ),
        CelestialObject(
            id = "andromeda",
            name = "Andromeda Galaxy (M31)",
            type = "Spiral Galaxy",
            description = "The nearest major spiral galaxy to the Milky Way, approaching at 110 km/s on a cosmic trajectory to merge in ~4.5 billion years.",
            region = CosmicRegion.UNIVERSE,
            visualKind = CelestialVisualKind.GALAXY,
            radius = 29f,
            primaryColor = Color(0xFFFDE047),
            secondaryColor = Color(0xFFC084FC),
            glowColor = Color(0xFFA855F7),
            staticPosition = Vec3(28f, 11f, -22f),
            rotationSpeed = 0.12f,
            stats = listOf(
                CelestialStat("Distance", "2.54 Million Light Years"),
                CelestialStat("Diameter", "220,000 Light Years"),
                CelestialStat("Stars", "~1 Trillion"),
                CelestialStat("Collision", "In 4.5 Billion Yrs")
            ),
            suggestedQuestions = listOf(
                "Will stars collide when Milky Way and Andromeda merge?",
                "Can Andromeda be seen with the naked eye?"
            )
        )
    )

    fun objectsFor(region: CosmicRegion): List<CelestialObject> =
        allObjects.filter { it.region == region }
}
