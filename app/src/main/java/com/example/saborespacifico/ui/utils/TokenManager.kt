package com.example.saborespacifico.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Gestor de tokens JWT y datos de sesión
 */
object TokenManager {

    private const val PREF_NAME = "sabores_pacifico_prefs"
    private const val KEY_TOKEN = "auth_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_RUT = "user_rut"  // ✅ NUEVO
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_ROLE = "user_role"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Guardar token y datos del usuario
     */
    fun saveToken(context: Context, token: String, userData: UserData) {
        getPreferences(context).edit().apply {
            putString(KEY_TOKEN, token)
            putString(KEY_USER_ID, userData.id)
            putString(KEY_USER_NAME, userData.name)
            putString(KEY_USER_RUT, userData.rut)  // ✅ NUEVO
            putString(KEY_USER_EMAIL, userData.email)
            putString(KEY_USER_ROLE, userData.role)
            apply()
        }
    }

    /**
     * Obtener token guardado
     */
    fun getToken(context: Context): String? {
        return getPreferences(context).getString(KEY_TOKEN, null)
    }

    /**
     * Obtener token con formato Bearer
     */
    fun getBearerToken(context: Context): String? {
        val token = getToken(context)
        return if (token != null) "Bearer $token" else null
    }

    /**
     * Verificar si hay sesión activa
     */
    fun isLoggedIn(context: Context): Boolean {
        return getToken(context) != null
    }

    /**
     * Obtener datos del usuario
     */
    fun getUserData(context: Context): UserData? {
        val prefs = getPreferences(context)
        val id = prefs.getString(KEY_USER_ID, null)
        val name = prefs.getString(KEY_USER_NAME, null)
        val rut = prefs.getString(KEY_USER_RUT, null)  // ✅ NUEVO
        val email = prefs.getString(KEY_USER_EMAIL, null)
        val role = prefs.getString(KEY_USER_ROLE, null)

        return if (id != null && name != null && rut != null && email != null && role != null) {  // ✅ Agregada validación de rut
            UserData(id, name, rut, email, role)  // ✅ Agregado rut
        } else {
            null
        }
    }

    /**
     * Cerrar sesión
     */
    fun clearToken(context: Context) {
        getPreferences(context).edit().clear().apply()
    }
}

// Data class para UserData
data class UserData(
    val id: String,
    val name: String,
    val rut: String,  // ✅ NUEVO
    val email: String,
    val role: String
)