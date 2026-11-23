package com.example.eva.network.dto

data class ArticuloDto(
    val id: Long,
    val titulo: String,
    val resumen: String?,
    val contenido: String,
    val categoria: String,
    val imagenUrl: String?,
    val publicado: Boolean
)