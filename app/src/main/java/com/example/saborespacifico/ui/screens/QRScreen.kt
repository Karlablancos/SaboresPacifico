package com.example.saborespacifico.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saborespacifico.model.Reserva
import com.example.saborespacifico.ui.theme.*
import com.example.saborespacifico.ui.utils.QRGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRScreen(
    reserva: Reserva,
    onBackClick: () -> Unit
) {
    val qrBitmap = remember(reserva) {
        QRGenerator.generateQRFromReserva(reserva, 512)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Código QR - Reserva",
                        fontWeight = FontWeight.Bold,
                        color = DoradoRestaurante
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = DoradoRestaurante
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Superficie
                )
            )
        },
        containerColor = NegroFondo
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "¡Reserva Confirmada!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = ConfirmadaVerde
            )

            Text(
                "Presenta este código QR al llegar al restaurante",
                fontSize = 14.sp,
                color = TextoMutado,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // QR Code
            Card(
                modifier = Modifier.size(300.dp),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.ui.graphics.Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Código QR de la reserva",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Detalles de la reserva
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Superficie
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Detalles de la Reserva",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DoradoClaro
                    )

                    Divider(color = TextoMutado.copy(alpha = 0.3f))

                    DetalleRow("Cliente:", reserva.nombreCompleto)
                    DetalleRow("Fecha:", reserva.fecha)
                    DetalleRow("Hora:", reserva.hora)
                    DetalleRow("Personas:", reserva.personas.toString())

                    if (reserva.mensaje.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Mensaje:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DoradoClaro
                        )
                        Text(
                            reserva.mensaje,
                            fontSize = 14.sp,
                            color = TextoMutado
                        )
                    }
                }
            }

            // Botón volver al inicio
            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DoradoRestaurante,
                    contentColor = NegroFondo
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "VOLVER AL INICIO",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DetalleRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = DoradoClaro
        )
        Text(
            value,
            fontSize = 14.sp,
            color = TextoBlanco
        )
    }
}
