package com.example.eva.data.local

import android.content.Context
import java.security.MessageDigest

class PreferenciasEstadisticas (context: Context) {

    private val preferencias =
        context.applicationContext.getSharedPreferences(
            "eva_preferencias_estadisticas",
            Context.MODE_PRIVATE
        )

    private fun claveDe(correo: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(
                correo.trim().lowercase()
                    .toByteArray(Charsets.UTF_8)
            )

        val resumen = bytes.joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }

        return "participacion_v1_$resumen"
    }

    fun obtenerDecision(correo: String): Boolean? {
        val clave = claveDe(correo)

        return if (preferencias.contains(clave)) {
            preferencias.getBoolean(clave, false)
        } else {
            null
        }
    }

    fun guardarDecision(
        correo: String,
        participar: Boolean
    ) {
        preferencias.edit()
            .putBoolean(claveDe(correo), participar)
            .apply()
    }

}