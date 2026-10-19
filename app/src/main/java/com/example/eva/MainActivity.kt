
package com.example.eva

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eva.ui.auth.PantallaLogin
import com.example.eva.ui.auth.PantallaRegistro
import com.example.eva.ui.calendar.PantallaCalendario
import com.example.eva.ui.diary.PantallaBitacora
import com.example.eva.ui.diary.PantallaCiclo
import com.example.eva.ui.gallery.PantallaGaleria
import com.example.eva.ui.home.HudPrincipal
import com.example.eva.ui.home.PantallaInstrucciones
import com.example.eva.ui.stats.PantallaEstadisticas
import com.example.eva.ui.theme.EVATheme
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

    val context = LocalContext.current

    val preferencias = remember {
        context.getSharedPreferences(
            "eva_sesion",
            Context.MODE_PRIVATE
        )
    }

    val loginViewModel: LoginViewModel = viewModel()
    val registroViewModel: RegistroDiarioViewModel = viewModel()

    var sesionIniciada by remember {
        mutableStateOf(
            preferencias.getBoolean("sesion_iniciada", false)
        )
    }

    val correoGuardado = remember {
        preferencias.getString("correo_usuario", null)
    }

    LaunchedEffect(correoGuardado) {
        loginViewModel.restaurarSesion(correoGuardado)
        registroViewModel.establecerUsuario(correoGuardado)
    }

    var pantallaActual by remember {
        mutableStateOf(
            if (sesionIniciada && !correoGuardado.isNullOrBlank()) {
                "principal"
            } else {
                "login"
            }
        )
    }

    fun guardarSesion() {

        val correo = loginViewModel.correoUsuarioActual

        if (correo.isNullOrBlank()) {
            pantallaActual = "login"
            return
        }

        preferencias.edit()
            .putBoolean("sesion_iniciada", true)
            .putString("correo_usuario", correo)
            .apply()

        registroViewModel.establecerUsuario(correo)

        sesionIniciada = true
        pantallaActual = "principal"
    }

    AnimatedContent(
        targetState = pantallaActual,
        transitionSpec = {
            fadeIn(
                animationSpec = tween(250)
            ) togetherWith fadeOut(
                animationSpec = tween(250)
            )
        },
        label = "NavegacionEVA"
    ) { pantalla ->

        when (pantalla) {

            "login" -> {
                PantallaLogin(
                    viewModel = loginViewModel,
                    onLoginExitoso = {
                        guardarSesion()
                    },
                    onIrARegistro = {
                        loginViewModel.limpiarMensajes()
                        pantallaActual = "registro"
                    }
                )
            }

            "registro" -> {
                PantallaRegistro(
                    viewModel = loginViewModel,
                    onRegistroExitoso = {
                        guardarSesion()
                    },
                    onVolverLogin = {
                        loginViewModel.limpiarMensajes()
                        pantallaActual = "login"
                    }
                )
            }

            "principal" -> {
                HudPrincipal(
                    viewModel = registroViewModel,
                    onIrARegistro = {
                        pantallaActual = "registro_diario"
                    },
                    onIrACalendario = {
                        pantallaActual = "calendario"
                    },
                    onIrAEstadisticas = {
                        pantallaActual = "estadisticas"
                    },
                    onIrAGaleria = {
                        pantallaActual = "galeria"
                    },
                    onIrAQueEsEva = {
                        pantallaActual = "instrucciones"
                    },
                    onIrACiclo = {
                        pantallaActual = "ciclo"
                    }
                )
            }

            "ciclo" -> {
                PantallaCiclo(
                    viewModel = registroViewModel,
                    onVolver = {
                        pantallaActual = "principal"
                    }
                )
            }

            "registro_diario" -> {
                PantallaBitacora(
                    viewModel = registroViewModel,
                    onRegistroGuardado = {
                        pantallaActual = "principal"
                    }
                )
            }

            "calendario" -> {
                PantallaCalendario(
                    viewModel = registroViewModel,
                    onVolver = {
                        pantallaActual = "principal"
                    }
                )
            }

            "estadisticas" -> {
                PantallaEstadisticas(
                    viewModel = registroViewModel,
                    onVolver = {
                        pantallaActual = "principal"
                    }
                )
            }

            "galeria" -> {
                PantallaGaleria(
                    viewModel = registroViewModel,
                    onVolver = {
                        pantallaActual = "principal"
                    }
                )
            }

            "instrucciones" -> {
                PantallaInstrucciones(
                    onVolver = {
                        pantallaActual = "principal"
                    }
                )
            }
        }
    }
}