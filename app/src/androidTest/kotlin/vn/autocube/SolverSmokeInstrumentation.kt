package vn.autocube

import android.app.Activity
import android.app.Instrumentation
import android.os.Bundle
import kotlinx.coroutines.*
import vn.autocube.cube.*
import vn.autocube.solver.*
import kotlin.random.Random

/** Framework-only Android runner, exercises the actual packaged asset without camera/UI input. */
class SolverSmokeInstrumentation : Instrumentation() {
    override fun onCreate(arguments: Bundle?) { super.onCreate(arguments); start() }

    override fun onStart() {
        val results = Bundle()
        try {
            runBlocking {
                val short = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
                val complex = Cube.SOLVED.apply(Move.parse("R U F2 L D B R2 F U2 D R B2 L2 U F D2 R L B U2"))
                val opened = CompletableDeferred<Unit>()
                var opens = 0
                var preparingMs = 0.0
                var searchingMs = 0.0
                val solver = TwoPhaseSolver {
                    opens++
                    opened.complete(Unit)
                    targetContext.assets.open("solver-tables-v1.acb")
                }
                var start = System.nanoTime()
                val one = solver.solve(CubeValidator.validate(short).valid!!) as SolveResult.Success
                results.putDouble("coldOneMoveMs", (System.nanoTime()-start)/1_000_000.0)
                check(one.moves == Move.parse("R'"))
                check(opens == 0)
                // Observe stages synchronously so preparation and search have separate timings.
                var stageAt = System.nanoTime()
                var prior = SolveStage.Idle
                val observer = launch(Dispatchers.Unconfined) {
                    solver.stage.collect { stage ->
                        val now = System.nanoTime()
                        val elapsed = (now-stageAt)/1_000_000.0
                        if (prior == SolveStage.Preparing) preparingMs += elapsed
                        if (prior == SolveStage.Searching) searchingMs += elapsed
                        prior = stage; stageAt = now
                    }
                }
                start = System.nanoTime()
                val answer = solver.solve(CubeValidator.validate(complex).valid!!) as SolveResult.Success
                results.putDouble("coldComplexMs",(System.nanoTime()-start)/1_000_000.0)
                observer.cancelAndJoin()
                check(complex.apply(answer.moves).solved)
                check(opens == 1)
                results.putDouble("preparingMs",preparingMs)
                results.putDouble("searchingMs",searchingMs)
                results.putInt("complexMoves",answer.moves.size)
                val random = Random(2026)
                val times = mutableListOf<Double>()
                repeat(20) {
                    val cube = Cube.SOLVED.apply(List(25) { Move.all[random.nextInt(18)] })
                    val began = System.nanoTime()
                    val plan = solver.solve(CubeValidator.validate(cube).valid!!) as SolveResult.Success
                    times += (System.nanoTime()-began)/1_000_000.0
                    check(cube.apply(plan.moves).solved)
                }
                check(opens == 1) // Warm calls reuse the successfully loaded tables.
                times.sort()
                results.putDouble("warmP50Ms",times[10])
                results.putDouble("warmP95Ms",times[19])
                results.putInt("warmCases",20)
                // Cancel as the actual asset opens, then retry using the same solver.
                val loading = CompletableDeferred<Unit>()
                val cancellable = TwoPhaseSolver {
                    loading.complete(Unit)
                    targetContext.assets.open("solver-tables-v1.acb")
                }
                val job = launch(Dispatchers.Default) { cancellable.solve(CubeValidator.validate(complex).valid!!) }
                withTimeout(10_000) { loading.await() }
                withTimeout(3000) { job.cancelAndJoin() }
                check(job.isCancelled && cancellable.stage.value == SolveStage.Idle)
                val retry = cancellable.solve(CubeValidator.validate(complex).valid!!) as SolveResult.Success
                check(complex.apply(retry.moves).solved)
                results.putString("cancelRetry","PASS")
                results.putString("status","PASS")
            }
            finish(Activity.RESULT_OK,results)
        } catch (e: Throwable) {
            results.putString("status","FAILED")
            results.putString("error",e.stackTraceToString())
            finish(Activity.RESULT_CANCELED,results)
        }
    }
}
