package vn.autocube.vision

import vn.autocube.cube.ColorScheme
import vn.autocube.cube.Face
import kotlin.math.abs

enum class ScanHint {
    Dark, Glare, Duplicate, WrongCenter, Hold, Align, Blur, CheckColors, Ready
}

data class ScanTarget(
    val face: Face,
    val scheme: ColorScheme = ColorScheme(),
    val centers: Map<Face, Rgb> = emptyMap()
)

data class FrameSamples(val colors: List<Rgb>, val glare: Boolean, val grid: ScanHint?)

data class FaceObservation(
    val colors: List<Rgb>,
    val guesses: List<ColorGuess>,
    val hint: ScanHint,
    val sampledAt: Long,
    val autoReady: Boolean
) {
    val canCapture get() = hint in listOf(ScanHint.Ready, ScanHint.CheckColors, ScanHint.Align, ScanHint.Blur)
    fun fresh(now: Long) = now - sampledAt in 0..500
}

/** Compare to the first sample of a continuous run so slow drift also resets the timer. */
class StabilityGate {
    private var anchor: List<Rgb>? = null
    private var since = 0L
    private var last = 0L
    val duration get() = last - since

    fun update(colors: List<Rgb>, nowMs: Long): Boolean {
        val start = anchor
        if (start == null || nowMs - last !in 0..350 || start.indices.any {
                ColorReader.distance(start[it], colors[it]) >= .08 ||
                    abs(start[it].brightness - colors[it].brightness) >= 18
            }) {
            anchor = colors.toList()
            since = nowMs
        }
        last = nowMs
        return duration >= 400
    }

    fun reset() { anchor = null }
}

/** Runs on the analysis executor. A still frame is only one of the capture conditions. */
class ScanQuality(private val target: ScanTarget) {
    private val gate = StabilityGate()
    private var clearSince: Long? = null

    fun reset() {
        gate.reset()
        clearSince = null
    }

    fun inspect(frame: FrameSamples, now: Long): FaceObservation {
        val colors = frame.colors
        val guesses = colors.map { ColorReader.classify(it, target.centers, target.scheme) }
        val center = guesses[4]
        val blocker = when {
            colors[4].brightness < 45 || colors.count { it.brightness < 45 } >= 3 -> ScanHint.Dark
            frame.glare -> ScanHint.Glare
            center.face != target.face && center.face in target.centers -> ScanHint.Duplicate
            center.face != target.face -> ScanHint.WrongCenter
            else -> null
        }
        if (blocker != null) reset()
        val stable = blocker == null && gate.update(colors, now)
        val warning = frame.grid ?: if (guesses.any { it.uncertain }) ScanHint.CheckColors else null
        if (blocker != null || warning != null) clearSince = null
        else if (clearSince == null) clearSince = now
        val hint = blocker ?: if (!stable) ScanHint.Hold else warning ?: ScanHint.Ready
        val auto = hint == ScanHint.Ready && gate.duration >= 900 && now - (clearSince ?: now) >= 900
        return FaceObservation(colors, guesses, hint, now, auto)
    }
}
