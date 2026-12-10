package vn.autocube.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.*
import kotlin.math.*

private data class Point(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Point) = Point(x+o.x,y+o.y,z+o.z)
    operator fun times(n: Float) = Point(x*n,y*n,z*n)
    fun dot(o: Point) = x*o.x+y*o.y+z*o.z
    fun cross(o: Point) = Point(y*o.z-z*o.y,z*o.x-x*o.z,x*o.y-y*o.x)
    fun rotate(axis: Point, angle: Float) = this*cos(angle)+axis.cross(this)*sin(angle)+axis*(dot(axis)*(1-cos(angle)))
}
private fun Vec.point() = Point(x.toFloat(),y.toFloat(),z.toFloat())
private data class Polygon(val corners: List<Point>, val normal: Point, val color: Color, val active: Boolean)

@Composable fun CubeViewport(cube: Cube, modifier: Modifier = Modifier, move: Move? = null, progress: Float = 0f) {
    val description = stringResource(R.string.cube_description)
    Canvas(modifier.fillMaxWidth().heightIn(min = 200.dp, max = 320.dp).aspectRatio(1.15f)
        .semantics { contentDescription = description }) {
        val camera = Point(4f, 3f, 6f)
        fun project(v: Point): Offset = Offset(size.width/2+(v.x*.832f-v.z*.555f)*size.minDimension*.20f,
            size.height/2+(-v.y*.908f+(v.x*.555f+v.z*.832f)*.419f)*size.minDimension*.20f)
        val axis = move?.let { Geometry.normal(it.face).point() }
        val angle = move?.let { -(if(it.turns == 3) -1 else it.turns)*PI.toFloat()/2*progress } ?: 0f
        val polygons = Geometry.stickers.mapIndexed { index, sticker ->
            val f = Face.entries[index/9]
            val center = sticker.position.point()+sticker.normal.point()*.51f
            val right = Geometry.right(f).point()*.46f; val up = Geometry.up(f).point()*.46f
            val active = move != null && sticker.position.dot(Geometry.normal(move.face)) == 1
            fun rotated(p: Point) = if(active) p.rotate(axis!!,angle) else p
            Polygon(listOf(center+right+up,center+right+up*-1f,center+right*-1f+up*-1f,center+right*-1f+up).map(::rotated),
                rotated(sticker.normal.point()), StickerColors[Face.valueOf(cube.facelets[index].toString()).ordinal],active)
        }.filter { it.normal.dot(camera) > .01f }.sortedBy { p -> p.corners.sumOf { it.dot(camera).toDouble() } }
        polygons.forEach { p ->
            val path = Path(); p.corners.map(::project).forEachIndexed { i, o -> if(i==0)path.moveTo(o.x,o.y) else path.lineTo(o.x,o.y) }; path.close()
            drawPath(path,p.color); drawPath(path,Color(0xFF143234), style=Stroke(2.dp.toPx()))
            if(p.active)drawPath(path,Deep,style=Stroke(3.dp.toPx()))
        }
        val inset = 10.dp.toPx(); val len = 20.dp.toPx()
        for (x in listOf(inset,size.width-inset)) for(y in listOf(inset,size.height-inset)) {
            val sx=if(x<size.width/2)1 else -1; val sy=if(y<size.height/2)1 else -1
            drawLine(Mint,Offset(x,y),Offset(x+len*sx,y),3.dp.toPx())
            drawLine(Mint,Offset(x,y),Offset(x,y+len*sy),3.dp.toPx())
        }
    }
}
