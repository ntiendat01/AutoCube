package vn.autocube.cube

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class CubeTest {
    @Test fun movesAndInverse() {
        for(m in Move.all) {
            assertEquals(Cube.SOLVED,Cube.SOLVED.apply(m).apply(m.inverse()))
            assertEquals(Cube.SOLVED,Cube.SOLVED.apply(List(4){m}))
            assertNotNull(CubeValidator.validate(Cube.SOLVED.apply(m)).valid)
        }
    }
    @Test fun independentRightTurnFixture() {
        // R: F right column -> U right column -> B left column (reversed) -> D right column.
        val expected="UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB"
        assertEquals(expected,Cube.SOLVED.apply(Move(Face.R)).facelets)
    }
    @Test fun impossibleStates() {
        fun changed(indices:IntArray, values:String):Cube {
            val a=Cube.SOLVED.facelets.toCharArray();indices.forEachIndexed{i,j->a[j]=values[i]};return Cube(String(a))
        }
        assertEquals(CubeIssue.EdgeFlip,CubeValidator.validate(changed(intArrayOf(5,10),"RU")).issue)
        assertEquals(CubeIssue.CornerTwist,CubeValidator.validate(changed(intArrayOf(8,9,20),"FUR")).issue)
        assertEquals(CubeIssue.ParityMismatch,CubeValidator.validate(changed(intArrayOf(10,19),"FR")).issue)
    }
    @Test fun cubieCompositionMatchesFacelets() {
        val random=Random(73);var cube=Cube.SOLVED;var cubie=Cubies()
        repeat(300){ val move=Move.all[random.nextInt(18)];cube=cube.apply(move)
            cubie=cubie.then(Cubies.decode(Cube.SOLVED.apply(move))!!)
            val decoded=Cubies.decode(cube)!!
            assertArrayEquals(decoded.cp,cubie.cp);assertArrayEquals(decoded.co,cubie.co)
            assertArrayEquals(decoded.ep,cubie.ep);assertArrayEquals(decoded.eo,cubie.eo)
            assertNotNull(CubeValidator.validate(cube).valid)
        }
    }
    @Test fun staleConfirmDoesNotSkip() {
        val initial=Cube.SOLVED.apply(Move(Face.R))
        val session=SolveSession(initial,listOf(Move(Face.R,3)))
        val next=session.confirm(0,0)
        assertEquals(1,next.confirmed);assertEquals(next,next.confirm(0,0));assertTrue(next.predicted.solved)
    }
}
