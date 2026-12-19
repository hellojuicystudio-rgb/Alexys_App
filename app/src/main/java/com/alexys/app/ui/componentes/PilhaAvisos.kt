package com.alexys.app.ui.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores
import kotlinx.coroutines.delay

data class Aviso(val id: Long, val texto: String)

// Avisos curtos que entram deslizando, ficam alguns segundos e saem sozinhos.
@Composable
fun PilhaAvisos(avisos: List<Aviso>, onDispensar: (Long) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(Espacos.pequeno),
    ) {
        avisos.forEach { aviso ->
            key(aviso.id) {
                ItemAviso(aviso, onDispensar)
            }
        }
    }
}

@Composable
private fun ItemAviso(aviso: Aviso, onDispensar: (Long) -> Unit) {
    val cores = LocalCores.current
    var visivel by remember { mutableStateOf(false) }

    LaunchedEffect(aviso.id) {
        visivel = true
        delay(4_000)
        visivel = false
        delay(300)
        onDispensar(aviso.id)
    }

    AnimatedVisibility(
        visible = visivel,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cores.superficieAlta, RoundedCornerShape(Espacos.raioCampo))
                .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioCampo))
                .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
        ) {
            BasicText(
                text = aviso.texto,
                style = TextStyle(color = cores.texto, fontSize = 13.sp),
            )
        }
    }
}
