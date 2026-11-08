package com.example.eva.ui.education

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.eva.data.Entity.ArticuloEducativoEntidad
import com.example.eva.ui.theme.FondoLavanda
import com.example.eva.ui.theme.FucsiaMy
import com.example.eva.ui.theme.MoradoCiclo
import com.example.eva.ui.theme.TarjetaLila
import com.example.eva.viewmodel.EducacionViewModel

@Composable
fun PantallaEducacion(
    viewModel: EducacionViewModel,
    esAdministrador: Boolean,
    onIrAAdministrarEducacion: () -> Unit
) {
    val todosLosArticulos by viewModel.articulos.collectAsState()
    val articulos = todosLosArticulos.filter { it.publicado }
    var busqueda by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Todas") }
    var articuloSeleccionado by remember { mutableStateOf<ArticuloEducativoEntidad?>(null) }
    val categorias = listOf("Todas") + articulos.map { it.categoria }.distinct().sorted()
    val resultados = articulos.filter { articulo ->
        val coincideCategoria = categoriaSeleccionada == "Todas" || articulo.categoria == categoriaSeleccionada
        val coincideBusqueda = busqueda.isBlank() ||
            articulo.titulo.contains(busqueda, ignoreCase = true) ||
            articulo.resumen.contains(busqueda, ignoreCase = true) ||
            articulo.contenido.contains(busqueda, ignoreCase = true)
        coincideCategoria && coincideBusqueda
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Aprende con EVA", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = MoradoCiclo)
        Text("Explora guías para conocer el ciclo menstrual, observar las muestras y utilizar el dispositivo.",
            style = MaterialTheme.typography.bodyMedium)

        if (esAdministrador) {
            OutlinedButton(onClick = onIrAAdministrarEducacion, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Editar contenido educativo")
            }
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar contenido") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categorias.forEach { categoria ->
                FilterChip(
                    selected = categoria == categoriaSeleccionada,
                    onClick = { categoriaSeleccionada = categoria },
                    label = { Text(categoria) }
                )
            }
        }

        if (resultados.isEmpty()) {
            Text("No se encontraron artículos para mostrar.")
        }

        resultados.forEach { articulo ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { articuloSeleccionado = articulo },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (articulo.imagenRuta.isNotBlank()) {
                        ImagenEducativa(
                            ruta = articulo.imagenRuta,
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                        )
                    }
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(articulo.categoria, style = MaterialTheme.typography.labelMedium, color = FucsiaMy)
                        Text(articulo.titulo, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold, color = MoradoCiclo)
                        Text(
                            articulo.resumen.ifBlank { articulo.contenido.take(110).replace("\n", " ") },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Leer artículo", color = MoradoCiclo, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = MoradoCiclo)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("EVA es una herramienta educativa de autoconocimiento. No confirma por sí sola la ovulación y no es un método anticonceptivo.",
            style = MaterialTheme.typography.bodySmall, color = MoradoCiclo)
    }

    articuloSeleccionado?.let { articulo ->
        Dialog(onDismissRequest = { articuloSeleccionado = null }) {
            Card(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.88f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FondoLavanda)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (articulo.imagenRuta.isNotBlank()) {
                        ImagenEducativa(
                            ruta = articulo.imagenRuta,
                            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp))
                        )
                    }
                    Text(articulo.categoria, color = FucsiaMy, style = MaterialTheme.typography.labelLarge)
                    Text(articulo.titulo, color = MoradoCiclo, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall)
                    if (articulo.resumen.isNotBlank()) {
                        Text(articulo.resumen, fontWeight = FontWeight.SemiBold)
                    }
                    Text(articulo.contenido, style = MaterialTheme.typography.bodyLarge)
                    HorizontalDivider()
                    Text("Material educativo. Ante dudas de salud o fertilidad, consulta con un profesional.",
                        style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { articuloSeleccionado = null },
                        modifier = Modifier.align(Alignment.End)) { Text("Cerrar") }
                }
            }
        }
    }
}
