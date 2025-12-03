package com.example.saborespacifico.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.saborespacifico.ui.theme.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * Componente para capturar foto
 * Usa la cámara nativa de Android y guarda la imagen localmente
 */
@Composable
fun CameraCapture(
    fotoBitmap: Bitmap?,
    onFotoCaptured: (Bitmap) -> Unit,
    onFotoDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    titulo: String = "Foto",  // ✅ Parámetro personalizable
    placeholder: String = "Toca para tomar foto",  // ✅ Parámetro personalizable
    descripcion: String = "Adjunta una foto clara"  // ✅ Parámetro personalizable
) {
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    // Crear archivo temporal para la foto
    val photoFile = remember {
        createImageFile(context)
    }

    photoUri = remember(photoFile) {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    // Launcher para solicitar permiso de cámara
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permiso concedido, no hacemos nada aquí
            // El launcher de cámara se abrirá desde el onClick
        } else {
            showPermissionDialog = true
        }
    }

    // Launcher para capturar la foto
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            // Convertir la imagen a Bitmap
            val bitmap = android.provider.MediaStore.Images.Media
                .getBitmap(context.contentResolver, photoUri)

            // Redimensionar para optimizar
            val resizedBitmap = resizeBitmap(bitmap, 800)
            onFotoCaptured(resizedBitmap)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (fotoBitmap == null) {
            // Botón para tomar foto
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable {
                        // Verificar permiso de cámara
                        when (PackageManager.PERMISSION_GRANTED) {
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) -> {
                                // Permiso ya concedido, abrir cámara
                                photoUri?.let { uri ->
                                    cameraLauncher.launch(uri)
                                }
                            }
                            else -> {
                                // Solicitar permiso
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = Superficie
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tomar foto",
                            tint = DoradoRestaurante,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            placeholder,  // ✅ Texto personalizable
                            color = TextoMutado,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            // Mostrar foto capturada
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    bitmap = fotoBitmap.asImageBitmap(),
                    contentDescription = "Foto capturada",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(2.dp, DoradoRestaurante, RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                // Botón para eliminar foto
                IconButton(
                    onClick = onFotoDeleted,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(CanceladaRojo, RoundedCornerShape(50))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar foto",
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
            }

            // Botón para retomar foto
            OutlinedButton(
                onClick = {
                    onFotoDeleted()
                    photoUri?.let { uri ->
                        cameraLauncher.launch(uri)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DoradoRestaurante
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, DoradoRestaurante)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retomar foto")
            }
        }

        Text(
            "* $descripcion",  // ✅ Texto personalizable
            fontSize = 12.sp,
            color = TextoMutado
        )
    }

    // Diálogo de permiso denegado
    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Permiso de cámara requerido") },
            text = {
                Text("Para tomar una foto, necesitamos acceso a tu cámara. Por favor, habilita el permiso en la configuración de la aplicación.")
            },
            confirmButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Entendido", color = DoradoRestaurante)
                }
            },
            containerColor = Superficie,
            titleContentColor = DoradoClaro,
            textContentColor = TextoBlanco
        )
    }
}

/**
 * Crea un archivo temporal para guardar la foto
 */
private fun createImageFile(context: Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val storageDir = context.getExternalFilesDir(null)
    return File.createTempFile(
        "JPEG_${timeStamp}_",
        ".jpg",
        storageDir
    )
}

/**
 * Redimensiona el bitmap para optimizar el almacenamiento
 */
private fun resizeBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
    var width = bitmap.width
    var height = bitmap.height

    if (width <= maxSize && height <= maxSize) {
        return bitmap
    }

    val aspectRatio = width.toFloat() / height.toFloat()

    if (width > height) {
        width = maxSize
        height = (width / aspectRatio).toInt()
    } else {
        height = maxSize
        width = (height * aspectRatio).toInt()
    }

    return Bitmap.createScaledBitmap(bitmap, width, height, true)
}

/**
 * Convierte un Bitmap a Base64 para enviar al backend
 */
fun bitmapToBase64(bitmap: Bitmap): String {
    val outputStream = java.io.ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
    val byteArray = outputStream.toByteArray()
    return android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT)
}

/**
 * Guarda el bitmap en un archivo
 */
fun saveBitmapToFile(context: Context, bitmap: Bitmap, fileName: String): File {
    val file = File(context.filesDir, fileName)
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }
    return file
}