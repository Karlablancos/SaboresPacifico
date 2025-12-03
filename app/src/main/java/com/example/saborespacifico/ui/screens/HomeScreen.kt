package com.example.saborespacifico.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saborespacifico.R
import com.example.saborespacifico.model.Reserva
import com.example.saborespacifico.model.EstadoReserva
import com.example.saborespacifico.model.EstadoSugerencia
import com.example.saborespacifico.model.Sugerencia
import com.example.saborespacifico.ui.theme.*
import com.example.saborespacifico.viewmodel.AuthViewModel
import com.example.saborespacifico.viewmodel.ReservaViewModel
import com.example.saborespacifico.viewmodel.SugerenciaViewModel
import com.example.saborespacifico.utils.TokenManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    reservaViewModel: ReservaViewModel,
    sugerenciaViewModel: SugerenciaViewModel,
    onNuevaReserva: () -> Unit,
    onVerCarta: () -> Unit,
    onSugerencias: () -> Unit,
    onVerReserva: (Reserva) -> Unit,
    onEditarReserva: (Reserva) -> Unit,
    onVerSugerencia: (Sugerencia) -> Unit,
    onLogout: () -> Unit  // ✅ NUEVO PARÁMETRO
) {
    val context = LocalContext.current
    val reservas by reservaViewModel.reservas.collectAsState()
    val sugerencias by sugerenciaViewModel.sugerencias.collectAsState()
    val userData = TokenManager.getUserData(context)

    var showDeleteDialog by remember { mutableStateOf(false) }
    var reservaToDelete by remember { mutableStateOf<Reserva?>(null) }

    // Cargar reservas y sugerencias al iniciar
    LaunchedEffect(Unit) {
        reservaViewModel.cargarReservas(context)
        sugerenciaViewModel.cargarSugerencias(context)
    }

    if (showDeleteDialog && reservaToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Cancelar Reserva") },
            text = { Text("¿Estás seguro de que deseas cancelar esta reserva?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        reservaViewModel.eliminarReserva(context, reservaToDelete!!.id.toString())
                        showDeleteDialog = false
                        reservaToDelete = null
                    }
                ) {
                    Text("Cancelar Reserva", color = CanceladaRojo)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Volver")
                }
            }
        )
    }

    // BOX CON IMAGEN DE FONDO
    Box(modifier = Modifier.fillMaxSize()) {
        // Imagen de fondo
        Image(
            painter = painterResource(id = R.drawable.fondo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Overlay oscuro semitransparente
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
        )

        // Contenido del Home
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Sabores del Pacífico",
                                fontWeight = FontWeight.Bold,
                                color = DoradoRestaurante,
                                fontSize = 18.sp
                            )
                            userData?.let {
                                Text(
                                    "Hola, ${it.name}! 👋",
                                    fontSize = 14.sp,
                                    color = TextoMutado
                                )
                            }
                        }
                    },
                    actions = {
                        TextButton(onClick = {
                            authViewModel.logout(context)
                            onLogout()  // ✅ AGREGADO
                        }) {
                            Text("Cerrar Sesión", color = DoradoClaro)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Superficie.copy(alpha = 0.95f)
                    )
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // BOTONES PRINCIPALES
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Botón NUEVA RESERVA
                        Button(
                            onClick = onNuevaReserva,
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
                                "🍽️ NUEVA RESERVA",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Botón VER CARTA
                        OutlinedButton(
                            onClick = onVerCarta,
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
                                "📖 VER CARTA",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Botón SUGERENCIAS
                        OutlinedButton(
                            onClick = onSugerencias,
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
                                "💬 SUGERENCIAS Y/O RECLAMOS",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    Divider(color = TextoMutado.copy(alpha = 0.3f))
                }

                // MIS RESERVAS
                item {
                    Text(
                        "Mis Reservas",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DoradoClaro
                    )
                }

                if (reservas.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Superficie.copy(alpha = 0.9f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "No tienes reservas aún. ¡Crea tu primera reserva!",
                                modifier = Modifier.padding(24.dp),
                                color = TextoMutado,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    items(reservas) { reserva ->
                        ReservaCard(
                            reserva = reserva,
                            onVerClick = { onVerReserva(reserva) },
                            onEditarClick = { onEditarReserva(reserva) },
                            onEliminarClick = {
                                reservaToDelete = reserva
                                showDeleteDialog = true
                            }
                        )
                    }
                }

                // SEPARADOR
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = TextoMutado.copy(alpha = 0.3f))
                }

                // MIS SUGERENCIAS
                item {
                    Text(
                        "Mis Sugerencias",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DoradoClaro
                    )
                }

                if (sugerencias.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Superficie.copy(alpha = 0.9f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "No has enviado sugerencias aún.",
                                modifier = Modifier.padding(24.dp),
                                color = TextoMutado,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    items(sugerencias) { sugerencia ->
                        SugerenciaCard(
                            sugerencia = sugerencia,
                            onVerClick = { onVerSugerencia(sugerencia) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReservaCard(
    reserva: Reserva,
    onVerClick: () -> Unit,
    onEditarClick: () -> Unit,
    onEliminarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Superficie.copy(alpha = 0.95f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "📅 ${convertirFechaADisplay(reserva.fecha)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoBlanco
                    )
                    Text(
                        "🕐 ${reserva.hora}",
                        fontSize = 14.sp,
                        color = TextoMutado
                    )
                    Text(
                        "👥 ${reserva.personas} personas",
                        fontSize = 14.sp,
                        color = TextoMutado
                    )
                    if (reserva.mensaje.isNotBlank()) {
                        Text(
                            "💬 ${reserva.mensaje}",
                            fontSize = 12.sp,
                            color = TextoMutado,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Badge de estado
                val estadoColor = when (reserva.estado) {
                    EstadoReserva.CONFIRMADA -> ConfirmadaVerde
                    EstadoReserva.PENDIENTE -> PendienteAmarillo
                    EstadoReserva.CANCELADA -> CanceladaRojo
                }

                Surface(
                    color = estadoColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, estadoColor)
                ) {
                    Text(
                        reserva.estado.name,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = estadoColor
                    )
                }
            }

            // Botones de acción
            if (reserva.estado != EstadoReserva.CANCELADA) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onVerClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DoradoRestaurante
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DoradoRestaurante)
                    ) {
                        Text("Ver QR", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onEditarClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PendienteAmarillo
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PendienteAmarillo)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Editar", fontSize = 12.sp)
                    }

                    IconButton(onClick = onEliminarClick) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Cancelar",
                            tint = CanceladaRojo
                        )
                    }
                }
            }
        }
    }
}

