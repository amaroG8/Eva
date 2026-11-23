package com.example.eva.network.dto

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface EstadisticasApi {

    @GET("api/estado")
    suspend fun verificarEstado(): Response<ResponseBody>

    @POST("api/estadisticas/aportes")
    suspend fun enviarAporteAnonimo(
        @Body aporte: AporteRequestDto
    ): Response<ResumenResponseDto>

    @GET("api/admin/estadisticas/resumen")
    suspend fun obtenerResumenAdmin(
        @Header("Authorization") authHeader: String
    ): Response<ResumenResponseDto>
}