package com.example.saborespacifico.ui.utils

import androidx.annotation.RawRes
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@Composable
fun RawVideoPlayer(
    @RawRes resId: Int,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    loop: Boolean = true,
    muted: Boolean = true
) {
    val context = LocalContext.current

    // Uri hacia res/raw/<archivo>
    val uri = remember(resId) {
        "android.resource://${context.packageName}/$resId".toUri()
    }

    // Crea el ExoPlayer y lo prepara una sola vez
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            repeatMode = if (loop) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
            playWhenReady = autoPlay
            if (muted) volume = 0f
            prepare()
        }
    }

    // Libera el player al salir del Composable
    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    // Vista nativa de Media3 dentro de Compose
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false // sin controles
            }
        }
    )
}
