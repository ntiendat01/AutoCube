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
import androidx.compose.ui.graphics.Brush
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
    Text(stringResource(R.string.review_help),style=MaterialTheme.typography.bodyLarge)
    Orientation()
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally) {
        val rows = listOf(listOf(null,Face.U,null,null), listOf(Face.L,Face.F,Face.R,Face.B), listOf(null,Face.D,null,null))
        rows.forEach { row -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            row.forEach { face -> Box(Modifier.weight(1f).aspectRatio(.85f)) {
                if (face != null) Column(Modifier.fillMaxSize().padding(3.dp).shadow(3.dp,RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceContainer,RoundedCornerShape(10.dp)).clickable(enabled=!state.busy) { editing=face.ordinal },horizontalAlignment=Alignment.CenterHorizontally) {
                    FaceGrid(state.draft,face,Modifier.weight(1f))
                    Text(faceName(face),style=MaterialTheme.typography.bodyMedium)
                }
            } }
        } }
    }
    SoftPanel {
        Face.entries.chunked(3).forEach { faces ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                faces.forEach { face ->
                    val count = state.draft.count { it == face.name[0] }
                    val name = stringResource(ColorNames[face.ordinal])
                    Column(Modifier.weight(1f).semantics { contentDescription = "$name $count/9" }) {
                        ColorLabel("$count/9", StickerColors[face.ordinal])
                    }
                }
            }
        }
    }
    val missing=state.draft.count{it=='?'}
    if(missing>0)Text(stringResource(R.string.missing,missing))
    PrimaryAction(stringResource(R.string.solve), !state.busy && missing==0) { vm.solve() }
    SecondaryAction(stringResource(R.string.rescan_face),!state.busy) { vm.openScan() }
    editing?.let { ordinal -> FaceEditor(state,Face.entries[ordinal],vm) { editing=null } }
}
@Composable private fun FaceGrid(draft:String,face:Face,modifier:Modifier=Modifier) {
    Column(modifier,verticalArrangement=Arrangement.spacedBy(2.dp)) {
        repeat(3) { r -> Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(2.dp)) {
            repeat(3) { c -> val ch=draft[face.ordinal*9+r*3+c]
                Box(Modifier.weight(1f).fillMaxHeight().background(if(ch=='?')Color(0xFFD3E5E5) else StickerColors[Face.valueOf(ch.toString()).ordinal],RoundedCornerShape(2.dp)).border(1.dp,Ink))
            }
        } }
    }
}
@Composable private fun FaceEditor(state:AppState,face:Face,vm:AppViewModel,onClose:()->Unit) {
    var cell by rememberSaveable(face) { mutableIntStateOf(0) }
    var rotateDialog by remember { mutableStateOf(false) }
    Dialog(onClose,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.edit_face,faceName(face)),style=MaterialTheme.typography.headlineMedium)
                val up = when(face) { Face.U -> Face.B; Face.D -> Face.F; else -> Face.U }
                Text(stringResource(R.string.edge_up,faceName(up)))
                Text(stringResource(R.string.choose_cell))
                repeat(3) { r -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    repeat(3) { c ->
                        val i=r*3+c; val ch=state.draft[face.ordinal*9+i]
                        val color=if(ch=='?')null else Face.valueOf(ch.toString())
                        val name=color?.let{stringResource(ColorNames[it.ordinal])} ?: stringResource(R.string.unknown)
                        val desc=stringResource(R.string.cell,faceName(face),r+1,c+1,name)
                        Box(Modifier.weight(1f).aspectRatio(1f).heightIn(min=64.dp)
                            .background(color?.let{StickerColors[it.ordinal]} ?: MaterialTheme.colorScheme.surfaceVariant,RoundedCornerShape(4.dp))
                            .border(if(cell==i)4.dp else 1.dp,if(cell==i)Deep else Ink,RoundedCornerShape(4.dp))
                            .clickable(enabled=i!=4 && !state.busy) { cell=i }
                            .semantics { contentDescription=desc; selected=cell==i },contentAlignment=Alignment.Center) {
                            if(i==4)Text(face.name,color=Ink)
                            if(ch=='?')Text("?",color=Ink)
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
                SecondaryAction(stringResource(R.string.rotate),!state.busy){rotateDialog=true}
                PrimaryAction(stringResource(R.string.done),!state.busy,onClose)
            }
        }
    }
    if(rotateDialog)AlertDialog(onDismissRequest={rotateDialog=false},text={Text(stringResource(R.string.rotate_warning))},
        confirmButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick={vm.rotate(face);rotateDialog=false}){Text(stringResource(R.string.rotate))}},
        dismissButton={TextButton(colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary), onClick={rotateDialog=false}){Text(stringResource(R.string.cancel))}})
}
