package vn.autocube.vision

import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import kotlin.math.abs
import kotlin.math.round

class ScanQualityTest {
    private val red = Rgb(198,40,40)
    private val green = Rgb(19,138,70)
    private val black = Rgb(10,10,10)
    private val clear = FrameSamples(List(9) { red }, false, null)
    private fun inspect(frame: FrameSamples, target: ScanTarget = ScanTarget(Face.R)): FaceObservation {
        val quality = ScanQuality(target)
        return (0..10).map { quality.inspect(frame,it*100L) }.last()
    }

    @Test fun blocksDarkGlareWrongAndDuplicateEvenWhenStationary() {
        val dark = inspect(FrameSampler.sample { _, _ -> black })
        val glare = inspect(FrameSampler.sample { _, _ -> Rgb(255,255,255) })
        val wrong = inspect(clear,ScanTarget(Face.F))
        val duplicate = inspect(clear,ScanTarget(Face.F, centers = mapOf(Face.R to red)))
        assertEquals(ScanHint.Dark,dark.hint)
        assertEquals(ScanHint.Glare,glare.hint)
        assertEquals(ScanHint.WrongCenter,wrong.hint)
        assertEquals(ScanHint.Duplicate,duplicate.hint)
        for (f in listOf(dark,glare,wrong,duplicate)) assertFalse(f.canCapture || f.autoReady)
    }

    @Test fun onlyClearStableFreshFramesCanAutoCapture() {
        val quality = ScanQuality(ScanTarget(Face.R))
        for (i in 0..9) {
            val result = quality.inspect(clear, 100L*i)
            assertEquals(i>=4,result.canCapture)
            assertEquals(i>=9,result.autoReady)
            assertFalse(result.fresh(result.sampledAt+501))
        }
        assertFalse(quality.inspect(clear, 1500).canCapture)
        quality.reset()
        assertFalse(quality.inspect(clear, 1600).canCapture)
        val unsure = inspect(clear.copy(colors = List(9) { if (it==2) black else red }))
        assertEquals(ScanHint.CheckColors,unsure.hint)
        assertTrue(unsure.canCapture)
        assertFalse(unsure.autoReady)
    }

    @Test fun sharpGroovesBlurAndMisalignment() {
        val aligned = FrameSampler.sample { x,y ->
            if (abs(round(x)-x)<.03f || abs(round(y)-y)<.03f) black else red
        }
        assertTrue(inspect(aligned).autoReady)
        val shifted = FrameSampler.sample { x,y ->
            if (abs(round(x)-x+.27f)<.03f || abs(round(y)-y+.27f)<.03f) black else red
        }
        val blurred = FrameSampler.sample { x,y ->
            val distance = minOf(abs(round(x)-x),abs(round(y)-y))
            Rgb(98 + (distance.coerceAtMost(.3f)*333).toInt(),40,40)
        }
        assertEquals(ScanHint.Align,inspect(shifted).hint)
        assertEquals(ScanHint.Blur,inspect(blurred).hint)
        assertFalse(inspect(blurred).autoReady)
        assertFalse(inspect(FrameSampler.sample { _, _ -> red }).autoReady)
    }

    @Test fun newGripUsesLogicalFaceAndCalibratedCenters() {
        val grip = ColorScheme(CubeColor.White, CubeColor.Red)
        assertTrue(inspect(clear,ScanTarget(Face.F, grip)).autoReady)
        assertEquals(Face.L, ColorReader.classify(green,scheme=grip).face)
        val orange = Rgb(245,124,0)
        val raw = List<Int?>(54) { listOf(0xEEEEEA,0x1565C0,red.packed,0xFFD500,green.packed,orange.packed)[it/9] }
        assertEquals(Cube.SOLVED.facelets,ScanPlan.merge("?".repeat(54),raw))
    }
}
