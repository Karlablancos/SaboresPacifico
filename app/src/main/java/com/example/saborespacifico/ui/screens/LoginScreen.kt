package com.example.saborespacifico.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saborespacifico.R
import com.example.saborespacifico.ui.theme.*

@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
    onVerCartaClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Imagen de fondo (cena_romantica)
        Image(
            painter = painterResource(id = R.drawable.cena_romantica),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Overlay oscuro
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.7f),
                            Color.Black.copy(alpha = 0.5f),
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )

        // Logo pequeño arriba a la izquierda
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier
                .padding(24.dp)
                .size(100.dp)
                .align(Alignment.TopStart),
            contentScale = ContentScale.Fit
        )

        // Contenido central
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Espaciador para subir los botones
            Spacer(modifier = Modifier.weight(0.3f))

            // Botón INGRESAR
            Button(
                onClick = onLoginClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DoradoRestaurante,
                    contentColor = NegroFondo
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(8.dp)
            ) {
                Text(
                    "INGRESAR",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón VER CARTA
            OutlinedButton(
                onClick = onVerCartaClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DoradoRestaurante
                ),
                border = androidx.compose.foundation.BorderStroke(2.dp, DoradoRestaurante),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "VER CARTA",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Texto informativo
            Text(
                "Sistema de Reservas",
                fontSize = 14.sp,
                color = TextoMutado
            )

            Spacer(modifier = Modifier.weight(0.7f))
        }
    }
}