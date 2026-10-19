package com.example.eva.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eva.data.Entity.ArticuloEducativoEntidad
import com.example.eva.ui.theme.FondoLavanda
import com.example.eva.ui.theme.MoradoCiclo
import com.example.eva.viewmodel.EducacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdministrador(
    viewModel: EducacionViewModel,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    BackHandler(onBack = onVolver)
    val articulos by viewModel.articulos.collectAsState()
    var articuloEnEdicion by remember { mutableStateOf<ArticuloEducativoEntidad?>(null) }
    var titulo by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var articuloAEliminar by remember { mutableStateOf<ArticuloEducativoEntidad?>(null) }

    fun abrirFormulario(articulo: ArticuloEducativoEntidad?) {
        articuloEnEdicion = articulo
        titulo = articulo?.titulo.orEmpty()
        contenido = articulo?.contenido.orEmpty()
        mostrarFormulario = true
    }

    Scaffold(
        containerColor = FondoLavanda,
        topBar = {
            TopAppBar(
                title = { Text("Administrador EVA", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver a EVA")
                    }
                },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FondoLavanda)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { abrirFormulario(null) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Agregar artículo") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Gestionar Educación",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MoradoCiclo
                )
                Text("Agrega, consulta, modifica o elimina los artículos que verá la usuaria.")
            }
            if (articulos.isEmpty()) {
                item { Text("Todavía no hay artículos. Presiona Agregar artículo.") }
            }
            items(articulos, key = { it.id }) { articulo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = androidx.compose.ui.graphics.Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            articulo.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            color = MoradoCiclo,
                            fontWeight = FontWeight.Bold
                        )
                        Text(articulo.contenido)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { abrirFormulario(articulo) }) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Text(" Editar")
                            }
                            OutlinedButton(onClick = { articuloAEliminar = articulo }) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Text(" Eliminar")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(76.dp)) }
        }
    }

    if (mostrarFormulario) {
        AlertDialog(
            onDismissRequest = { mostrarFormulario = false },
            title = {
                Text(if (articuloEnEdicion == null) "Nuevo artículo" else "Editar artículo")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contenido,
                        onValueChange = { contenido = it },
                        label = { Text("Contenido educativo") },
                        minLines = 4,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (titulo.isBlank() || contenido.isBlank()) {
                        Text("Completa el título y el contenido.", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.guardarArticulo(articuloEnEdicion?.id, titulo, contenido)
                        mostrarFormulario = false
                    },
                    enabled = titulo.isNotBlank() && contenido.isNotBlank()
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarFormulario = false }) { Text("Cancelar") }
            }
        )
    }

    articuloAEliminar?.let { articulo ->
        AlertDialog(
            onDismissRequest = { articuloAEliminar = null },
            title = { Text("Eliminar artículo") },
            text = { Text("¿Eliminar '${articulo.titulo}'? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarArticulo(articulo)
                    articuloAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { articuloAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}
