
package com.example.eva

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eva.data.local.PreferenciasEstadisticas
import com.example.eva.network.RetrofitClient
import com.example.eva.ui.theme.PantallaSplash
import com.example.eva.ui.admin.PantallaAdministrador
import com.example.eva.ui.auth.PantallaLogin
import com.example.eva.ui.auth.PantallaRegistro
import com.example.eva.ui.calendar.PantallaCalendario
import com.example.eva.ui.diary.PantallaBitacora
import com.example.eva.ui.diary.PantallaCiclo
import com.example.eva.ui.gallery.PantallaGaleria
import com.example.eva.ui.home.HudPrincipal
import com.example.eva.ui.home.PantallaInstrucciones
import com.example.eva.ui.privacy.PreferenciaEstadisticasDialog
import com.example.eva.ui.stats.PantallaEstadisticas
import com.example.eva.ui.theme.EVATheme
import com.example.eva.viewmodel.EducacionViewModel
import com.example.eva.viewmodel.LoginViewModel
import com.example.eva.viewmodel.RegistroDiarioViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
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

    // PRUEBA DE CONEXION CON AWS
    LaunchedEffect(Unit) {
        try {
            val respuesta = RetrofitClient.api.probarConexion()

            if (respuesta.isSuccessful) {
                val mensaje = respuesta.body()?.string()
                Log.d("EVA_API", "Conexion exitosa: $mensaje")
            } else {
                Log.e("EVA_API", "Error HTTP: ${respuesta.code()}")
            }

        } catch (e: Exception) {
            Log.e("EVA_API", "Error de conexion: ${e.message}", e)
        }
    }

    val preferencias = remember {
        context.getSharedPreferences(
            "eva_sesion",
            Context.MODE_PRIVATE
        )
    }

    val loginViewModel: LoginViewModel = viewModel()
    val registroViewModel: RegistroDiarioViewModel = viewModel()
    val educacionViewModel: EducacionViewModel = viewModel()

    // Preferencias de participación en estadísticas
    val preferenciasEstadisticas = remember(context) {
        PreferenciasEstadisticas(context)
    }

    // SPLASH INICIAL
    var pantallaActual by remember {
        mutableStateOf("splash")
    }

    LaunchedEffect(Unit) {

        // Mostrar splash durante 2 segundos
        delay(2000)

        // Comprobar sesion guardada
        val correo = preferencias.getString(
            "correo_usuario",
            null
        )

        val activa = preferencias.getBoolean(
            "sesion_iniciada",
            false
        )

        val restaurada =
            activa && loginViewModel.restaurarSesion(correo)

        if (restaurada) {
            registroViewModel.establecerUsuario(
                loginViewModel.correoUsuarioActual
            )
            pantallaActual = "principal"
        } else {
            preferencias.edit().clear().apply()
            loginViewModel.cerrarSesion()
            registroViewModel.establecerUsuario(null)
            pantallaActual = "login"
        }
    }
    // Preferencia guardada para la cuenta actual
    val correoPrivacidad = loginViewModel.correoUsuarioActual

    var decisionEstadisticas by remember(correoPrivacidad) {
        mutableStateOf<Boolean?>(
            correoPrivacidad?.let {
                preferenciasEstadisticas.obtenerDecision(it)
            }
        )
    }

    var mostrarPreferenciaEstadisticas by remember(correoPrivacidad) {
        mutableStateOf(false)
    }

