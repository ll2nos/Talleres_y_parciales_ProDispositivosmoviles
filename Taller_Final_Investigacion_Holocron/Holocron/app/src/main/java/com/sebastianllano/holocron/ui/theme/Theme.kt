package com.sebastianllano.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AzulSable = Color(0xFF4DA8FF)
val Espacio = Color(0xFF0B0B10)
val PanelOscuro = Color(0xFF1A1A22)
val PanelElevado = Color(0xFF24242E)
val TextoClaro = Color(0xFFE8E8EE)
val RojoSith = Color(0xFFFF6B6B)

private val HolocronColors = darkColorScheme(
    primary = AzulSable,
    onPrimary = Color(0xFF06121F),
    secondary = AzulSable,
    onSecondary = Color(0xFF06121F),
    background = Espacio,
    onBackground = TextoClaro,
    surface = Espacio,
    onSurface = TextoClaro,
    surfaceVariant = PanelOscuro,
    onSurfaceVariant = TextoClaro,
    surfaceContainer = PanelOscuro,
    surfaceContainerHigh = PanelElevado,
    surfaceContainerHighest = PanelElevado,
    error = RojoSith
)

@Composable
fun HolocronTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = HolocronColors, content = content)
}
