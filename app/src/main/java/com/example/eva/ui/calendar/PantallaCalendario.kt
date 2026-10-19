package com.example.eva.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eva.data.Entity.RegistroDiarioEntidad

import com.example.eva.viewmodel.RegistroDiarioViewModel
import java.util.Calendar



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCalendario(
    viewModel: RegistroDiarioViewModel,
    onVolver: () -> Unit
) {
    val registros by viewModel.listaRegistros.collectAsState()

    val mapaRegistros = remember(registros) {
        registros.associateBy { it.fecha }
    }
    var registroSeleccionado by remember { mutableStateOf<RegistroDiarioEntidad?>(null) }
    var fechaSinRegistroSeleccionada by remember { mutableStateOf<String?>(null) }


    val calendario = Calendar.getInstance()
    val anio = calendario.get(Calendar.YEAR)
    val mes = calendario.get(Calendar.MONTH)

    calendario.set(anio, mes, 1)
    val primerDiaSemana = calendario.get(Calendar.DAY_OF_WEEK) - 1
    val diasEnMes = calendario.getActualMaximum(Calendar.DAY_OF_MONTH)

    val listaDias = remember(anio, mes) {
        val lista = mutableListOf<String?>()
        repeat(primerDiaSemana) { lista.add(null) }
        for (dia in 1..diasEnMes) {
            lista.add(String.format("%04d-%02d-%02d", anio, mes + 1, dia))
        }
        lista
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendario del ciclo")},
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ){ paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Observaciones del mes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                ColorCalendario(color = MaterialTheme.colorScheme.primaryContainer, texto = "Helecho/Fértil")
                ColorCalendario(color = MaterialTheme.colorScheme.tertiaryContainer, texto = "Transición")
                ColorCalendario(color = MaterialTheme.colorScheme.secondaryContainer, texto = "Puntos/No fértil")
            }

            Spacer(modifier = Modifier.height(16.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb").forEach { dia ->
                    Text(
                        text = dia,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))


            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listaDias) { fechaStr ->
                    if (fechaStr == null) {
                        Box(modifier = Modifier.size(42.dp))
                    } else {
                        val registroDia = mapaRegistros[fechaStr]
                        val numeroDia = fechaStr.takeLast(2).toInt()

                        // Asignamos color según el patrón registrado (RF-15)
                        val colorFondo = when (registroDia?.patronCristalizacion) {
                            "Sin helechos visibles" -> MaterialTheme.colorScheme.primaryContainer
                            "Patrón de helechos" -> MaterialTheme.colorScheme.tertiaryContainer
                            "Patrón de helechos marcado" -> MaterialTheme.colorScheme.secondaryContainer
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(colorFondo)
                                .clickable {
                                    if (registroDia != null) {
                                        registroSeleccionado = registroDia
                                    } else {
                                        fechaSinRegistroSeleccionada = fechaStr
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = numeroDia.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (registroDia != null) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }


    if (registroSeleccionado != null) {
        val reg = registroSeleccionado!!
        val cantidadFotos = if (reg.rutasFotos.isBlank()) 0 else reg.rutasFotos.split(",").filter { it.isNotBlank() }.size

        AlertDialog(
            onDismissRequest = { registroSeleccionado = null },
            title = { Text("Detalle del ${reg.fecha}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Patrón: ${reg.patronCristalizacion}", fontWeight = FontWeight.SemiBold)
                    Text("• Dolor menstrual: ${if (reg.dolorMenstrual) "Sí" else "No"}")
                    Text("• Sensibilidad: ${if (reg.sensibilidad) "Sí" else "No"}")
                    Text("• Dolor abdominal: ${if (reg.dolorAbdominal) "Sí" else "No"}")
                    Text("• Flujo: ${reg.tipoFlujo}")
                    Text("• Estado emocional: ${reg.emocion}")
                    Text("• Clima: ${reg.clima}")
                    Text("• Temperatura: ${reg.temperatura} °C")
                    Text("• Nivel de ansiedad: ${reg.nivelAnsiedad}/10")
                    Text("• Fotos registradas: $cantidadFotos muestra(s)", fontWeight = FontWeight.Medium)
                    if (reg.notasLibres.isNotBlank()) {
                        Text("• Notas: ${reg.notasLibres}")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { registroSeleccionado = null }) {
                    Text("Cerrar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewModel.eliminarRegistro(reg.fecha)
                        registroSeleccionado = null
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar")
                }
            }
        )
    }


    if (fechaSinRegistroSeleccionada != null) {
        AlertDialog(
            onDismissRequest = { fechaSinRegistroSeleccionada = null },
            title = { Text("Día $fechaSinRegistroSeleccionada") },
            text = { Text("No hay observaciones registradas en esta fecha.") },
            confirmButton = {
                Button(onClick = { fechaSinRegistroSeleccionada = null }) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@Composable
fun ColorCalendario(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = texto, style = MaterialTheme.typography.labelSmall)
    }
}

