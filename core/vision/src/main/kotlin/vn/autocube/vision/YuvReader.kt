package vn.autocube.vision

import java.nio.ByteBuffer

/** Plane offsets include the buffer position, row padding and interleaved chroma stride. */
data class PlaneBytes(val buffer: ByteBuffer, val rowStride: Int, val pixelStride: Int) {
    fun at(x: Int, y: Int): Int = buffer.get(buffer.position() + y * rowStride + x * pixelStride).toInt() and 255
}
object YuvReader {
    fun read(planes: List<PlaneBytes>, x: Int, y: Int): Rgb {
        val luminance = (planes[0].at(x,y)-16).coerceAtLeast(0)*1.164
        val u = planes[1].at(x/2,y/2)-128
        val v = planes[2].at(x/2,y/2)-128
        fun channel(value: Double) = value.toInt().coerceIn(0,255)
        return Rgb(channel(luminance+1.596*v),channel(luminance-.392*u-.813*v),channel(luminance+2.017*u))
    }
}
