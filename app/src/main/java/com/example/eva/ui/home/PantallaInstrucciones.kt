
package com.example.eva.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.eva.ui.theme.FondoLavanda
import com.example.eva.ui.theme.MoradoCiclo

private data class PasoInstruccion(
    val numero: String,
    val titulo: String,
    val descripcion: String,
    val recomendacion: String,
    val icono: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInstrucciones(
    onVolver: () -> Unit
) {
    val pasos = listOf(
        PasoInstruccion(
            numero = "01",
            titulo = "Conoce EVA",
            descripcion = "Explora las secciones de la aplicación para familiarizarte con sus funciones.",
            recomendacion = "Comienza por la pantalla de inicio.",
            icono = Icons.Default.MenuBook
        ),
        PasoInstruccion(
            numero = "02",
            titulo = "Registra tu información",
            descripcion = "Entra en la bitácora y completa los campos que correspondan a tu registro diario.",
            recomendacion = "Revisa los datos antes de guardar.",
            icono = Icons.Default.EditNote
        ),
        PasoInstruccion(
            numero = "03",
            titulo = "Consulta tus fotografías",
            descripcion = "Utiliza la galería para revisar las imágenes que hayas guardado en la aplicación.",
            recomendacion = "Comprueba la fecha y el contenido de cada registro.",
            icono = Icons.Default.CameraAlt
        ),
        PasoInstruccion(
            numero = "04",
            titulo = "Revisa el calendario",
            descripcion = "Consulta tus registros organizados por fecha para encontrar información anterior.",
            recomendacion = "Selecciona la fecha que quieras revisar.",
            icono = Icons.Default.CalendarMonth
        ),
        PasoInstruccion(
            numero = "05",
            titulo = "Observa las estadísticas",
            descripcion = "Utiliza las estadísticas para visualizar los datos que la aplicación haya recopilado.",
            recomendacion = "Las estadísticas dependen de la información que registres.",
            icono = Icons.Default.Insights
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Guía de uso", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FondoLavanda)
            )
        },
        containerColor = FondoLavanda
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Guía de uso de EVA",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MoradoCiclo,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Aprende a utilizar las funciones principales paso a paso.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MoradoCiclo,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))
            }

            items(pasos) { paso ->
                TarjetaPaso(paso = paso)
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MoradoCiclo,
                                modifier = Modifier.size(28.dp)
                            )

                            Text(
                                text = "  Antes de terminar",
                                color = MoradoCiclo,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Guarda tus registros y revisa que la información esté correcta. Si utilizas un dispositivo físico, sigue sus instrucciones oficiales.",
                            color = MoradoCiclo,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onVolver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver al inicio")
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TarjetaPaso(paso: PasoInstruccion) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = paso.icono,
                    contentDescription = null,
                    tint = MoradoCiclo,
                    modifier = Modifier.size(38.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = "PASO ${paso.numero}",
                        color = MoradoCiclo,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = paso.titulo,
                        color = MoradoCiclo,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = paso.descripcion,
                color = MoradoCiclo,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = paso.recomendacion,
                color = Color(0xFF8C3970),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}