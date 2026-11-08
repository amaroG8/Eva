package com.example.eva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.ArticuloEducativoEntidad
import com.example.eva.data.local.BaseDeDatosEva
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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
            val articulo = ArticuloEducativoEntidad(
                id = id ?: 0,
                titulo = titulo.trim(),
                contenido = contenido.trim(),
                categoria = categoria,
                resumen = resumen.trim(),
                imagenRuta = imagenRuta,
                publicado = publicado
            )
            if (id == null) articuloDao.insertarArticulo(articulo)
            else articuloDao.actualizarArticulo(articulo)
        }
    }

    fun eliminarArticulo(articulo: ArticuloEducativoEntidad) {
        viewModelScope.launch {
            articuloDao.eliminarArticulo(articulo)
        }
    }
}
