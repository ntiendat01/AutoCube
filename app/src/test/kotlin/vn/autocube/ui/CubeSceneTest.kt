package vn.autocube.ui

import org.junit.Assert.*
import org.junit.Test
import vn.autocube.cube.*
import kotlin.math.PI

class CubeSceneTest {
    private fun near(a: Point, b: Point) {
        assertEquals(a.x,b.x,.0001f)
        assertEquals(a.y,b.y,.0001f)
        assertEquals(a.z,b.z,.0001f)
    }

    @Test fun knownClockwiseFixturesAndAllDomainEndpoints() {
        val quarter = -PI.toFloat()/2
        near(Point(1f,1f,-1f),Point(1f,1f,1f).rotate(Point(1f,0f,0f),quarter))
        near(Point(1f,-1f,1f),Point(1f,1f,1f).rotate(Point(0f,0f,1f),quarter))
        for (move in Move.all) {
            val axis = Geometry.normal(move.face)
            val angle = -(if (move.turns == 3) -1 else move.turns)*PI.toFloat()/2
            for (sticker in Geometry.stickers.filter { it.position.dot(axis)==1 }) {
                var position = sticker.position
                var normal = sticker.normal
                repeat(move.turns) { position=position.clockwise(axis); normal=normal.clockwise(axis) }
                near(position.point(),sticker.position.point().rotate(axis.point(),angle))
                near(normal.point(),sticker.normal.point().rotate(axis.point(),angle))
            }
        }
    }

    @Test fun arcsAreOutsideFaceAndFollowTurnDirectionForEveryMove() {
        for (move in Move.all) {
            val points = TurnArc.points(move)
            val normal = Geometry.normal(move.face).point()
            for (point in points) assertEquals(1.64f,point.dot(normal),.0001f)
            val direction = points[0].cross(points[1]).dot(normal)
            assertTrue(if (move.turns == 3) direction>0 else direction<0)
            val angle = -(if (move.turns == 3) -1 else move.turns)*PI.toFloat()/2
            near(points[0].rotate(normal,angle),points.last())
        }
    }

    @Test fun focusedCameraSeesEveryFaceAndDefaultHasCanonicalDirections() {
        for (face in Face.entries) assertTrue(CubeView.facing(face).visible(face))
        val base = CubeView()
        assertTrue(base.visible(Face.U));assertTrue(base.visible(Face.F));assertTrue(base.visible(Face.R))
        assertFalse(base.visible(Face.B));assertFalse(base.visible(Face.D));assertFalse(base.visible(Face.L))
        val projection = CubeProjection(base)
        val x = projection.project(Point(1f,0f,0f))
        val y = projection.project(Point(0f,1f,0f))
        assertTrue(x.first>0);assertTrue(y.second<0)
    }

    @Test fun orbitAndZoomAreBoundedAndProjectionRemainsFinite() {
        var view = CubeView()
        for (i in 0..200) {
            view = view.orbit(177f,if (i%2==0) 999f else -999f,if (i%2==0) 10f else .001f)
            assertTrue(view.yaw in -PI.toFloat()..PI.toFloat())
            assertTrue(view.pitch in -1.75f..0.95f)
            assertTrue(view.zoom in .75f..1.65f)
            val projection = CubeProjection(view)
            for (point in TurnArc.points(Move(Face.B))) {
                val (x,y) = projection.project(point)
                assertTrue(x.isFinite() && y.isFinite())
            }
        }
    }
}
