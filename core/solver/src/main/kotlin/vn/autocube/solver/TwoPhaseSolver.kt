package vn.autocube.solver

import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vn.autocube.cube.*
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.InputStream
import java.io.IOException

sealed interface SolveResult {
    data class Success(val moves: List<Move>) : SolveResult
    data object Timeout : SolveResult
    data object Failed : SolveResult
}

enum class SolveStage { Idle, Preparing, Searching }

/** Original implementation of two-phase search; no third-party solver source or tables. */
class TwoPhaseSolver(private val tableSource: (() -> InputStream)? = null) {
    private val mutableStage = MutableStateFlow(SolveStage.Idle)
    val stage = mutableStage.asStateFlow()
    private val mutex = Mutex()
    private var tables: Tables? = null
    suspend fun solve(cube: ValidCube, timeoutMillis: Long = 10_000): SolveResult = withContext(Dispatchers.Default) {
        mutex.withLock {
            try {
                if (cube.cube.solved) return@withLock SolveResult.Success(emptyList())
                if (timeoutMillis <= 0) return@withLock SolveResult.Timeout
                val context = coroutineContext
                val budgetNanos = timeoutMillis.coerceAtMost(Long.MAX_VALUE / 1_000_000) * 1_000_000
                var searchStarted = System.nanoTime()
                val check = {
                    context.ensureActive()
                    if (System.nanoTime() - searchStarted >= budgetNanos) throw SearchTimeout()
                }
                mutableStage.value = SolveStage.Searching
                val short = ShortSolutions.find(cube.cubies,check)
                if (short != null) return@withLock verified(cube,short)
                mutableStage.value = SolveStage.Preparing
                val t = tables ?: loadTables { context.ensureActive() }.also { tables = it }
                // Preparation has its own duration. Search remains limited after the tables are ready.
                searchStarted = System.nanoTime()
                mutableStage.value = SolveStage.Searching
                val moves = Search(t,check).solve(cube.cubies)
                if (moves != null) verified(cube,moves) else SolveResult.Failed
            } catch (_: SearchTimeout) { SolveResult.Timeout }
            finally { mutableStage.value = SolveStage.Idle }
        }
    }

    private fun loadTables(check: () -> Unit): Tables {
        if (tableSource != null) {
            try { return tableSource.invoke().use { TableCodec.read(it,check) } }
            catch (_: IOException) { /* Offline regeneration if a packaged asset cannot be read. */ }
            catch (_: IllegalArgumentException) { /* Reject an incompatible or corrupted asset. */ }
        }
        return Tables(check)
    }

    private fun verified(cube: ValidCube, moves: List<Move>): SolveResult =
        if (cube.cube.apply(moves).solved) SolveResult.Success(moves) else SolveResult.Failed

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
        companion object { val transforms get() = ShortSolutions.transforms }
    }
}
