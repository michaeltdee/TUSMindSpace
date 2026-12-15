package ie.tus.mindspace.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Light colour scheme: only the colours Material 3 needs; anything not set uses the default.
private val LightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = OffWhite,
    primaryContainer = PaleGreen,
    onPrimaryContainer = DeepGreen,
    secondaryContainer = PaleGreen,
    onSecondaryContainer = DeepGreen,
    background = OffWhite,
    onBackground = DeepGreen,
    surface = OffWhite,
    onSurface = DeepGreen,
    surfaceContainer = OffWhite // the bottom bar; otherwise Material uses a lilac default
)

// Dark colour scheme: the same idea with darker backgrounds and lighter text.
private val DarkColors = darkColorScheme(
    primary = SoftGreen,
    onPrimary = NightGreen,
    primaryContainer = DeepGreen,
    onPrimaryContainer = PaleGreen,
    secondaryContainer = DeepGreen,
    onSecondaryContainer = PaleGreen,
    background = NightGreen,
    onBackground = PaleGreen,
    surface = NightGreen,
    onSurface = PaleGreen,
    surfaceContainer = NightGreen
)

// Wraps every screen so it uses our colours. Picks dark or light from the phone's setting.
// Dynamic colour (colours taken from the user's wallpaper) is not used, so the app always looks the same.
@Composable
fun TusMindSpaceTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
