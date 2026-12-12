package vn.autocube.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R
import vn.autocube.cube.Face
import vn.autocube.vision.*

@Composable
fun ScanScreen(state: AppState, vm: AppViewModel, scroll: ScrollState) {
    val context = LocalContext.current
    fun hasCamera() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    var allowed by remember { mutableStateOf(hasCamera()) }
    var denied by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        allowed = it
        denied = !it
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { allowed = hasCamera() }
    val face = state.scanFace
    val saved = remember(state.samples) {
        Face.entries.mapNotNull { f -> state.samples[f.ordinal*9+4]?.let { f to Rgb.unpack(it) } }.toMap()
    }
    val target = remember(face, saved, state.scheme) { ScanTarget(face, state.scheme, saved) }
    var previous by remember { mutableStateOf(face) }
    val path = remember(face) { if (face == previous) null else ScanRotation(previous, face) }
    SideEffect { previous = face }
    var auto by rememberSaveable { mutableStateOf(false) }
    var playing by remember(face) { mutableStateOf(path != null) }
    var captured by remember(face) { mutableStateOf<FaceObservation?>(null) }
    var failed by remember(face) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.scan_target, faceName(face)), Modifier.weight(1f),
            style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.faces_saved, saved.size), color = MaterialTheme.colorScheme.secondary)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val top = ScanPlan.top(face).ordinal
        ColorLabel(stringResource(R.string.scan_top, stringResource(ColorNames[top])), StickerColors[top], Modifier.weight(1f))
        ColorLabel(stringResource(R.string.scan_center, stringResource(ColorNames[face.ordinal])),
            StickerColors[face.ordinal], Modifier.weight(1f))
    }
    if (!allowed || failed) {
        if (!allowed) {
            Text(stringResource(if (denied) R.string.camera_denied else R.string.camera_explain))
            PrimaryAction(stringResource(R.string.allow_camera)) { permission.launch(Manifest.permission.CAMERA) }
            if (denied) SecondaryAction(stringResource(R.string.open_settings)) {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
            }
        } else {
            Text(stringResource(R.string.camera_failed))
            SecondaryAction(stringResource(R.string.retry_camera)) { failed = false }
        }
        SecondaryAction(stringResource(if(state.rescanFace!=null) R.string.cancel_rescan else R.string.manual)) { vm.openReview() }
        return
    }
    val frame = captured
    LaunchedEffect(face, playing, frame != null) { scroll.scrollTo(0) }
    when {
        frame != null -> FaceConfirmation(face, frame, state.busy,
            onSave = { labels, edits -> vm.saveScan(face, frame, labels, edits) },
            onRetake = { captured = null; auto = false })
        playing && path != null -> ScanTransition(path) { playing = false }
        else -> key(target) {
            LiveScan(target, auto, { auto = it }, { captured = it }, { failed = true })
        }
    }
    FaceProgress(face, saved.keys, !state.busy && state.rescanFace == null) {
        if (it != face) { captured = null; vm.chooseScanFace(it) }
    }
    if (path != null && !playing && frame == null) {
        SecondaryAction(stringResource(R.string.repeat_rotation, rotationText(path))) { playing = true }
    }
    SecondaryAction(stringResource(if (state.rescanFace != null) R.string.cancel_rescan else R.string.review), !state.busy, vm::openReview)
}

@Composable
private fun LiveScan(
    target: ScanTarget, auto: Boolean, onAuto: (Boolean) -> Unit,
    onCapture: (FaceObservation) -> Unit, onError: () -> Unit
) {
    var observation by remember { mutableStateOf<FaceObservation?>(null) }
    var active by remember { mutableStateOf(true) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { active = false; observation = null }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { active = true }
    val current = observation
    LaunchedEffect(current, auto) {
        if (current == null) return@LaunchedEffect
        if (auto && current.autoReady && current.fresh(SystemClock.elapsedRealtime())) onCapture(current)
        else {
            delay(501)
            if (observation === current) observation = null
        }
    }
    if (active) CameraPreview(target, current, { observation = it }, onError)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(hintText(current?.hint)), Modifier.weight(1f).semantics {
            liveRegion = LiveRegionMode.Polite
        }, style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.heightIn(min = 48.dp).toggleable(auto, role = Role.Switch, onValueChange = onAuto),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.auto_capture), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = auto, onCheckedChange = null, colors = SwitchDefaults.colors(
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedThumbColor = MaterialTheme.colorScheme.secondary
            ))
        }
    }
    val action = if (current?.canCapture == true && current.hint != ScanHint.Ready)
        R.string.capture_check else R.string.capture_face
    PrimaryAction(stringResource(action), current?.canCapture == true) {
        if (current != null && current.fresh(SystemClock.elapsedRealtime())) onCapture(current)
        else observation = null
    }
}

private fun hintText(hint: ScanHint?) = when (hint) {
    ScanHint.Dark -> R.string.scan_dark
    ScanHint.Glare -> R.string.scan_glare
    ScanHint.Duplicate -> R.string.scan_duplicate
    ScanHint.WrongCenter -> R.string.center_mismatch
    ScanHint.Align -> R.string.scan_align
    ScanHint.Blur -> R.string.scan_blur
    ScanHint.CheckColors -> R.string.scan_uncertain
    ScanHint.Ready -> R.string.scan_ready
    ScanHint.Hold, null -> R.string.scan_hold
}

@Composable
private fun FaceProgress(active: Face, saved: Set<Face>, enabled: Boolean, select: (Face) -> Unit) {
    Row(Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        ScanPlan.order.forEach { f ->
            val name = faceName(f)
            val status = stringResource(when {
                f == active -> R.string.current_face
                f in saved -> R.string.saved_face
                else -> R.string.pending_face
            })
            Surface(
                onClick = { select(f) }, enabled = enabled, shape = MaterialTheme.shapes.medium,
                modifier = Modifier.size(48.dp).semantics {
                    contentDescription = name
                    stateDescription = status
                    selected = f == active
                },
                color = if (f == active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (f in saved) stringResource(R.string.checked_face, f.name) else f.name)
                }
            }
        }
    }
}
