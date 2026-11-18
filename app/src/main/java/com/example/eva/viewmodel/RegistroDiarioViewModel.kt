
package com.example.eva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.data.local.BaseDeDatosEva
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroDiarioViewModel(
    aplicacion: Application
) : AndroidViewModel(aplicacion) {

    private val baseDeDatos =
        BaseDeDatosEva.obtenerBaseDeDatos(aplicacion)

    private val registroDao = baseDeDatos.registroDiarioDao()
    private val usuarioDao = baseDeDatos.usuarioDao()

    private val correoActivo = MutableStateFlow<String?>(null)

    private val _fechaInicioCiclo =
        MutableStateFlow("")

    val fechaInicioCiclo: StateFlow<String> =
        _fechaInicioCiclo.asStateFlow()

    private val _mensaje =
        MutableStateFlow<String?>(null)

    val mensaje: StateFlow<String?> =
        _mensaje.asStateFlow()

    val listaRegistros: StateFlow<List<RegistroDiarioEntidad>> =
        correoActivo
            .flatMapLatest { correo ->
                if (correo.isNullOrBlank()) {
                    flowOf(emptyList())
                } else {
                    registroDao.obtenerRegistrosDeUsuario(correo)
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun establecerUsuario(correo: String?) {
        val correoLimpio = correo
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.isNotBlank() }

        correoActivo.value = correoLimpio

        if (correoLimpio != null) {
            cargarFechaInicioCiclo(correoLimpio)
        } else {
            _fechaInicioCiclo.value = ""
        }
    }

    private fun cargarFechaInicioCiclo(correo: String) {
        viewModelScope.launch {
            val usuario =
                usuarioDao.obtenerUsuarioPorCorreo(correo)

            _fechaInicioCiclo.value =
                usuario?.fechaInicioCiclo ?: ""
        }
    }

    fun guardarFechaInicioCiclo(fecha: String) {
        viewModelScope.launch {
            val correo = correoActivo.value

            if (correo.isNullOrBlank()) {
                _mensaje.value = "Inicia sesión primero."
                return@launch
            }

            val fechaValida = runCatching {
                LocalDate.parse(fecha)
            }.getOrNull()

            if (fechaValida == null) {
                _mensaje.value = "La fecha no es válida."
                return@launch
            }

            if (fechaValida.isAfter(LocalDate.now())) {
                _mensaje.value =
                    "No puedes registrar una fecha futura."
                return@launch
            }

            usuarioDao.actualizarFechaInicioCiclo(
                correo,
                fecha
            )

            _fechaInicioCiclo.value = fecha
            _mensaje.value = "Fecha de inicio guardada."
        }
    }

    fun calcularDiaDelCiclo(): Int? {
        val fecha = runCatching {
            LocalDate.parse(_fechaInicioCiclo.value)
        }.getOrNull() ?: return null

        val hoy = LocalDate.now()

        if (fecha.isAfter(hoy)) return null

        return java.time.temporal.ChronoUnit.DAYS
            .between(fecha, hoy)
            .toInt() + 1
    }

    fun guardarRegistro(
        registro: RegistroDiarioEntidad
    ) {
        viewModelScope.launch {
            val correo = correoActivo.value

            if (correo.isNullOrBlank()) {
                _mensaje.value = "Inicia sesión primero."
                return@launch
            }

            val fecha = runCatching {
                LocalDate.parse(registro.fecha)
            }.getOrNull()

            if (fecha == null) {
                _mensaje.value = "La fecha no es válida."
                return@launch
            }

            if (fecha.isAfter(LocalDate.now())) {
                _mensaje.value =
                    "No puedes guardar registros futuros."
                return@launch
            }

            registroDao.insertarOActualizarRegistro(
                registro.copy(correoUsuario = correo)
            )

            _mensaje.value = "Registro guardado."
        }
    }

    fun eliminarRegistro(fecha: String) {
        viewModelScope.launch {
            val correo = correoActivo.value
                ?: return@launch

            registroDao.eliminarRegistro(
                correo,
                fecha
            )

            _mensaje.value = "Registro eliminado."
        }
    }

    fun eliminarTodosLosDatos() {
        viewModelScope.launch {
            val correo = correoActivo.value
                ?: return@launch

            registroDao.eliminarTodosLosRegistrosDeUsuario(
                correo
            )

            usuarioDao.actualizarFechaInicioCiclo(
                correo,
                ""
            )

            _fechaInicioCiclo.value = ""
            _mensaje.value = "Se eliminaron tus registros."
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
