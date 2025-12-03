package com.example.saborespacifico.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saborespacifico.api.ReservaRequest
import com.example.saborespacifico.api.ReservaUpdateRequest
import com.example.saborespacifico.api.RetrofitClient
import com.example.saborespacifico.model.Reserva
import com.example.saborespacifico.model.EstadoReserva
import com.example.saborespacifico.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReservaViewModel : ViewModel() {

    private val _formState = MutableStateFlow(FormularioReserva())
    val formState: StateFlow<FormularioReserva> = _formState.asStateFlow()

    private val _reservas = MutableStateFlow<List<Reserva>>(emptyList())
    val reservas: StateFlow<List<Reserva>> = _reservas.asStateFlow()

    private val _reservaActual = MutableStateFlow<Reserva?>(null)
    val reservaActual: StateFlow<Reserva?> = _reservaActual.asStateFlow()

    private val _reservaState = MutableStateFlow<ReservaState>(ReservaState.Idle)
    val reservaState: StateFlow<ReservaState> = _reservaState.asStateFlow()

    /**
     * Actualizar campo del formulario
     */
    fun updateFormField(field: String, value: String) {
        _formState.value = when (field) {
            "fecha" -> _formState.value.copy(fecha = value)
            "hora" -> _formState.value.copy(hora = value)
            "personas" -> _formState.value.copy(personas = value)
            "mensaje" -> _formState.value.copy(mensaje = value)
            else -> _formState.value
        }
    }

    /**
     * Cargar reservas del usuario desde el backend
     */
    fun cargarReservas(context: Context) {
        viewModelScope.launch {
            try {
                val token = TokenManager.getBearerToken(context)
                if (token == null) return@launch

                val response = RetrofitClient.apiService.obtenerReservas(token)

                if (response.isSuccessful && response.body() != null) {
                    val reservasResponse = response.body()!!.reservas

                    val reservasLocales = reservasResponse.map { r ->
                        Reserva(
                            id = r.id ?: "",
                            nombreCompleto = r.nombreCompleto,
                            fecha = r.fecha,
                            hora = r.hora,
                            personas = r.personas,
                            mensaje = r.mensaje,
                            estado = EstadoReserva.valueOf(r.estado)
                        )
                    }

                    _reservas.value = reservasLocales
                }
            } catch (e: Exception) {
                println("Error al cargar reservas: ${e.message}")
            }
        }
    }

    /**
     * Crear nueva reserva (sin datos personales, el backend los toma del token)
     */
    fun crearReserva(context: Context) {
        viewModelScope.launch {
            _reservaState.value = ReservaState.Loading

            try {
                val form = _formState.value

                // Validar campos
                if (form.fecha.isBlank() || form.hora.isBlank() || form.personas.isBlank()) {
                    _reservaState.value = ReservaState.Error("Todos los campos son obligatorios")
                    return@launch
                }

                // Crear request (solo datos de la reserva)
                val request = ReservaRequest(
                    fecha = form.fecha,
                    hora = form.hora,
                    personas = form.personas.toIntOrNull() ?: 1,
                    mensaje = form.mensaje
                )

                // Obtener token
                val token = TokenManager.getBearerToken(context)
                if (token == null) {
                    _reservaState.value = ReservaState.Error("No hay sesión activa")
                    return@launch
                }

                // Enviar al backend
                val response = RetrofitClient.apiService.crearReserva(token, request)

                if (response.isSuccessful && response.body() != null) {
                    val createdResponse = response.body()!!
                    val reservaResponse = createdResponse.reserva  // ✅ Acceder a .reserva

                    // Crear reserva local
                    val nuevaReserva = Reserva(
                        id = reservaResponse.id ?: "",
                        nombreCompleto = reservaResponse.nombreCompleto,
                        fecha = reservaResponse.fecha,
                        hora = reservaResponse.hora,
                        personas = reservaResponse.personas,
                        mensaje = reservaResponse.mensaje,
                        estado = EstadoReserva.valueOf(reservaResponse.estado)
                    )

                    _reservaActual.value = nuevaReserva
                    _reservaState.value = ReservaState.Success("Reserva creada exitosamente")

                    // Recargar lista de reservas
                    cargarReservas(context)

                } else {
                    _reservaState.value = ReservaState.Error("Error al crear reserva: ${response.message()}")
                }

            } catch (e: Exception) {
                _reservaState.value = ReservaState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    /**
     * Actualizar una reserva existente
     */
    fun actualizarReserva(context: Context, reservaId: String) {
        viewModelScope.launch {
            _reservaState.value = ReservaState.Loading

            try {
                val form = _formState.value

                val request = ReservaUpdateRequest(
                    fecha = form.fecha,
                    hora = form.hora,
                    personas = form.personas.toIntOrNull() ?: 1,
                    mensaje = form.mensaje
                )

                val token = TokenManager.getBearerToken(context)
                if (token == null) {
                    _reservaState.value = ReservaState.Error("No hay sesión activa")
                    return@launch
                }

                val response = RetrofitClient.apiService.actualizarReserva(token, reservaId, request)

                if (response.isSuccessful && response.body() != null) {
                    _reservaState.value = ReservaState.Success("Reserva actualizada exitosamente")
                    cargarReservas(context)
                } else {
                    _reservaState.value = ReservaState.Error("Error al actualizar reserva")
                }

            } catch (e: Exception) {
                _reservaState.value = ReservaState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    /**
     * Eliminar/Cancelar una reserva
     */
    fun eliminarReserva(context: Context, reservaId: String) {
        viewModelScope.launch {
            _reservaState.value = ReservaState.Loading

            try {
                val token = TokenManager.getBearerToken(context)
                if (token == null) {
                    _reservaState.value = ReservaState.Error("No hay sesión activa")
                    return@launch
                }

                val response = RetrofitClient.apiService.eliminarReserva(token, reservaId)

                if (response.isSuccessful) {
                    _reservaState.value = ReservaState.Success("Reserva cancelada exitosamente")
                    cargarReservas(context)
                } else {
                    _reservaState.value = ReservaState.Error("Error al cancelar reserva")
                }

            } catch (e: Exception) {
                _reservaState.value = ReservaState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    /**
     * Cargar datos de una reserva en el formulario para editar
     */
    fun cargarReservaParaEditar(reserva: Reserva) {
        _formState.value = FormularioReserva(
            fecha = reserva.fecha,
            hora = reserva.hora,
            personas = reserva.personas.toString(),
            mensaje = reserva.mensaje
        )
    }

    /**
     * Limpiar formulario
     */
    fun limpiarFormulario() {
        _formState.value = FormularioReserva()
    }

    /**
     * Establecer reserva actual para ver QR
     */
    fun verReserva(reserva: Reserva) {
        _reservaActual.value = reserva
    }

    /**
     * Limpiar reserva actual
     */
    fun limpiarReservaActual() {
        _reservaActual.value = null
    }

    /**
     * Resetear estado de reserva
     */
    fun resetReservaState() {
        _reservaState.value = ReservaState.Idle
    }
}

/**
 * Data class para el estado del formulario (SIN datos personales)
 */
data class FormularioReserva(
    val fecha: String = "",
    val hora: String = "",
    val personas: String = "",
    val mensaje: String = ""
)

/**
 * Estados de la reserva
 */
sealed class ReservaState {
    object Idle : ReservaState()
    object Loading : ReservaState()
    data class Success(val message: String) : ReservaState()
    data class Error(val message: String) : ReservaState()
}