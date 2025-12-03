package com.example.saborespacifico.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saborespacifico.model.Reserva
import com.example.saborespacifico.ui.theme.*
import com.example.saborespacifico.ui.utils.Validators
import com.example.saborespacifico.viewmodel.ReservaState
import com.example.saborespacifico.viewmodel.ReservaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservaFormScreen(
    viewModel: ReservaViewModel,
    reservaParaEditar: Reserva? = null,
    onBackClick: () -> Unit,
    onReservaCreada: () -> Unit
) {
    val context = LocalContext.current
    val formState by viewModel.formState.collectAsState()
    val reservaState by viewModel.reservaState.collectAsState()

    var showErrors by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var fechaVisible by remember { mutableStateOf("") }

    val isEditMode = reservaParaEditar != null

    // Cargar datos si es modo edición
    LaunchedEffect(reservaParaEditar) {
        if (reservaParaEditar != null) {
            viewModel.cargarReservaParaEditar(reservaParaEditar)
            // Convertir fecha de YYYY-MM-DD a DD-MM-YYYY para mostrar
            val partes = reservaParaEditar.fecha.split("-")
            if (partes.size == 3) {
                fechaVisible = "${partes[2]}-${partes[1]}-${partes[0]}"
            }
        }
    }

    // Observar el estado de la reserva
    LaunchedEffect(reservaState) {
        when (reservaState) {
            is ReservaState.Success -> {
                if (isEditMode) {
                    // Si es edición, volver al home
                    onBackClick()
                } else {
                    // Si es creación nueva, mostrar QR
                    onReservaCreada()
                }
                viewModel.limpiarFormulario()
                fechaVisible = ""
                viewModel.resetReservaState()
            }
            is ReservaState.Error -> {
                errorMessage = (reservaState as ReservaState.Error).message
                showErrors = true
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "Editar Reserva" else "Nueva Reserva",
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
            Text(
                if (isEditMode) "Modifica los detalles de tu reserva" else "Completa los detalles de tu reserva",
                fontSize = 16.sp,
                color = TextoMutado
            )

            // Fecha en formato DD-MM-AAAA
            OutlinedTextField(
                value = fechaVisible,
                onValueChange = { input ->
                    fechaVisible = input
                    showErrors = false
                    // Convertir DD-MM-AAAA a AAAA-MM-DD para validación
                    if (input.length == 10 && input.count { it == '-' } == 2) {
                        val parts = input.split("-")
                        if (parts.size == 3) {
                            val dia = parts[0]
                            val mes = parts[1]
                            val anio = parts[2]
                            val fechaISO = "$anio-$mes-$dia"
                            viewModel.updateFormField("fecha", fechaISO)
                        }
                    }
                },
                label = { Text("Fecha (DD-MM-AAAA)") },
                placeholder = { Text("06-12-2025") },  // ✅ ACTUALIZADO
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true,
                supportingText = { Text("Formato: DD-MM-AAAA", color = TextoMutado) },
                isError = showErrors && fechaVisible.isNotBlank() && !Validators.isValidDateTodayOrLater(formState.fecha)  // ✅ ACTUALIZADO
            )

            // Hora
            OutlinedTextField(
                value = formState.hora,
                onValueChange = {
                    viewModel.updateFormField("hora", it)
                    showErrors = false
                },
                label = { Text("Hora (HH:MM)") },
                placeholder = { Text("20:00") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true,
                supportingText = { Text("Horario: 12:00 - 23:00", color = TextoMutado) },
                isError = showErrors && formState.hora.isNotBlank() && !Validators.isValidReservationTime(formState.hora)  // ✅ ACTUALIZADO
            )

            // Cantidad de personas
            OutlinedTextField(
                value = formState.personas,
                onValueChange = {
                    viewModel.updateFormField("personas", it)
                    showErrors = false
                },
                label = { Text("Cantidad de personas") },
                placeholder = { Text("2") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true,
                isError = showErrors && formState.personas.isNotBlank() && (formState.personas.toIntOrNull() == null || formState.personas.toInt() < 1)  // ✅ ACTUALIZADO
            )

            // Mensaje (opcional)
            OutlinedTextField(
                value = formState.mensaje,
                onValueChange = {
                    viewModel.updateFormField("mensaje", it)
                },
                label = { Text("Mensaje (opcional)") },
                placeholder = { Text("Ej: Mesa cerca de la ventana") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                maxLines = 4
            )

            // Mensaje de error
            if (showErrors && errorMessage.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CanceladaRojo.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        errorMessage,
                        modifier = Modifier.padding(12.dp),
                        color = CanceladaRojo,
                        fontSize = 14.sp
                    )
                }
            }

            // Botón Confirmar/Actualizar
            Button(
                onClick = {
                    // Validar formulario
                    val errors = mutableListOf<String>()

                    if (!Validators.isValidDateTodayOrLater(formState.fecha)) {
                        errors.add("Fecha inválida (debe ser hoy o posterior)")
                    }

                    if (!Validators.isValidReservationTime(formState.hora)) {
                        errors.add("Hora inválida (12:00 - 23:00)")
                    }

                    if (formState.personas.toIntOrNull() == null ||
                        formState.personas.toInt() < 1) {
                        errors.add("Cantidad de personas inválida")
                    }

                    if (errors.isEmpty()) {
                        if (isEditMode) {
                            // ✅ Actualizar reserva existente
                            viewModel.actualizarReserva(context, reservaParaEditar!!.id)
                        } else {
                            // ✅ Crear nueva reserva
                            viewModel.crearReserva(context)
                        }
                    } else {
                        showErrors = true
                        errorMessage = errors.joinToString("\n• ", "• ")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DoradoRestaurante,
                    contentColor = NegroFondo
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = reservaState !is ReservaState.Loading
            ) {
                if (reservaState is ReservaState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = NegroFondo
                    )
                } else {
                    Text(
                        if (isEditMode) "ACTUALIZAR RESERVA" else "CONFIRMAR RESERVA",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}