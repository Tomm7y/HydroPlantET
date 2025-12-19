package com.hydroplant.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Backend Local (Cambia 10.0.2.2 por tu IP local si usas celular físico)
    private const val BASE_URL = "http://10.0.2.2:8081/"

    // API Pública y Gratuita
    private const val WEATHER_URL = "https://api.open-meteo.com/"

    val instance: HydroApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HydroApiService::class.java)
    }

    val weatherInstance: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(WEATHER_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}