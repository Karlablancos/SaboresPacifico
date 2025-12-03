package com.example.saborespacifico

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.saborespacifico.model.Reserva
import com.example.saborespacifico.model.Sugerencia
import com.example.saborespacifico.ui.screens.*
import com.example.saborespacifico.ui.theme.SaboresPacificoTheme
import com.example.saborespacifico.utils.TokenManager
import com.example.saborespacifico.viewmodel.AuthViewModel
import com.example.saborespacifico.viewmodel.ReservaViewModel
import com.example.saborespacifico.viewmodel.SugerenciaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SaboresPacificoTheme {
                SaboresPacificoApp()
            }
        }
    }
}

@Composable
fun SaboresPacificoApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val reservaViewModel: ReservaViewModel = viewModel()
    val sugerenciaViewModel: SugerenciaViewModel = viewModel()

    val reservaActual by reservaViewModel.reservaActual.collectAsState()

    var reservaParaEditar by remember { mutableStateOf<Reserva?>(null) }
    var sugerenciaParaVer by remember { mutableStateOf<Sugerencia?>(null) }
    var startDestination by remember { mutableStateOf("login") }

    // Verificar sesión y determinar destino inicial
    LaunchedEffect(Unit) {
        val context = navController.context
        startDestination = if (TokenManager.isLoggedIn(context)) {
            authViewModel.checkLoginStatus(context)
            "home"
        } else {
            "login"
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Login
        composable("login") {
            LoginScreenWithAuth(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate("register")
                },
                onVerCartaClick = {
                    navController.navigate("carta")
                }
            )
        }

        // Register
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // Carta (sin autenticación)
        composable("carta") {
            CartaScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Home
        composable("home") {
            HomeScreen(
                authViewModel = authViewModel,
                reservaViewModel = reservaViewModel,
                sugerenciaViewModel = sugerenciaViewModel,
                onNuevaReserva = {
                    reservaParaEditar = null
                    reservaViewModel.limpiarFormulario()
                    navController.navigate("form")
                },
                onVerCarta = {
                    navController.navigate("carta")
                },
                onSugerencias = {
                    navController.navigate("sugerencias")
                },
                onVerReserva = { reserva ->
                    reservaViewModel.verReserva(reserva)
                    navController.navigate("qr")
                },
                onEditarReserva = { reserva ->
                    reservaParaEditar = reserva
                    navController.navigate("form")
                },
                onVerSugerencia = { sugerencia ->
                    sugerenciaParaVer = sugerencia
                    navController.navigate("sugerencia_detalle")
                },
                onLogout = {  // ✅ NUEVO
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Formulario de Reserva (Crear o Editar)
        composable("form") {
            ReservaFormScreen(
                viewModel = reservaViewModel,
                reservaParaEditar = reservaParaEditar,
                onBackClick = {
                    navController.popBackStack()
                },
                onReservaCreada = {
                    navController.navigate("qr") {
                        popUpTo("home")
                    }
                }
            )
        }

        // QR Screen
        composable("qr") {
            reservaActual?.let { reserva ->
                QRScreen(
                    reserva = reserva,
                    onBackClick = {
                        reservaViewModel.limpiarReservaActual()
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }

        // Sugerencias y Reclamos
        composable("sugerencias") {
            SugerenciasScreen(
                viewModel = sugerenciaViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Detalle de Sugerencia
        composable("sugerencia_detalle") {
            sugerenciaParaVer?.let { sugerencia ->
                SugerenciaDetalleScreen(
                    sugerencia = sugerencia,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}