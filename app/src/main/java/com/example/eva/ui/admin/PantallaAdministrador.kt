package com.example.eva.ui.admin

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.eva.data.Entity.ArticuloEducativoEntidad
import com.example.eva.network.RetrofitClient
import com.example.eva.network.dto.ResumenResponseDto
import com.example.eva.ui.education.ImagenEducativa
import com.example.eva.ui.education.guardarImagenEducativa
import com.example.eva.ui.theme.FondoLavanda
import com.example.eva.ui.theme.MoradoCiclo
import com.example.eva.viewmodel.EducacionViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdministrador(
    viewModel: EducacionViewModel,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    BackHandler(onBack = onVolver)
    val contexto = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val articulos by viewModel.articulos.collectAsState()
    val categorias = listOf("Ciclo menstrual", "Patrones", "Uso de EVA", "Preguntas frecuentes", "General")

    // Estados para el Informe Global de Estadísticas
    var resumenGlobal by remember { mutableStateOf<ResumenResponseDto?>(null) }
    var cargandoResumen by remember { mutableStateOf(false) }
    var errorResumen by remember { mutableStateOf<String?>(null) }

    fun cargarInformeEstadisticas() {
        coroutineScope.launch {
            cargandoResumen = true
            errorResumen = null
            try {
                val credenciales = "prueba@admin.com:12345678"
                val authHeader = "Basic " + Base64.encodeToString(credenciales.toByteArray(), Base64.NO_WRAP)
                val respuesta = RetrofitClient.estadisticasApi.obtenerResumenAdmin(authHeader)
                if (respuesta.isSuccessful && respuesta.body() != null) {
                    resumenGlobal = respuesta.body()
                } else {
                    errorResumen = "No se pudo cargar el informe (código ${respuesta.code()})"
                }
            } catch (e: Exception) {
                errorResumen = "Sin conexión con el microservicio de estadísticas"
            } finally {
                cargandoResumen = false
            }
        }
    }

    LaunchedEffect(Unit) {
        cargarInformeEstadisticas()
    }

    // Estados para el CRUD de Artículos
    var articuloEnEdicion by remember { mutableStateOf<ArticuloEducativoEntidad?>(null) }
    var titulo by remember { mutableStateOf("") }
    var resumen by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("General") }
    var contenido by remember { mutableStateOf("") }
    var imagenRuta by remember { mutableStateOf("") }
    var publicado by remember { mutableStateOf(true) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var articuloAEliminar by remember { mutableStateOf<ArticuloEducativoEntidad?>(null) }
    var errorImagen by remember { mutableStateOf(false) }
    var mensajePermiso by remember { mutableStateOf<String?>(null) }

    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val guardada = guardarImagenEducativa(contexto, uri)
            if (guardada != null) {
                imagenRuta = guardada
                errorImagen = false
            } else {
                errorImagen = true
            }
        }
    }

    val permisoGaleria = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val launcherPermisoGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            mensajePermiso = null
            selectorImagen.launch("image/*")
        } else {
            mensajePermiso = "Se requiere permiso de galería para seleccionar una imagen."
        }
    }

    fun abrirFormulario(articulo: ArticuloEducativoEntidad?) {
        articuloEnEdicion = articulo
        titulo = articulo?.titulo.orEmpty()
        resumen = articulo?.resumen.orEmpty()
        categoria = articulo?.categoria ?: "General"
        contenido = articulo?.contenido.orEmpty()
        imagenRuta = articulo?.imagenRuta.orEmpty()
        publicado = articulo?.publicado ?: true
        errorImagen = false
        mensajePermiso = null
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
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Informe Estadístico Global",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MoradoCiclo
                            )
                            IconButton(
                                onClick = { cargarInformeEstadisticas() },
                                enabled = !cargandoResumen
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Actualizar informe")
                            }
                        }

                        if (cargandoResumen) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        } else if (errorResumen != null) {
                            Text(
                                text = errorResumen!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (resumenGlobal != null) {
                            val datos = resumenGlobal!!
                            Text(
                                text = "Aportes recibidos: ${datos.aportesDePrueba} | Total observaciones: ${datos.totalObservaciones}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            HorizontalDivider()
                            Text(
                                text = "• Sin helechos visibles: ${datos.sinHelechos} (${String.format("%.1f", datos.porcentajeSinHelechos)}%)",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• Patrón de helechos: ${datos.helechos} (${String.format("%.1f", datos.porcentajeHelechos)}%)",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• Patrón de helechos marcados: ${datos.helechosMarcados} (${String.format("%.1f", datos.porcentajeHelechosMarcados)}%)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }


            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Gestionar Educación",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MoradoCiclo
                )
                Text("Crea guías con imagen, categoría y resumen. Guarda borradores o publica artículos.")
            }
            if (articulos.isEmpty()) {
                item { Text("Todavía no hay artículos. Presiona Agregar artículo.") }
            }
            items(articulos, key = { it.id }) { articulo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (articulo.imagenRuta.isNotBlank()) {
                            ImagenEducativa(
                                ruta = articulo.imagenRuta,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(128.dp)
                            )
                        }
                        Text(articulo.categoria, style = MaterialTheme.typography.labelMedium)
                        Text(
                            articulo.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            color = MoradoCiclo,
                            fontWeight = FontWeight.Bold
                        )
                        if (articulo.resumen.isNotBlank()) Text(articulo.resumen)
                        Text(
                            if (articulo.publicado) "Publicado" else "Borrador",
                            color = if (articulo.publicado) MoradoCiclo else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium
                        )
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
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (mostrarFormulario) {
        Dialog(onDismissRequest = { mostrarFormulario = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FondoLavanda)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        if (articuloEnEdicion == null) "Nuevo artículo" else "Editar artículo",
                        style = MaterialTheme.typography.titleLarge,
                        color = MoradoCiclo,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Categoría", fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categorias.forEach { opcion ->
                            FilterChip(
                                selected = categoria == opcion,
                                onClick = { categoria = opcion },
                                label = { Text(opcion) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = resumen,
                        onValueChange = { resumen = it },
                        label = { Text("Resumen para la tarjeta") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contenido,
                        onValueChange = { contenido = it },
                        label = { Text("Contenido completo") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (imagenRuta.isNotBlank()) {
                        ImagenEducativa(
                            ruta = imagenRuta,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val tienePermiso = ContextCompat.checkSelfPermission(
                                contexto,
                                permisoGaleria
                            ) == PackageManager.PERMISSION_GRANTED

                            if (tienePermiso) {
                                mensajePermiso = null
                                selectorImagen.launch("image/*")
                            } else {
                                launcherPermisoGaleria.launch(permisoGaleria)
                            }
                        }) {
                            Icon(Icons.Default.Image, contentDescription = null)
                            Text(" Elegir foto")
                        }
                        if (imagenRuta.isNotBlank()) {
                            TextButton(onClick = { imagenRuta = "" }) { Text("Quitar foto") }
                        }
                    }
                    mensajePermiso?.let { aviso ->
                        Text(
                            text = aviso,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (errorImagen) {
                        Text(
                            "No se pudo guardar la imagen seleccionada.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text(
                        "Imagen guardada en la nube.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Publicado", modifier = Modifier.weight(1f))
                        Switch(checked = publicado, onCheckedChange = { publicado = it })
                    }
                    if (titulo.isBlank() || contenido.isBlank()) {
                        Text("Completa el título y el contenido.", color = MaterialTheme.colorScheme.error)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { mostrarFormulario = false }) { Text("Cancelar") }
                        Button(
                            onClick = {
                                viewModel.guardarArticulo(
                                    id = articuloEnEdicion?.id,
                                    titulo = titulo,
                                    contenido = contenido,
                                    categoria = categoria,
                                    resumen = resumen,
                                    imagenRuta = imagenRuta,
                                    publicado = publicado
                                )
                                mostrarFormulario = false
                            },
                            enabled = titulo.isNotBlank() && contenido.isNotBlank()
                        ) { Text("Guardar") }
                    }
                }
            }
        }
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