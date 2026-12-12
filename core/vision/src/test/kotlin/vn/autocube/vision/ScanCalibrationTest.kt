package vn.autocube.vision

import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*

class ScanCalibrationTest {
    @Test fun warmLightSeparatesCloseColorsAfterCalibration() {
        val references = mapOf(
            Face.R to Rgb(212, 72, 40),
            Face.L to Rgb(238, 131, 32),
            Face.D to Rgb(232, 185, 65),
            Face.U to Rgb(222, 211, 182)
        )
        for ((face, reference) in references) {
            val adjusted = Rgb(reference.r*4/5, reference.g*4/5, reference.b*4/5)
            assertEquals(ColorGuess(face,false),ColorReader.classify(adjusted, references))
        }
        assertTrue(ColorReader.classify(Rgb(225, 101, 36), references).uncertain)
    }

    @Test fun anInterruptionRequiresANewClearInterval() {
        val target = ScanTarget(Face.R)
        val quality = ScanQuality(target)
        val frame = FrameSamples(List(9) { Rgb(198,40,40) },false,null)
        for (t in 0..8) assertFalse(quality.inspect(frame,100L*t).autoReady)
        assertFalse(quality.inspect(frame.copy(grid=ScanHint.Blur),900).autoReady)
        for (t in 10..18) assertFalse(quality.inspect(frame,100L*t).autoReady)
        assertTrue(quality.inspect(frame,1900).autoReady)
        assertFalse(quality.inspect(frame.copy(glare=true),2000).canCapture)
        assertFalse(quality.inspect(frame,2100).canCapture)
        assertFalse(quality.inspect(frame,2200).canCapture)
    }

    @Test fun asymmetricPatternStaysInRowMajorOrder() {
        val expected = listOf(0xffd500,0xc62828,0xeeeeea,0xf57c00,0x138a46,0x1565c0,0x138a46,0xeeeeea,0xc62828)
        val frame = FrameSampler.sample { x, y -> Rgb.unpack(expected[y.toInt()*3 + x.toInt()]) }
        assertEquals(expected, frame.colors.map { it.packed })
        val quality = ScanQuality(ScanTarget(Face.F))
        val result = (0..10).map { quality.inspect(frame,it*100L) }.last()
        assertEquals("DRULFBFUR", result.guesses.joinToString("") { it.face.name })
        assertTrue(result.autoReady)
    }
}
