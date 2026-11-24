
package com.example.eva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.UsuarioEntidad
import com.example.eva.data.local.BaseDeDatosEva
import com.example.eva.network.RetrofitClient
import com.example.eva.network.dto.LoginRequest
import com.example.eva.network.dto.RegistroRequest
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    aplicacion: Application
) : AndroidViewModel(aplicacion) {

    private val baseDeDatos =
        BaseDeDatosEva.obtenerBaseDeDatos(aplicacion)

    private val usuarioDao = baseDeDatos.usuarioDao()
    private val registroDao = baseDeDatos.registroDiarioDao()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin

    private val _mensajeRegistro = MutableStateFlow<String?>(null)
    val mensajeRegistro: StateFlow<String?> = _mensajeRegistro

    var correoUsuarioActual: String? = null
        private set

    var rolUsuarioActual: String = "USUARIO"
        private set

    suspend fun restaurarSesion(correo: String?): Boolean {
        val correoNormalizado = correo?.trim()?.lowercase()

        if (correoNormalizado.isNullOrBlank()) return false

        val usuario = usuarioDao.obtenerUsuarioPorCorreo(correoNormalizado)
            ?: return false

        correoUsuarioActual = usuario.correo
        rolUsuarioActual = resolverRol(usuario.correo)

        return true
    }

    fun cerrarSesion() {
        correoUsuarioActual = null
        rolUsuarioActual = "USUARIO"
        limpiarMensajes()
    }

    // INICIO DE SESION EN AWS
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

            try {
                val respuesta = RetrofitClient.api.iniciarSesion(
                    LoginRequest(
                        correo = correoLimpio,
                        password = contrasena
                    )
                )

                if (!respuesta.isSuccessful) {
                    _errorLogin.value = when (respuesta.code()) {
                        401 -> "Correo o contraseña incorrectos."
                        400 -> "Los datos ingresados no son válidos."
                        else -> "No se pudo iniciar sesión. Inténtalo nuevamente."
                    }
                    return@launch
                }

                val datosUsuario = respuesta.body()

                if (datosUsuario == null) {
                    _errorLogin.value = "El servidor devolvió una respuesta vacía."
                    return@launch
                }

                val rolAsignado = resolverRol(correoLimpio)
                val usuarioLocal =
                    usuarioDao.obtenerUsuarioPorCorreo(correoLimpio)

                if (usuarioLocal == null) {
                    usuarioDao.insertarUsuario(
                        UsuarioEntidad(
                            correo = datosUsuario.correo,
                            contrasena = generarHash(contrasena),
                            nombre = datosUsuario.nombre,
                            rol = rolAsignado
                        )
                    )
                }

                val usuarioGuardado =
                    usuarioDao.obtenerUsuarioPorCorreo(correoLimpio)

                if (usuarioGuardado == null) {
                    _errorLogin.value =
                        "No se pudieron guardar los datos del usuario."
                    return@launch
                }

                registroDao.asignarRegistrosAntiguos(usuarioGuardado.correo)

                correoUsuarioActual = usuarioGuardado.correo
                rolUsuarioActual = rolAsignado

                _errorLogin.value = null
                _mensajeRegistro.value = null

                onExito()

            } catch (e: IOException) {
                _errorLogin.value =
                    "No se pudo conectar con el servidor. Revisa tu conexión a Internet."
            } catch (e: Exception) {
                _errorLogin.value =
                    "Ocurrió un error al iniciar sesión. Inténtalo nuevamente."
            }
        }
    }

    // REGISTRO DE USUARIOS EN AWS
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
                    return@launch
                }

                !correoLimpio.matches(
                    Regex(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
                    )
                ) -> {

                    _mensajeRegistro.value =
                        "Ingresa un correo electrónico válido."
                    return@launch
                }

                contrasena.length < 8 -> {
                    _mensajeRegistro.value =
                        "La contraseña debe tener al menos 8 caracteres."
                    return@launch
                }

                contrasena != confirmarContrasena -> {
                    _mensajeRegistro.value =
                        "Las contraseñas no coinciden."
                    return@launch
                }

                usuarioDao.obtenerUsuarioPorCorreo(correoLimpio) != null -> {
                    _mensajeRegistro.value =
                        "Ya existe una cuenta con ese correo."
                    return@launch
                }
            }

            try {
                // Enviar los datos al backend
                val respuesta = RetrofitClient.api.registrarUsuario(
                    RegistroRequest(
                        nombre = nombreLimpio,
                        correo = correoLimpio,
                        password = contrasena
                    )
                )

                if (!respuesta.isSuccessful) {
                    _mensajeRegistro.value = when (respuesta.code()) {
                        409 -> "Ya existe una cuenta con ese correo."
                        400 -> "Los datos ingresados no son válidos."
                        else -> "No se pudo registrar la cuenta. Inténtalo nuevamente."
                    }
                    return@launch
                }

                val datosUsuario = respuesta.body()

                if (datosUsuario == null) {
                    _mensajeRegistro.value =
                        "El servidor devolvió una respuesta vacía."
                    return@launch
                }

                val rolAsignado = resolverRol(correoLimpio)

                // Guardar el usuario en Room después de registrarlo en AWS.
                usuarioDao.insertarUsuario(
                    UsuarioEntidad(
                        correo = datosUsuario.correo,
                        contrasena = generarHash(contrasena),
                        nombre = datosUsuario.nombre,
                        rol = rolAsignado
                    )
                )

                registroDao.asignarRegistrosAntiguos(correoLimpio)

                correoUsuarioActual = correoLimpio
                rolUsuarioActual = rolAsignado

                _mensajeRegistro.value = null
                _errorLogin.value = null

                onExito()

            } catch (e: IOException) {
                _mensajeRegistro.value =
                    "No se pudo conectar con el servidor. Revisa tu conexión a Internet."
            } catch (e: Exception) {
                _mensajeRegistro.value =
                    "Ocurrió un error al registrar la cuenta. Inténtalo nuevamente."
            }
        }
    }

    fun limpiarMensajes() {
        _errorLogin.value = null
        _mensajeRegistro.value = null
    }

    private fun resolverRol(correo: String): String {
        return if (correo.trim().equals("prueba@admin.com", ignoreCase = true)) {
            "ADMIN"
        } else {
            "USUARIO"
        }
    }

    private fun generarHash(contrasena: String): String {
        val iteraciones = 120_000

        val sal = ByteArray(16).also {
            SecureRandom().nextBytes(it)
        }

        val especificacion = PBEKeySpec(
            contrasena.toCharArray(),
            sal,
            iteraciones,
            256
        )

        val hash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(especificacion)
            .encoded

        especificacion.clearPassword()

        return "PBKDF2:$iteraciones:${hexadecimal(sal)}:${hexadecimal(hash)}"
    }

    private fun hexadecimal(bytes: ByteArray): String {
        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }
}
