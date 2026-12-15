package com.example.proyectoeva2.ui.animaciones

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

/**
 * Hace que el contenido aparezca con un fade + deslizamiento suave hacia arriba.
 * Con "retrasoMs" se puede escalonar: cada elemento aparece un poquito después del anterior.
 */
@Composable
fun Aparecer(
    retrasoMs: Int = 0,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(retrasoMs.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(400)) +
                slideInVertically(animationSpec = tween(400)) { alturaTotal -> alturaTotal / 4 }
    ) {
        contenido()
    }
}
