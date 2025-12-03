package com.example.saborespacifico.model

import android.graphics.Bitmap

data class Sugerencia(
    val id: String = "",
    val descripcion: String,
    val fotoPlatillo: Bitmap? = null,
    val fotoPlatilloBase64: String? = null,
    val nombreUsuario: String = "",
    val correoUsuario: String = "",
    val estado: EstadoSugerencia = EstadoSugerencia.RECIBIDA,  // ✅ Agregado
    val createdAt: String = ""  // ✅ Agregado (fecha de creación)
)

enum class EstadoSugerencia {
    RECIBIDA,
    EN_REVISION,
    RESUELTA
}