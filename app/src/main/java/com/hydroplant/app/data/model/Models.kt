package com.hydroplant.app.data.model

import com.google.gson.annotations.SerializedName

// USUARIOS
data class UserResponse(
    val id: Long,
    val username: String,
    val rol: String
)

data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(val username: String, val password: String, val rol: String)

// NUEVO: Para enviar solo el rol
data class RoleRequest(val rol: String)

// CLIMA
data class WeatherResponse(
    @SerializedName("current_weather")
    val currentWeather: CurrentWeather
)

data class CurrentWeather(
    val temperature: Double,
    @SerializedName("weathercode")
    val weatherCode: Int,
    val windspeed: Double
)