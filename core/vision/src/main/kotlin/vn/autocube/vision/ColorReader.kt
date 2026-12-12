package vn.autocube.vision

import vn.autocube.cube.Face
import vn.autocube.cube.ColorScheme
import kotlin.math.*

data class Rgb(val r: Int, val g: Int, val b: Int) {
    val brightness get() = maxOf(r,g,b)
    val packed get() = (r shl 16) or (g shl 8) or b
    companion object { fun unpack(c: Int) = Rgb(c shr 16 and 255, c shr 8 and 255, c and 255) }
}
data class ColorGuess(val face: Face, val uncertain: Boolean)

/** Heuristic baseline, never presented as a calibrated probability. */
object ColorReader {
    private val defaults = listOf(0xEEEEEA, 0xC62828, 0x138A46, 0xFFD500, 0xF57C00, 0x1565C0)
    private fun feature(c: Rgb): DoubleArray {
        val max = maxOf(c.r, c.g, c.b).toDouble().coerceAtLeast(1.0)
        val min = minOf(c.r, c.g, c.b).toDouble()
        val delta = max - min
        var hue = when {
            delta < 1 -> 0.0
            max == c.r.toDouble() -> ((c.g - c.b) / delta) % 6
            max == c.g.toDouble() -> (c.b - c.r) / delta + 2
            else -> (c.r - c.g) / delta + 4
        } * PI / 3
        if (hue < 0) hue += 2 * PI
        val saturation = delta / max
        return doubleArrayOf(cos(hue) * saturation, sin(hue) * saturation, saturation)
    }
    fun distance(a: Rgb, b: Rgb): Double {
        val x = feature(a); val y = feature(b)
        return sqrt(x.indices.sumOf { (x[it] - y[it]).pow(2) })
    }
    fun classify(
        rgb: Rgb, centers: Map<Face, Rgb> = emptyMap(), scheme: ColorScheme = ColorScheme()
    ): ColorGuess {
        val ranked = Face.entries.map { f -> f to distance(rgb, centers[f] ?: Rgb.unpack(defaults[scheme[f].ordinal])) }.sortedBy { it.second }
        val best = ranked[0]
        val exposure = maxOf(rgb.r, rgb.g, rgb.b)
        return ColorGuess(best.first, best.second > .50 || ranked[1].second - best.second < .12 || exposure < 45)
    }
}
