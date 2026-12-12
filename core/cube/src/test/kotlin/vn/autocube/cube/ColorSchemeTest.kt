package vn.autocube.cube

import org.junit.Assert.*
import org.junit.Test

class ColorSchemeTest {
    @Test fun allGripsRoundTripAndPreserveHandedness() {
        val encodings = mutableSetOf<String>()
        for (up in CubeColor.entries) for (front in CubeColor.entries) {
            if (up.ordinal % 3 == front.ordinal % 3) {
                assertThrows(IllegalArgumentException::class.java) { ColorScheme(up, front) }
                continue
            }
            val grip = ColorScheme(up, front)
            encodings += grip.encode()
            assertEquals(grip, ColorScheme.decode(grip.encode()))
            for (face in Face.entries) assertEquals(face, grip.face(grip[face]))
        }
        assertEquals(24, encodings.size)
        assertEquals("012345", ColorScheme().encode())
        assertEquals(CubeColor.Blue, ColorScheme(CubeColor.White, CubeColor.Red)[Face.R])
        assertEquals(CubeColor.Orange, ColorScheme(CubeColor.Yellow, CubeColor.Green)[Face.R])
        assertThrows(IllegalArgumentException::class.java) { ColorScheme.decode("012354") }
    }
}
