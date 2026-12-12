package vn.autocube.vision

import kotlin.math.abs

/** All points use cell coordinates in the same 3x3 reticle as the preview. */
object FrameSampler {
    const val OFFSET = .12f
    const val SPAN = .76f
    fun fraction(position: Float) = OFFSET + SPAN * position / 3f

    fun sample(pixel: (Float, Float) -> Rgb): FrameSamples {
        var clipped = 0
        var highlight = false
        val colors = List(9) { i ->
            val samples = ArrayList<Rgb>(25)
            for (dy in -2..2) for (dx in -2..2) {
                samples += pixel(i % 3 + .5f + dx * .07f, i / 3 + .5f + dy * .07f)
            }
            val center = Rgb(samples.map { it.r }.sorted()[12], samples.map { it.g }.sorted()[12],
                samples.map { it.b }.sorted()[12])
            val white = samples.count { minOf(it.r, it.g, it.b) >= 250 }
            if (white >= 18) clipped++
            if (white >= 4 && minOf(center.r, center.g, center.b) < 160) highlight = true
            center
        }
        // Probe each internal seam in both directions. A colored jump OR a dark groove is an edge.
        var sharp = 0
        var visible = 0
        var shifted = 0
        for (vertical in listOf(true, false)) for (cell in 0..2) for (seam in 1..2) {
            val line = (-8..8).map {
                val x = seam + it * .045f
                val y = cell + .5f
                if (vertical) pixel(x, y) else pixel(y, x)
            }
            val jumps = line.zipWithNext { a, b -> contrast(a, b) }
            val peak = jumps.maxOrNull() ?: 0
            val central = jumps.subList(4, 12).maxOrNull() ?: 0
            if (peak >= 32 && central < peak * .55f) shifted++
            if (central >= 32) sharp++
            if (line.any { contrast(line[0], it) > 45 }) visible++
        }
        val grid = when {
            shifted >= 4 || visible < 5 -> ScanHint.Align
            sharp < 5 -> ScanHint.Blur
            else -> null
        }
        // A single saturated white sticker may be genuine.
        return FrameSamples(colors, highlight || clipped >= 5, grid)
    }

    private fun contrast(a: Rgb, b: Rgb) = maxOf(abs(a.r-b.r), abs(a.g-b.g), abs(a.b-b.b))
}
