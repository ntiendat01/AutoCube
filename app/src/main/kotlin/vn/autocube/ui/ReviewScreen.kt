package vn.autocube.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import vn.autocube.*
import vn.autocube.R
import vn.autocube.cube.*

@Composable fun ReviewScreen(state: AppState, vm: AppViewModel) {
    var editing by rememberSaveable { mutableStateOf<Int?>(null) }
    var filter by rememberSaveable { mutableStateOf<Int?>(null) }
    val analysis = remember(state.draft) { ReviewAnalysis.inspect(state.draft) }
    Box(Modifier.fillMaxSize(),contentAlignment = Alignment.TopCenter) {
    Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
    PreviousPlanBanner(state,vm)
    ReviewFindings(analysis) { editing=analysis.missing.first()/9 }
    Orientation()
    val rows = listOf(listOf(null,Face.U,null,null), listOf(Face.L,Face.F,Face.R,Face.B), listOf(null,Face.D,null,null))
    rows.forEach { row -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
        row.forEach { face -> Box(Modifier.weight(1f)) {
            if (face != null) {
                val missing = analysis.missing.count { it/9 == face.ordinal }
                val label = if (missing > 0) stringResource(R.string.review_face_missing,faceName(face),missing)
                    else stringResource(R.string.review_face_open,faceName(face))
                Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(2.dp).shadow(3.dp,RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer,RoundedCornerShape(10.dp))
                    .clickable(enabled=!state.busy) { editing=face.ordinal }
                    .semantics(mergeDescendants = true) { contentDescription=label },
                    horizontalAlignment=Alignment.CenterHorizontally) {
                    FaceGrid(state.draft,face,Modifier.fillMaxWidth().aspectRatio(1f),filter)
                    Text(if (missing > 0) stringResource(R.string.review_face_missing, faceName(face), missing) else faceName(face),
                        Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = if (missing > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                }
            }
        } }
    } }
    ReviewCounts(analysis,filter) { filter=it }
    Text(stringResource(R.string.review_help),style=MaterialTheme.typography.bodyMedium)
    Face.entries.chunked(3).forEach { faces ->
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            faces.forEach { face ->
                TextButton(onClick={ editing=face.ordinal },enabled=!state.busy,modifier=Modifier.weight(1f).heightIn(min=48.dp),
                    colors=ButtonDefaults.textButtonColors(contentColor=MaterialTheme.colorScheme.secondary)) {
                    Text(faceName(face),style=MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
    }
    Surface(shadowElevation=4.dp) {
        Column(Modifier.padding(12.dp)) {
            PrimaryAction(stringResource(R.string.solve),!state.busy && analysis.valid,vm::solve)
        }
    }
    }
    }
    editing?.let { ordinal -> FaceEditor(state,Face.entries[ordinal],vm,filter) { editing=null } }
}
@Composable private fun FaceGrid(draft:String,face:Face,modifier:Modifier=Modifier,filter:Int?=null) {
    Column(modifier,verticalArrangement=Arrangement.spacedBy(2.dp)) {
        repeat(3) { r -> Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(2.dp)) {
            repeat(3) { c -> val ch=draft[face.ordinal*9+r*3+c]
                Box(Modifier.weight(1f).fillMaxHeight().background(if(ch=='?')Color(0xFFD3E5E5) else StickerColors[Face.valueOf(ch.toString()).ordinal],RoundedCornerShape(2.dp)).border(if(filter!=null && ch==Face.entries[filter].name[0])3.dp else 1.dp,if(filter!=null && ch==Face.entries[filter].name[0])MaterialTheme.colorScheme.secondary else Ink),contentAlignment=Alignment.Center) {
                    if(ch=='?') Text(stringResource(R.string.question_mark),color=Ink)
                }
            }
        } }
    }
}
@Composable private fun FaceEditor(state:AppState,face:Face,vm:AppViewModel,filter:Int?,onClose:()->Unit) {
    var cell by rememberSaveable(face) { mutableIntStateOf((0..8).firstOrNull { state.draft[face.ordinal*9+it]=='?' } ?: (0..8).firstOrNull { it!=4 && filter!=null && state.draft[face.ordinal*9+it]==Face.entries[filter].name[0] } ?: 0) }
    var rotateDialog by remember { mutableStateOf(false) }
    Dialog(onClose,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.edit_face,faceName(face)),style=MaterialTheme.typography.headlineMedium)
                val up = when(face) { Face.U -> Face.B; Face.D -> Face.F; else -> Face.U }
                Text(stringResource(R.string.edge_up,faceName(up)))
                val selectedColor = state.draft[face.ordinal * 9 + cell]
                val selectedName = if (selectedColor == '?') stringResource(R.string.unknown)
                    else stringResource(ColorNames[Face.valueOf(selectedColor.toString()).ordinal])
                Text(stringResource(R.string.review_cell_selected, cell / 3 + 1, cell % 3 + 1, selectedName),
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                val missingCells = (0..8).filter { state.draft[face.ordinal * 9 + it] == '?' }
                if (missingCells.isNotEmpty()) SecondaryAction(stringResource(R.string.review_next_missing), !state.busy) {
                    cell = missingCells.firstOrNull { it > cell } ?: missingCells.first()
                }
                LaunchedEffect(state.draft) {
                    if(state.draft[face.ordinal*9+cell]!='?') (0..8).firstOrNull { state.draft[face.ordinal*9+it]=='?' }?.let { cell=it }
                }
                repeat(3) { r -> Row(Modifier.widthIn(max = 320.dp).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    repeat(3) { c ->
                        val i=r*3+c; val ch=state.draft[face.ordinal*9+i]
                        val color=if(ch=='?')null else Face.valueOf(ch.toString())
                        val name=color?.let{stringResource(ColorNames[it.ordinal])} ?: stringResource(R.string.unknown)
                        val desc=stringResource(R.string.cell,faceName(face),r+1,c+1,name)
                        val status=stringResource(if(i==4) R.string.center_locked else if(ch=='?') R.string.review_cell_status else R.string.choose_cell)
                        Box(Modifier.weight(1f).aspectRatio(1f).heightIn(min=64.dp)
                            .background(color?.let{StickerColors[it.ordinal]} ?: MaterialTheme.colorScheme.surfaceVariant,RoundedCornerShape(4.dp))
                            .border(if(cell==i)4.dp else 1.dp,if(cell==i)MaterialTheme.colorScheme.secondary else Ink,RoundedCornerShape(4.dp))
                            .clickable(enabled=i!=4 && !state.busy) { cell=i }
                            .semantics { contentDescription=desc; stateDescription=status; selected=cell==i },contentAlignment=Alignment.Center) {
                            if(i==4)Text(face.name,color=Ink)
                            if(ch=='?')Text(stringResource(R.string.question_mark),color=Ink)
                        }
                    }
                } }
                Face.entries.chunked(3).forEach { row -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    row.forEach { color -> OutlinedButton(onClick={vm.edit(face.ordinal*9+cell,color)},enabled=!state.busy,
                        modifier=Modifier.weight(1f).heightIn(min=56.dp),contentPadding=PaddingValues(4.dp)) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Box(Modifier.size(16.dp).background(StickerColors[color.ordinal]).border(1.dp,Ink))
                            Text(stringResource(ColorNames[color.ordinal]),style=MaterialTheme.typography.bodyMedium)
                        }
                    } }
                } }
                SecondaryAction(stringResource(R.string.review_rescan,faceName(face)),!state.busy) { vm.rescan(face);onClose() }
                SecondaryAction(stringResource(R.string.rotate),!state.busy){rotateDialog=true}
                PrimaryAction(stringResource(R.string.done),!state.busy,onClose)
            }
        }
    }
    if(rotateDialog)AlertDialog(onDismissRequest={rotateDialog=false},
        title={Text(stringResource(R.string.review_rotation_preview))},
        text={Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.rotate_warning))
            val chars=state.draft.toCharArray()
            val order=intArrayOf(6,3,0,7,4,1,8,5,2)
            repeat(9) { chars[face.ordinal*9+it]=state.draft[face.ordinal*9+order[it]] }
            FaceGrid(String(chars),face,Modifier.size(180.dp))
        }},
        confirmButton={TextButton(enabled=!state.busy,colors=ButtonDefaults.textButtonColors(contentColor=MaterialTheme.colorScheme.secondary),onClick={vm.rotate(face);rotateDialog=false}){Text(stringResource(R.string.review_rotation_apply))}},
        dismissButton={TextButton(onClick={rotateDialog=false}){Text(stringResource(R.string.cancel))}})
}
