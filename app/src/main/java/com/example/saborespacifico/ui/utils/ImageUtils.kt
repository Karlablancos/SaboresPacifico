package com.example.saborespacifico.ui.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64

/**
 * Convierte una cadena Base64 a Bitmap
 */
fun base64ToBitmap(base64String: String?): Bitmap? {
    if (base64String.isNullOrEmpty()) return null

    return try {
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: Exception) {
        println("Error al convertir Base64 a Bitmap: ${e.message}")
        null
    }
}