package com.example.saborespacifico.ui.screens

import android.graphics.Bitmap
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.saborespacifico.ui.components.CameraCapture
import com.example.saborespacifico.ui.theme.*
import com.example.saborespacifico.viewmodel.SugerenciaState
import com.example.saborespacifico.viewmodel.SugerenciaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SugerenciasScreen(
    onBackClick: () -> Unit,
    viewModel: SugerenciaViewModel = viewModel()
) {
    val context = LocalContext.current
    val descripcion by viewModel.descripcion.collectAsState()
    val sugerenciaState by viewModel.sugerenciaState.collectAsState()

    var fotoPlatillo by remember { mutableStateOf<Bitmap?>(null) }
    var showErrors by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Observar estado
    LaunchedEffect(sugerenciaState) {
        when (sugerenciaState) {
            is SugerenciaState.Success -> {
                fotoPlatillo = null
                viewModel.updateDescripcion("")
                viewModel.resetState()
                onBackClick()
            }
            is SugerenciaState.Error -> {
                errorMessage = (sugerenciaState as SugerenciaState.Error).message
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
                        "Sugerencias y Reclamos",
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
                "Cuéntanos tu experiencia",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DoradoClaro
            )

            Text(
                "Tu opinión es importante para nosotros. Comparte tus sugerencias o reclamos y adjunta una foto del platillo.",
                fontSize = 14.sp,
                color = TextoMutado
            )

            // Captura de foto del platillo
            Text(
                "Foto del platillo",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextoBlanco
            )

            // ✅ PARÁMETROS PERSONALIZADOS
            CameraCapture(
                fotoBitmap = fotoPlatillo,
                onFotoCaptured = { bitmap ->
                    fotoPlatillo = bitmap
                    showErrors = false
                },
                onFotoDeleted = {
                    fotoPlatillo = null
                },
                titulo = "Foto del platillo",
                placeholder = "Toca para capturar una foto",
                descripcion = "Adjunta una foto clara del platillo"
            )

            Divider(color = TextoMutado.copy(alpha = 0.3f))

            // Descripción
            Text(
                "Describe tu situación",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextoBlanco
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = {
                    viewModel.updateDescripcion(it)
                    showErrors = false
                },
                label = { Text("Descripción") },
                placeholder = { Text("Ejemplo: Pedí mi comida sin champiñones, pero llegó con champiñones...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                maxLines = 8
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

            // Botón Enviar
            Button(
                onClick = {
                    val errors = mutableListOf<String>()

                    if (descripcion.isBlank()) {
                        errors.add("Debes describir tu sugerencia o reclamo")
                    }

                    if (fotoPlatillo == null) {
                        errors.add("Debes tomar una foto del platillo")
                    }

                    if (errors.isEmpty()) {
                        viewModel.enviarSugerencia(context, fotoPlatillo)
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
                enabled = sugerenciaState !is SugerenciaState.Loading
            ) {
                if (sugerenciaState is SugerenciaState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = NegroFondo
                    )
                } else {
                    Text(
                        "ENVIAR SUGERENCIA",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}