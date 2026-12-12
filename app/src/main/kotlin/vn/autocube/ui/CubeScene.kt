package vn.autocube.ui

import vn.autocube.cube.*
import kotlin.math.*

internal data class Point(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Point) = Point(x+o.x,y+o.y,z+o.z)
    operator fun times(n: Float) = Point(x*n,y*n,z*n)
    fun dot(o: Point) = x*o.x+y*o.y+z*o.z
    fun cross(o: Point) = Point(y*o.z-z*o.y,z*o.x-x*o.z,x*o.y-y*o.x)
    fun unit() = this * (1f / sqrt(dot(this)))
    fun rotate(axis: Point, angle: Float) = this*cos(angle)+axis.cross(this)*sin(angle)+axis*(dot(axis)*(1-cos(angle)))
}
internal fun Vec.point() = Point(x.toFloat(),y.toFloat(),z.toFloat())

internal data class CubeView(val yaw: Float = 0f, val pitch: Float = 0f, val zoom: Float = 1f) {
    fun orbit(dx: Float, dy: Float, scale: Float) = copy(
        yaw = wrap(yaw-dx*.009f),
        pitch = (pitch+dy*.009f).coerceIn(-1.75f,.95f),
        zoom = (zoom*scale).coerceIn(.75f,1.65f)
    )
    val camera: Point get() {
        val azimuth = .5880026f+yaw
        val elevation = .3942444f+pitch
        return Point(sin(azimuth)*cos(elevation),sin(elevation),cos(azimuth)*cos(elevation))*8f
    }
    fun visible(face: Face) = Geometry.normal(face).point().dot(camera) > .1f
    companion object {
        private fun wrap(value: Float): Float {
            val full = (2*PI).toFloat()
            return ((value+PI.toFloat())%full+full)%full-PI.toFloat()
        }
        fun facing(face: Face): CubeView {
            val target = (Geometry.normal(face).point()*7f+Geometry.up(face).point()*2f+Geometry.right(face).point()*2f).unit()
            return CubeView(wrap(atan2(target.x,target.z)-.5880026f),asin(target.y)-.3942444f)
        }
        fun initial(face: Face) = if (face in listOf(Face.B,Face.L,Face.D)) facing(face) else CubeView()
    }
}

internal class CubeProjection(val view: CubeView) {
    val camera = view.camera
    val forward = camera.unit()
    private val right = Point(0f,1f,0f).cross(forward).unit()
    private val up = forward.cross(right).unit()
    fun project(point: Point): Pair<Float,Float> {
        val perspective = 12f/(12f-point.dot(forward))
        return point.dot(right)*perspective*view.zoom to -point.dot(up)*perspective*view.zoom
    }
}

internal object TurnArc {
    fun points(move: Move, segments: Int = 36): List<Point> {
        val n = Geometry.normal(move.face).point()
        val r = Geometry.right(move.face).point()
        val u = Geometry.up(move.face).point()
        val sweep = -(if (move.turns == 3) -1 else move.turns)*PI.toFloat()/2
        return (0..segments).map { step ->
            val angle = PI.toFloat()*.23f+sweep*step/segments
            n*1.64f+r*(cos(angle)*1.02f)+u*(sin(angle)*1.02f)
        }
    }
}
