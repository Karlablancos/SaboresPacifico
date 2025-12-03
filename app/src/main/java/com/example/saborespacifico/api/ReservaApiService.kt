package com.example.saborespacifico.api

import retrofit2.Response
import retrofit2.http.*

interface ReservaApiService {

    // ========== AUTH ENDPOINTS ==========

    @POST("/api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("/api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("/api/auth/profile")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): Response<UserProfileResponse>

    // ========== RESERVAS ENDPOINTS ==========

    @POST("/api/reservas")
    suspend fun crearReserva(
        @Header("Authorization") token: String,
        @Body reserva: ReservaRequest
    ): Response<ReservaCreatedResponse>

    @GET("/api/reservas")
    suspend fun obtenerReservas(
        @Header("Authorization") token: String
    ): Response<ReservasListResponse>

    @GET("/api/reservas/{id}")
    suspend fun obtenerReserva(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<ReservaSingleResponse>

    @PUT("/api/reservas/{id}")
    suspend fun actualizarReserva(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body reserva: ReservaUpdateRequest
    ): Response<ReservaUpdatedResponse>

    @DELETE("/api/reservas/{id}")
    suspend fun eliminarReserva(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<DeleteResponse>

    // ========== SUGERENCIAS ENDPOINTS ==========

    @POST("/api/sugerencias")
    suspend fun enviarSugerencia(
        @Header("Authorization") token: String,
        @Body sugerencia: SugerenciaRequest
    ): Response<SugerenciaResponse>

    @GET("/api/sugerencias")
    suspend fun obtenerSugerencias(
        @Header("Authorization") token: String
    ): Response<SugerenciasListResponse>  // ✅ NUEVO

    @GET("/api/sugerencias/{id}")
    suspend fun obtenerSugerencia(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<SugerenciaSingleResponse>  // ✅ NUEVO
}

// ========== AUTH MODELS ==========

data class RegisterRequest(
    val name: String,
    val rut: String,  // ✅ NUEVO
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val message: String,
    val user: UserData,
    val token: String
)

data class UserData(
    val id: String,
    val name: String,
    val rut: String,  // ✅ NUEVO
    val email: String,
    val role: String
)

data class UserProfileResponse(
    val message: String,
    val user: UserData
)

// ========== RESERVAS MODELS ==========

data class ReservaRequest(
    val fecha: String,
    val hora: String,
    val personas: Int,
    val mensaje: String = ""
)

data class ReservaUpdateRequest(
    val fecha: String,
    val hora: String,
    val personas: Int,
    val mensaje: String = ""
)

data class ReservaResponse(
    val id: String,
    val nombreCompleto: String,
    val correo: String,
    val telefono: String = "",
    val fecha: String,
    val hora: String,
    val personas: Int,
    val mensaje: String,
    val estado: String,
    val createdAt: String? = null
)

data class ReservaCreatedResponse(
    val message: String,
    val reserva: ReservaResponse
)

data class ReservaSingleResponse(
    val message: String,
    val reserva: ReservaResponse
)

data class ReservaUpdatedResponse(
    val message: String,
    val reserva: ReservaResponse
)

data class ReservasListResponse(
    val message: String,
    val count: Int,
    val reservas: List<ReservaResponse>
)

data class DeleteResponse(
    val message: String,
    val id: String
)

// ========== SUGERENCIAS MODELS ==========

data class SugerenciaRequest(
    val descripcion: String,
    val fotoPlatillo: String? = null
)

data class SugerenciaResponse(
    val message: String,
    val sugerencia: SugerenciaData
)

// ✅ NUEVO: Para GET /sugerencias (lista)
data class SugerenciasListResponse(
    val message: String,
    val count: Int,
    val sugerencias: List<SugerenciaData>
)

// ✅ NUEVO: Para GET /sugerencias/:id (individual)
data class SugerenciaSingleResponse(
    val message: String,
    val sugerencia: SugerenciaData
)

// SugerenciaData actualizado con TODOS los campos
data class SugerenciaData(
    val id: String,
    val descripcion: String,
    val fotoPlatillo: String? = null,  // ✅ AGREGADO
    val nombreUsuario: String,
    val correoUsuario: String = "",  // ✅ AGREGADO
    val estado: String,  // ✅ AGREGADO
    val createdAt: String  // ✅ Cambiado de "fecha"
)