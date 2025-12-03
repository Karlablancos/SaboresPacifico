package com.example.saborespacifico.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saborespacifico.api.RetrofitClient
import com.example.saborespacifico.api.SugerenciaRequest
import com.example.saborespacifico.model.EstadoSugerencia
import com.example.saborespacifico.model.Sugerencia
import com.example.saborespacifico.ui.components.bitmapToBase64
import com.example.saborespacifico.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SugerenciaViewModel : ViewModel() {

    private val _descripcion = MutableStateFlow("")
    val descripcion: StateFlow<String> = _descripcion.asStateFlow()

    private val _sugerenciaState = MutableStateFlow<SugerenciaState>(SugerenciaState.Idle)
    val sugerenciaState: StateFlow<SugerenciaState> = _sugerenciaState.asStateFlow()

    // ✅ NUEVO: Lista de sugerencias del usuario
    private val _sugerencias = MutableStateFlow<List<Sugerencia>>(emptyList())
    val sugerencias: StateFlow<List<Sugerencia>> = _sugerencias.asStateFlow()

    fun updateDescripcion(text: String) {
        _descripcion.value = text
    }

    // ✅ NUEVO: Cargar sugerencias del usuario
    fun cargarSugerencias(context: Context) {
        viewModelScope.launch {
            try {
                val token = TokenManager.getBearerToken(context)
                if (token == null) return@launch

                val response = RetrofitClient.apiService.obtenerSugerencias(token)

                if (response.isSuccessful && response.body() != null) {
                    val sugerenciasResponse = response.body()!!.sugerencias

                    val sugerenciasLocales = sugerenciasResponse.map { s ->
                        Sugerencia(
                            id = s.id,
                            descripcion = s.descripcion,
                            fotoPlatilloBase64 = s.fotoPlatillo,
                            nombreUsuario = s.nombreUsuario,
                            correoUsuario = s.correoUsuario,
                            estado = EstadoSugerencia.valueOf(s.estado),
                            createdAt = s.createdAt
                        )
                    }

                    _sugerencias.value = sugerenciasLocales
                }
            } catch (e: Exception) {
                println("Error al cargar sugerencias: ${e.message}")
            }
        }
    }

    fun enviarSugerencia(context: Context, fotoBitmap: Bitmap?) {
        viewModelScope.launch {
            _sugerenciaState.value = SugerenciaState.Loading

            try {
                val fotoBase64 = fotoBitmap?.let { bitmapToBase64(it) } ?: ""

                val request = SugerenciaRequest(
                    descripcion = _descripcion.value,
                    fotoPlatillo = fotoBase64
                )

                val token = TokenManager.getBearerToken(context)
                if (token == null) {
                    _sugerenciaState.value = SugerenciaState.Error("No hay sesión activa")
                    return@launch
                }

                val response = RetrofitClient.apiService.enviarSugerencia(token, request)

                if (response.isSuccessful) {
                    _sugerenciaState.value = SugerenciaState.Success("Sugerencia enviada exitosamente")
                    cargarSugerencias(context)  // ✅ Recargar lista
                } else {
                    _sugerenciaState.value = SugerenciaState.Error("Error al enviar sugerencia")
                }

            } catch (e: Exception) {
                _sugerenciaState.value = SugerenciaState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun resetState() {
        _sugerenciaState.value = SugerenciaState.Idle
    }
}

sealed class SugerenciaState {
    object Idle : SugerenciaState()
    object Loading : SugerenciaState()
    data class Success(val message: String) : SugerenciaState()
    data class Error(val message: String) : SugerenciaState()
}