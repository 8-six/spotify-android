package com.quackify.compose.player

import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** How the colour pools move behind the Now Playing artwork. One style is picked per track. */
internal enum class NpvMotionStyle {
    /** Four wide pools wander on slow looping paths. */
    Drift,

    /** Tall soft ribbons sway sideways like an aurora. */
    Aurora,

    /** Pools circle the centre and swell as they go. */
    Orbit;

    companion object {
        /** The same track always gets the same style, so a replay looks familiar. */
        fun forTrack(seed: String): NpvMotionStyle = entries[abs(seed.hashCode()) % entries.size]
    }
}

private const val TAU = 2f * Math.PI.toFloat()

/**
 * Cover-coloured motion over the Now Playing wash. It reuses the baked pool
 * mask the mesh shimmer already owns, so each tick is a handful of scaled
 * image draws: no blur, no allocation beyond a colour filter per pool, and no
 * recomposition because the clock is read in the draw phase only.
 *
 * Seed the phases from the track so two songs never animate the same way.
 */
internal fun Modifier.npvMotionBackdrop(
    seed: String,
    palette: DeepFeelPalette,
    dominantColor: Color,
    clock: State<Float>?,
): Modifier = drawWithCache {
    // Everything that depends only on the track or the palette is settled once here.
    val style = NpvMotionStyle.forTrack(seed)
    val colors = listOf(palette.accent, palette.glow, palette.base, dominantColor)
    val filters = colors.map { ColorFilter.tint(it) }
    val rnd = Random(seed.hashCode())
    val phases = FloatArray(colors.size) { rnd.nextFloat() * TAU }
    val speeds = IntArray(colors.size) { 1 + rnd.nextInt(2) }
    val mask = meshPoolMask()
    val w = size.width
    val h = size.height
    onDrawBehind {
    if (clock == null || w <= 0f || h <= 0f) return@onDrawBehind
    val t = clock.value * TAU
    for (i in colors.indices) {
        val phase = phases[i]
        val speed = speeds[i]
        val a = t * speed + phase
        val cx: Float
        val cy: Float
        val rx: Float
        val ry: Float
        when (style) {
            NpvMotionStyle.Drift -> {
                cx = w * (0.5f + 0.38f * sin(a * 0.9f + i))
                cy = h * (0.45f + 0.30f * sin(a * 1.3f + i * 2.1f))
                rx = w * (0.55f + 0.10f * sin(a + i))
                ry = rx
            }
            NpvMotionStyle.Aurora -> {
                cx = w * (0.15f + 0.23f * i + 0.12f * sin(a + i))
                cy = h * (0.35f + 0.08f * cos(a * 0.7f + i))
                rx = w * (0.34f + 0.06f * sin(a * 1.1f))
                ry = h * (0.55f + 0.08f * cos(a + i))
            }
            NpvMotionStyle.Orbit -> {
                val radius = w * (0.22f + 0.10f * i)
                cx = w * 0.5f + radius * cos(a + i * TAU / colors.size)
                cy = h * 0.40f + radius * 0.9f * sin(a + i * TAU / colors.size)
                rx = w * (0.45f + 0.12f * sin(a * 1.5f + i))
                ry = rx
            }
        }
        val alpha = 0.30f + 0.12f * sin(a * 0.8f + i)
        drawImage(
            image = mask,
            dstOffset = IntOffset((cx - rx).toInt(), (cy - ry).toInt()),
            dstSize = IntSize((rx * 2f).toInt().coerceAtLeast(1), (ry * 2f).toInt().coerceAtLeast(1)),
            alpha = alpha.coerceIn(0f, 1f),
            colorFilter = filters[i],
        )
    }
    }
}
