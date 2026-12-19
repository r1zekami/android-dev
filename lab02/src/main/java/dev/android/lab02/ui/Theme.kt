package dev.android.lab02.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Palette = lightColorScheme(
    primary = Color(0xFF245C50), onPrimary = Color.White,
    secondary = Color(0xFF725C3E), background = Color(0xFFF5F5EF),
    surface = Color(0xFFFFFEF8), surfaceVariant = Color(0xFFE7ECE5),
    onBackground = Color(0xFF202C27), onSurface = Color(0xFF202C27)
)
@Composable
fun LabTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = Palette, content = content) }
