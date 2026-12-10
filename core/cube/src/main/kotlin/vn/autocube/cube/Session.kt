package vn.autocube.cube

data class SolveSession(val initial: Cube, val moves: List<Move>, val confirmed: Int = 0, val revision: Long = 0) {
    init { require(confirmed in 0..moves.size); require(initial.apply(moves).solved) }
    val predicted get() = initial.apply(moves.take(confirmed))
    val finished get() = confirmed == moves.size
    fun confirm(expectedRevision: Long, expectedIndex: Int): SolveSession =
        if (expectedRevision == revision && expectedIndex == confirmed && !finished)
            copy(confirmed = confirmed + 1, revision = revision + 1) else this
    fun undoConfirmation() = if (confirmed > 0) copy(confirmed = confirmed - 1, revision = revision + 1) else this
}
