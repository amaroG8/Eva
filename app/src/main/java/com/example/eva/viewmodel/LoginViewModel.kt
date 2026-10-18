
package com.example.eva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.UsuarioEntidad
import com.example.eva.data.local.BaseDeDatosEva
import java.security.MessageDigest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarioDao =
        BaseDeDatosEva.obtenerBaseDeDatos(aplicacion).usuarioDao()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin

    private val _mensajeRegistro = MutableStateFlow<String?>(null)
    val mensajeRegistro: StateFlow<String?> = _mensajeRegistro

    fun validarLogin(
        correo: String,
        contrasena: String,
        onExito: () -> Unit
    ) {
        viewModelScope.launch {
            val correoLimpio = correo.trim().lowercase()

            if (correoLimpio.isBlank() || contrasena.isBlank()) {
                _errorLogin.value = "Completa todos los campos."
                return@launch
            }

            val usuario = usuarioDao.obtenerUsuarioPorCorreo(correoLimpio)

            if (usuario == null) {
                _errorLogin.value = "Correo o contraseña incorrectos."
                return@launch
            }

            val hashIngresado = generarHash(contrasena)

            // Permite validar usuarios antiguos creados antes de este cambio.
            val contrasenaCorrecta =
                usuario.contrasena == hashIngresado ||
                        usuario.contrasena == contrasena

            if (contrasenaCorrecta) {
                // Actualiza contraseñas antiguas que estaban guardadas en texto.
                if (usuario.contrasena == contrasena) {
                    usuarioDao.insertarUsuario(
                        usuario.copy(contrasena = hashIngresado)
                    )
                }

                _errorLogin.value = null
                onExito()
            } else {
                _errorLogin.value = "Correo o contraseña incorrectos."
            }
        }
    }

    fun registrarUsuario(
        nombre: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String,
        onExito: () -> Unit
    ) {
        viewModelScope.launch {
            val nombreLimpio = nombre.trim()
            val correoLimpio = correo.trim().lowercase()

            when {
                nombreLimpio.isBlank() ||
                        correoLimpio.isBlank() ||
                        contrasena.isBlank() ||
                        confirmarContrasena.isBlank() -> {
                    _mensajeRegistro.value =
                        "Completa todos los campos."
                }

                !correoLimpio.matches(
                    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                ) -> {
                    _mensajeRegistro.value =
                        "Ingresa un correo electrónico válido."
                }

                contrasena.length < 8 -> {
                    _mensajeRegistro.value =
                        "La contraseña debe tener al menos 8 caracteres."
                }

                contrasena != confirmarContrasena -> {
                    _mensajeRegistro.value =
                        "Las contraseñas no coinciden."
                }

                usuarioDao.obtenerUsuarioPorCorreo(correoLimpio) != null -> {
                    _mensajeRegistro.value =
                        "Ya existe una cuenta con ese correo."
                }

                else -> {
                    usuarioDao.insertarUsuario(
                        UsuarioEntidad(
                            correo = correoLimpio,
                            contrasena = generarHash(contrasena),
                            nombre = nombreLimpio
                        )
                    )

                    _mensajeRegistro.value = null
                    _errorLogin.value = null
                    onExito()
                }
            }
        }
    }

    fun limpiarMensajes() {
        _errorLogin.value = null
        _mensajeRegistro.value = null
    }

    private fun generarHash(contrasena: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(contrasena.toByteArray(Charsets.UTF_8))

        return bytes.joinToString("") { byte ->
            "%02x".format(byte)
        }
    }
}
