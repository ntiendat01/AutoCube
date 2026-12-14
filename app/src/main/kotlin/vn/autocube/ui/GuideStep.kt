package vn.autocube.ui

import vn.autocube.cube.SolveSession

/** The viewed index is independent of the last committed checkpoint. */
internal data class GuideStep(val session: SolveSession, val index: Int) {
    val total = session.moves.size
    val current = session.confirmed
    val reference = index != current
    val move = session.moves[index]
    val before = session.initial.apply(session.moves.take(index))
    val after = before.apply(move)
    val changedCount = before.facelets.indices.count { before.facelets[it] != after.facelets[it] }

    fun window(capacity: Int): IntRange {
        val size = capacity.coerceIn(1, total)
        val start = if (reference) minOf(index, total - size) else index
        return start until minOf(start + size, total)
    }
}
