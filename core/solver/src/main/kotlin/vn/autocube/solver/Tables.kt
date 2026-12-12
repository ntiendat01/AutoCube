package vn.autocube.solver

import vn.autocube.cube.*

internal class Tables(private val check: () -> Unit, restored: TableData? = null) {
    val phase2Moves = intArrayOf(0, 1, 2, 4, 7, 9, 10, 11, 13, 16)
    private val transforms get() = ShortSolutions.transforms
    val transitions: Array<IntArray?> = restored?.transitions?.map { it }?.toTypedArray() ?: arrayOfNulls(6)
    private val sizes = intArrayOf(2187, 2048, 495, 40320, 40320, 24)
    init {
        if (restored == null) for (type in 0..5) {
            val moveIds = if (type < 3) (0..17).toList() else phase2Moves.toList()
            val table = IntArray(sizes[type] * moveIds.size)
            for (value in 0 until sizes[type]) {
                if (value % 512 == 0) check()
                val c = Coordinates.decode(value, type)
                moveIds.forEachIndexed { i, m -> table[value * moveIds.size + i] = Coordinates.encode(c.then(transforms[m]), type) }
            }
            transitions[type] = table
        }
    }
    fun next(type: Int, value: Int, move: Int) = transitions[type]!![value * (if (type < 3) 18 else 10) + move]
    val twistSlice = restored?.pruning?.get(0) ?: pruning(0, 2, 0, Coordinates.sliceSolved)
    val flipSlice = restored?.pruning?.get(1) ?: pruning(1, 2, 0, Coordinates.sliceSolved)
    val cornerSlice = restored?.pruning?.get(2) ?: pruning(3, 5, 0, 0)
    val edgeSlice = restored?.pruning?.get(3) ?: pruning(4, 5, 0, 0)
    private fun pruning(a: Int, b: Int, rootA: Int, rootB: Int): ByteArray {
        val width = sizes[b]
        val distances = ByteArray(sizes[a] * width) { -1 }
        val queue = IntArray(distances.size)
        var head = 0; var tail = 1
        queue[0] = rootA * width + rootB; distances[queue[0]] = 0
        while (head < tail) {
            if (head % 4096 == 0) check()
            val state = queue[head++]
            val depth = distances[state] + 1
            val x = state / width; val y = state % width
            for (m in 0 until if (a < 3) 18 else 10) {
                val n = next(a, x, m) * width + next(b, y, m)
                if (distances[n] < 0) { distances[n] = depth.toByte(); queue[tail++] = n }
            }
        }
        return distances
    }
    fun phase1Bound(t: Int, f: Int, s: Int) = maxOf(twistSlice[t * 495 + s].toInt(), flipSlice[f * 495 + s].toInt())
    fun phase2Bound(c: Int, e: Int, s: Int) = maxOf(cornerSlice[c * 24 + s].toInt(), edgeSlice[e * 24 + s].toInt())
}
