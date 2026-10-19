package com.example.eva.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val EsquemaColoresMyCiclo = lightColorScheme(
    primary = MoradoCiclo,
    onPrimary = Color.White,
    primaryContainer = TarjetaLila,
    onPrimaryContainer = MoradoCiclo,
    secondary = FucsiaMy,
    onSecondary = Color.White,
    secondaryContainer = TarjetaRosa,
    onSecondaryContainer = MoradoCiclo,
    background = FondoLavanda,
    surface = Color.White,
    onBackground = MoradoCiclo,
    onSurface = MoradoCiclo
)

@Composable
fun EVATheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsquemaColoresMyCiclo,
        typography = Typography,
        content = content
    )
}