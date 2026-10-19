package com.example.eva.viewmodel

import android.app.Application
import android.content.pm.ApplicationInfo
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.eva.data.Entity.UsuarioEntidad
import com.example.eva.data.local.BaseDeDatosEva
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
        rolUsuarioActual = usuario.rol
        return true
    }

    fun cerrarSesion() {
        correoUsuarioActual = null
        rolUsuarioActual = "USUARIO"
        limpiarMensajes()
    }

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

            val usuario =
                usuarioDao.obtenerUsuarioPorCorreo(correoLimpio)

            if (usuario == null ||
                !verificarContrasena(contrasena, usuario.contrasena)
            ) {
                _errorLogin.value =
                    "Correo o contraseña incorrectos."
                return@launch
            }

            // Actualiza contraseñas antiguas al formato más seguro.
            if (!usuario.contrasena.startsWith("PBKDF2:")) {
                usuarioDao.actualizarContrasena(
                    correoLimpio,
                    generarHash(contrasena)
                )
            }

            // Compatibilidad con registros creados por la versión anterior.
            registroDao.asignarRegistrosAntiguos(usuario.correo)

            correoUsuarioActual = usuario.correo
            rolUsuarioActual = usuario.rol

            _errorLogin.value = null
            onExito()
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
                    Regex(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
                    )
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
                    // SOLO para probar en un teléfono con APK de depuración.
                    // No se habilita en versiones release ni sirve como autorización de producción.
                    val esDepuracion = (getApplication<Application>().applicationInfo.flags and
                            ApplicationInfo.FLAG_DEBUGGABLE) != 0
                    val rolNuevo = if (esDepuracion && correoLimpio == "amaro@admin.com") {
                        "ADMIN"
                    } else {
                        "USUARIO"
                    }

                    usuarioDao.insertarUsuario(
                        UsuarioEntidad(
                            correo = correoLimpio,
                            contrasena = generarHash(contrasena),
                            nombre = nombreLimpio,
                            rol = rolNuevo
                        )
                    )

                    registroDao.asignarRegistrosAntiguos(
                        correoLimpio
                    )

                    correoUsuarioActual = correoLimpio
                    rolUsuarioActual = rolNuevo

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

    private fun generarHash(
        contrasena: String
    ): String {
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

    private fun verificarContrasena(
        entrada: String,
        almacenada: String
    ): Boolean {

        if (almacenada.startsWith("PBKDF2:")) {
            val partes = almacenada.split(":")

            if (partes.size != 4) return false

            val iteraciones =
                partes[1].toIntOrNull() ?: return false

            val sal =
                desdeHexadecimal(partes[2]) ?: return false

            val hashEsperado =
                desdeHexadecimal(partes[3]) ?: return false

            val especificacion = PBEKeySpec(
                entrada.toCharArray(),
                sal,
                iteraciones,
                hashEsperado.size * 8
            )

            val hashEntrada = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(especificacion)
                .encoded

            especificacion.clearPassword()

            return MessageDigest.isEqual(
                hashEsperado,
                hashEntrada
            )
        }

        // Compatibilidad con las contraseñas de versiones anteriores.
        val shaAnterior = MessageDigest
            .getInstance("SHA-256")
            .digest(entrada.toByteArray(Charsets.UTF_8))
            .joinToString("") {
                "%02x".format(it)
            }

        return almacenada == shaAnterior ||
                almacenada == entrada
    }

    private fun hexadecimal(
        bytes: ByteArray
    ): String {
        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }

    private fun desdeHexadecimal(
        texto: String
    ): ByteArray? {
        if (texto.length % 2 != 0) return null

        return runCatching {
            ByteArray(texto.length / 2) { indice ->
                texto.substring(
                    indice * 2,
                    indice * 2 + 2
                ).toInt(16).toByte()
            }
        }.getOrNull()
    }
}