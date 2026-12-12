package vn.autocube.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R
import vn.autocube.solver.SolveStage

@Composable
fun SolvingScreen(state: AppState, vm: AppViewModel) {
    Column(Modifier.widthIn(max = 420.dp).fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(24.dp))
        Text(stringResource(if (state.solveStage == SolveStage.Preparing) R.string.initializing_solver else R.string.solving),
            style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.solving_offline), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        SecondaryAction(stringResource(R.string.cancel), onClick = vm::cancelSolve)
    }
}
