package com.example.eva.ui.diary

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.eva.data.Entity.RegistroDiarioEntidad
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.eva.ui.gallery.cargarBitmapDesdeRuta
import com.example.eva.ui.gallery.esFotoNitida
import com.example.eva.ui.theme.*
import com.example.eva.viewmodel.RegistroDiarioViewModel
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBitacora(
    viewModel: RegistroDiarioViewModel,
    onRegistroGuardado: () -> Unit
) {
    val contexto = LocalContext.current
    val registros by viewModel.listaRegistros.collectAsState()

    val calendarioActual = Calendar.getInstance()
    val anioActual = calendarioActual.get(Calendar.YEAR)
    val mesActual = calendarioActual.get(Calendar.MONTH)
    val diaActual = calendarioActual.get(Calendar.DAY_OF_MONTH)

    val fechaHoyFormateada = remember {
        String.format("%04d-%02d-%02d", anioActual, mesActual + 1, diaActual)
    }

    var fechaSeleccionada by remember { mutableStateOf(fechaHoyFormateada) }
    val registroExistente = remember(registros, fechaSeleccionada) {
        registros.find { it.fecha == fechaSeleccionada }
    }

    var usarDispositivoEva by remember(registroExistente) {
        mutableStateOf(registroExistente?.patronCristalizacion != "Método Sintotérmico")
    }

    var patronSeleccionado by remember(registroExistente) {
        mutableStateOf(
            if (registroExistente?.patronCristalizacion == "Método Sintotérmico") "Sin helechos visibles"
            else registroExistente?.patronCristalizacion ?: "Sin helechos visibles"
        )
    }
    var dolorMenstrual by remember(registroExistente) { mutableStateOf(registroExistente?.dolorMenstrual ?: false) }
    var sensibilidad by remember(registroExistente) { mutableStateOf(registroExistente?.sensibilidad ?: false) }
    var dolorAbdominal by remember(registroExistente) { mutableStateOf(registroExistente?.dolorAbdominal ?: false) }
    var tipoFlujo by remember(registroExistente) { mutableStateOf(registroExistente?.tipoFlujo ?: "Normal") }
    var emocion by remember(registroExistente) { mutableStateOf(registroExistente?.emocion ?: "Tranquila") }
    var temperaturaTexto by remember(registroExistente) { mutableStateOf(registroExistente?.temperatura?.toString() ?: "36.5") }
    var nivelAnsiedad by remember(registroExistente) { mutableStateOf(registroExistente?.nivelAnsiedad?.toFloat() ?: 3f) }
    var notasLibres by remember(registroExistente) { mutableStateOf(registroExistente?.notasLibres ?: "") }


    var listaFotos by remember(registroExistente) {
        val rutas = registroExistente?.rutasFotos ?: ""
        mutableStateOf(if (rutas.isBlank()) emptyList() else rutas.split(",").filter { it.isNotBlank() })
    }

    var mensajePermiso by remember { mutableStateOf<String?>(null) }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            listaFotos = listaFotos + uris.map { it.toString() }
        }
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val archivo = File(contexto.filesDir, "muestra_eva_${System.currentTimeMillis()}.jpg")
            FileOutputStream(archivo).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            listaFotos = listaFotos + archivo.absolutePath
        }
    }

    val permisoGaleria = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            mensajePermiso = null
            launcherCamara.launch()
        } else {
            mensajePermiso = "Se requiere permiso de cámara para tomar fotografías."
        }
    }

    val launcherPermisoGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            mensajePermiso = null
            launcherGaleria.launch("image/*")
        } else {
            mensajePermiso = "Se requiere permiso de galería para seleccionar imágenes."
        }
    }

    val datePickerDialog = DatePickerDialog(
        contexto,
        { _, anio, mes, dia -> fechaSeleccionada = String.format("%04d-%02d-%02d", anio, mes + 1, dia) },
        anioActual, mesActual, diaActual
    ).apply { datePicker.maxDate = System.currentTimeMillis() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro Diario EVA") },
                navigationIcon = {
                    IconButton(onClick = onRegistroGuardado) {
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
                .imePadding()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedCard(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Fecha del registro", style = MaterialTheme.typography.labelMedium)
                        Text(
                            fechaSeleccionada,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = FucsiaMy)
                }
            }


            Card(
                colors = CardDefaults.cardColors(containerColor = TarjetaLila),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (usarDispositivoEva) "Modo: Con Dispositivo EVA" else "Modo: Solo Sintotérmico",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (usarDispositivoEva) "Incluye patrón de saliva y fotos" else "Solo temperatura basal y flujo cervical",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Switch(
                        checked = usarDispositivoEva,
                        onCheckedChange = { usarDispositivoEva = it }
                    )
                }
            }


            AnimatedVisibility(visible = usarDispositivoEva) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TarjetaRosa),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Muestra de Saliva y Fotografía",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        val opcionesPatron =
                            listOf("Sin helechos visibles", "Patrón de helechos", "Patrón de helechos marcados")
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            opcionesPatron.forEach { patron ->
                                FilterChip(
                                    selected = (patronSeleccionado == patron),
                                    onClick = { patronSeleccionado = patron },
                                    label = {
                                        Text(
                                            patron,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val tienePermiso = ContextCompat.checkSelfPermission(
                                        contexto,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (tienePermiso) {
                                        mensajePermiso = null
                                        launcherCamara.launch()
                                    } else {
                                        launcherPermisoCamara.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = FucsiaMy)
                            ) {
                                Text("Tomar Foto")
                            }
                            OutlinedButton(
                                onClick = {
                                    val tienePermiso = ContextCompat.checkSelfPermission(
                                        contexto,
                                        permisoGaleria
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (tienePermiso) {
                                        mensajePermiso = null
                                        launcherGaleria.launch("image/*")
                                    } else {
                                        launcherPermisoGaleria.launch(permisoGaleria)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Subir Galería")
                            }
                        }

                        mensajePermiso?.let { aviso ->
                            Text(
                                text = aviso,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (listaFotos.isNotEmpty()) {
                            Text(
                                "Fotos cargadas hoy (${listaFotos.size}):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            listaFotos.forEachIndexed { idx, ruta ->
                                val bmp = remember(ruta) { cargarBitmapDesdeRuta(contexto, ruta) }
                                val nitida = remember(bmp) { bmp?.let { esFotoNitida(it) } ?: true }
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(48.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Muestra #${idx + 1}",
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (nitida) "✓ Nitidez óptima" else "⚠️ Poca nitidez",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (nitida) VerdeFertil else MaterialTheme.colorScheme.error
                                            )
                                        }
                                        IconButton(onClick = {
                                            listaFotos =
                                                listaFotos.toMutableList().apply { removeAt(idx) }
                                        }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Borrar",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Datos Sintotérmicos y Síntomas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = temperaturaTexto,
                        onValueChange = { temperaturaTexto = it },
                        label = { Text("Temperatura Basal (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MoradoCiclo,
                            unfocusedTextColor = MoradoCiclo,
                            cursorColor = FucsiaMy,
                            focusedBorderColor = FucsiaMy,
                            unfocusedBorderColor = MoradoCiclo
                        )
                    )

                    Text("Flujo Cervical", fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Escaso", "Normal", "Elástico/Fértil").forEach { opcion ->
                            FilterChip(selected = (tipoFlujo == opcion), onClick = { tipoFlujo = opcion }, label = { Text(opcion) })
                        }
                    }

                    Text("Síntomas Físicos", fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = dolorMenstrual, onClick = { dolorMenstrual = !dolorMenstrual }, label = { Text("Dolor menstrual") })
                        FilterChip(selected = sensibilidad, onClick = { sensibilidad = !sensibilidad }, label = { Text("Sensibilidad") })
                    }
                    FilterChip(selected = dolorAbdominal, onClick = { dolorAbdominal = !dolorAbdominal }, label = { Text("Dolor abdominal") })

                    Text("Estado Emocional", fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Tranquila", "Feliz", "Sensible", "Irritable").forEach { opcion ->
                            FilterChip(selected = (emocion == opcion), onClick = { emocion = opcion }, label = { Text(opcion, style = MaterialTheme.typography.labelSmall) })
                        }
                    }

                    Text("Nivel de Ansiedad: ${nivelAnsiedad.roundToInt()}/10", fontWeight = FontWeight.SemiBold)
                    Slider(value = nivelAnsiedad, onValueChange = { nivelAnsiedad = it }, valueRange = 1f..10f, steps = 8)

                    OutlinedTextField(
                        value = notasLibres,
                        onValueChange = { notasLibres = it },
                        label = { Text("Notas del día") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MoradoCiclo,
                            unfocusedTextColor = MoradoCiclo,
                            cursorColor = FucsiaMy,
                            focusedBorderColor = FucsiaMy,
                            unfocusedBorderColor = MoradoCiclo
                        )
                    )
                }
            }


            Button(
                onClick = {
                    val tempFloat = temperaturaTexto.toFloatOrNull() ?: 36.5f
                    val patronFinal = if (usarDispositivoEva) patronSeleccionado else "Método Sintotérmico"
                    val nuevoRegistro = RegistroDiarioEntidad(
                        fecha = fechaSeleccionada,
                        patronCristalizacion = patronFinal,
                        dolorMenstrual = dolorMenstrual,
                        sensibilidad = sensibilidad,
                        dolorAbdominal = dolorAbdominal,
                        tipoFlujo = tipoFlujo,
                        emocion = emocion,
                        temperatura = tempFloat,
                        nivelAnsiedad = nivelAnsiedad.roundToInt(),
                        notasLibres = notasLibres,
                        rutasFotos = if (usarDispositivoEva) listaFotos.joinToString(",") else ""
                    )
                    viewModel.guardarRegistro(nuevoRegistro)
                    onRegistroGuardado()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MoradoCiclo)
            ) {
                Text("Guardar Registro Completo", fontWeight = FontWeight.Bold)
            }
        }
    }
}