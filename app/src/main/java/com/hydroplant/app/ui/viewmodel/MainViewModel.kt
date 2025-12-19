package com.hydroplant.app.ui.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.*
import androidx.room.Room
import com.hydroplant.app.data.local.AppDatabase
import com.hydroplant.app.data.model.Cultivo
import com.hydroplant.app.data.remote.RetrofitClient
import com.hydroplant.app.data.repository.CultivoRepository
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(application, AppDatabase::class.java, "hydroplant-db")
        .fallbackToDestructiveMigration()
        .build()

    private val repository = CultivoRepository(db.cultivoDao(), RetrofitClient.instance)

    val cultivos = MutableLiveData<List<Cultivo>>()
    val clima = MutableLiveData<String>()
    val error = MutableLiveData<String>()

    private fun getRol(): String {
        val prefs = getApplication<Application>().getSharedPreferences("HydroPrefs", Context.MODE_PRIVATE)
        return prefs.getString("ROLE", "INVITADO") ?: "INVITADO"
    }

    fun cargarDatos(userId: Long) {
        viewModelScope.launch {
            try {
                val lista = repository.obtenerCultivos(userId)
                cultivos.postValue(lista)
            } catch (e: Exception) { error.postValue(e.message) }
        }
    }

    fun cargarClima(lat: Double = -33.4489, lon: Double = -70.6693, nombreCiudad: String = "") {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.weatherInstance.getWeather(lat, lon)
                val condicion = when(response.currentWeather.weatherCode) {
                    0 -> "Despejado ☀️"
                    in 1..3 -> "Nublado ☁️"
                    in 51..67 -> "Lluvia 🌧️"
                    else -> "Normal"
                }
                val prefijo = if (nombreCiudad.isNotEmpty()) "$nombreCiudad: " else ""
                clima.postValue("$prefijo${response.currentWeather.temperature}°C - $condicion")
            } catch (e: Exception) { clima.postValue("Clima no disponible") }
        }
    }

    // --- LÓGICA DE LÍMITES POR ROL ---
    fun agregarCultivo(cultivo: Cultivo, onSuccess: () -> Unit) {
        val rol = getRol().uppercase().trim()

        viewModelScope.launch {
            // Consultar cantidad actual en BD
            val listaActual = repository.obtenerCultivos(cultivo.usuarioId)
            val cantidad = listaActual.size

            Log.d("HydroRole", "Rol detectado: $rol | Cantidad actual: $cantidad")

            // Regla 1: INVITADO (Máx 3)
            if (rol == "INVITADO" && cantidad >= 3) {
                error.postValue("⚠️ Límite de Invitado (3 plantas) alcanzado.")
                return@launch
            }

            // Regla 2: BASICO (Máx 10)
            if (rol == "BASICO" && cantidad >= 10) {
                error.postValue("⚠️ Plan Básico lleno (10 plantas).")
                return@launch
            }

            // Regla 3: PREMIUM (Máx 25)
            if (rol == "PREMIUM" && cantidad >= 25) {
                error.postValue("⚠️ Límite Premium alcanzado (25 plantas).")
                return@launch
            }

            // NOTA: Si el rol es "ADMIN" (o cualquier otro),
            // pasa directo aquí sin restricciones.

            repository.guardarCultivo(cultivo)
            cargarDatos(cultivo.usuarioId)
            onSuccess()
        }
    }

    fun actualizarCultivo(cultivo: Cultivo) {
        viewModelScope.launch {
            repository.actualizarCultivo(cultivo)
            cargarDatos(cultivo.usuarioId)
        }
    }

    fun eliminarCultivo(cultivo: Cultivo) {
        viewModelScope.launch {
            repository.eliminarCultivo(cultivo)
            cargarDatos(cultivo.usuarioId)
        }
    }
}