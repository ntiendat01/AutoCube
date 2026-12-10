package vn.autocube.cube

enum class Face { U, R, F, D, L, B }
data class Move(val face: Face, val turns: Int = 1) {
    init { require(turns in 1..3) }
    fun inverse() = copy(turns = 4 - turns)
    override fun toString() = face.name + when (turns) { 2 -> "2"; 3 -> "'"; else -> "" }
    companion object {
        val all = Face.entries.flatMap { f -> (1..3).map { Move(f, it) } }
        fun parse(text: String): List<Move> = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map {
            require(it.matches(Regex("[URFDLB][2']?")))
            Move(Face.valueOf(it.take(1)), when (it.drop(1)) { "2" -> 2; "'" -> 3; else -> 1 })
        }
    }
}

/** Canonical URFDLB, row-major from outside each face. */
data class Cube(val facelets: String) {
    init { require(facelets.length == 54 && facelets.all { c -> Face.entries.any { it.name[0] == c } }) }
    val solved get() = facelets == SOLVED.facelets
    fun apply(moves: List<Move>) = moves.fold(this) { c, m -> c.apply(m) }
    fun apply(move: Move): Cube {
        var current = facelets
        repeat(move.turns) {
            val next = current.toCharArray()
            Geometry.stickers.forEachIndexed { index, sticker ->
                if (sticker.position.dot(Geometry.normal(move.face)) == 1) {
                    val rotated = Sticker(sticker.position.clockwise(Geometry.normal(move.face)),
                        sticker.normal.clockwise(Geometry.normal(move.face)))
                    next[Geometry.stickers.indexOf(rotated)] = current[index]
                }
            }
            current = String(next)
        }
        return Cube(current)
    }
    companion object { val SOLVED = Cube(Face.entries.joinToString("") { it.name.repeat(9) }) }
}

data class Vec(val x: Int, val y: Int, val z: Int) {
    operator fun plus(o: Vec) = Vec(x + o.x, y + o.y, z + o.z)
    operator fun times(n: Int) = Vec(x * n, y * n, z * n)
    fun dot(o: Vec) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec) = Vec(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun clockwise(axis: Vec) = axis * dot(axis) + axis.cross(this) * -1
}
data class Sticker(val position: Vec, val normal: Vec)
object Geometry {
    fun normal(face: Face) = when (face) {
        Face.U -> Vec(0, 1, 0); Face.R -> Vec(1, 0, 0); Face.F -> Vec(0, 0, 1)
        Face.D -> Vec(0, -1, 0); Face.L -> Vec(-1, 0, 0); Face.B -> Vec(0, 0, -1)
    }
    fun right(face: Face) = when (face) {
        Face.U, Face.F, Face.D -> Vec(1, 0, 0); Face.R -> Vec(0, 0, -1)
        Face.L -> Vec(0, 0, 1); Face.B -> Vec(-1, 0, 0)
    }
    fun up(face: Face) = when (face) {
        Face.U -> Vec(0, 0, -1); Face.D -> Vec(0, 0, 1); else -> Vec(0, 1, 0)
    }
    val stickers = Face.entries.flatMap { f -> (0..8).map { i ->
        Sticker(normal(f) + right(f) * (i % 3 - 1) + up(f) * (1 - i / 3), normal(f))
    } }
}
