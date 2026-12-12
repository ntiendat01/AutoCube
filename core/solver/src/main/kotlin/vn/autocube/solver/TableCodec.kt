package vn.autocube.solver

import java.io.*
import java.security.DigestInputStream
import java.security.DigestOutputStream
import java.security.MessageDigest
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

internal data class TableData(val transitions: Array<IntArray>, val pruning: Array<ByteArray>)

/** Owned tables only. Fixed dimensions and SHA-256 prevent accepting partial/stale assets. */
internal object TableCodec {
    const val ASSET = "solver-tables-v1.acb"
    const val SHA256 = "3527b98c41808f8731ebeae512da1ea60acccdb6e04968926ed5a67eb0e98606"
    private val sizes = intArrayOf(2187,2048,495,40320,40320,24)
    private val pruneSizes = intArrayOf(2187*495,2048*495,40320*24,40320*24)
    private const val MAGIC = 0x41435542

    fun read(source: InputStream, check: () -> Unit): Tables {
        val digest = MessageDigest.getInstance("SHA-256")
        DataInputStream(BufferedInputStream(DigestInputStream(GZIPInputStream(source), digest))).use { input ->
            require(input.readInt() == MAGIC && input.readInt() == 1) { "Invalid tables version" }
            val transitions = Array(6) { type ->
                val moves = if (type < 3) 18 else 10
                require(input.readInt() == sizes[type] * moves)
                IntArray(sizes[type] * moves) { i ->
                    if (i % 4096 == 0) check()
                    input.readUnsignedShort().also { require(it < sizes[type]) }
                }
            }
            val pruning = Array(4) { i ->
                require(input.readInt() == pruneSizes[i])
                ByteArray(pruneSizes[i]).also { bytes ->
                    for (offset in bytes.indices step 8192) {
                        check()
                        input.readFully(bytes, offset, minOf(8192,bytes.size-offset))
                    }
                }
            }
            require(input.read() == -1) { "Trailing table data" }
            require(digest.digest().hex() == SHA256) { "Tables checksum mismatch" }
            return Tables(check,TableData(transitions,pruning))
        }
    }

    fun write(tables: Tables, destination: OutputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        DataOutputStream(BufferedOutputStream(DigestOutputStream(GZIPOutputStream(destination),digest))).use { output ->
            output.writeInt(MAGIC)
            output.writeInt(1)
            tables.transitions.forEach { nullable ->
                val values = requireNotNull(nullable)
                output.writeInt(values.size)
                values.forEach { output.writeShort(it) }
            }
            listOf(tables.twistSlice,tables.flipSlice,tables.cornerSlice,tables.edgeSlice).forEach {
                output.writeInt(it.size)
                output.write(it)
            }
        }
        return digest.digest().hex()
    }

    private fun ByteArray.hex() = joinToString("") { "%02x".format(it.toInt() and 255) }
}
