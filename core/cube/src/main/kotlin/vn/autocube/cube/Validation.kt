package vn.autocube.cube

/** Cubie ordering: URF,UFL,ULB,UBR,DFR,DLF,DBL,DRB; UR,UF,UL,UB,DR,DF,DL,DB,FR,FL,BL,BR. */
class Cubies(
    val cp: IntArray = IntArray(8) { it }, val co: IntArray = IntArray(8),
    val ep: IntArray = IntArray(12) { it }, val eo: IntArray = IntArray(12)
) {
    fun then(m: Cubies) = Cubies(
        IntArray(8) { cp[m.cp[it]] }, IntArray(8) { (co[m.cp[it]] + m.co[it]) % 3 },
        IntArray(12) { ep[m.ep[it]] }, IntArray(12) { (eo[m.ep[it]] + m.eo[it]) % 2 })
    companion object {
        val corners = arrayOf(intArrayOf(8,9,20), intArrayOf(6,18,38), intArrayOf(0,36,47), intArrayOf(2,45,11),
            intArrayOf(29,26,15), intArrayOf(27,44,24), intArrayOf(33,53,42), intArrayOf(35,17,51))
        val edges = arrayOf(intArrayOf(5,10), intArrayOf(7,19), intArrayOf(3,37), intArrayOf(1,46),
            intArrayOf(32,16), intArrayOf(28,25), intArrayOf(30,43), intArrayOf(34,52),
            intArrayOf(23,12), intArrayOf(21,41), intArrayOf(50,39), intArrayOf(48,14))
        val cornerColors = corners.map { a -> a.map { Cube.SOLVED.facelets[it] } }
        val edgeColors = edges.map { a -> a.map { Cube.SOLVED.facelets[it] } }
        fun decode(cube: Cube): Cubies? {
            val result = Cubies()
            for (i in corners.indices) {
                val colors = corners[i].map { cube.facelets[it] }
                val orientation = colors.indexOfFirst { it == 'U' || it == 'D' }
                if (orientation < 0) return null
                val id = cornerColors.indexOfFirst { it[1] == colors[(orientation + 1) % 3] && it[2] == colors[(orientation + 2) % 3] }
                if (id < 0 || cornerColors[id][0] != colors[orientation]) return null
                result.cp[i] = id; result.co[i] = orientation
            }
            for (i in edges.indices) {
                val colors = edges[i].map { cube.facelets[it] }
                val id = edgeColors.indexOfFirst { it == colors || it == colors.reversed() }
                if (id < 0) return null
                result.ep[i] = id; result.eo[i] = if (edgeColors[id] == colors) 0 else 1
            }
            return result
        }
    }
}

enum class CubeIssue { ColorCount, Center, InvalidCubie, DuplicateCubie, CornerTwist, EdgeFlip, ParityMismatch }
class ValidCube internal constructor(val cube: Cube, val cubies: Cubies)
data class Validation(val valid: ValidCube? = null, val issue: CubeIssue? = null)
object CubeValidator {
    fun validate(cube: Cube): Validation {
        fun fail(issue: CubeIssue) = Validation(issue = issue)
        if (Face.entries.any { f -> cube.facelets.count { it == f.name[0] } != 9 }) return fail(CubeIssue.ColorCount)
        if (Face.entries.any { cube.facelets[it.ordinal * 9 + 4] != it.name[0] }) return fail(CubeIssue.Center)
        val c = Cubies.decode(cube) ?: return fail(CubeIssue.InvalidCubie)
        if (c.cp.toSet().size != 8 || c.ep.toSet().size != 12) return fail(CubeIssue.DuplicateCubie)
        if (c.co.sum() % 3 != 0) return fail(CubeIssue.CornerTwist)
        if (c.eo.sum() % 2 != 0) return fail(CubeIssue.EdgeFlip)
        if (parity(c.cp) != parity(c.ep)) return fail(CubeIssue.ParityMismatch)
        return Validation(ValidCube(cube, c))
    }
    private fun parity(a: IntArray): Int = a.indices.sumOf { i -> (i + 1 until a.size).count { a[i] > a[it] } } % 2
}
