package vn.autocube.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import vn.autocube.AppState
import vn.autocube.AppViewModel
import vn.autocube.R
import vn.autocube.cube.Face
import vn.autocube.vision.*

@Composable
fun ScanScreen(state: AppState, vm: AppViewModel) {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(ContextCompat.checkSelfPermission(context,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED) }
    var denied by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed=it; denied=!it }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        allowed = ContextCompat.checkSelfPermission(context,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED
    }
    val face = state.scanFace
    var observation by remember(face) { mutableStateOf<FaceObservation?>(null) }
    var captured by remember(face) { mutableStateOf<FaceObservation?>(null) }
    var failed by remember(face) { mutableStateOf(false) }
    var labels by remember(face) { mutableStateOf("") }
    var selectedCell by remember(face) { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { observation=null }
    Text(stringResource(R.string.scan_target,faceName(face)),style=MaterialTheme.typography.headlineMedium)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ColorLabel(stringResource(R.string.scan_top,stringResource(ColorNames[ScanPlan.top(face).ordinal])), StickerColors[ScanPlan.top(face).ordinal], Modifier.weight(1f))
        ColorLabel(stringResource(R.string.scan_center,stringResource(ColorNames[face.ordinal])), StickerColors[face.ordinal], Modifier.weight(1f))
    }
    if (!allowed) {
        Text(stringResource(if(denied)R.string.camera_denied else R.string.camera_explain))
        PrimaryAction(stringResource(R.string.allow_camera)) { permission.launch(Manifest.permission.CAMERA) }
        if(denied) SecondaryAction(stringResource(R.string.open_settings)) {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:${context.packageName}")))
        }
        SecondaryAction(stringResource(R.string.manual)) { vm.openReview() }
        return
    }
    if (failed) {
        Text(stringResource(R.string.camera_failed))
        SecondaryAction(stringResource(R.string.retry_camera)) { failed=false }
        SecondaryAction(stringResource(R.string.manual)) { vm.openReview() }
        return
    }
    if (captured == null) {
        key(face) { CameraPreview(onObservation={observation=it},onError={failed=true;observation=null}) }
        val current=observation
        Text(stringResource(if(current?.stable==true)R.string.scan_ready else R.string.scan_hold), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        PrimaryAction(stringResource(R.string.capture_face),!state.busy && current?.stable==true) {
            if(current != null && SystemClock.elapsedRealtime()-current.sampledAt < 1000) {
                captured=current
                labels=current.colors.map { ColorReader.classify(it) }.map { it.face.name[0] }.joinToString("")
            } else observation=null
        }
    } else {
        val sample=captured!!
        Text(stringResource(R.string.confirm_colors))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 208.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) { row -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    repeat(3) { column ->
                        val i=row*3+column; val guess=Face.valueOf(labels[i].toString())
                        val uncertain=ColorReader.classify(sample.colors[i]).uncertain
                        val desc=stringResource(R.string.cell,faceName(face),row+1,column+1,stringResource(ColorNames[guess.ordinal]))
                        Box(Modifier.weight(1f).aspectRatio(1f).heightIn(min=64.dp)
                            .background(StickerColors[guess.ordinal]).border(if(selectedCell==i)4.dp else 1.dp,Ink)
                            .clickable { selectedCell=i }.semantics { contentDescription=desc;selected=selectedCell==i },contentAlignment=Alignment.Center) {
                            if(uncertain)Text("?",color=Ink)
                        }
                    }
                } }
            }
        }
        Text(stringResource(R.string.scan_edit_help))
        Face.entries.chunked(3).forEach { row -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            row.forEach { color -> OutlinedButton(onClick={labels=labels.toCharArray().also{it[selectedCell]=color.name[0]}.concatToString()},
                modifier=Modifier.weight(1f).heightIn(min=48.dp),contentPadding=PaddingValues(4.dp)) {
                Text(stringResource(ColorNames[color.ordinal]),style=MaterialTheme.typography.bodyMedium)
            } }
        } }
        if(labels[4]!=face.name[0])Text(stringResource(R.string.center_mismatch),color=MaterialTheme.colorScheme.error)
        PrimaryAction(stringResource(R.string.save_face),!state.busy && labels[4]==face.name[0]) {
            vm.saveScan(face,sample.colors,labels)
            // VM commit advances the wizard; this local frame is never reused for another face.
        }
        SecondaryAction(stringResource(R.string.recapture),!state.busy) { captured=null;observation=null }
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
        ScanPlan.order.forEach { f ->
            val saved=state.samples[f.ordinal*9+4]!=null
            OutlinedButton(onClick={captured=null;observation=null;vm.chooseScanFace(f)},enabled=!state.busy,
                modifier=Modifier.weight(1f).heightIn(min=48.dp),contentPadding=PaddingValues(0.dp)) {
                Text(f.name+(if(saved)"✓" else ""))
            }
        }
    }
    SecondaryAction(stringResource(R.string.review),!state.busy) { vm.openReview() }
}
