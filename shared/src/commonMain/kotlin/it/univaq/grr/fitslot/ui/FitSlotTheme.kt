package it.univaq.grr.fitslot.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val coloriFitSlot = lightColorScheme(
    primary = Color(0xFF306A75),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2E5E5),
    onPrimaryContainer = Color(0xFF214F58),
    secondary = Color(0xFF4B6265),
    secondaryContainer = Color(0xFFD2E5E5),
    onSecondaryContainer = Color(0xFF214F58),
    tertiary = Color(0xFF4B6265),
    background = Color(0xFFDEE8E6),
    onBackground = Color(0xFF4B6265),
    surface = Color(0xFFE9EFEB),
    onSurface = Color(0xFF354D50),
    surfaceVariant = Color(0xFFDEE8E6),
    onSurfaceVariant = Color(0xFF4B6265),
    surfaceContainerLow = Color(0xFFF0F4F1),
    surfaceContainer = Color(0xFFE9EFEB),
    surfaceContainerHigh = Color(0xFFE1EBE7),
    outline = Color(0xFF60797A),
    outlineVariant = Color(0xFFAABFBA),
)

@Composable
fun FitSlotTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = coloriFitSlot, content = content)
}
