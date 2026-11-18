
package com.example.eva.network

import com.example.eva.network.dto.AuthResponse
import com.example.eva.network.dto.LoginRequest
import com.example.eva.network.dto.RegistroRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("api/prueba")
    suspend fun probarConexion(): Response<ResponseBody>

    @POST("api/auth/login")
    suspend fun iniciarSesion(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("api/auth/registro")
    suspend fun registrarUsuario(
        @Body request: RegistroRequest
    ): Response<AuthResponse>
}
