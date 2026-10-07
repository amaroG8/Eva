package com.example.eva.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Dorado,
    secondary = DoradoClaro,
    tertiary = DoradoOscuro,

    background = FondoCrema,
    surface = Blanco,

    onPrimary = Blanco,
    onSecondary = TextoPrincipal,
    onTertiary = Blanco,

    onBackground = TextoPrincipal,
    onSurface = TextoPrincipal
)

private val DarkColorScheme = darkColorScheme(
    primary = DoradoClaro,
    secondary = Dorado,
    tertiary = DoradoOscuro,

    background = TextoPrincipal,
    surface = ColorOscuro,

    onPrimary = TextoPrincipal,
    onSecondary = Blanco,
    onTertiary = Blanco,

    onBackground = Blanco,
    onSurface = Blanco
)

@Composable
fun EvaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}