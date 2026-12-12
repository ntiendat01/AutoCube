package vn.autocube.solver

import kotlinx.coroutines.runBlocking
import vn.autocube.cube.*
import kotlin.random.Random
import java.io.File

/** Same seeded corpus before/after changes. Desktop timings are not Android performance. */
object SolverBenchmark {
    @JvmStatic fun main(args: Array<String>) = runBlocking {
        val source = args.getOrNull(1)?.let { File(it) }
        val solver = TwoPhaseSolver(source?.let { file -> { file.inputStream() } })
        val initial = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
        val start = System.nanoTime()
        val first = solver.solve(CubeValidator.validate(initial).valid!!) as SolveResult.Success
        println("coldFixtureMs=${(System.nanoTime()-start)/1_000_000.0} moves=${first.moves.joinToString(" ")}")
        val complex = Cube.SOLVED.apply(Move.parse("R U F2 L D B R2 F U2 D R B2 L2 U F D2 R L B U2"))
        val complexStart = System.nanoTime()
        val complexResult = solver.solve(CubeValidator.validate(complex).valid!!) as SolveResult.Success
        check(complex.apply(complexResult.moves).solved)
        println("firstComplexMs=${(System.nanoTime()-complexStart)/1_000_000.0} moves=${complexResult.moves.size}")
        val random = Random(2026)
        val latencies = mutableListOf<Double>()
        val lengths = mutableListOf<Int>()
        var failures = 0
        repeat(args.firstOrNull()?.toInt() ?: 1000) {
            val cube = Cube.SOLVED.apply(List(25) { Move.all[random.nextInt(18)] })
            val before = System.nanoTime()
            val result = solver.solve(CubeValidator.validate(cube).valid!!)
            latencies += (System.nanoTime()-before)/1_000_000.0
            if (result is SolveResult.Success) {
                check(cube.apply(result.moves).solved)
                lengths += result.moves.size
            } else failures++
        }
        val sorted = latencies.sorted()
        println("corpus=${latencies.size} seed=2026 scrambleLength=25 failures=$failures")
        println("warmMs p50=${sorted[sorted.size/2]} p95=${sorted[(sorted.size*.95).toInt().coerceAtMost(sorted.lastIndex)]} max=${sorted.last()}")
        println("moves avg=${lengths.average()} max=${lengths.maxOrNull()} totalMs=${latencies.sum()}")
        if (source != null) {
            val genStart = System.nanoTime()
            Tables({})
            val generated = (System.nanoTime()-genStart)/1_000_000.0
            val readStart = System.nanoTime()
            source.inputStream().use { TableCodec.read(it) {} }
            println("preparationMs generated=$generated asset=${(System.nanoTime()-readStart)/1_000_000.0}")
        }
    }
}
