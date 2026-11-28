package org.umn.projekutssemester5.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PawCareCoral,
    onPrimary = Color.White,
    primaryContainer = PawCareCoralLight,
    onPrimaryContainer = PawCareCoralDark,
    secondary = PawCareCoral,
    onSecondary = Color.White,
    background = PawCareBackground,
    onBackground = PawCareTextPrimary,
    surface = PawCareSurface,
    onSurface = PawCareTextPrimary,
    surfaceVariant = PawCareBackground,
    onSurfaceVariant = PawCareTextSecondary,
    outline = PawCareBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = PawCareCoral,
    onPrimary = Color.White,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun ProjekUTSSemester5Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent PawCare branding by default
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
