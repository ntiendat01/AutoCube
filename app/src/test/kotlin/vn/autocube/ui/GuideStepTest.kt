package vn.autocube.ui

import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*

class GuideStepTest {
    private val right = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
    private val plan = SolveSession(right, Move.parse("R' " + "U U' ".repeat(12)))

    @Test fun browsingUsesViewedWindowAndDoesNotEditThePlan() {
        val preview = GuideStep(plan, 21)
        assertEquals(21..24, preview.window(4))
        assertEquals(21..21, preview.window(1))
        assertEquals(21..24, GuideStep(plan, 24).window(4))
        assertTrue(preview.reference)
        assertEquals(0, plan.confirmed)
        assertEquals(right, plan.predicted)
        val active = plan.confirm(0, 0)
        assertEquals(1..4, GuideStep(active, 1).window(4))
        assertEquals(0..3, GuideStep(active, 0).window(4))
        assertEquals(1, active.confirmed)
    }

    @Test fun selectionAlwaysStaysVisibleAtBothEndsAndWithOneSlot() {
        for (current in listOf(0, 1, 18, 24)) {
            val session = plan.copy(confirmed = current)
            for (i in session.moves.indices) {
                val step = GuideStep(session, i)
                for (capacity in 1..5) {
                    val range = step.window(capacity)
                    assertTrue(i in range)
                    assertTrue(range.all { it in session.moves.indices })
                    assertTrue(range.count() <= capacity)
                }
            }
        }
    }

    @Test fun rightPrimeOnlyMarksTheTwelveChangedPositions() {
        val step = GuideStep(plan, 0)
        assertEquals(Cube.SOLVED, step.after)
        assertEquals(12, step.changedCount)
        val result = cubeMesh(step.after, physicalColors, null, false, previous = step.before)
        val changed = result.filter { it.changed }
        assertEquals(12, changed.size)
        assertFalse(result.any { it.layer })
        assertTrue(changed.all { it.center.x == 1f })
        assertEquals(setOf(Face.U, Face.F, Face.D, Face.B),
            Face.entries.filter { face -> changed.any { it.normal == Geometry.normal(face).point() } }.toSet())
    }

    @Test fun allTurnsLeaveCentersUnmarkedAndDoNotColorStaticViews() {
        for (move in Move.all) {
            val before = right.apply(Move.parse("L U2 F' D B"))
            val after = before.apply(move)
            val mesh = cubeMesh(after, physicalColors, null, false, before)
            assertFalse(mesh.any { it.changed && it.center == it.normal * 1.5f })
            assertEquals(before.facelets.indices.count { before.facelets[it] != after.facelets[it] },
                mesh.count { it.changed })
            assertFalse(cubeMesh(before, physicalColors, move.face, false).any { it.changed })
        }
    }

    @Test fun onlyFocusedViewsNameAFaceAndDefaultIsOblique() {
        assertNull(CubeView().focusedFace())
        for (face in Face.entries) {
            assertEquals(face, CubeView.facing(face).focusedFace())
            assertEquals(face, CubeView.facing(face).copy(zoom = 1.65f).focusedFace())
        }
    }
}
