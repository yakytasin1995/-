package com.garagepro.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Amber = Color(0xFFFFB300)
private val AmberDark = Color(0xFFFFC949)
private val BgDark = Color(0xFF131417)
private val SurfaceDark = Color(0xFF1E2024)
private val RedAlert = Color(0xFFEF5350)

private val DarkColors = darkColorScheme(
    primary = Amber,
    secondary = AmberDark,
    background = BgDark,
    surface = SurfaceDark,
    error = RedAlert
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFE65100),
    secondary = Amber
)

@Composable
fun GarageProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
