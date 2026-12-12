package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R
import vn.autocube.cube.Cube

@Composable
fun HomeScreen(state: AppState, vm: AppViewModel, onNew: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Text(stringResource(R.string.offline), Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text(stringResource(R.string.home_title), style = MaterialTheme.typography.displaySmall)
        Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.secondary)
    }
    CubeViewport(Cube.SOLVED)
    val saved = state.previous != null || state.session != null || state.draft.count { it == '?' } < 48 || state.samples.any { it != null }
    if (saved) {
        SoftPanel {
            Text(stringResource(R.string.saved_session), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(state.session?.let { stringResource(R.string.confirmed, it.confirmed, it.moves.size) }
                ?: stringResource(R.string.saved_draft, state.draft.count { it != '?' }),
                style = MaterialTheme.typography.titleLarge)
            PrimaryAction(stringResource(R.string.continue_session), !state.busy) { vm.resume() }
        }
        SecondaryAction(stringResource(R.string.new_cube), !state.busy, onNew)
    } else {
        PrimaryAction(stringResource(R.string.scan), !state.busy) { vm.openScan() }
        SecondaryAction(stringResource(R.string.manual), !state.busy) { vm.openReview() }
    }
}
