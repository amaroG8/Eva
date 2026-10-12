
package com.example.eva

import android.app.DatePickerDialog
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.eva.ui.theme.EvaTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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
                onEducacion = {
                    pantallaActual = "educacion"
                }
            )
        }

        "registro" -> {
            PantallaRegistro(
                onVolver = {
                    pantallaActual = "principal"
                },
                onGuardar = {
                    pantallaActual = "principal"
                }
            )
        }

        "calendario" -> {
            PantallaCalendario(
                onVolver = {
                    pantallaActual = "principal"
                }
            )
        }

        "educacion" -> {
            PantallaEducacion(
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

        Text(text = "Tu ciclo, tu registro")

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onComenzar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Comenzar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "EVA te ayuda a registrar tus observaciones " +
                    "y organizar tus fechas."
        )
    }
}

@Composable
fun PantallaPrincipal(
    onRegistrar: () -> Unit,
    onCalendario: () -> Unit,
    onEducacion: () -> Unit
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

        Text(text = "Tu ciclo, tu registro")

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
            onClick = onEducacion,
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
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Registrar observación",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Patrón observado")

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
            Text(text = "Seleccionado: $patronSeleccionado")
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

@Composable
fun PantallaCalendario(
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current

    var fechaSeleccionada by remember {
        mutableStateOf(
            SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            ).format(Calendar.getInstance().time)
        )
    }

    var nombreEvento by remember {
        mutableStateOf("")
    }

    var eventos by remember {
        mutableStateOf(listOf<String>())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Calendario EVA",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Fecha seleccionada: $fechaSeleccionada")

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val calendario = Calendar.getInstance()

                DatePickerDialog(
                    contexto,
                    { _, anio, mes, dia ->
                        fechaSeleccionada = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dia,
                            mes + 1,
                            anio
                        )
                    },
                    calendario.get(Calendar.YEAR),
                    calendario.get(Calendar.MONTH),
                    calendario.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Seleccionar fecha")
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = nombreEvento,
            onValueChange = { nombreEvento = it },
            label = { Text("Nombre del evento") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (nombreEvento.isNotBlank()) {
                    eventos = eventos + "$fechaSeleccionada - $nombreEvento"
                    nombreEvento = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar evento")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Mis eventos",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (eventos.isEmpty()) {
            Text(text = "Todavía no tienes eventos registrados.")
        } else {
            eventos.forEach { evento ->
                Text(
                    text = "• $evento",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al inicio")
        }
    }
}

@Composable
fun PantallaEducacion(
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Educación",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "EVA permite registrar observaciones del ciclo " +
                    "y consultar información educativa."
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}

