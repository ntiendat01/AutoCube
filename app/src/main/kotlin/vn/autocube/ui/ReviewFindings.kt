package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.ReviewAnalysis
import vn.autocube.cube.*

@Composable
internal fun ReviewFindings(analysis: ReviewAnalysis, fixMissing: () -> Unit) {
    SoftPanel {
        Text(stringResource(when {
            analysis.valid -> R.string.review_ready
            analysis.missing.isNotEmpty() -> R.string.review_missing
            else -> issueMessage(analysis.issue)
        },analysis.missing.size),style=MaterialTheme.typography.titleMedium,
            modifier=Modifier.semantics { liveRegion=LiveRegionMode.Polite })
        if(analysis.missing.isNotEmpty()) SecondaryAction(stringResource(R.string.review_fix_missing),onClick=fixMissing)
        if(analysis.issue==CubeIssue.ColorCount) Text(stringResource(R.string.review_candidates))
        if(analysis.issue!=null && analysis.issue!=CubeIssue.ColorCount) Text(stringResource(R.string.review_global))
    }
}

@Composable
internal fun ReviewCounts(analysis: ReviewAnalysis, filter: Int?, select: (Int?) -> Unit) {
    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Face.entries.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                row.forEach { face ->
                    val count=analysis.counts[face.ordinal]
                    val name=stringResource(ColorNames[face.ordinal])
                    val label=when {
                        count>9 -> stringResource(R.string.review_excess,name,count-9)
                        count<9 -> stringResource(R.string.review_shortage,name,9-count)
                        else -> stringResource(R.string.review_count,name,count)
                    }
                    if(count>9) FilterChip(selected=filter==face.ordinal,onClick={ select(face.ordinal) },
                        modifier=Modifier.weight(1f).heightIn(min=48.dp),label={ColorLabel(label,StickerColors[face.ordinal])})
                    else Box(Modifier.weight(1f).heightIn(min=48.dp).padding(8.dp)) {
                        ColorLabel(label,StickerColors[face.ordinal])
                    }
                }
            }
        }
        if(filter!=null) {
            Text(stringResource(R.string.review_filter,stringResource(ColorNames[filter])))
            SecondaryAction(stringResource(R.string.review_clear_filter)) { select(null) }
        }
    }
}
internal fun issueMessage(issue: CubeIssue?) = when(issue) {
    CubeIssue.ColorCount -> R.string.review_color_issue
    CubeIssue.Center -> R.string.review_centers
    CubeIssue.InvalidCubie -> R.string.review_cubie
    CubeIssue.DuplicateCubie -> R.string.review_duplicate
    CubeIssue.CornerTwist -> R.string.review_twist
    CubeIssue.EdgeFlip -> R.string.review_flip
    CubeIssue.ParityMismatch -> R.string.review_parity
    else -> R.string.review_candidates
}
