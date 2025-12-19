package com.hydroplant.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydroplant.app.data.model.LoginRequest
import com.hydroplant.app.data.model.RegisterRequest
import com.hydroplant.app.data.model.UserResponse
import com.hydroplant.app.data.remote.HydroApiService
import com.hydroplant.app.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel(private val api: HydroApiService = RetrofitClient.instance) : ViewModel() {

    // LiveData para comunicar resultados a la Activity
    private val _loginResult = MutableLiveData<Result<UserResponse>>()
    val loginResult: LiveData<Result<UserResponse>> = _loginResult

    private val _registerResult = MutableLiveData<Result<UserResponse>>()
    val registerResult: LiveData<Result<UserResponse>> = _registerResult

    private val _validationError = MutableLiveData<String>()
    val validationError: LiveData<String> = _validationError

    fun login(user: String, pass: String) {
        if (user.isEmpty() || pass.isEmpty()) {
            _validationError.value = "Por favor completa los campos"
            return
        }

        viewModelScope.launch {
            try {
                val response = api.login(LoginRequest(user, pass))
                _loginResult.value = Result.success(response)
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            }
        }
    }

    fun register(user: String, pass: String) {
        if (user.isEmpty() || pass.isEmpty()) {
            _validationError.value = "Escribe usuario y contraseña"
            return
        }

        // --- VALIDACIONES DE SEGURIDAD ---
        if (pass.length < 8) {
            _validationError.value = "La contraseña debe tener mínimo 8 caracteres"
            return
        }
        if (!pass.any { it.isDigit() }) {
            _validationError.value = "La contraseña debe incluir al menos un número"
            return
        }
        // --------------------------------

        viewModelScope.launch {
            try {
                // Por defecto creamos como BASICO
                val response = api.register(RegisterRequest(user, pass, "BASICO"))
                _registerResult.value = Result.success(response)
            } catch (e: HttpException) {
                if (e.code() == 400) {
                    _registerResult.value = Result.failure(Exception("USER_EXISTS"))
                } else {
                    _registerResult.value = Result.failure(e)
                }
            } catch (e: Exception) {
                _registerResult.value = Result.failure(e)
            }
        }
    }

    fun resetPassword(user: String, pass: String) {
        if (pass.length < 8 || !pass.any { it.isDigit() }) {
            _validationError.value = "Contraseña insegura (Mín 8 caracteres + 1 número)"
            return
        }
        viewModelScope.launch {
            try {
                api.actualizarPassword(LoginRequest(user, pass))
                _validationError.value = "SUCCESS_RESET" // Usamos este canal para mensajes simples
            } catch (e: Exception) {
                _validationError.value = "Error al actualizar: ${e.message}"
            }
        }
    }
}