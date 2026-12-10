package vn.autocube.solver

import vn.autocube.cube.Cubies

internal object Coordinates {
    private val combinations = (0 until 4096).filter { Integer.bitCount(it) == 4 }
    private val sliceIds = combinations.withIndex().associate { it.value to it.index }
    val sliceSolved = sliceIds.getValue(0xF00)
    fun rank(a: IntArray): Int {
        var result = 0
        for (i in a.indices) result = result * (a.size - i) + (i + 1 until a.size).count { a[it] < a[i] }
        return result
    }
    fun permutation(rank: Int, n: Int): IntArray {
        var value = rank
        val digits = IntArray(n)
        for (i in n - 1 downTo 0) { digits[i] = value % (n - i); value /= n - i }
        val available = (0 until n).toMutableList()
        return IntArray(n) { available.removeAt(digits[it]) }
    }
    fun encode(c: Cubies, type: Int): Int = when (type) {
        0 -> c.co.take(7).fold(0) { a, b -> a * 3 + b }
        1 -> c.eo.take(11).fold(0) { a, b -> a * 2 + b }
        2 -> sliceIds.getValue(c.ep.indices.fold(0) { a, i -> if (c.ep[i] >= 8) a or (1 shl i) else a })
        3 -> rank(c.cp)
        4 -> rank(c.ep.copyOfRange(0, 8))
        else -> rank(c.ep.copyOfRange(8, 12).map { it - 8 }.toIntArray())
    }
    fun decode(value: Int, type: Int): Cubies {
        val c = Cubies()
        when (type) {
            0, 1 -> {
                val a = if (type == 0) c.co else c.eo
                val base = if (type == 0) 3 else 2
                var rest = value
                for (i in a.size - 2 downTo 0) { a[i] = rest % base; rest /= base }
                a[a.lastIndex] = (base - a.sum() % base) % base
            }
            2 -> {
                var outer = 0; var inner = 8
                for (i in 0..11) c.ep[i] = if (combinations[value] and (1 shl i) != 0) inner++ else outer++
            }
            3 -> permutation(value, 8).copyInto(c.cp)
            4 -> permutation(value, 8).copyInto(c.ep)
            5 -> permutation(value, 4).map { it + 8 }.toIntArray().copyInto(c.ep, 8)
        }
        return c
    }
}
