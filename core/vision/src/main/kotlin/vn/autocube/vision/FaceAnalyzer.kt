package vn.autocube.vision

import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

/** Immutable result only; no ImageProxy or frame leaves this class. */
data class FaceObservation(val colors: List<Rgb>, val stable: Boolean, val sampledAt: Long)

class FaceAnalyzer(
    private val viewSize: () -> Pair<Int, Int>,
    private val onResult: (FaceObservation?) -> Unit
) : ImageAnalysis.Analyzer {
    @Volatile private var sensorToView: Matrix? = null
    private val gate = StabilityGate()
    private var lastSample = 0L
    override fun getTargetCoordinateSystem() = ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED
    override fun updateTransform(matrix: Matrix?) {
        sensorToView = matrix?.let(::Matrix)
    }
    override fun analyze(image: ImageProxy) {
        try {
            val now = SystemClock.elapsedRealtime()
            if (now - lastSample < 100) return
            lastSample = now
            val view = sensorToView ?: return invalidate()
            val inverse = Matrix()
            if (!view.invert(inverse)) return invalidate()
            val (width, height) = viewSize()
            if (width <= 0 || height <= 0) return invalidate()
            val planes = image.planes.map { PlaneBytes(it.buffer,it.rowStride,it.pixelStride) }
            val colors = (0..8).map { i ->
                val samples = ArrayList<Rgb>(25)
                for (dy in -2..2) for (dx in -2..2) {
                    // Reticle is 12%..88% of view; patches stay inside sticker centers.
                    val point = floatArrayOf(width * (.12f + .76f * ((i % 3 + .5f + dx * .025f) / 3)),
                        height * (.12f + .76f * ((i / 3 + .5f + dy * .025f) / 3)))
                    inverse.mapPoints(point)
                    image.imageInfo.sensorToBufferTransformMatrix.mapPoints(point)
                    val x = point[0].toInt(); val y = point[1].toInt()
                    if (!image.cropRect.contains(x,y)) return invalidate()
                    samples += YuvReader.read(planes,x,y)
                }
                Rgb(samples.map { it.r }.sorted()[12],samples.map { it.g }.sorted()[12],samples.map { it.b }.sorted()[12])
            }
            onResult(FaceObservation(colors,gate.update(colors,now),now))
        } catch (_: RuntimeException) { invalidate() }
        finally { image.close() }
    }
    private fun invalidate() { gate.reset(); onResult(null) }
}
