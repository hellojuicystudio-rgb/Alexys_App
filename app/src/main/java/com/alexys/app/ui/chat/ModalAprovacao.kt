package com.alexys.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores

// Pede aprovação antes de enviar qualquer coisa ao agente, conforme seguranca/politica-aprovacao.md.
@Composable
fun ModalAprovacao(texto: String, onCancelar: () -> Unit, onAprovar: () -> Unit) {
    val cores = LocalCores.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .clickable(onClick = onCancelar),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Espacos.grande)
                .background(cores.superficie, RoundedCornerShape(Espacos.raioBolha))
                .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioBolha))
                .padding(Espacos.grande)
                .clickable(onClick = {}),
            verticalArrangement = Arrangement.spacedBy(Espacos.medio),
        ) {
            BasicText(
                text = "Enviar ao agente?",
                style = TextStyle(color = cores.texto, fontSize = 17.sp, fontWeight = FontWeight.Medium),
            )
            BasicText(
                text = "O agente vai ler a sua memória e o app (somente leitura) e responder com o pedido abaixo:",
                style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
            )
            BasicText(
                text = if (texto.length > 300) texto.take(300) + "…" else texto,
                style = TextStyle(color = cores.texto, fontSize = 14.sp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Espacos.medio)) {
                BasicText(
                    text = "Aprovar",
                    style = TextStyle(color = cores.textoSobreDestaque, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier
                        .background(cores.destaque, RoundedCornerShape(20.dp))
                        .clickable(onClick = onAprovar)
                        .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
                )
                BasicText(
                    text = "Cancelar",
                    style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                    modifier = Modifier.clickable(onClick = onCancelar).padding(Espacos.pequeno),
                )
            }
        }
    }
}
