package com.inouiw.carelink.ui.theme

// What it does: applies the colours, fonts and text sizes to everything inside it.

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Fixed brand palette: no dynamic colour, so the app looks the same on every phone.
private val CareLinkColors = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    primaryContainer = PurpleTint,
    onPrimaryContainer = PurpleDark,
    secondary = Magenta,
    onSecondary = Color.White,
    secondaryContainer = MagentaTint,
    onSecondaryContainer = MagentaInk,
    background = Ground,
    onBackground = Ink,
    surface = SurfaceWhite,
    onSurface = Ink,
    surfaceVariant = OfflineBg,
    onSurfaceVariant = Muted,
    outline = FieldBorder,
    outlineVariant = Border,
    error = Danger,
    onError = Color.White,
)

// Wraps the whole app. Everything inside uses our colours and text styles.
@Composable
fun CareLinkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CareLinkColors,
        typography = Typography,
        content = content
    )
}
