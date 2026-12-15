package vn.autocube

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.Lifecycle
import vn.autocube.cube.Cube
import vn.autocube.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AppViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return AppViewModel(application) as T
            }
        }
        setContent { AutoCubeTheme { AutoCubeApp(viewModel(factory = factory)) } }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AutoCubeApp(vm:AppViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val experience: ExperienceViewModel = viewModel()
    val options by experience.options.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.pauseGuide() }
    var newDialog by remember { mutableStateOf(false) }
    BackHandler(state.screen!=Screen.Home) { if(state.busy)vm.cancelSolve() else vm.back() }
    val palette = remember(state.scheme) { CubePalette(state.scheme) }
    CompositionLocalProvider(LocalCubePalette provides palette,
        LocalExperience provides options, LocalExperienceChange provides experience::update) {
        CommitFeedback(state.feedbackTick)
        AppScaffold(state, vm) { newDialog = true }
        RecoveryDialog(state, vm)
    }
    state.error?.let { message -> AlertDialog(onDismissRequest=vm::dismissError,text={Text(stringResource(message))},confirmButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick=vm::dismissError){Text(stringResource(R.string.close))}}) }
    if(newDialog)AlertDialog(onDismissRequest={newDialog=false},title={Text(stringResource(R.string.new_title))},text={Text(stringResource(R.string.new_warning))},
        confirmButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick={newDialog=false;vm.newCube()}){Text(stringResource(R.string.new_cube))}},dismissButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick={newDialog=false}){Text(stringResource(R.string.cancel))}})

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(state: AppState, vm: AppViewModel, onNew: () -> Unit) {
    val title=when(state.screen){Screen.Home->R.string.app_name; Screen.Setup->R.string.scan_setup; Screen.Scan->R.string.scan; Screen.Review->R.string.review; Screen.Align->R.string.align
        Screen.History->R.string.previous_step;Screen.Guide->R.string.guide;Screen.Check->R.string.check_short;Screen.Complete->R.string.app_name}
    val dispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
    val backLabel = stringResource(R.string.back)
    Scaffold(topBar={if (state.screen != Screen.Guide) TopAppBar(colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent), title={Text(stringResource(title), style = MaterialTheme.typography.titleLarge)},actions = { SettingsAction() }, navigationIcon={
        if(state.screen!=Screen.Home)TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick=dispatcher::onBackPressed){Text("‹", fontSize = 30.sp, modifier = Modifier.semantics { contentDescription = backLabel })}
    })}) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            if (state.solving) SolvingScreen(state, vm)
            else if (state.screen == Screen.Home) HomeScreen(state, vm, onNew)
            else if (state.screen == Screen.Guide) GuideScreen(state, vm, dispatcher::onBackPressed)
            else if (state.screen == Screen.Review) ReviewScreen(state, vm)
            else key(state.screen) {
                val scroll = rememberScrollState()
                Column(Modifier.widthIn(max=640.dp).fillMaxWidth().verticalScroll(scroll).padding(20.dp),
                verticalArrangement=Arrangement.spacedBy(16.dp)) {
                if (state.screen != Screen.Home) PreviousPlanBanner(state, vm)
                when(state.screen) {
                    Screen.Home -> Unit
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
                    Screen.Review -> Unit
                    Screen.History -> HistoryScreen(state, vm)
                    Screen.Align -> {
                        if (state.resumeCheck) ResumeCheck(state, vm)
                        state.session?.let { session -> SolutionOverview(session, state.busy) {
                            vm.completeFromOverview(session.revision, session.confirmed)
                        } }
                        CubeViewport(state.session?.predicted ?: Cube.SOLVED)
                        SoftPanel { Orientation(); Text(stringResource(R.string.align_brief)) }
                        HelpDisclosure(stringResource(R.string.align_help))
                        PrimaryAction(stringResource(R.string.aligned),!state.busy && !state.resumeCheck){vm.aligned()}
                        SecondaryAction(stringResource(R.string.rescan_current), !state.busy, vm::startRecovery)
                    }
                    Screen.Guide -> Unit
                    Screen.Check -> {
                        CubeViewport(state.session?.predicted ?: Cube.SOLVED)
                        Text(stringResource(R.string.check_help))
                        if ((state.session?.confirmed ?: 0) > 0) SecondaryAction(stringResource(R.string.previous_step), !state.busy, vm::openHistory)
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
