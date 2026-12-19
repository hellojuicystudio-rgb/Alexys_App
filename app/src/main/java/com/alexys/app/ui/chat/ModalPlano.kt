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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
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

// Mostra o plano que o GitHub preparou. Nada é executado até o usuário aprovar.
@Composable
fun ModalPlano(texto: String, onAprovar: () -> Unit, onRecusar: () -> Unit) {
    val cores = LocalCores.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Espacos.grande)
                .background(cores.superficie, RoundedCornerShape(Espacos.raioBolha))
                .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioBolha))
                .padding(Espacos.grande),
            verticalArrangement = Arrangement.spacedBy(Espacos.medio),
        ) {
            BasicText(
                text = "Plano para aprovação",
                style = TextStyle(color = cores.texto, fontSize = 17.sp, fontWeight = FontWeight.Medium),
            )
            BasicText(
                text = "Nada será executado até você aprovar.",
                style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                BasicText(
                    text = texto,
                    style = TextStyle(color = cores.texto, fontSize = 14.sp),
                )
            }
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
                    text = "Recusar",
                    style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                    modifier = Modifier.clickable(onClick = onRecusar).padding(Espacos.pequeno),
                )
            }
        }
    }
}
