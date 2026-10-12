package com.example.eva.data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.jar.Attributes

@Entity(tableName = "usuarios")
data class UsuarioEntidad(
    @PrimaryKey val correo: String,
    val contrasena: String,
    val nombre: String
)