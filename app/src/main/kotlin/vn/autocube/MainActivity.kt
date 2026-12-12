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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val palette = remember(state.scheme) { CubePalette(state.scheme) }
    CompositionLocalProvider(LocalCubePalette provides palette) {
        AppScaffold(state, vm) { newDialog = true }
    }
    state.error?.let { message -> AlertDialog(onDismissRequest=vm::dismissError,text={Text(stringResource(message))},confirmButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick=vm::dismissError){Text(stringResource(R.string.close))}}) }
    if(newDialog)AlertDialog(onDismissRequest={newDialog=false},title={Text(stringResource(R.string.new_title))},text={Text(stringResource(R.string.new_warning))},
        confirmButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick={newDialog=false;vm.newCube()}){Text(stringResource(R.string.new_cube))}},dismissButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick={newDialog=false}){Text(stringResource(R.string.cancel))}})
    if(state.recovery)AlertDialog(onDismissRequest=vm::dismissRecovery,title={Text(stringResource(R.string.recovery))},text={
        Column { Text(stringResource(R.string.recovery_help));SecondaryAction(stringResource(R.string.undo),!state.busy){vm.undo()}
            SecondaryAction(stringResource(R.string.new_cube),!state.busy){vm.dismissRecovery();newDialog=true} }
    },confirmButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick=vm::realign){Text(stringResource(R.string.realign))}},dismissButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick=vm::dismissRecovery){Text(stringResource(R.string.close))}})
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(state: AppState, vm: AppViewModel, onNew: () -> Unit) {
    val title=when(state.screen){Screen.Home->R.string.app_name; Screen.Setup->R.string.scan_setup; Screen.Scan->R.string.scan; Screen.Review->R.string.review; Screen.Align->R.string.align
        Screen.Guide->R.string.guide;Screen.Check->R.string.check_short;Screen.Complete->R.string.app_name}
    val backLabel = stringResource(R.string.back)
    Scaffold(topBar={TopAppBar(colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent), title={Text(stringResource(title), style = MaterialTheme.typography.titleLarge)},navigationIcon={
        if(state.screen!=Screen.Home)TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick={if(state.busy)vm.cancelSolve() else vm.back()}){Text("‹", fontSize = 30.sp, modifier = Modifier.semantics { contentDescription = backLabel })}
    })}) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            if (state.screen == Screen.Guide) GuideScreen(state, vm)
            else key(state.screen) {
                val scroll = rememberScrollState()
                Column(Modifier.widthIn(max=640.dp).fillMaxWidth().verticalScroll(scroll).padding(20.dp),
                verticalArrangement=Arrangement.spacedBy(16.dp)) {
                when(state.screen) {
                    Screen.Home -> HomeScreen(state, vm, onNew)
                    Screen.Setup -> {
                        CubeViewport(Cube.SOLVED)
                        SoftPanel {
                            GripControl(state, vm)
                            Text(stringResource(R.string.setup_brief), style = MaterialTheme.typography.bodyLarge)
                        }
                        HelpDisclosure(stringResource(R.string.scan_setup_help))
                        PrimaryAction(stringResource(R.string.begin_scan),!state.busy){vm.beginScan()}
                        SecondaryAction(stringResource(R.string.manual),!state.busy){vm.openReview()}
                    }
                    Screen.Scan -> ScanScreen(state,vm,scroll)
                    Screen.Review -> ReviewScreen(state,vm)
                    Screen.Align -> {
                        state.session?.let { SolutionOverview(it) }
                        CubeViewport(state.session?.predicted ?: Cube.SOLVED)
                        SoftPanel { Orientation(); Text(stringResource(R.string.align_brief)) }
                        HelpDisclosure(stringResource(R.string.align_help))
                        PrimaryAction(stringResource(R.string.aligned),!state.busy){vm.aligned()}
                        SecondaryAction(stringResource(R.string.new_cube),!state.busy){onNew()}
                    }
                    Screen.Guide -> Unit
                    Screen.Check -> {
                        CubeViewport(state.session?.predicted ?: Cube.SOLVED)
                        Text(stringResource(R.string.check_help))
                        PrimaryAction(stringResource(R.string.cube_solved),!state.busy){vm.completed()}
                        SecondaryAction(stringResource(R.string.not_yet),!state.busy){vm.recover()}
                    }
                    Screen.Complete -> {
                        Text(stringResource(R.string.success), style = MaterialTheme.typography.displaySmall)
                        CubeViewport(Cube.SOLVED)
                        PrimaryAction(stringResource(R.string.another),!state.busy){vm.newCube()}
                    }
                }
                if(state.busy) { CircularProgressIndicator(color=MaterialTheme.colorScheme.secondary)
                    if(state.solving){Text(stringResource(R.string.solving));SecondaryAction(stringResource(R.string.cancel)){vm.cancelSolve()}} }
            } }
        }
    }
}
