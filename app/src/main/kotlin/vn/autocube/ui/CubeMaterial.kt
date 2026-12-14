package vn.autocube.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val graphite = Color(0xFF122329)
private val seam = Color(0xFF08161B)

private fun rounded(points: List<Offset>, radius: Float) = Path().apply {
    points.forEachIndexed { i, p ->
        val a = p + (points[(i + 3) % 4] - p) * radius
        val b = p + (points[(i + 1) % 4] - p) * radius
        if (i == 0) moveTo(a.x,a.y) else lineTo(a.x,a.y)
        quadraticTo(p.x,p.y,b.x,b.y)
    }
    close()
}

internal fun DrawScope.drawTile(facet: Facet, points: List<Offset>, scale: Float, shadow: Float) {
    val shell = rounded(points, .082f)
    // A square backing closes the pinholes where four rounded tiles meet.
    drawPath(rounded(points, .008f), seam)
    val base = lerp(facet.sticker ?: return, Color.Black, shadow)
    val center = (points[0]+points[1]+points[2]+points[3]) * .25f
    val height = (points.maxOf { it.y } - points.minOf { it.y }).coerceAtLeast(1f)
    val start = center - Offset(.24f, .48f) * height
    val end = center + Offset(.24f, .48f) * height
    val rim = (scale * .018f).coerceAtMost(1.25.dp.toPx())
    drawPath(shell, Brush.linearGradient(listOf(Color(0xFF3B5257), graphite, seam), start, end),
        style = Stroke(rim))
    val sticker = rounded(points.map { center + (it - center) * .894f }, .16f)
    val shade = lerp(base, Color.Black, .075f)
    val light = lerp(base, Color.White, .16f)
    drawPath(sticker, Brush.linearGradient(
        0f to light, .38f to base, 1f to shade, start = start, end = end))
    drawPath(sticker, Brush.linearGradient(
        listOf(Color.White.copy(alpha = .52f), Color.Transparent, Color.Black.copy(alpha = .26f)),
        start, end), style = Stroke(rim * 1.35f))
    if (facet.layer || facet.changed) {
        val width = (scale * .047f).coerceIn(1.2.dp.toPx(), 2.8.dp.toPx())
        drawPath(sticker, Ink.copy(alpha = .65f), style = Stroke(width + rim))
        drawPath(sticker, Mint, style = Stroke(width))
    }
    if (facet.changed) {
        val width = points.maxOf { it.x } - points.minOf { it.x }
        val radius = minOf(scale * .095f, minOf(width, height) * .15f, 5.dp.toPx())
        drawCircle(Ink, radius * 1.45f, center)
        drawCircle(Mint, radius, center)
    }
}

/** Build the head in screen space so a tilted face still gives a legible direction. */
internal fun DrawScope.drawTurnArrow(points: List<Offset>, scale: Float) {
    val unit = (scale / 52f).coerceIn(.72.dp.toPx(), 1.45.dp.toPx())
    val tip = points.last()
    // End the shaft inside the head. A round cap at the tip blunts the point.
    val neck = points.indexOfLast { (tip - it).getDistance() >= unit * 10f }.coerceAtLeast(0)
    val tangent = tip - points[neck]
    val dir = tangent / tangent.getDistance().coerceAtLeast(.01f)
    val side = Offset(-dir.y,dir.x) * (9f * unit)
    val back = tip - dir * (16f * unit)
    val shaft = Path().apply {
        moveTo(points.first().x,points.first().y)
        for (i in 1..neck) lineTo(points[i].x,points[i].y)
    }
    val head = Path().apply {
        moveTo(tip.x,tip.y)
        lineTo((back+side).x,(back+side).y)
        lineTo((back-side).x,(back-side).y)
        close()
    }
    drawPath(shaft, seam, style = Stroke(10f * unit, cap = StrokeCap.Round))
    drawPath(head, seam, style = Stroke(4.8f * unit, join = StrokeJoin.Round))
    drawPath(head, seam)
    drawPath(shaft, Mint, style = Stroke(5.5f * unit, cap = StrokeCap.Round))
    drawPath(head, Mint)
}
