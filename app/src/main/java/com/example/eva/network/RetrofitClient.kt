
package com.example.eva.network

import com.example.eva.network.dto.EducacionApi
import com.example.eva.network.dto.EstadisticasApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.getValue

object RetrofitClient {


    private const val BASE_URL = "https://eva-app.duckdns.org/"
    private const val EDUCACION_BASE_URL = "https://eva-app.duckdns.org/educacion/"
    private const val ESTADISTICAS_BASE_URL = "https://eva-app.duckdns.org/estadisticas/"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val educacionApi: EducacionApi by lazy {
        Retrofit.Builder()
            .baseUrl(EDUCACION_BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EducacionApi::class.java)
    }

    val estadisticasApi: EstadisticasApi by lazy {
        Retrofit.Builder()
            .baseUrl(ESTADISTICAS_BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EstadisticasApi::class.java)
    }
}
