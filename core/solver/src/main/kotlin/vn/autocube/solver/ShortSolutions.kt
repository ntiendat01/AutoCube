package vn.autocube.solver

import vn.autocube.cube.*

/** Meet in the middle through depth four. One small reverse map is shared across calls. */
internal object ShortSolutions {
    val transforms by lazy { Move.all.map { Cubies.decode(Cube.SOLVED.apply(it))!! } }
    private data class Node(val cube: Cubies, val path: List<Move>)
    private val reverse by lazy {
        val result = mutableMapOf<String, List<Move>>()
        var frontier = listOf(Node(Cubies(), emptyList()))
        repeat(3) { depth ->
            frontier.forEach { result.putIfAbsent(key(it.cube), it.path.asReversed().map(Move::inverse)) }
            if (depth < 2) frontier = expand(frontier)
        }
        result
    }

    fun find(cube: Cubies, check: () -> Unit): List<Move>? {
        var frontier = listOf(Node(cube, emptyList()))
        repeat(3) { depth ->
            for (node in frontier) {
                check()
                reverse[key(node.cube)]?.let { return node.path + it }
            }
            if (depth < 2) frontier = expand(frontier)
        }
        return null
    }

    private fun expand(nodes: List<Node>): List<Node> = buildList {
        for (node in nodes) for ((i, move) in Move.all.withIndex()) {
            if (move.face == node.path.lastOrNull()?.face) continue
            add(Node(node.cube.then(transforms[i]), node.path + move))
        }
    }

    private fun key(c: Cubies) = buildString(40) {
        for (a in listOf(c.cp,c.co,c.ep,c.eo)) for (value in a) append(value.toChar())
    }
}
