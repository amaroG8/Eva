package com.example.eva.ui.diary

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.eva.data.Entity.RegistroDiarioEntidad

import com.example.eva.viewmodel.RegistroDiarioViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBitacora(
    viewModel: RegistroDiarioViewModel,
    onRegistroGuardado: () -> Unit
) {
    val contexto = LocalContext.current
    val formatoFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val fechaActual = formatoFecha.format(Date())


    var fechaSeleccionada by remember { mutableStateOf(fechaActual) }
    var patronSeleccionado by remember { mutableStateOf("Puntos/No fértil") }
    var dolorMenstrual by remember { mutableStateOf(false) }
    var sensibilidad by remember { mutableStateOf(false) }
    var dolorAbdominal by remember { mutableStateOf(false) }
    var tipoFlujo by remember { mutableStateOf("Normal") }
    var emocion by remember { mutableStateOf("Tranquila") }
    var temperatura by remember { mutableStateOf(36.5f) }
    var nivelAnsiedad by remember { mutableStateOf(3f) }
    var clima by remember { mutableStateOf("Templado") }
    var notasLibres by remember { mutableStateOf("") }


    val calendario = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        contexto,
        { _, anio, mes, dia ->
            val calSeleccionado = Calendar.getInstance().apply {
                set(anio, mes, dia)
            }
            val fechaFormateada = formatoFecha.format(calSeleccionado.time)


            if (calSeleccionado.time.after(Date())) {

            } else {
                fechaSeleccionada = fechaFormateada
            }
        },
        calendario.get(Calendar.YEAR),
        calendario.get(Calendar.MONTH),
        calendario.get(Calendar.DAY_OF_MONTH)
    ).apply {

        datePicker.maxDate = System.currentTimeMillis()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bitácora Diaria - EVA") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedCard(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = "Calendario")
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Fecha del Registro", style = MaterialTheme.typography.labelMedium)
                        Text(fechaSeleccionada, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }


            Text("Patrón de Cristalización (Saliva)", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Puntos/No fértil", "Transición", "Helecho/Fértil").forEach { patron ->
                    FilterChip(
                        selected = patronSeleccionado == patron,
                        onClick = { patronSeleccionado = patron },
                        label = { Text(patron, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }


            Text("Síntomas", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = dolorMenstrual,
                    onClick = { dolorMenstrual = !dolorMenstrual },
                    label = { Text("Dolor menstrual") }
                )
                FilterChip(
                    selected = sensibilidad,
                    onClick = { sensibilidad = !sensibilidad },
                    label = { Text("Sensibilidad") }
                )
                FilterChip(
                    selected = dolorAbdominal,
                    onClick = { dolorAbdominal = !dolorAbdominal },
                    label = { Text("Dolor abdominal") }
                )
            }


            Text("Nivel de Ansiedad: ${nivelAnsiedad.toInt()}/10", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = nivelAnsiedad,
                onValueChange = { nivelAnsiedad = it },
                valueRange = 1f..10f,
                steps = 8
            )

            OutlinedTextField(
                value = temperatura.toString(),
                onValueChange = { temperatura = it.toFloatOrNull() ?: 36.5f },
                label = { Text("Temperatura corporal (°C)") },
                modifier = Modifier.fillMaxWidth()
            )


            OutlinedTextField(
                value = notasLibres,
                onValueChange = { notasLibres = it },
                label = { Text("Notas libres opcionales") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))


            Button(
                onClick = {
                    val nuevoRegistro = RegistroDiarioEntidad(
                        fecha = fechaSeleccionada,
                        patronCristalizacion = patronSeleccionado,
                        dolorMenstrual = dolorMenstrual,
                        sensibilidad = sensibilidad,
                        dolorAbdominal = dolorAbdominal,
                        tipoFlujo = tipoFlujo,
                        emocion = emocion,
                        temperatura = temperatura,
                        nivelAnsiedad = nivelAnsiedad.toInt(),
                        clima = clima,
                        notasLibres = notasLibres,
                        rutasFotos = "" // Aquí se enlazará la galería
                    )
                    viewModel.guardarRegistro(nuevoRegistro)
                    onRegistroGuardado()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Registro Diario")
            }
        }
    }
}