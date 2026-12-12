package vn.autocube.solver

import org.junit.Assert.*
import org.junit.Test
import java.io.*
import java.util.zip.*
import kotlinx.coroutines.CancellationException

class TableCodecTest {
    private val asset get() = File(System.getProperty("autocube.tables"))

    @Test fun packagedTablesMatchFreshGenerationExactly() {
        val generated = Tables({})
        val restored = TableCodec.read(asset.inputStream()) {}
        for (i in 0..5) assertArrayEquals(generated.transitions[i],restored.transitions[i])
        assertArrayEquals(generated.twistSlice,restored.twistSlice)
        assertArrayEquals(generated.flipSlice,restored.flipSlice)
        assertArrayEquals(generated.cornerSlice,restored.cornerSlice)
        assertArrayEquals(generated.edgeSlice,restored.edgeSlice)
        val out = ByteArrayOutputStream()
        assertEquals(TableCodec.SHA256,TableCodec.write(generated,out))
        assertArrayEquals(asset.readBytes(),out.toByteArray())
    }

    @Test fun rejectsMissingBytesWrongVersionLengthAndChecksum() {
        val raw = GZIPInputStream(asset.inputStream()).use { it.readBytes() }
        fun zip(bytes: ByteArray): InputStream {
            val output = ByteArrayOutputStream()
            GZIPOutputStream(output).use { it.write(bytes) }
            return ByteArrayInputStream(output.toByteArray())
        }
        assertThrows(EOFException::class.java) { TableCodec.read(zip(raw.copyOf(100))) {} }
        assertThrows(IllegalArgumentException::class.java) {
            TableCodec.read(zip(raw.copyOf().also { it[7] = 99 })) {}
        }
        assertThrows(IllegalArgumentException::class.java) {
            TableCodec.read(zip(raw.copyOf().also { it[8] = 127 })) {}
        }
        assertThrows(IllegalArgumentException::class.java) {
            TableCodec.read(zip(raw.copyOf().also { it[it.lastIndex] = 30 })) {}
        }
    }

    @Test fun loadingCanBeCancelledAndClosesInput() {
        var closed = false
        val source = object : ByteArrayInputStream(asset.readBytes()) {
            override fun close() { closed = true; super.close() }
        }
        assertThrows(CancellationException::class.java) {
            TableCodec.read(source) { throw CancellationException("Stopped") }
        }
        assertTrue(closed)
    }
}
