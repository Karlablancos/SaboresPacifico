package com.example.saborespacifico.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Colores del restaurante
val DoradoRestaurante = Color(0xFFD4AF37)
val DoradoOscuro = Color(0xFFB89224)
val DoradoClaro = Color(0xFFF3E6BA)
val NegroFondo = Color(0xFF0B0B0B)
val Superficie = Color(0xFF121212)
val TextoBlanco = Color(0xFFF3F3F3)
val TextoMutado = Color(0xFFCFC8B9)

// Estados
val ConfirmadaVerde = Color(0xFF5CB85C)
val PendienteAmarillo = Color(0xFFF0AD4E)
val CanceladaRojo = Color(0xFFD9534F)

private val LightColors = lightColorScheme(
    primary = DoradoRestaurante,
    onPrimary = TextoBlanco,
    secondary = DoradoOscuro,
    onSecondary = TextoBlanco,
    background = Superficie,
    onBackground = TextoBlanco,
    surface = Superficie,
    onSurface = TextoBlanco,
    error = CanceladaRojo
)

private val DarkColors = darkColorScheme(
    primary = DoradoRestaurante,
    onPrimary = TextoBlanco,
    secondary = DoradoOscuro,
    onSecondary = TextoBlanco,
    background = NegroFondo,
    onBackground = TextoBlanco,
    surface = NegroFondo,
    onSurface = TextoBlanco,
    error = CanceladaRojo
)




@Composable
fun SaboresPacificoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    // Si tu Type.kt expone "Typography", esto compila directo.
    // Si el nombre es distinto, cámbialo aquí.
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}