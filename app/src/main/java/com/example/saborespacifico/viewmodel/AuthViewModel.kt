package com.example.saborespacifico.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saborespacifico.api.LoginRequest
import com.example.saborespacifico.api.RegisterRequest
import com.example.saborespacifico.api.RetrofitClient
import com.example.saborespacifico.utils.TokenManager
import com.example.saborespacifico.utils.UserData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    /**
     * Verificar si hay sesión activa
     */
    fun checkLoginStatus(context: Context) {
        _isLoggedIn.value = TokenManager.isLoggedIn(context)
    }

    /**
     * Iniciar sesión
     */
    fun login(context: Context, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                val request = LoginRequest(email, password)
                val response = RetrofitClient.apiService.login(request)

                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!

                    // Guardar token y datos del usuario
                    TokenManager.saveToken(
                        context,
                        authResponse.token,
                        UserData(
                            id = authResponse.user.id,
                            name = authResponse.user.name,
                            rut = authResponse.user.rut,  // ✅ NUEVO
                            email = authResponse.user.email,
                            role = authResponse.user.role
                        )
                    )

                    _isLoggedIn.value = true
                    _authState.value = AuthState.Success(authResponse.message)
                } else {
                    _authState.value = AuthState.Error("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    /**
     * Registrar nuevo usuario
     */
    fun register(context: Context, name: String, rut: String, email: String, password: String) {  // ✅ Agregado rut
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                val request = RegisterRequest(name, rut, email, password)  // ✅ Agregado rut
                val response = RetrofitClient.apiService.register(request)

                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!

                    // Guardar token y datos del usuario
                    TokenManager.saveToken(
                        context,
                        authResponse.token,
                        UserData(
                            id = authResponse.user.id,
                            name = authResponse.user.name,
                            rut = authResponse.user.rut,  // ✅ NUEVO
                            email = authResponse.user.email,
                            role = authResponse.user.role
                        )
                    )

                    _isLoggedIn.value = true
                    _authState.value = AuthState.Success(authResponse.message)
                } else {
                    _authState.value = AuthState.Error("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    /**
     * Cerrar sesión
     */
    fun logout(context: Context) {
        TokenManager.clearToken(context)
        _isLoggedIn.value = false
        _authState.value = AuthState.Idle
    }

    /**
     * Resetear estado
     */
    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
}

/**
 * Estados de autenticación
 */
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}