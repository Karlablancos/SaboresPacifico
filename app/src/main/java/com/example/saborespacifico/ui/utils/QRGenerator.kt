package com.example.saborespacifico.ui.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.example.saborespacifico.model.Reserva

object QRGenerator {

    /**
     * Genera un código QR a partir de los datos de una reserva
     * @param reserva Objeto con los datos de la reserva
     * @param size Tamaño del QR en píxeles (por defecto 512)
     * @return Bitmap con el código QR generado
     */
    fun generateQRFromReserva(reserva: Reserva, size: Int = 512): Bitmap {
        // Crear texto con los datos de la reserva
        val qrContent = buildString {
            appendLine("=== RESERVA SABORES DEL PACÍFICO ===")
            appendLine()
            appendLine("Reserva ID: ${reserva.id}")
            appendLine("Cliente: ${reserva.nombreCompleto}")
            appendLine("Fecha: ${reserva.fecha}")
            appendLine("Hora: ${reserva.hora}")
            appendLine("Personas: ${reserva.personas}")
            appendLine("Estado: ${reserva.estado}")
            appendLine()
            appendLine("Contacto:")
            if (reserva.mensaje.isNotEmpty()) {
                appendLine()
                appendLine("Mensaje: ${reserva.mensaje}")
            }
        }

        return generateQR(qrContent, size)
    }

    /**
     * Genera un código QR a partir de texto
     * @param content Texto a codificar
     * @param size Tamaño del QR en píxeles
     * @return Bitmap con el código QR
     */
    fun generateQR(content: String, size: Int = 512): Bitmap {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)

        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(
                    x,
                    y,
                    if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                )
            }
        }

        return bitmap
    }
}
