package com.example.eva.network.dto

data class ResumenResponseDto (
    val aportesDePrueba: Long,
    val totalObservaciones: Long,
    val sinHelechos: Long,
    val helechos: Long,
    val helechosMarcados: Long,
    val porcentajeSinHelechos: Double,
    val porcentajeHelechos: Double,
    val porcentajeHelechosMarcados: Double
)