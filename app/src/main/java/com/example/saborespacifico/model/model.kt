package com.example.saborespacifico.model

import android.graphics.Bitmap

data class Reserva(
    val id: String,
    val nombreCompleto: String,
    val fecha: String,
    val hora: String,
    val personas: Int,
    val mensaje: String = "",
    val estado: EstadoReserva = EstadoReserva.CONFIRMADA
)

enum class EstadoReserva {
    PENDIENTE,
    CONFIRMADA,
    CANCELADA
}

// Ejemplos para testing (puedes eliminarlos después)
val reservasEjemplo = listOf(
    Reserva(
        id = "1",
        nombreCompleto = "Katy Cuestas",
        fecha = "2024-11-25",
        hora = "20:00",
        personas = 4,
        mensaje = "Mesa cerca de la ventana",
        estado = EstadoReserva.CONFIRMADA
    ),
    Reserva(
        id = "2",
        nombreCompleto = "Daniela Montefinale",
        fecha = "2024-11-25",
        hora = "19:30",
        personas = 2,
        mensaje = "",
        estado = EstadoReserva.PENDIENTE
    )
)