package vn.autocube

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import vn.autocube.cube.Cube
import vn.autocube.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AutoCubeTheme { AutoCubeApp() } }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AutoCubeApp(vm:AppViewModel=viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.pauseGuide() }
    var newDialog by remember { mutableStateOf(false) }
    BackHandler(state.screen!=Screen.Home) { if(state.busy)vm.cancelSolve() else vm.back() }
    val title=when(state.screen){Screen.Home->R.string.app_name; Screen.Setup->R.string.scan_setup; Screen.Scan->R.string.scan; Screen.Review->R.string.review; Screen.Align->R.string.align
        Screen.Guide->R.string.guide;Screen.Check->R.string.check_title;Screen.Complete->R.string.success}
    Scaffold(topBar={TopAppBar(title={Text(stringResource(title))},navigationIcon={
        if(state.screen!=Screen.Home)TextButton(onClick={if(state.busy)vm.cancelSolve() else vm.back()}){Text(stringResource(R.string.back))}
    })}) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max=640.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement=Arrangement.spacedBy(16.dp)) {
                when(state.screen) {
                    Screen.Home -> {
                        Text(stringResource(R.string.headline),style=MaterialTheme.typography.displaySmall)
                        Text(stringResource(R.string.intro),style=MaterialTheme.typography.bodyLarge)
                        CubeViewport(Cube.SOLVED)
                        Text(stringResource(R.string.offline),style=MaterialTheme.typography.bodyMedium)
                        if(state.session!=null || state.draft.count{it=='?'}<48 || state.samples.any{it!=null}) {
                            Text(state.session?.let{stringResource(R.string.confirmed,it.confirmed,it.moves.size)}
                                ?:stringResource(R.string.saved_draft,state.draft.count{it!='?'}))
                            PrimaryAction(stringResource(R.string.continue_session),!state.busy){vm.resume()}
                            SecondaryAction(stringResource(R.string.new_cube),!state.busy){newDialog=true}
                        } else {
                            PrimaryAction(stringResource(R.string.scan),!state.busy){vm.openScan()}
                            SecondaryAction(stringResource(R.string.manual),!state.busy){vm.openReview()}
                        }
                    }
                    Screen.Setup -> {
                        CubeViewport(Cube.SOLVED)
                        Text(stringResource(R.string.scan_setup_help))
                        Text(stringResource(R.string.fixed_scheme))
                        PrimaryAction(stringResource(R.string.begin_scan),!state.busy){vm.beginScan()}
                        SecondaryAction(stringResource(R.string.manual),!state.busy){vm.openReview()}
                    }
                    Screen.Scan -> ScanScreen(state,vm)
                    Screen.Review -> ReviewScreen(state,vm)
                    Screen.Align -> {
                        CubeViewport(state.session?.predicted ?: Cube.SOLVED)
                        Orientation();Text(stringResource(R.string.align_help))
                        PrimaryAction(stringResource(R.string.aligned),!state.busy){vm.aligned()}
                        SecondaryAction(stringResource(R.string.new_cube),!state.busy){newDialog=true}
                    }
                    Screen.Guide -> GuideScreen(state,vm)
                    Screen.Check -> {
                        CubeViewport(state.session?.predicted ?: Cube.SOLVED)
                        Text(stringResource(R.string.check_help))
                        PrimaryAction(stringResource(R.string.cube_solved),!state.busy){vm.completed()}
                        SecondaryAction(stringResource(R.string.not_yet),!state.busy){vm.recover()}
                    }
                    Screen.Complete -> {
                        CubeViewport(Cube.SOLVED)
                        PrimaryAction(stringResource(R.string.another),!state.busy){vm.newCube()}
                    }
                }
                if(state.busy) { CircularProgressIndicator(color=MaterialTheme.colorScheme.secondary)
                    if(state.solving){Text(stringResource(R.string.solving));SecondaryAction(stringResource(R.string.cancel)){vm.cancelSolve()}} }
            }
        }
    }
    state.error?.let { message -> AlertDialog(onDismissRequest=vm::dismissError,text={Text(stringResource(message))},confirmButton={TextButton(onClick=vm::dismissError){Text(stringResource(R.string.close))}}) }
    if(newDialog)AlertDialog(onDismissRequest={newDialog=false},title={Text(stringResource(R.string.new_title))},text={Text(stringResource(R.string.new_warning))},
        confirmButton={TextButton(onClick={newDialog=false;vm.newCube()}){Text(stringResource(R.string.new_cube))}},dismissButton={TextButton(onClick={newDialog=false}){Text(stringResource(R.string.cancel))}})
    if(state.recovery)AlertDialog(onDismissRequest=vm::dismissRecovery,title={Text(stringResource(R.string.recovery))},text={
        Column { Text(stringResource(R.string.recovery_help));SecondaryAction(stringResource(R.string.undo),!state.busy){vm.undo()}
            SecondaryAction(stringResource(R.string.new_cube),!state.busy){vm.dismissRecovery();newDialog=true} }
    },confirmButton={TextButton(onClick=vm::realign){Text(stringResource(R.string.realign))}},dismissButton={TextButton(onClick=vm::dismissRecovery){Text(stringResource(R.string.close))}})
}
