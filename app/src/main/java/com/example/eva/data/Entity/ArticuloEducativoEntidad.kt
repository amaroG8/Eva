package com.example.eva.data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articulos_educativos")
data class ArticuloEducativoEntidad(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val contenido: String
)
