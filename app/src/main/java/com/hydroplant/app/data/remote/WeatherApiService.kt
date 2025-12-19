package com.hydroplant.app.data.remote

import com.hydroplant.app.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    // Open-Meteo no necesita API Key
    // Ejemplo: v1/forecast?latitude=-33.45&longitude=-70.66&current_weather=true
    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current_weather") current: Boolean = true
    ): WeatherResponse
}