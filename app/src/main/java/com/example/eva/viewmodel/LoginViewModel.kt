package com.example.eva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.UsuarioEntidad

import com.example.eva.data.local.BaseDeDatosEva
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {
    private val usuarioDao = BaseDeDatosEva.obtenerBaseDeDatos(aplicacion).usuarioDao()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin

    fun validarLogin(correo: String, contrasena: String, onExito: () -> Unit) {
        viewModelScope.launch {
            if (correo.isBlank() || contrasena.isBlank()) {
                _errorLogin.value = "Por favor completa todos los campos"
                return@launch
            }


            // ideal para pruebas locales rápidas (ej: prueba@eva.com / 1234)
            if (usuarioDao.obtenerUsuarioPorCorreo("prueba@eva.com") == null) {
                usuarioDao.insertarUsuario(
                    UsuarioEntidad(
                        correo = "prueba@eva.com",
                        contrasena = "1234",
                        nombre = "Administrador",

                    )
                )
            }


            val usuarioEncontrado = usuarioDao.obtenerUsuarioPorCorreo(correo)

            if (usuarioEncontrado != null && usuarioEncontrado.contrasena == contrasena) {
                _errorLogin.value = null
                onExito()
            } else {
                _errorLogin.value = "Correo o contraseña incorrectos"
            }
        }
    }
}