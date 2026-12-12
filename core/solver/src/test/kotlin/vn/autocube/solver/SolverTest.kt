package vn.autocube.solver

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import kotlin.random.Random

class SolverTest {
    @Test fun coordinateRoundTrips() {
        for ((type,size) in listOf(2187,2048,495,40320,40320,24).withIndex())
            for(i in 0 until size)assertEquals(i,Coordinates.encode(Coordinates.decode(i,type),type))
    }
    @Test fun cancellationStopsInitialization() = runBlocking {
        val solver = TwoPhaseSolver()
        val valid = CubeValidator.validate(Cube.SOLVED.apply(Move.parse("R U F2 L D B R2 F U2 D R B2 L2 U F D2 R L B U2"))).valid!!
        val task = launch(Dispatchers.Default) { solver.solve(valid) }
        delay(10)
        withTimeout(2000) { task.cancelAndJoin() }
        assertTrue(task.isCancelled)
    }
    @Test fun seededScrambles() = runBlocking {
        val random=Random(2026);val solver=TwoPhaseSolver()
        val count=System.getProperty("autocube.corpus", "20").toInt()
        val started=System.nanoTime()
        var maxMoves=0
        repeat(count){
            val cube=Cube.SOLVED.apply(List(25){Move.all[random.nextInt(18)]})
            val result=solver.solve(CubeValidator.validate(cube).valid!!)
            assertTrue("case $it: $result",result is SolveResult.Success)
            assertTrue(cube.apply((result as SolveResult.Success).moves).solved)
            maxMoves=maxOf(maxMoves,result.moves.size)
        }
        println("corpus=$count elapsedMs=${(System.nanoTime()-started)/1_000_000} maxMoves=$maxMoves")
        assertEquals(SolveResult.Timeout,solver.solve(CubeValidator.validate(Cube.SOLVED.apply(Move(Face.R))).valid!!,0))
    }
}
