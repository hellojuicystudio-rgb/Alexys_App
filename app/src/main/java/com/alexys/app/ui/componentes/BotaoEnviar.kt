package com.alexys.app.ui.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.ui.tema.LocalCores

// Botão de enviar: encolhe ao toque (mola), troca de cor conforme ativo e mostra
// os pontinhos enquanto o agente responde. Inspirado no padrão do beUI; implementação própria.
@Composable
fun BotaoEnviar(ativo: Boolean, ocupado: Boolean, onClick: () -> Unit) {
    val cores = LocalCores.current
    val interacao = remember { MutableInteractionSource() }
    val pressionado by interacao.collectIsPressedAsState()

    val escala by animateFloatAsState(
        targetValue = if (pressionado) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "escala",
    )
    val fundo by animateColorAsState(
        targetValue = if (ativo || ocupado) cores.destaque else cores.superficieAlta,
        animationSpec = tween(200),
        label = "fundo",
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .graphicsLayer { scaleX = escala; scaleY = escala }
            .background(fundo, CircleShape)
            .clickable(
                interactionSource = interacao,
                indication = null,
                enabled = ativo && !ocupado,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (ocupado) {
            PontinhosCarregando(cor = cores.textoSobreDestaque, tamanho = 5.dp)
        } else {
            BasicText(
                text = "↑",
                style = TextStyle(
                    color = if (ativo) cores.textoSobreDestaque else cores.textoSecundario,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}
