package com.example.eva.network.dto

import com.example.eva.network.dto.ArticuloDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EducacionApi {

    // Endpoints públicos
    @GET("api/articulos")
    suspend fun obtenerArticulos(): List<ArticuloDto>

    @GET("api/articulos/{id}")
    suspend fun obtenerArticulo(
        @Path("id") id: Long
    ): ArticuloDto

    // Endpoints administrativos (requieren Basic Auth)
    @GET("api/admin/articulos")
    suspend fun obtenerArticulosAdmin(
        @Header("Authorization") authHeader: String
    ): List<ArticuloDto>

    @POST("api/admin/articulos")
    suspend fun crearArticulo(
        @Header("Authorization") authHeader: String,
        @Body articulo: ArticuloDto
    ): Response<ArticuloDto>

    @PUT("api/admin/articulos/{id}")
    suspend fun actualizarArticulo(
        @Header("Authorization") authHeader: String,
        @Path("id") id: Long,
        @Body articulo: ArticuloDto
    ): Response<ArticuloDto>

    @DELETE("api/admin/articulos/{id}")
    suspend fun eliminarArticulo(
        @Header("Authorization") authHeader: String,
        @Path("id") id: Long
    ): Response<Unit>
}