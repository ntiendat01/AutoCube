package vn.autocube.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vn.autocube.R
import vn.autocube.cube.Face

val FaceNames = listOf(R.string.face_u, R.string.face_r, R.string.face_f, R.string.face_d, R.string.face_l, R.string.face_b)
internal val physicalNames = listOf(R.string.white, R.string.red, R.string.green, R.string.yellow, R.string.orange, R.string.blue)

@Composable
fun PrimaryAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp), enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 1.dp, disabledElevation = 0.dp),
        border = BorderStroke(1.dp, if (enabled) Mint else MaterialTheme.colorScheme.outlineVariant),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SecondaryAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SoftPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f)),
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun ColorLabel(label: String, color: Color, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(Modifier.size(12.dp), shape = RoundedCornerShape(4.dp), color = color, border = BorderStroke(1.dp, Ink.copy(alpha = .25f))) {}
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun Orientation() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ColorLabel(stringResource(R.string.orientation_top, stringResource(ColorNames[0])), StickerColors[0], Modifier.weight(1f))
        ColorLabel(stringResource(R.string.orientation_front, stringResource(ColorNames[2])), StickerColors[2], Modifier.weight(1f))
    }
}

@Composable
fun HelpDisclosure(text: String) {
    var open by remember { mutableStateOf(false) }
    TextButton(onClick = { open = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)) {
        Text(stringResource(R.string.help), style = MaterialTheme.typography.bodyMedium)
    }
    if (open) AlertDialog(onDismissRequest = { open = false }, text = { Text(text) },
        confirmButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.close)) } })
}

@Composable fun faceName(face: Face) = stringResource(FaceNames[face.ordinal])
