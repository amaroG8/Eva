package com.example.eva.ui.gallery


import android.R
import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.net.Uri
import android.widget.Space
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.eva.viewmodel.RegistroDiarioViewModel
import java.util.Calendar
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eva.data.Entity.RegistroDiarioEntidad
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGaleria(
    viewModel: RegistroDiarioViewModel,
    onVolver: () -> Unit
){
    val contexto = LocalContext.current
    val registros by viewModel.listaRegistros.collectAsState()


    val calActual = Calendar.getInstance()
    val anioActual = calActual.get(Calendar.YEAR)
    val mesActual = calActual.get(Calendar.MONTH)
    val diaActual = calActual.get(Calendar.DAY_OF_MONTH)
    val fechaHoy = String.format("%04d-%02d-%02d", anioActual, mesActual + 1, diaActual)

    var fechaSeleccionada by remember { mutableStateOf(fechaHoy)}

    val registroDelDia = remember(registros, fechaSeleccionada) {
        registros.find { it.fecha == fechaSeleccionada }
    }

    var listaFotosDia by remember(registroDelDia){
        val rutasGuardadas = registroDelDia?.rutasFotos ?: ""
        mutableStateOf(
            if (rutasGuardadas.isBlank()) emptyList()
            else rutasGuardadas.split(",").filter { it.isNotBlank() }
        )
    }

    var mostrarAlertaNitidez by remember {mutableStateOf(false)}

    val datePickerDialog = DatePickerDialog(
        contexto,
        { _, anio, mes ,dia  ->
            fechaSeleccionada = String.format("%04d-%02d-%02d", anio, mes +1, dia)
        },
        anioActual,
        mesActual,
        diaActual
    ).apply {
        datePicker.maxDate = System.currentTimeMillis()
    }

    fun guardarFotosEnRoom(nuevasRutas: List<String>){
        listaFotosDia = nuevasRutas
        val rutasUnidas = nuevasRutas.joinToString(";")

        val registroACtualizado = registroDelDia?.copy(
            rutasFotos = rutasUnidas
        )?: RegistroDiarioEntidad(
            fecha = fechaSeleccionada,
            patronCristalizacion = "Puntos/No fértil",
            dolorMenstrual = false,
            sensibilidad = false,
            dolorAbdominal = false,
            tipoFlujo = "Normal",
            emocion = "Tranquila",
            temperatura = 36.5f,
            nivelAnsiedad = 3,
            clima = "Templado",
            notasLibres = "",
            rutasFotos = rutasUnidas
        )
        viewModel.guardarRegistro(registroACtualizado)
    }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()){
            val nuevas = uris.map { it.toString() }
            guardarFotosEnRoom(listaFotosDia + nuevas)
        }
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null){
            val archivo = File(contexto.filesDir, "muestra_eva_${System.currentTimeMillis()}.jpg")
            FileOutputStream(archivo).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG,90,out)
            }
            if (bitmap.width < 300 || bitmap.height < 300){
                mostrarAlertaNitidez = true
            }

            guardarFotosEnRoom(listaFotosDia + archivo.absolutePath)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Muestras y Fotografías") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // recomendación diaria
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Recomendacion",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Recomendación EVA: Sube la foto de tu muestra todos los días a la misma hora para llevar un registro visual preciso de tu ciclo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            // selector de fecha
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
                        Text("Fecha de las fotografías", style = MaterialTheme.typography.labelMedium)
                        Text(fechaSeleccionada, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // botones de camara y galeria
            Text(
                text = "Agregar fotografías de la muestra",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { launcherCamara.launch() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tomar Foto")
                }

                OutlinedButton(
                    onClick = { launcherGaleria.launch("image/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Subir de Galeria")
                }
            }

            OutlinedButton(
                onClick = { mostrarAlertaNitidez = true},
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Warning, contentDescription = "Nitidez", Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Evaluar nitidez de la ultima toma ")
            }

            Divider()

            // lista fotos guardadas en el día
            Text(
                text = "Fotos guardadas en este dia (${listaFotosDia.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (listaFotosDia.isEmpty()){
                Text(
                    text = "Aún no has subido fotos para el dia $fechaSeleccionada.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                listaFotosDia.forEachIndexed { index, ruta ->
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Fotografias de muestra #${index + 1}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = ruta.takeLast(35),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val nuevaLista = listaFotosDia.toMutableStateList().apply { removeAt(index) }
                                    guardarFotosEnRoom(nuevaLista)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar foto",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

        }
    }

    //alerta nitidez
    if (mostrarAlertaNitidez) {
        AlertDialog(
            onDismissRequest = { mostrarAlertaNitidez = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Alerta de nitidez",
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Foto poco nítida detectada") },
            text = {
                Text(
                    "La imagen capturada no tiene suficiente nitidez o enfoque para distinguir claramente el patrón de cristalización (Puntos, Transición o Helecho).\n\nTe sugerimos limpiar el lente, mejorar la iluminación y repetir la fotografía."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarAlertaNitidez = false
                        launcherCamara.launch() // Abre la cámara directo para repetirla
                    }
                ) {
                    Text("Repetir Foto")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarAlertaNitidez = false }) {
                    Text("Mantener igual")
                }
            }
        )
    }
}


