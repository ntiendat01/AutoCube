package vn.autocube.solver

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import java.io.File
import kotlin.random.Random

class ShortSolutionsTest {
    @Test fun independentRightFixtureNeedsOneMoveWithoutTables() = runBlocking {
        val cube = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
        val solver = TwoPhaseSolver { error("Near-solved input must not load tables") }
        assertEquals(SolveResult.Success(Move.parse("R'")),solver.solve(CubeValidator.validate(cube).valid!!))
        assertEquals(SolveResult.Success(emptyList<Move>()),solver.solve(CubeValidator.validate(Cube.SOLVED).valid!!))
    }

    @Test fun allOneAndTwoMoveStatesAndSeededFourMoveStates() = runBlocking {
        val solver = TwoPhaseSolver { error("Short input must not load tables") }
        suspend fun verify(scramble: List<Move>) {
            val cube = Cube.SOLVED.apply(scramble)
            val result = solver.solve(CubeValidator.validate(cube).valid!!) as SolveResult.Success
            assertTrue(result.moves.size <= scramble.size)
            assertTrue(cube.apply(result.moves).solved)
            if (scramble.size == 1) assertEquals(listOf(scramble.single().inverse()), result.moves)
        }
        for (a in Move.all) { verify(listOf(a)); for (b in Move.all) verify(listOf(a,b)) }
        val random = Random(42)
        repeat(100) { verify(List(4) { Move.all[random.nextInt(18)] }) }
    }

    @Test fun corruptAssetRegeneratesAndStillVerifiesSolution() = runBlocking {
        val cube = Cube.SOLVED.apply(Move.parse("R U F2 L D B R2 F U2 D R B2 L2 U F D2 R L B U2"))
        val solver = TwoPhaseSolver { byteArrayOf(0,0,0).inputStream() }
        val result = solver.solve(CubeValidator.validate(cube).valid!!) as SolveResult.Success
        assertTrue(cube.apply(result.moves).solved)
        assertEquals(SolveStage.Idle,solver.stage.value)
    }

    @Test fun packagedTablesSolveAndZeroBudgetTimesOut() = runBlocking {
        val source = File(System.getProperty("autocube.tables"))
        val solver = TwoPhaseSolver { source.inputStream() }
        val cube = Cube.SOLVED.apply(Move.parse("R U F2 L D B R2 F U2 D R B2 L2 U F D2 R L B U2"))
        assertEquals(SolveResult.Timeout,solver.solve(CubeValidator.validate(cube).valid!!,0))
        val result = solver.solve(CubeValidator.validate(cube).valid!!) as SolveResult.Success
        assertTrue(cube.apply(result.moves).solved)
        assertEquals(SolveStage.Idle,solver.stage.value)
    }
}
