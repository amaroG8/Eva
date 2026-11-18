package com.example.eva.ui.education

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.io.File
import java.util.UUID

fun guardarImagenEducativa(contexto: Context, uri: Uri): String? {
    return runCatching {
        val carpeta = File(contexto.filesDir, "imagenes_educacion")
        if (!carpeta.exists()) carpeta.mkdirs()
        val archivo = File(carpeta, "imagen_${UUID.randomUUID()}.img")
        val entrada = contexto.contentResolver.openInputStream(uri) ?: return@runCatching null
        entrada.use { origen ->
            archivo.outputStream().use { destino -> origen.copyTo(destino) }
        }
        archivo.absolutePath
    }.getOrNull()
}

@Composable
fun ImagenEducativa(
    ruta: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val imagen = remember(ruta) {
        if (ruta.isBlank()) null else runCatching {
            val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(ruta, opciones)
            var escala = 1
            while (opciones.outWidth / escala > 1200 || opciones.outHeight / escala > 1200) {
                escala *= 2
            }
            val decodificacion = BitmapFactory.Options().apply { inSampleSize = escala }
            BitmapFactory.decodeFile(ruta, decodificacion)?.asImageBitmap()
        }.getOrNull()
    }
    if (imagen != null) {
        Image(
            bitmap = imagen,
            contentDescription = "Imagen del artículo educativo",
            modifier = modifier,
            contentScale = contentScale
        )
    }
}
