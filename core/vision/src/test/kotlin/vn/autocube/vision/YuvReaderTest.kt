package vn.autocube.vision

import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class YuvReaderTest {
    @Test fun respectsRowPixelStrideAndBufferOffset() {
        val bytes = ByteBuffer.wrap(byteArrayOf(99,99,0,10,0,20,99,99,0,30,0,40))
        bytes.position(2)
        val plane = PlaneBytes(bytes,6,2)
        assertEquals(0,plane.at(0,0))
        assertEquals(30,PlaneBytes(bytes,6,1).at(1,1))
        assertEquals(0,plane.at(1,1))
    }
    @Test fun neutralBlackAndWhiteConversion() {
        val chroma=PlaneBytes(ByteBuffer.wrap(byteArrayOf(128.toByte())),1,1)
        fun sample(y: Int) = YuvReader.read(listOf(PlaneBytes(ByteBuffer.wrap(byteArrayOf(y.toByte())),1,1),chroma,chroma),0,0)
        assertEquals(Rgb(0,0,0),sample(16))
        val white=sample(235)
        assertTrue(white.r in 253..255 && white.r==white.g && white.g==white.b)
    }
}
