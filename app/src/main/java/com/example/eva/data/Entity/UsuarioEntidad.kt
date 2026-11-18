package com.example.eva.data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntidad(
    @PrimaryKey
    val correo: String,

    val contrasena: String,

    val nombre: String,

    // Todas las cuentas nuevas se crean como usuarios normales
    val rol: String = "USUARIO",

    // Fecha del inicio de la última menstruación
    val fechaInicioCiclo: String = ""
)