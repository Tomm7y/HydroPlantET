package com.hydroplant.app.data.remote

import com.hydroplant.app.data.model.*
import retrofit2.http.*

interface HydroApiService {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): UserResponse

    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): UserResponse

    @PUT("/api/auth/reset-password")
    suspend fun actualizarPassword(@Body request: LoginRequest): UserResponse

    // NUEVO: Actualizar Rol
    @PUT("/api/auth/role/{id}")
    suspend fun actualizarRol(@Path("id") id: Long, @Body request: RoleRequest): UserResponse

    @GET("/api/cultivos/usuario/{userId}")
    suspend fun getCultivos(@Path("userId") userId: Long): List<Cultivo>

    @POST("/api/cultivos")
    suspend fun crearCultivo(@Body cultivo: Cultivo): Cultivo

    @DELETE("/api/cultivos/{id}")
    suspend fun eliminarCultivo(@Path("id") id: Long)

    @PUT("/api/cultivos/{id}")
    suspend fun actualizarCultivo(@Path("id") id: Long, @Body cultivo: Cultivo): Cultivo
}