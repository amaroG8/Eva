
package com.example.eva.network

import com.example.eva.network.dto.EducacionApi
import com.example.eva.network.dto.EstadisticasApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.getValue

object RetrofitClient {
    private const val BASE_URL = "https://eva-app.duckdns.org/"

    private const val EDUCACION_BASE_URL = "https://eva-app.duckdns.org/educacion/"

    private const val ESTADISTICAS_BASE_URL = "https://eva-app.duckdns.org/estadisticas/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val educacionApi: EducacionApi by lazy {
        Retrofit.Builder()
            .baseUrl(EDUCACION_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EducacionApi::class.java)
    }

    val estadisticasApi: EstadisticasApi by lazy {
        Retrofit.Builder()
            .baseUrl(ESTADISTICAS_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EstadisticasApi::class.java)
    }
}
