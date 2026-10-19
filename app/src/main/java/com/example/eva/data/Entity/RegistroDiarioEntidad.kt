package com.example.eva.data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registros_diarios")
data class RegistroDiarioEntidad(
    @PrimaryKey val fecha: String, // Formato "YYYY-MM-DD"
    val patronCristalizacion: String,
    val dolorMenstrual: Boolean,
    val sensibilidad: Boolean,
    val dolorAbdominal: Boolean,
    val tipoFlujo: String,
    val emocion: String,
    val temperatura: Float,
    val nivelAnsiedad: Int,  // Deslizador de 1 a 10
    val clima: String,
    val notasLibres: String,
    val rutasFotos: String
)