// Card para sugerencias con botón "Ver detalle"
@Composable
fun SugerenciaCard(
    sugerencia: Sugerencia,
    onVerClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Superficie.copy(alpha = 0.95f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val fechaFormateada = if (sugerencia.createdAt.isNotBlank()) {
                        convertirFechaADisplay(sugerencia.createdAt.substringBefore("T"))
                    } else {
                        "Fecha no disponible"
                    }

                    Text(
                        "📅 $fechaFormateada",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoBlanco
                    )
                    Text(
                        "💬 ${sugerencia.descripcion.take(60)}${if (sugerencia.descripcion.length > 60) "..." else ""}",
                        fontSize = 14.sp,
                        color = TextoMutado,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Badge de estado
                val estadoColor = when (sugerencia.estado) {
                    EstadoSugerencia.RECIBIDA -> PendienteAmarillo
                    EstadoSugerencia.EN_REVISION -> DoradoRestaurante
                    EstadoSugerencia.RESUELTA -> ConfirmadaVerde
                }

                Surface(
                    color = estadoColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, estadoColor)
                ) {
                    Text(
                        when (sugerencia.estado) {
                            EstadoSugerencia.RECIBIDA -> "RECIBIDA"
                            EstadoSugerencia.EN_REVISION -> "EN REVISIÓN"
                            EstadoSugerencia.RESUELTA -> "RESUELTA"
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = estadoColor
                    )
                }
            }

            // Botón "Ver detalle"
            OutlinedButton(
                onClick = onVerClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DoradoRestaurante
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, DoradoRestaurante)
            ) {
                Text("Ver detalle", fontSize = 12.sp)
            }
        }
    }
}

/**
 * Convierte fecha de YYYY-MM-DD a DD-MM-YYYY
 */
fun convertirFechaADisplay(fecha: String): String {
    val partes = fecha.split("-")
    return if (partes.size == 3) {
        "${partes[2]}-${partes[1]}-${partes[0]}"
    } else {
        fecha
    }
}