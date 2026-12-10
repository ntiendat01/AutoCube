package vn.autocube.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import vn.autocube.*
import vn.autocube.R

@Composable fun GuideScreen(state: AppState, vm: AppViewModel) {
    val session=state.session ?: return
    val move=session.moves.getOrNull(session.confirmed) ?: return
    val progress=remember(session.revision){Animatable(0f)}
    var playing by remember(session.revision){mutableStateOf(false)}
    val scope=rememberCoroutineScope()
    Text(stringResource(R.string.step,session.confirmed+1,session.moves.size),style=MaterialTheme.typography.headlineMedium)
    LinearProgressIndicator(progress={session.confirmed.toFloat()/session.moves.size},modifier=Modifier.fillMaxWidth(),color=MaterialTheme.colorScheme.secondary)
    Orientation()
    CubeViewport(session.predicted,move=move,progress=progress.value)
    Text(stringResource(if(progress.value==1f)R.string.after_move else R.string.before_move),style=MaterialTheme.typography.bodyMedium)
    Text(move.toString(),fontSize=40.sp)
    Text(stringResource(when(move.turns){2->R.string.move_double;3->R.string.move_prime;else->R.string.move_clockwise},faceName(move.face)),style=MaterialTheme.typography.bodyLarge)
    SecondaryAction(stringResource(R.string.replay),!playing && !state.busy) {
        scope.launch { playing=true; progress.snapTo(0f);progress.animateTo(1f,tween(900));playing=false }
    }
    PrimaryAction(stringResource(R.string.confirm_move),!state.busy && !playing) { vm.confirm(session.revision,session.confirmed) }
    SecondaryAction(stringResource(R.string.mismatch),!state.busy){vm.recover()}
}
