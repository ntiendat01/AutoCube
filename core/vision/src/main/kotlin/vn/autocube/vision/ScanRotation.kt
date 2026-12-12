package vn.autocube.vision

import vn.autocube.cube.Face
import vn.autocube.cube.Geometry
import vn.autocube.cube.Vec

/** Which side comes toward the viewer. Rotations are about fixed preview axes. */
enum class BringForward(val axis: Vec) {
    Right(Vec(0, -1, 0)), Left(Vec(0, 1, 0)), Top(Vec(1, 0, 0)), Bottom(Vec(-1, 0, 0))
}

data class ScanPose(val front: Vec, val up: Vec) {
    private val right = up.cross(front)

    fun project(v: Vec) = Vec(v.dot(right), v.dot(up), v.dot(front))

    fun turn(side: BringForward) = when (side) {
        BringForward.Right -> ScanPose(right, up)
        BringForward.Left -> ScanPose(right * -1, up)
        BringForward.Top -> ScanPose(up, front * -1)
        BringForward.Bottom -> ScanPose(up * -1, front)
    }

    companion object {
        fun at(face: Face) = ScanPose(Geometry.normal(face), Geometry.normal(ScanPlan.top(face)))
    }
}

data class ScanRotation(val from: Face, val to: Face) {
    val start = ScanPose.at(from)
    val turns: List<BringForward> = shortestPath(ScanPose.at(to))
    val poses = turns.runningFold(start, ScanPose::turn)

    // Only 24 possible grips. Matching both axes prevents a sideways or inverted target.
    private fun shortestPath(target: ScanPose): List<BringForward> {
        val queue = ArrayDeque<Pair<ScanPose, List<BringForward>>>()
        val seen = mutableSetOf(start)
        queue.add(start to emptyList())
        while (queue.isNotEmpty()) {
            val (pose, path) = queue.removeFirst()
            if (pose == target) return path
            for (side in BringForward.entries) {
                val next = pose.turn(side)
                if (seen.add(next)) queue.add(next to path + side)
            }
        }
        error("Invalid scan orientation")
    }
}
