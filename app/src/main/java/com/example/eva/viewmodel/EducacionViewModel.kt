package com.example.eva.viewmodel

import android.app.Application
import android.util.Base64
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.ArticuloEducativoEntidad
import com.example.eva.data.local.BaseDeDatosEva
import com.example.eva.network.RetrofitClient
import com.example.eva.network.dto.ArticuloDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EducacionViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val articuloDao = BaseDeDatosEva
        .obtenerBaseDeDatos(aplicacion)
        .articuloEducativoDao()

    val articulos: StateFlow<List<ArticuloEducativoEntidad>> =
        articuloDao.observarArticulos().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    init {
        sincronizarArticulosDesdeApi()
    }

    private fun generarAuthHeader(
        usuario: String = "prueba@admin.com",
        clave: String = "12345678"
    ): String {
        val credenciales = "$usuario:$clave"
        return "Basic " + Base64.encodeToString(credenciales.toByteArray(), Base64.NO_WRAP)
    }

    fun sincronizarArticulosDesdeApi() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = null
            try {
                val remotos = RetrofitClient.educacionApi.obtenerArticulos()
                remotos.forEach { dto ->
                    val entidad = ArticuloEducativoEntidad(
                        id = dto.id.toInt(),
                        titulo = dto.titulo,
                        contenido = dto.contenido,
                        categoria = dto.categoria,
                        resumen = dto.resumen.orEmpty(),
                        imagenRuta = dto.imagenUrl.orEmpty(),
                        publicado = dto.publicado
                    )
                    articuloDao.insertarArticulo(entidad)
                }
            } catch (e: Exception) {
                Log.e("EducacionViewModel", "Error al sincronizar con backend: ${e.message}")
                _mensajeError.value = "Mostrando contenido local sin conexión"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun guardarArticulo(
        id: Int?,
        titulo: String,
        contenido: String,
        categoria: String,
        resumen: String,
        imagenRuta: String,
        publicado: Boolean
    ) {
        if (titulo.isBlank() || contenido.isBlank()) return

        viewModelScope.launch {
            val dto = ArticuloDto(
                id = id?.toLong() ?: 0L,
                titulo = titulo.trim(),
                resumen = resumen.trim(),
                contenido = contenido.trim(),
                categoria = categoria,
                imagenUrl = imagenRuta.ifBlank { null },
                publicado = publicado
            )

            try {
                val auth = generarAuthHeader()
                val respuesta = if (id == null) {
                    RetrofitClient.educacionApi.crearArticulo(auth, dto)
                } else {
                    RetrofitClient.educacionApi.actualizarArticulo(auth, id.toLong(), dto)
                }

                if (respuesta.isSuccessful && respuesta.body() != null) {
                    val guardado = respuesta.body()!!
                    val entidadRemota = ArticuloEducativoEntidad(
                        id = guardado.id.toInt(),
                        titulo = guardado.titulo,
                        contenido = guardado.contenido,
                        categoria = guardado.categoria,
                        resumen = guardado.resumen.orEmpty(),
                        imagenRuta = guardado.imagenUrl.orEmpty(),
                        publicado = guardado.publicado
                    )
                    articuloDao.insertarArticulo(entidadRemota)
                    return@launch
                }
            } catch (e: Exception) {
                Log.e("EducacionViewModel", "Error guardando en API, guardando localmente: ${e.message}")
            }

            // Respaldo local en Room si falla la red
            val articuloLocal = ArticuloEducativoEntidad(
                id = id ?: 0,
                titulo = titulo.trim(),
                contenido = contenido.trim(),
                categoria = categoria,
                resumen = resumen.trim(),
                imagenRuta = imagenRuta,
                publicado = publicado
            )
            if (id == null) articuloDao.insertarArticulo(articuloLocal)
            else articuloDao.actualizarArticulo(articuloLocal)
        }
    }

    fun eliminarArticulo(articulo: ArticuloEducativoEntidad) {
        viewModelScope.launch {
            try {
                val auth = generarAuthHeader()
                RetrofitClient.educacionApi.eliminarArticulo(auth, articulo.id.toLong())
            } catch (e: Exception) {
                Log.e("EducacionViewModel", "Error eliminando en API: ${e.message}")
            }
            articuloDao.eliminarArticulo(articulo)
        }
    }
}