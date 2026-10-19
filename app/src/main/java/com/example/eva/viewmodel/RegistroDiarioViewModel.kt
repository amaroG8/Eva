package com.example.eva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.data.local.BaseDeDatosEva
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RegistroDiarioViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {
    private val dao = BaseDeDatosEva.obtenerBaseDeDatos(aplicacion).registroDiarioDao()

    val listaRegistros: StateFlow<List<RegistroDiarioEntidad>> = dao.obtenertodoslosregistros()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun guardarRegistro(registro: RegistroDiarioEntidad) {
        viewModelScope.launch {
            dao.insertarOActualizarRegistro(registro)
        }
    }

    fun eliminarRegistro(fecha: String) {
        viewModelScope.launch {
            dao.eliminarRegistro(fecha)
        }
    }
}