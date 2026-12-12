package vn.autocube

import vn.autocube.cube.*

/** Findings are evidence to inspect, never proposed replacement colors. */
data class ReviewAnalysis(val missing: List<Int>, val counts: List<Int>, val issue: CubeIssue?) {
    val valid get() = missing.isEmpty() && issue == null
    companion object {
        fun inspect(draft: String): ReviewAnalysis {
            val missing = draft.indices.filter { draft[it] == '?' }
            return ReviewAnalysis(missing, Face.entries.map { f -> draft.count { it == f.name[0] } },
                if (missing.isEmpty()) CubeValidator.validate(Cube(draft)).issue else null)
        }
    }
}
