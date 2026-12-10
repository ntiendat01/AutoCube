package vn.autocube.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.Face

val FaceNames = listOf(R.string.face_u,R.string.face_r,R.string.face_f,R.string.face_d,R.string.face_l,R.string.face_b)
val ColorNames = listOf(R.string.white,R.string.red,R.string.green,R.string.yellow,R.string.orange,R.string.blue)
@Composable fun PrimaryAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp), enabled=enabled,
        shape=RoundedCornerShape(16.dp), border=BorderStroke(1.dp,MaterialTheme.colorScheme.secondary),
        contentPadding=PaddingValues(16.dp)) { Text(label) }
}
@Composable fun SecondaryAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick,enabled=enabled,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),
        colors=ButtonDefaults.textButtonColors(contentColor=MaterialTheme.colorScheme.secondary)) { Text(label) }
}
@Composable fun Orientation() { Text(stringResource(R.string.orientation),style=MaterialTheme.typography.bodyMedium) }
@Composable fun faceName(face: Face) = stringResource(FaceNames[face.ordinal])
