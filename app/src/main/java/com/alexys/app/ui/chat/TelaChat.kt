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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.atualizacao.VerificadorAtualizacao
import com.alexys.app.ui.atualizacao.BannerAtualizacao
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores

data class Mensagem(val texto: String, val doUsuario: Boolean)

@Composable
fun TelaChat(verificador: VerificadorAtualizacao, onAbrirConfiguracoes: () -> Unit) {
    val cores = LocalCores.current
    val mensagens = remember { mutableStateListOf<Mensagem>() }
    var rascunho by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cores.fundo)
            .safeDrawingPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(Espacos.medio),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "Alexys",
                style = TextStyle(color = cores.texto, fontSize = 17.sp, fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
            )
            BasicText(
                text = "Config",
                style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                modifier = Modifier.clickable(onClick = onAbrirConfiguracoes).padding(Espacos.pequeno),
            )
        }

        BannerAtualizacao(verificador = verificador)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = Espacos.medio),
            verticalArrangement = Arrangement.spacedBy(Espacos.pequeno),
        ) {
            items(mensagens) { Bolha(it) }
        }

        BarraEntrada(
            valor = rascunho,
            onValorMudou = { rascunho = it },
            onEnviar = {
                val texto = rascunho.trim()
                if (texto.isNotEmpty()) {
                    mensagens.add(Mensagem(texto, doUsuario = true))
                    rascunho = ""
                    // TODO: rotear com src/roteador (local ou delegar ao agente)
                }
            },
        )
    }
}

@Composable
private fun Bolha(mensagem: Mensagem) {
    val cores = LocalCores.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mensagem.doUsuario) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(
                    if (mensagem.doUsuario) cores.superficieAlta else cores.fundo,
                    RoundedCornerShape(Espacos.raioBolha),
                )
                .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
        ) {
            BasicText(
                text = mensagem.texto,
                style = TextStyle(color = cores.texto, fontSize = 15.sp),
            )
        }
    }
}

@Composable
private fun BarraEntrada(
    valor: String,
    onValorMudou: (String) -> Unit,
    onEnviar: () -> Unit,
) {
    val cores = LocalCores.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Espacos.medio)
            .background(cores.superficie, RoundedCornerShape(Espacos.raioCampo))
            .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioCampo))
            .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = valor,
            onValueChange = onValorMudou,
            textStyle = TextStyle(color = cores.texto, fontSize = 15.sp),
            cursorBrush = SolidColor(cores.texto),
            modifier = Modifier.weight(1f).padding(vertical = Espacos.pequeno),
            decorationBox = { interno ->
                if (valor.isEmpty()) {
                    BasicText(
                        text = "Pergunte qualquer coisa…",
                        style = TextStyle(color = cores.textoSecundario, fontSize = 15.sp),
                    )
                }
                interno()
            },
        )
        Box(
            modifier = Modifier
                .height(40.dp)
                .background(cores.destaque, CircleShape)
                .clickable(onClick = onEnviar)
                .padding(horizontal = Espacos.medio),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = "Enviar",
                style = TextStyle(color = cores.textoSobreDestaque, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}
