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

private const val AZIMUTH = .64f
private const val ELEVATION = .50f
private const val DISTANCE = 18f

internal data class CubeView(val yaw: Float = 0f, val pitch: Float = 0f, val zoom: Float = 1f) {
    fun orbit(dx: Float, dy: Float, scale: Float) = copy(
        yaw = wrap(yaw-dx*.009f),
        pitch = (pitch+dy*.009f).coerceIn(-1.75f,.95f),
        zoom = (zoom*scale).coerceIn(.75f,1.65f)
    )
    val camera: Point get() {
        val azimuth = AZIMUTH + yaw
        val elevation = ELEVATION + pitch
        return Point(sin(azimuth)*cos(elevation),sin(elevation),cos(azimuth)*cos(elevation))*DISTANCE
    }
    // Leave a margin beyond the edge-on plane so the arc cannot look reversed.
    fun visible(face: Face) = Geometry.normal(face).point().dot(camera) > DISTANCE * .24f

    // Only name a face when it is clearly frontmost. The physical grip stays fixed.
    fun focusedFace(): Face? {
        val eye = camera
        return Face.entries.firstOrNull { Geometry.normal(it).point().dot(eye) > DISTANCE * .86f }
    }

    fun toward(target: CubeView, t: Float): CubeView {
        if (t >= 1f) return target
        return CubeView(wrap(yaw + wrap(target.yaw - yaw) * t),
            pitch + (target.pitch - pitch) * t, zoom + (target.zoom - zoom) * t)
    }
    companion object {
        private fun wrap(value: Float): Float {
            val full = (2*PI).toFloat()
            return ((value+PI.toFloat())%full+full)%full-PI.toFloat()
        }
        fun facing(face: Face): CubeView {
            val target = (Geometry.normal(face).point()*7f+Geometry.up(face).point()*2f+Geometry.right(face).point()*2f).unit()
            return CubeView(wrap(atan2(target.x,target.z)-AZIMUTH),asin(target.y)-ELEVATION)
        }
        fun initial(face: Face) = if (face in listOf(Face.B,Face.L,Face.D)) facing(face) else CubeView()
    }
}

internal class CubeProjection(val view: CubeView) {
    val camera = view.camera
    val forward = camera.unit()
    private val right = Point(0f,1f,0f).cross(forward).unit()
    private val up = forward.cross(right).unit()
    fun light(normal: Point) = (.085f - .12f * normal.dot(up) + .075f * normal.dot(right)).coerceIn(0f,.19f)
    fun project(point: Point): Pair<Float,Float> {
        val perspective = DISTANCE/(DISTANCE-point.dot(forward))
        return point.dot(right)*perspective*view.zoom to -point.dot(up)*perspective*view.zoom
    }
}

internal object TurnArc {
    fun points(move: Move, segments: Int = 36): List<Point> {
        val n = Geometry.normal(move.face).point()
        val r = Geometry.right(move.face).point()
        val u = Geometry.up(move.face).point()
        val sweep = -(if (move.turns == 3) -1 else move.turns)*PI.toFloat()/2
        // Keep opposite directions on the same arc. Run along the long axis of oblique faces.
        val middle = PI.toFloat() * when (move.face) {
            Face.R -> .82f
            Face.U -> -.30f
            else -> .5f
        }
        return (0..segments).map { step ->
            val angle = middle + sweep * (step.toFloat() / segments - .5f)
            n*1.64f+r*(cos(angle)*1.09f)+u*(sin(angle)*1.09f)
        }
    }
}
