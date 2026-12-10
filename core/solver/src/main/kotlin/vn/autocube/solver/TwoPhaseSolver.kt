package vn.autocube.solver

import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vn.autocube.cube.*
import kotlin.coroutines.coroutineContext

sealed interface SolveResult {
    data class Success(val moves: List<Move>) : SolveResult
    data object Timeout : SolveResult
    data object Failed : SolveResult
}

/** Original implementation of two-phase search; no third-party solver source or tables. */
class TwoPhaseSolver {
    private val mutex = Mutex()
    private var tables: Tables? = null
    suspend fun solve(cube: ValidCube, timeoutMillis: Long = 10_000): SolveResult = withContext(Dispatchers.Default) {
        mutex.withLock {
            if (cube.cube.solved) return@withLock SolveResult.Success(emptyList())
            val context = coroutineContext
            val t = tables ?: Tables { context.ensureActive() }.also { tables = it }
            val deadline = System.nanoTime() + timeoutMillis * 1_000_000
            try {
                val search = Search(t) {
                    context.ensureActive()
                    if (System.nanoTime() >= deadline) throw SearchTimeout()
                }
                val moves = search.solve(cube.cubies)
                if (moves != null && cube.cube.apply(moves).solved) SolveResult.Success(moves) else SolveResult.Failed
            } catch (_: SearchTimeout) { SolveResult.Timeout }
        }
    }
    private class SearchTimeout : RuntimeException()
    private class Search(val t: Tables, val check: () -> Unit) {
        private val path = IntArray(32)
        private var answer: List<Move>? = null
        private var nodes = 0
        private fun tick() { if (++nodes % 1024 == 0) check() }
        private fun skip(face: Int, previous: Int) = face == previous || (face % 3 == previous % 3 && face < previous)
        fun solve(c: Cubies): List<Move>? {
            check()
            val twist = Coordinates.encode(c, 0); val flip = Coordinates.encode(c, 1); val slice = Coordinates.encode(c, 2)
            for (depth in t.phase1Bound(twist, flip, slice)..12) {
                if (phase1(c, twist, flip, slice, depth, 0, -1)) return answer
            }
            return null
        }
        private fun phase1(initial: Cubies, twist: Int, flip: Int, slice: Int, left: Int, level: Int, previous: Int): Boolean {
            tick()
            if (t.phase1Bound(twist, flip, slice) > left) return false
            if (left == 0) {
                if (twist != 0 || flip != 0 || slice != Coordinates.sliceSolved) return false
                var c = initial
                for (i in 0 until level) c = c.then(transforms[path[i]])
                val cp = Coordinates.encode(c, 3); val ep = Coordinates.encode(c, 4); val sp = Coordinates.encode(c, 5)
                for (depth in t.phase2Bound(cp, ep, sp)..12) {
                    if (phase2(cp, ep, sp, depth, level, previous)) return true
                }
                return false
            }
            for (m in 0..17) {
                val face = m / 3
                if (skip(face, previous)) continue
                path[level] = m
                if (phase1(initial, t.next(0, twist, m), t.next(1, flip, m), t.next(2, slice, m), left - 1, level + 1, face)) return true
            }
            return false
        }
        private fun phase2(cp: Int, ep: Int, sp: Int, left: Int, level: Int, previous: Int): Boolean {
            tick()
            if (t.phase2Bound(cp, ep, sp) > left) return false
            if (left == 0) {
                if (cp != 0 || ep != 0 || sp != 0) return false
                answer = (0 until level).map { Move.all[path[it]] }; return true
            }
            for (i in t.phase2Moves.indices) {
                val m = t.phase2Moves[i]; val face = m / 3
                if (skip(face, previous)) continue
                path[level] = m
                if (phase2(t.next(3, cp, i), t.next(4, ep, i), t.next(5, sp, i), left - 1, level + 1, face)) return true
            }
            return false
        }
        companion object { val transforms = Move.all.map { Cubies.decode(Cube.SOLVED.apply(it))!! } }
    }
}
