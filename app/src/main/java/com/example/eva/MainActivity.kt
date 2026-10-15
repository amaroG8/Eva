package com.example.eva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eva.ui.auth.PantallaLogin
import com.example.eva.ui.calendar.PantallaCalendario
import com.example.eva.ui.diary.PantallaBitacora
import com.example.eva.ui.gallery.PantallaGaleria
import com.example.eva.ui.stats.PantallaEstadisticas

import com.example.eva.ui.theme.EvaTheme
import com.example.eva.viewmodel.LoginViewModel
import com.example.eva.viewmodel.RegistroDiarioViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            EvaTheme {
                AplicacionEVA()
            }
        }
    }
}

@Composable
fun AplicacionEVA() {
    val registroViewModel: RegistroDiarioViewModel = viewModel()

    var pantallaActual by remember {
        mutableStateOf("inicio")
    }

    when (pantallaActual) {

        "inicio" -> {
            PantallaInicio(
                onComenzar = {
                    pantallaActual = "principal"
                }
            )
        }

        "principal" -> {
            PantallaPrincipal(
                onRegistrar = {
                    pantallaActual = "registro"
                },
                onCalendario = {
                    pantallaActual = "calendario"
                },
                onEstadisticas = {
                    pantallaActual = "estadisticas"
                },
                onGaleria = {
                    pantallaActual = "galeria"
                }
            )
        }

        "registro" -> {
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
    }
}

@Composable
fun PantallaInicio(
    onComenzar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "EVA",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Tu ciclo, tu registro"
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onComenzar
        ) {
            Text("Comenzar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                // Información sobre EVA
            }
        ) {
            Text("¿Qué es EVA?")
        }
    }
}

@Composable
fun PantallaPrincipal(
    onRegistrar: () -> Unit,
    onCalendario: () -> Unit,
    onEstadisticas: () -> Unit,
    onGaleria: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "EVA",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Día del ciclo"
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRegistrar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar observación")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onCalendario,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calendario")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onEstadisticas,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Gráficos y Comparación")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onGaleria,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fotografías de Muestras")
        }

        OutlinedButton(
            onClick = {
                // Educación
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Educación")
        }


    }
}