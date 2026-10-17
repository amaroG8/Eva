package com.example.eva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.data.local.BaseDeDatosEva
import com.example.eva.ui.auth.PantallaLogin
import com.example.eva.ui.calendar.PantallaCalendario
import com.example.eva.ui.diary.PantallaBitacora
import com.example.eva.ui.gallery.PantallaGaleria
import com.example.eva.ui.home.HudPrincipal

import com.example.eva.ui.home.PantallaQueEsEva
import com.example.eva.ui.stats.PantallaEstadisticas
import com.example.eva.ui.theme.EVATheme
import com.example.eva.ui.theme.FucsiaMy
import com.example.eva.ui.theme.MoradoCiclo


import com.example.eva.viewmodel.LoginViewModel
import com.example.eva.viewmodel.RegistroDiarioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EVATheme {
                AplicacionEVA()
            }
        }
    }
}

@Composable
fun AplicacionEVA() {
    val registroViewModel: RegistroDiarioViewModel = viewModel()

    var pantallaActual by remember { mutableStateOf("principal") }

    AnimatedContent(
        targetState = pantallaActual,
        transitionSpec = {
            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
        },
        label = "NavegacionAnimada"
    ) { pantalla ->
        when (pantalla) {
            "principal" -> {
                HudPrincipal(
                    viewModel = registroViewModel,
                    onIrARegistro = { pantallaActual = "registro" },
                    onIrACalendario = { pantallaActual = "calendario" },
                    onIrAEstadisticas = { pantallaActual = "estadisticas" },
                    onIrAGaleria = { pantallaActual = "galeria" },
                    onIrAQueEsEva = { pantallaActual = "que_es_eva" }
                )
            }
            "registro" -> {
                PantallaBitacora(
                    viewModel = registroViewModel,
                    onRegistroGuardado = { pantallaActual = "principal" }
                )
            }
            "calendario" -> {
                PantallaCalendario(
                    viewModel = registroViewModel,
                    onVolver = { pantallaActual = "principal" }
                )
            }
            "estadisticas" -> {
                PantallaEstadisticas(
                    viewModel = registroViewModel,
                    onVolver = { pantallaActual = "principal" }
                )
            }
            "galeria" -> {
                PantallaGaleria(
                    viewModel = registroViewModel,
                    onVolver = { pantallaActual = "principal" }
                )
            }
            "que_es_eva" -> {
                PantallaQueEsEva (
                    onVolver = { pantallaActual = "principal" }
                )
            }
        }
    }
}