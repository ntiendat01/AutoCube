package vn.autocube.vision

import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*

class ScanRotationTest {
    @Test fun wizardSequence() {
        val right = BringForward.Right
        val top = BringForward.Top
        assertEquals(
            listOf(listOf(right), listOf(right), listOf(right), listOf(right, top), listOf(top, top)),
            ScanPlan.order.zipWithNext { a, b -> ScanRotation(a, b).turns }
        )
    }

    @Test fun everyTransitionEndsUprightAndMatchesRenderAxis() {
        val up = listOf(Face.B, Face.U, Face.U, Face.F, Face.U, Face.U)
        for (a in Face.entries) for (b in Face.entries) {
            val path = ScanRotation(a,b)
            assertEquals(Geometry.normal(b), path.poses.last().front)
            assertEquals(Geometry.normal(up[b.ordinal]), path.poses.last().up)
            path.turns.forEachIndexed { i, turn ->
                for (v in Face.entries.map(Geometry::normal)) {
                    val start = path.poses[i].project(v)
                    val rotated = turn.axis.cross(start) + turn.axis * turn.axis.dot(start)
                    assertEquals(path.poses[i+1].project(v), rotated)
                }
            }
        }
    }
}
