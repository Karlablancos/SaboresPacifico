package com.example.saborespacifico.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saborespacifico.ui.theme.*
import com.example.saborespacifico.viewmodel.AuthState
import com.example.saborespacifico.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()

    var name by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // ✅ Observar cambios en el estado - SIN pantalla de éxito
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                onBackClick()  // ✅ Volver directo al login
            }
            is AuthState.Error -> {
                errorMessage = (authState as AuthState.Error).message
                showError = true
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Crear Cuenta",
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Bienvenido a Sabores del Pacífico",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DoradoClaro
            )

            Text(
                "Crea tu cuenta para hacer reservas",
                fontSize = 14.sp,
                color = TextoMutado
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Nombre
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    showError = false
                },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true
            )

            // RUT
            OutlinedTextField(
                value = rut,
                onValueChange = {
                    rut = it
                    showError = false
                },
                label = { Text("RUT") },
                placeholder = { Text("12.345.678-9") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true,
                supportingText = {
                    Text(
                        "Formato: 12.345.678-9",
                        color = TextoMutado,
                        fontSize = 12.sp
                    )
                }
            )

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    showError = false
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            // Contraseña
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    showError = false
                },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                supportingText = {
                    Text(
                        "Mínimo 6 caracteres",
                        color = TextoMutado,
                        fontSize = 12.sp
                    )
                }
            )

            // Confirmar contraseña
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    showError = false
                },
                label = { Text("Confirmar contraseña") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoradoRestaurante,
                    focusedLabelColor = DoradoRestaurante,
                    cursorColor = DoradoRestaurante,
                    unfocusedTextColor = TextoBlanco,
                    focusedTextColor = TextoBlanco
                ),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            // Mensaje de error
            if (showError) {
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

            Spacer(modifier = Modifier.height(8.dp))

            // Botón Registrarse
            Button(
                onClick = {
                    // Validaciones
                    when {
                        name.isBlank() || rut.isBlank() || email.isBlank() || password.isBlank() -> {
                            errorMessage = "Por favor completa todos los campos"
                            showError = true
                        }
                        password.length < 6 -> {
                            errorMessage = "La contraseña debe tener al menos 6 caracteres"
                            showError = true
                        }
                        password != confirmPassword -> {
                            errorMessage = "Las contraseñas no coinciden"
                            showError = true
                        }
                        else -> {
                            viewModel.register(context, name, rut, email, password)
                        }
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
                enabled = authState !is AuthState.Loading
            ) {
                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = NegroFondo
                    )
                } else {
                    Text(
                        "CREAR CUENTA",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón pequeño "Volver"
            TextButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Volver",
                    color = DoradoRestaurante,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}