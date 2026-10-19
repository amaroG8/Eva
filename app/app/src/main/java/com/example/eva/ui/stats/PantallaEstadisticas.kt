package com.example.eva.ui.stats

import androidx.compose.foundation.background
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

import com.example.eva.viewmodel.RegistroDiarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEstadisticas(
    viewModel: RegistroDiarioViewModel,
    onVolver: () -> Unit
) {
    val registros by viewModel.listaRegistros.collectAsState()


    val registrosPorMes = remember(registros) {
        registros.groupBy { it.fecha.take(7) } // Toma "2026-10" de "2026-10-14"
    }

    val mesesDisponibles = remember(registrosPorMes) {
        registrosPorMes.keys.sortedDescending()
    }

    var mesSeleccionado1 by remember(mesesDisponibles) {
        mutableStateOf(mesesDisponibles.firstOrNull() ?: "2026-10")
    }
    var mesSeleccionado2 by remember(mesesDisponibles) {
        mutableStateOf(mesesDisponibles.getOrNull(1) ?: mesesDisponibles.firstOrNull() ?: "2026-09")
    }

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

                // --- SECCIÓN 2: GRÁFICO DE SÍNTOMAS Y ANSIEDAD (RF-17) ---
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

                        Divider(modifier = Modifier.padding(vertical = 4.dp))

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

                // Selector rápido de meses si hay más de uno
                if (mesesDisponibles.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = etiqueta, style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(
            progress = proporcion.coerceIn(0f, 1f),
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
            Divider()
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