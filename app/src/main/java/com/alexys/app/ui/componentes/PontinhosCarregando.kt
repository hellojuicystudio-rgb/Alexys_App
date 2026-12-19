package com.alexys.app.ui.componentes

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Três pontos que pulsam em sequência: indica que o agente está respondendo.
@Composable
fun PontinhosCarregando(cor: Color, tamanho: Dp = 6.dp) {
    val transicao = rememberInfiniteTransition(label = "pontinhos")
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { indice ->
            val alfa by transicao.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 600, delayMillis = indice * 150),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "alfa$indice",
            )
            Box(
                modifier = Modifier
                    .size(tamanho)
                    .graphicsLayer { alpha = alfa }
                    .background(cor, CircleShape),
            )
        }
    }
}
