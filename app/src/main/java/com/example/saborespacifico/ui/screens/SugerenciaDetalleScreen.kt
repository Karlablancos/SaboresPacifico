package com.example.saborespacifico.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saborespacifico.model.EstadoSugerencia
import com.example.saborespacifico.model.Sugerencia
import com.example.saborespacifico.ui.theme.*
import com.example.saborespacifico.ui.utils.base64ToBitmap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SugerenciaDetalleScreen(
    sugerencia: Sugerencia,
    onBackClick: () -> Unit
) {
    val fotoBitmap: Bitmap? = base64ToBitmap(sugerencia.fotoPlatilloBase64)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detalle de Sugerencia",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Badge de estado
            val estadoColor = when (sugerencia.estado) {
                EstadoSugerencia.RECIBIDA -> PendienteAmarillo
                EstadoSugerencia.EN_REVISION -> DoradoRestaurante
                EstadoSugerencia.RESUELTA -> ConfirmadaVerde
            }

            Surface(
                color = estadoColor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, estadoColor),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    when (sugerencia.estado) {
                        EstadoSugerencia.RECIBIDA -> "RECIBIDA"
                        EstadoSugerencia.EN_REVISION -> "EN REVISIÓN"
                        EstadoSugerencia.RESUELTA -> "RESUELTA"
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = estadoColor
                )
            }

            // Fecha
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Superficie
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "📅",
                        fontSize = 24.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        Text(
                            "Fecha de envío",
                            fontSize = 14.sp,
                            color = TextoMutado
                        )
                        Text(
                            convertirFechaParaDetalle(sugerencia.createdAt.substringBefore("T")),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoBlanco
                        )
                    }
                }
            }

            // Descripción
            Text(
                "Descripción",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DoradoClaro
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Superficie
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    sugerencia.descripcion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    fontSize = 16.sp,
                    color = TextoBlanco,
                    lineHeight = 24.sp
                )
            }

            // Foto del platillo
            Text(
                "Foto del platillo",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DoradoClaro
            )

            if (fotoBitmap != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Superficie
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Image(
                        bitmap = fotoBitmap.asImageBitmap(),
                        contentDescription = "Foto del platillo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Superficie
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No se pudo cargar la imagen",
                            color = TextoMutado,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Información adicional
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Superficie.copy(alpha = 0.5f)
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
                        "ℹ️ Información",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DoradoClaro
                    )
                    Text(
                        "Tu sugerencia ha sido ${when(sugerencia.estado) {
                            EstadoSugerencia.RECIBIDA -> "recibida y será revisada pronto"
                            EstadoSugerencia.EN_REVISION -> "puesta en revisión por nuestro equipo"
                            EstadoSugerencia.RESUELTA -> "resuelta. Gracias por tu feedback"
                        }}.",
                        fontSize = 14.sp,
                        color = TextoMutado,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Convierte fecha de YYYY-MM-DD a DD-MM-YYYY
 */
private fun convertirFechaParaDetalle(fecha: String): String {
    val partes = fecha.split("-")
    return if (partes.size == 3) {
        "${partes[2]}-${partes[1]}-${partes[0]}"
    } else {
        fecha
    }
}