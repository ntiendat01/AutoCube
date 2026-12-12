package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import vn.autocube.R

@Composable
internal fun GuideHeader(index: Int, total: Int, after: Boolean, enabled: Boolean, reference: Boolean, confirmed: Int, toggle: () -> Unit) {
    val status: @Composable () -> Unit = {
        TextButton(onClick = toggle,enabled = enabled,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(if (after) R.string.after_move else R.string.before_move),style = MaterialTheme.typography.bodyMedium)
        }
    }
    val heading: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier.semantics(mergeDescendants = true) { liveRegion=LiveRegionMode.Polite }) {
            Text(stringResource(when { !reference -> R.string.step; index < confirmed -> R.string.guide_review_step; else -> R.string.guide_preview_step },index+1,total),
                style = MaterialTheme.typography.titleLarge)
            if (reference) Text(stringResource(R.string.guide_confirmed_count,confirmed),
                style = MaterialTheme.typography.bodySmall,color = MaterialTheme.colorScheme.secondary)
        }
    }
    if (LocalDensity.current.fontScale > 1.3f) Column(Modifier.fillMaxWidth()) {
        heading(Modifier)
        status()
    } else Row(Modifier.fillMaxWidth(),verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        heading(Modifier.weight(1f))
        status()
    }
}
