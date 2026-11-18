package com.example.eva.data.Entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articulos_educativos")
data class ArticuloEducativoEntidad(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val contenido: String,
    @ColumnInfo(defaultValue = "'General'")
    val categoria: String = "General",
    @ColumnInfo(defaultValue = "''")
    val resumen: String = "",
    @ColumnInfo(defaultValue = "''")
    val imagenRuta: String = "",
    @ColumnInfo(defaultValue = "1")
    val publicado: Boolean = true
)
