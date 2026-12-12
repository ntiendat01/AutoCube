package vn.autocube.cube

/** Order is independent of the current grip. Standard opposite pairs are three apart. */
enum class CubeColor { White, Red, Green, Yellow, Orange, Blue }

/** Logical URFDLB axes expressed in the physical cube's standard frame. */
data class ColorScheme(val top: CubeColor = CubeColor.White, val front: CubeColor = CubeColor.Green) {
    init { require(top.ordinal % 3 != front.ordinal % 3) }

    private val colors = run {
        fun axis(color: CubeColor) = Geometry.normal(Face.entries[color.ordinal])
        val u = axis(top)
        val f = axis(front)
        val r = u.cross(f)
        listOf(u, r, f, u * -1, r * -1, f * -1).map { direction ->
            CubeColor.entries.single { axis(it) == direction }
        }
    }

    operator fun get(face: Face) = colors[face.ordinal]
    fun face(color: CubeColor) = Face.entries[colors.indexOf(color)]
    fun encode() = colors.joinToString("") { it.ordinal.toString() }

    companion object {
        fun decode(value: String): ColorScheme {
            require(value.length == 6 && value.all { it in '0'..'5' })
            val scheme = ColorScheme(CubeColor.entries[value[0].digitToInt()], CubeColor.entries[value[2].digitToInt()])
            require(scheme.encode() == value)
            return scheme
        }
    }
}
