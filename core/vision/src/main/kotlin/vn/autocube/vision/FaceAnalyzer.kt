package vn.autocube.vision

import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

class FaceAnalyzer(
    target: ScanTarget,
    private val viewSize: () -> Pair<Int, Int>,
    private val onResult: (FaceObservation?) -> Unit
) : ImageAnalysis.Analyzer {
    @Volatile private var sensorToView: Matrix? = null
    private var activeTransform: Matrix? = null
    private val quality = ScanQuality(target)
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
            if (activeTransform != view) quality.reset()
            activeTransform = view
            val inverse = Matrix()
            if (!view.invert(inverse)) return invalidate()
            val (width, height) = viewSize()
            if (width <= 0 || height <= 0) return invalidate()
            val matrix = Matrix().apply { setConcat(image.imageInfo.sensorToBufferTransformMatrix, inverse) }
            val planes = image.planes.map { PlaneBytes(it.buffer, it.rowStride, it.pixelStride) }
            val crop = image.cropRect
            val point = FloatArray(2)
            val frame = FrameSampler.sample { col, row ->
                point[0] = width * FrameSampler.fraction(col)
                point[1] = height * FrameSampler.fraction(row)
                matrix.mapPoints(point)
                val x = point[0].toInt()
                val y = point[1].toInt()
                require(crop.contains(x,y))
                YuvReader.read(planes,x,y)
            }
            if (sensorToView == view && viewSize() == (width to height)) onResult(quality.inspect(frame, now))
            else invalidate()
        } catch (_: RuntimeException) { invalidate() }
        finally { image.close() }
    }
    private fun invalidate() { quality.reset(); onResult(null) }
}
