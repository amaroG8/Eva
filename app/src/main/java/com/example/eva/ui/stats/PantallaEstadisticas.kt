package com.example.eva.ui.stats

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.network.RetrofitClient
import com.example.eva.network.dto.AporteRequestDto
import com.example.eva.viewmodel.RegistroDiarioViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEstadisticas(
    viewModel: RegistroDiarioViewModel,
    onVolver: () -> Unit
) {
    val registros by viewModel.listaRegistros.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val registrosPorMes = remember(registros) {
        registros.groupBy { it.fecha.take(7) } // Toma "2026-11" de "2026-11-23"
    }

    val mesesDisponibles = remember(registrosPorMes) {
        registrosPorMes.keys.sortedDescending()
    }

    var mesSeleccionado1 by remember(mesesDisponibles) {
        mutableStateOf(mesesDisponibles.firstOrNull() ?: "2026-11")
    }
    var mesSeleccionado2 by remember(mesesDisponibles) {
        mutableStateOf(mesesDisponibles.getOrNull(1) ?: mesesDisponibles.firstOrNull() ?: "2026-10")
    }


    var consentimientoAceptado by remember { mutableStateOf(false) }
    var enviandoEstadisticas by remember { mutableStateOf(false) }
    var mensajeEnvio by remember { mutableStateOf<String?>(null) }

    val listaMesActual = registrosPorMes[mesSeleccionado1] ?: emptyList()
    val listaMesComparar = registrosPorMes[mesSeleccionado2] ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gráficos y Evolución") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (registros.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Aún no hay registros guardados para generar gráficos. Registra al menos un día en la bitácora.",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Text(
                    text = "Distribución de Patrones ($mesSeleccionado1)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val total = listaMesActual.size.coerceAtLeast(1)
                        val cantHelecho = listaMesActual.count { it.patronCristalizacion == "Patrón de helechos marcados" }
                        val cantTransicion = listaMesActual.count { it.patronCristalizacion == "Patrón de helechos" }
                        val cantPuntos = listaMesActual.count { it.patronCristalizacion == "Sin helechos visibles" }

                        BarraGrafico(
                            etiqueta = "Patrón de helechos marcados ($cantHelecho días)",
                            proporcion = cantHelecho.toFloat() / total,
                            color = MaterialTheme.colorScheme.primary
                        )
                        BarraGrafico(
                            etiqueta = "Patrón de helechos ($cantTransicion días)",
                            proporcion = cantTransicion.toFloat() / total,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        BarraGrafico(
                            etiqueta = "Sin helechos visibles ($cantPuntos días)",
                            proporcion = cantPuntos.toFloat() / total,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Text(
                    text = "Frecuencia de Síntomas ($mesSeleccionado1)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val total = listaMesActual.size.coerceAtLeast(1)
                        val diasDolorMenstrual = listaMesActual.count { it.dolorMenstrual }
                        val diasSensibilidad = listaMesActual.count { it.sensibilidad }
                        val diasDolorAbdominal = listaMesActual.count { it.dolorAbdominal }
                        val promedioAnsiedad = if (listaMesActual.isNotEmpty()) {
                            listaMesActual.map { it.nivelAnsiedad }.average()
                        } else 0.0

                        BarraGrafico(
                            etiqueta = "Dolor menstrual ($diasDolorMenstrual días)",
                            proporcion = diasDolorMenstrual.toFloat() / total,
                            color = MaterialTheme.colorScheme.error
                        )
                        BarraGrafico(
                            etiqueta = "Sensibilidad ($diasSensibilidad días)",
                            proporcion = diasSensibilidad.toFloat() / total,
                            color = MaterialTheme.colorScheme.primary
                        )
                        BarraGrafico(
                            etiqueta = "Dolor abdominal ($diasDolorAbdominal días)",
                            proporcion = diasDolorAbdominal.toFloat() / total,
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "Promedio de Ansiedad del mes: ${String.format("%.1f", promedioAnsiedad)} / 10",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "Comparación entre Meses (Sin predicción)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (mesesDisponibles.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        mesesDisponibles.forEach { mes ->
                            FilterChip(
                                selected = mesSeleccionado2 == mes,
                                onClick = { mesSeleccionado2 = mes },
                                label = { Text("Comparar con $mes") }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TarjetaResumenMes(
                        tituloMes = mesSeleccionado1,
                        registrosMes = listaMesActual,
                        modifier = Modifier.weight(1f)
                    )
                    TarjetaResumenMes(
                        tituloMes = mesSeleccionado2,
                        registrosMes = listaMesComparar,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Aporte Estadístico Anónimo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Tus registros diarios y datos personales permanecen privados en tu dispositivo. Puedes compartir voluntariamente solo el conteo agregado de patrones observados para investigación educativa.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = consentimientoAceptado,
                                onCheckedChange = { consentimientoAceptado = it }
                            )
                            Text(
                                text = "Acepto compartir de forma anónima el recuento de mis patrones.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    enviandoEstadisticas = true
                                    mensajeEnvio = null
                                    try {
                                        val totalSin = registros.count { it.patronCristalizacion == "Sin helechos visibles" }.coerceAtMost(100)
                                        val totalHelechos = registros.count { it.patronCristalizacion == "Patrón de helechos" }.coerceAtMost(100)
                                        val totalMarcados = registros.count { it.patronCristalizacion == "Patrón de helechos marcados" }.coerceAtMost(100)

                                        val respuesta = RetrofitClient.estadisticasApi.enviarAporteAnonimo(
                                            AporteRequestDto(
                                                sinHelechos = totalSin,
                                                helechos = totalHelechos,
                                                helechosMarcados = totalMarcados
                                            )
                                        )
                                        mensajeEnvio = if (respuesta.isSuccessful) {
                                            "¡Gracias! Conteo anónimo enviado correctamente."
                                        } else {
                                            "No se pudo enviar el aporte (código ${respuesta.code()})."
                                        }
                                    } catch (e: Exception) {
                                        mensajeEnvio = "Error de conexión con el servidor de estadísticas."
                                    } finally {
                                        enviandoEstadisticas = false
                                    }
                                }
                            },
                            enabled = consentimientoAceptado && !enviandoEstadisticas,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (enviandoEstadisticas) "Enviando..." else "Compartir conteo anónimo")
                        }

                        mensajeEnvio?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (msg.startsWith("¡Gracias!")) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BarraGrafico(
    etiqueta: String,
    proporcion: Float,
    color: Color
) {
    val progresoAnimado by animateFloatAsState(
        targetValue = proporcion.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "progreso_barra"
    )

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = etiqueta, style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(
            progress = { progresoAnimado },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun TarjetaResumenMes(
    tituloMes: String,
    registrosMes: List<RegistroDiarioEntidad>,
    modifier: Modifier = Modifier
) {
    val tempPromedio = if (registrosMes.isNotEmpty()) {
        registrosMes.map { it.temperatura }.average()
    } else 0.0

    val ansiedadPromedio = if (registrosMes.isNotEmpty()) {
        registrosMes.map { it.nivelAnsiedad }.average()
    } else 0.0

    OutlinedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Mes: $tituloMes",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            Text("• Días registrados: ${registrosMes.size}", style = MaterialTheme.typography.bodySmall)
            Text(
                "• Días con helechos marcados: ${registrosMes.count { it.patronCristalizacion == "Patrón de helechos marcados" }}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "• Días con patrón de helechos: ${registrosMes.count { it.patronCristalizacion == "Patrón de helechos" }}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "• Días sin helechos visibles: ${registrosMes.count { it.patronCristalizacion == "Sin helechos visibles" }}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "• Temp. media: ${String.format("%.1f", tempPromedio)} °C",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "• Ansiedad media: ${String.format("%.1f", ansiedadPromedio)}/10",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}