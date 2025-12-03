package com.example.saborespacifico.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.saborespacifico.ui.theme.*

// datos del menú
data class MenuItem(
    val nombre: String,
    val descripcion: String,
    val precio: String
)

// Menú completo
val menuCompleto = mapOf(
    "Entradas" to listOf(
        MenuItem(
            "Ceviche Clásico Peruano",
            "Cubos de pescado fresco macerados en leche de tigre con ají limo, cebolla morada, camote glaseado y cancha",
            "$11.990"
        ),
        MenuItem(
            "Empanadas Chilenas",
            "Horno: pino (carne, cebolla, huevo, aceitunas) y opción queso",
            "$4.990"
        ),
        MenuItem(
            "Tiradito de Pescado",
            "Láminas de pescado blanco en salsa de ají amarillo, limón y cilantro",
            "$11.990"
        )
    ),
    "Platos de Fondo" to listOf(
        MenuItem(
            "Lomo Saltado",
            "Lomo, cebolla, tomate y ají salteados. Con papas rústicas y arroz",
            "$12.990"
        ),
        MenuItem(
            "Pastel de Choclo",
            "Guiso de vacuno y pollo con pasta de choclo gratinada",
            "$8.990"
        ),
        MenuItem(
            "Ají de Gallina",
            "Pechuga desmenuzada en salsa cremosa de ají amarillo y queso",
            "$13.990"
        ),
        MenuItem(
            "Cazuela de Vacuno",
            "Sopa tradicional con verduras de estación",
            "$7.990"
        ),
        MenuItem(
            "Pescado a lo Macho",
            "Filete frito/plancha con salsa de mariscos y ají",
            "$15.890"
        )
    ),
    "Postres" to listOf(
        MenuItem(
            "Suspiro a la Limeña",
            "Manjar con merengue de oporto y canela",
            "$4.890"
        ),
        MenuItem(
            "Mote con Huesillo",
            "Clásico jugo acaramelado con mote y huesillos",
            "$3.000"
        ),
        MenuItem(
            "Tres Leches",
            "Bizcocho bañado en tres leches con crema",
            "$4.890"
        )
    ),
    "Tragos y Bebidas" to listOf(
        MenuItem(
            "Pisco Sour Peruano",
            "",
            "$7.990"
        ),
        MenuItem(
            "Terremoto Chileno",
            "",
            "$8.990"
        ),
        MenuItem(
            "Chicha Morada",
            "Sin alcohol",
            "$4.000"
        ),
        MenuItem(
            "Selección de Vinos Chilenos",
            "",
            "$4.500"
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartaScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Nuestra Carta",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            menuCompleto.forEach { (categoria, items) ->
                item {
                    // Categoría
                    Text(
                        categoria,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DoradoRestaurante,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(items) { item ->
                    MenuItemCard(item)
                }
            }
        }
    }
}

@Composable
fun MenuItemCard(item: MenuItem) {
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
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    item.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoBlanco,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    item.precio,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DoradoClaro
                )
            }

            if (item.descripcion.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    item.descripcion,
                    fontSize = 14.sp,
                    color = TextoMutado
                )
            }
        }
    }
}