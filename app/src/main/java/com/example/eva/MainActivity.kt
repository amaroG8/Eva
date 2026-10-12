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
import com.example.eva.ui.diary.PantallaBitacora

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
    val loginViewModel: LoginViewModel = viewModel()

    var pantallaActual by remember { mutableStateOf("login") }

    when (pantallaActual) {
        "login" -> {
            PantallaLogin(
                viewModel = loginViewModel,
                onLoginExitoso = {
                    pantallaActual = "inicio"
                }
            )
        }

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
                // Mas adelante mostraremos informacion sobre EVA
            }
        ) {
            Text("¿Qué es EVA?")
        }
    }
}

@Composable
fun PantallaPrincipal(
    onRegistrar: () -> Unit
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
            text = "Día 1 del ciclo"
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
            onClick = {
                // Mas adelante abriremos el calendario
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calendario")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                // Mas adelante abriremos la seccion educativa
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Educación")
        }
    }
}

@Composable
fun PantallaRegistro(
    onVolver: () -> Unit,
    onGuardar: () -> Unit
) {

    var patronSeleccionado by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Registrar observación",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Patrón observado"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                patronSeleccionado = "Puntos / No fértil"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Puntos / No fértil")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                patronSeleccionado = "Transición"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Transición")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                patronSeleccionado = "Helecho / Fértil"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Helecho / Fértil")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (patronSeleccionado.isNotEmpty()) {

            Text(
                text = "Seleccionado: $patronSeleccionado"
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onGuardar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }

}