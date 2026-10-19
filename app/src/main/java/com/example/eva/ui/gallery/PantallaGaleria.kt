package com.example.eva.ui.gallery

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.unit.dp
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.ui.theme.AmbarTransicion
import com.example.eva.ui.theme.FucsiaMy
import com.example.eva.ui.theme.MoradoCiclo
import com.example.eva.ui.theme.TarjetaLila
import com.example.eva.ui.theme.VerdeFertil

import com.example.eva.viewmodel.RegistroDiarioViewModel
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import kotlin.math.abs
data class MuestraSeleccionada(
    val registro: RegistroDiarioEntidad,
    val rutaFoto: String,
    val numeroMuestra: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGaleria(
    viewModel: RegistroDiarioViewModel,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current
    val registros by viewModel.listaRegistros.collectAsState()


    var filtroPatron by remember { mutableStateOf("Todos") }
    var muestraAmpliada by remember { mutableStateOf<MuestraSeleccionada?>(null) }


    val diasConFotos = remember(registros, filtroPatron) {
        registros
            .filter { it.rutasFotos.isNotBlank() }
            .filter { filtroPatron == "Todos" || it.patronCristalizacion.contains(filtroPatron, ignoreCase = true) }
            .sortedByDescending { it.fecha }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Evolución de Muestras", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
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

            Text(
                text = "Filtrar evolución por patrón:",
                style = MaterialTheme.typography.labelLarge,
                color = MoradoCiclo
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Sin helechos", "Helechos", "Helechos marcados").forEach { opcion ->
                    FilterChip(
                        selected = (filtroPatron == opcion),
                        onClick = { filtroPatron = opcion },
                        label = { Text(opcion) }
                    )
                }
            }


            if (diasConFotos.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = TarjetaLila)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = MoradoCiclo, modifier = Modifier.size(40.dp))
                        Text("Sin fotografías en esta categoría", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Registra tu día y sube una foto desde la Bitácora para ver aquí cómo evoluciona tu patrón a través de los días.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                diasConFotos.forEach { reg ->
                    val fotosDelDia = reg.rutasFotos.split(",").filter { it.isNotBlank() }
                    val colorEtiqueta = when {
                        reg.patronCristalizacion.contains("Helechos") -> VerdeFertil
                        reg.patronCristalizacion.contains("Helechos marcados") -> AmbarTransicion
                        else -> MoradoCiclo
                    }

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Fecha: ${reg.fecha}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MoradoCiclo
                                    )
                                    Text(
                                        text = "Temp: ${reg.temperatura} °C • Flujo: ${reg.tipoFlujo}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }

                                Surface(
                                    color = colorEtiqueta.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = reg.patronCristalizacion,
                                        color = colorEtiqueta,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }


                            fotosDelDia.forEachIndexed { index, ruta ->
                                val bmp = remember(ruta) { cargarBitmapDesdeRuta(contexto, ruta) }
                                val nitida = remember(bmp) { bmp?.let { esFotoNitida(it) } ?: true }

                                if (bmp != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                muestraAmpliada = MuestraSeleccionada(reg, ruta, index + 1)
                                            }
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Muestra del ${reg.fecha}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )


                                        Surface(
                                            color = Color.Black.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (nitida) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = if (nitida) Color(0xFF4ADE80) else Color(0xFFF87171),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = if (nitida) "Muestra #${index + 1} • Toca para ampliar" else "Muestra #${index + 1} (Poca nitidez) • Toca para ver",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    if (muestraAmpliada != null) {
        val seleccion = muestraAmpliada!!
        val bmpGrande = remember(seleccion.rutaFoto) { cargarBitmapDesdeRuta(contexto, seleccion.rutaFoto) }
        val esNitida = remember(bmpGrande) { bmpGrande?.let { esFotoNitida(it) } ?: true }

        AlertDialog(
            onDismissRequest = { muestraAmpliada = null },
            title = {
                Column {
                    Text("Muestra del ${seleccion.registro.fecha}", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Patrón registrado: ${seleccion.registro.patronCristalizacion}",
                        style = MaterialTheme.typography.labelMedium,
                        color = FucsiaMy
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (bmpGrande != null) {
                        Image(
                            bitmap = bmpGrande.asImageBitmap(),
                            contentDescription = "Foto ampliada",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = TarjetaLila),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("• Temperatura: ${seleccion.registro.temperatura} °C | Flujo: ${seleccion.registro.tipoFlujo}")
                            Text(
                                text = if (esNitida) "✓ Nitidez óptima para distinguir el patrón."
                                else "⚠️ Baja nitidez o contraste detectado en esta toma.",
                                color = if (esNitida) VerdeFertil else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { muestraAmpliada = null }) {
                    Text("Cerrar vista")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {

                        val fotosActuales = seleccion.registro.rutasFotos
                            .split(",")
                            .filter { it.isNotBlank() && it != seleccion.rutaFoto }
                        viewModel.guardarRegistro(
                            seleccion.registro.copy(rutasFotos = fotosActuales.joinToString(","))
                        )
                        muestraAmpliada = null
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar foto")
                }
            }
        )
    }
}

fun cargarBitmapDesdeRuta(contexto: Context, ruta: String): Bitmap? {
    return try {
        val opciones = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bmp = if (ruta.startsWith("content://")) {
            val uri = Uri.parse(ruta)
            contexto.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opciones)
            }
        } else {
            BitmapFactory.decodeFile(ruta, opciones)
        }
        bmp?.copy(Bitmap.Config.ARGB_8888, false)
    } catch (e: Exception) {
        null
    }
}

fun esFotoNitida(bitmap: Bitmap): Boolean {
    return try {
        val ancho = bitmap.width
        val alto = bitmap.height
        if (ancho < 10 || alto < 10) return false

        var sumaDiferencias = 0L
        var muestras = 0
        val pasoX = (ancho / 20).coerceAtLeast(1)
        val pasoY = (alto / 20).coerceAtLeast(1)

        for (x in 0 until (ancho - pasoX) step pasoX) {
            for (y in 0 until (alto - pasoY) step pasoY) {
                val p1 = bitmap.getPixel(x, y)
                val p2 = bitmap.getPixel(x + pasoX, y)
                val p3 = bitmap.getPixel(x, y + pasoY)

                val gris1 = (AndroidColor.red(p1) + AndroidColor.green(p1) + AndroidColor.blue(p1)) / 3
                val gris2 = (AndroidColor.red(p2) + AndroidColor.green(p2) + AndroidColor.blue(p2)) / 3
                val gris3 = (AndroidColor.red(p3) + AndroidColor.green(p3) + AndroidColor.blue(p3)) / 3

                sumaDiferencias += abs(gris1 - gris2) + abs(gris1 - gris3)
                muestras += 2
            }
        }

        val promedioContraste = if (muestras > 0) sumaDiferencias.toDouble() / muestras else 0.0
        promedioContraste >= 8.0
    } catch (e: Exception) {
        true
    }
}