// Mostrar aviso si el usuario no ha respondido
    LaunchedEffect(
        pantallaActual,
        correoPrivacidad,
        decisionEstadisticas
    ) {
        if (
            pantallaActual == "principal" &&
            correoPrivacidad != null &&
            decisionEstadisticas == null
        ) {
            mostrarPreferenciaEstadisticas = true
        }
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
        pantallaActual = "principal"
    }

    fun cerrarSesion() {

        preferencias.edit()
            .remove("sesion_iniciada")
            .remove("correo_usuario")
            .apply()

        loginViewModel.cerrarSesion()
        registroViewModel.establecerUsuario(null)
        pantallaActual = "login"
    }

    AnimatedContent(
        targetState = pantallaActual,
        transitionSpec = {
            val entrandoDesdePrincipal =
                initialState == "principal" && targetState !in listOf("login", "splash")
            val volviendoAPrincipal =
                targetState == "principal" && initialState !in listOf("login", "registro", "splash")

            when {
                entrandoDesdePrincipal -> {
                    (slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth / 3 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(320))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> -fullWidth / 4 },
                                animationSpec = tween(320, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(240)))
                }

                volviendoAPrincipal -> {
                    (slideInHorizontally(
                        initialOffsetX = { fullWidth -> -fullWidth / 4 },
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(320))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth / 3 },
                                animationSpec = tween(320, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(240)))
                }

                else -> {
                    (fadeIn(tween(380)) + scaleIn(initialScale = 0.97f, animationSpec = tween(380))) togetherWith
                            fadeOut(tween(300))
                }
            }
        },
        label = "NavegacionEVA"
    ) { pantalla ->

        when (pantalla) {

            "splash" -> PantallaSplash()

            "login" -> PantallaLogin(
                viewModel = loginViewModel,
                onLoginExitoso = {
                    guardarSesion()
                },
                onIrARegistro = {
                    loginViewModel.limpiarMensajes()
                    pantallaActual = "registro"
                }
            )

            "registro" -> PantallaRegistro(
                viewModel = loginViewModel,
                onRegistroExitoso = {
                    guardarSesion()
                },
                onVolverLogin = {
                    loginViewModel.limpiarMensajes()
                    pantallaActual = "login"
                }
            )

            "administrador" -> {
                if (loginViewModel.rolUsuarioActual == "ADMIN") {
                    PantallaAdministrador(
                        viewModel = educacionViewModel,
                        onVolver = {
                            pantallaActual = "principal"
                        },
                        onCerrarSesion = {
                            cerrarSesion()
                        }
                    )
                }
            }

            "principal" -> HudPrincipal(
                viewModel = registroViewModel,
                educacionViewModel = educacionViewModel,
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
                },
                esAdministrador =
                    loginViewModel.rolUsuarioActual == "ADMIN",
                onIrAAdministrarEducacion = {
                    pantallaActual = "administrador"
                },
                onAbrirPrivacidad = {
                    mostrarPreferenciaEstadisticas = true
                },
                onCerrarSesion = {
                    cerrarSesion()
                }
            )

            "ciclo" -> PantallaCiclo(
                viewModel = registroViewModel,
                onVolver = {
                    pantallaActual = "principal"
                }
            )

            "registro_diario" -> PantallaBitacora(
                viewModel = registroViewModel,
                onRegistroGuardado = {
                    pantallaActual = "principal"
                }
            )

            "calendario" -> PantallaCalendario(
                viewModel = registroViewModel,
                onVolver = {
                    pantallaActual = "principal"
                }
            )

            "estadisticas" -> PantallaEstadisticas(
                viewModel = registroViewModel,
                onVolver = {
                    pantallaActual = "principal"
                }
            )

            "galeria" -> PantallaGaleria(
                viewModel = registroViewModel,
                onVolver = {
                    pantallaActual = "principal"
                }
            )

            "instrucciones" -> PantallaInstrucciones(
                onVolver = {
                    pantallaActual = "principal"
                }
            )
        }
    }

    if (
        pantallaActual == "principal" &&
        mostrarPreferenciaEstadisticas &&
        correoPrivacidad != null
    ) {
        PreferenciaEstadisticasDialog(
            decisionActual = decisionEstadisticas,

            onGuardar = { participar ->
                preferenciasEstadisticas.guardarDecision(
                    correoPrivacidad,
                    participar
                )
                decisionEstadisticas = participar
                mostrarPreferenciaEstadisticas = false
            },

            onCerrar = {
                mostrarPreferenciaEstadisticas = false
            }
        )
    }
}