package vn.autocube.vision

import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.Face

class ColorReaderTest {
    private val palette = listOf(0xEEEEEA,0xC62828,0x138A46,0xFFD500,0xF57C00,0x1565C0)
    @Test fun distinctCubeColorsAndDarkerSamples() {
        palette.forEachIndexed { index, value ->
            val c = Rgb.unpack(value)
            assertEquals(Face.entries[index],ColorReader.classify(c).face)
            assertEquals(Face.entries[index],ColorReader.classify(Rgb(c.r*3/4,c.g*3/4,c.b*3/4)).face)
        }
        assertTrue(ColorReader.classify(Rgb(10,10,10)).uncertain)
    }
    @Test fun centerReferencesAdaptWithoutEnforcingColorCounts() {
        val centers = Face.entries.associateWith { Rgb.unpack(palette[it.ordinal]) }
        for ((face,color) in centers) {
            assertEquals(face,ColorReader.classify(color,centers).face)
            assertFalse(ColorReader.classify(color,centers).uncertain)
        }
        val raw=List<Int?>(54) { palette[it/9] }
        val draft=Face.entries.joinToString("") { it.name.repeat(9) }
        // Explicit manual corrections survive the final center calibration.
        val corrected=draft.toCharArray().also{it[0]='R'}.concatToString()
        val correctedRaw=raw.toMutableList().also{it[0]=null}
        assertEquals('R',ScanPlan.merge(corrected,correctedRaw)[0])
        val wrongCounts=raw.toMutableList().also{it[0]=palette[1]}
        val merged=ScanPlan.merge(draft,wrongCounts)
        assertEquals(10,merged.count{it=='R'})
    }
    @Test fun stabilityRequiresTimeAndResetsOnMotion() {
        val gate=StabilityGate()
        val face=List(9){Rgb(180,40,40)}
        assertFalse(gate.update(face,1000))
        assertFalse(gate.update(face,1200))
        assertTrue(gate.update(face,1400))
        val moved=face.toMutableList().also{it[0]=Rgb(10,50,170)}
        assertFalse(gate.update(moved,1500))
        gate.reset()
        assertFalse(gate.update(face,2000))
    }
    @Test fun faceOrientationMatchesCanonicalSpec() {
        assertEquals(listOf(Face.F,Face.R,Face.B,Face.L,Face.U,Face.D),ScanPlan.order)
        assertEquals(Face.B,ScanPlan.top(Face.U))
        assertEquals(Face.F,ScanPlan.top(Face.D))
        for(f in listOf(Face.F,Face.R,Face.B,Face.L))assertEquals(Face.U,ScanPlan.top(f))
    }
}
