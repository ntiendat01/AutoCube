package vn.autocube.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import vn.autocube.R

val Mint = Color(0xFF80DED9)
val Ink = Color(0xFF143234)
val Deep = Color(0xFF006568)
private val Typeface = FontFamily(Font(R.font.be_vietnam_pro))
private val Light = lightColorScheme(primary = Mint, onPrimary = Color(0xFF083B3D),
    secondary = Deep, secondaryContainer = Color(0xFFDDF6F3), onSecondaryContainer = Ink, surfaceVariant = Color(0xFFE4F1F0), primaryContainer = Color(0xFFDDF6F3), onPrimaryContainer = Ink,
    background = Color(0xFFF4FAFA), surface = Color(0xFFF4FAFA), onSurface = Ink,
    surfaceContainer = Color(0xFFFFFFFF), outlineVariant = Color(0xFFD3E5E5), onBackground = Ink, onSurfaceVariant = Color(0xFF4C6668), outline = Color(0xFF5D8183), error = Color(0xFFB42318))
private val Dark = darkColorScheme(primary = Mint, onPrimary = Color(0xFF083B3D),
    secondary = Mint, secondaryContainer = Color(0xFF164649), onSecondaryContainer = Color(0xFFC7F5F0), surfaceVariant = Color(0xFF254044), primaryContainer = Color(0xFF164649), onPrimaryContainer = Color(0xFFC7F5F0),
    background = Color(0xFF0D2023), surface = Color(0xFF0D2023), onSurface = Color(0xFFDDEEEE),
    surfaceContainer = Color(0xFF173034), outlineVariant = Color(0xFF355256), onBackground = Color(0xFFDDEEEE), onSurfaceVariant = Color(0xFFA8C2C4))
@Composable fun AutoCubeTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = Typography(
        displaySmall = TextStyle(fontFamily = Typeface, fontSize = 36.sp, lineHeight = 46.sp, fontWeight = FontWeight.Bold),
        headlineMedium = TextStyle(fontFamily = Typeface, fontSize = 24.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontFamily = Typeface),
        titleSmall = base.titleSmall.copy(fontFamily = Typeface),
        headlineSmall = base.headlineSmall.copy(fontFamily = Typeface),
        labelSmall = base.labelSmall.copy(fontFamily = Typeface),
        labelMedium = base.labelMedium.copy(fontFamily = Typeface),
        bodySmall = base.bodySmall.copy(fontFamily = Typeface),
        titleLarge = TextStyle(fontFamily = Typeface, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontFamily = Typeface, fontSize = 16.sp, lineHeight = 26.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = Typeface, fontSize = 14.sp, lineHeight = 20.sp),
        labelLarge = base.labelLarge.copy(fontFamily = Typeface, fontSize = 16.sp)
    ), content = content)
}
internal val physicalColors = listOf(Color(0xFFF4F4F0), Color(0xFFC62828), Color(0xFF138A46),
    Color(0xFFFFD500), Color(0xFFF57C00), Color(0xFF1565C0))
