package com.alexys.app.ui.configuracoes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.seguranca.CofreToken
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores

@Composable
fun TelaConfiguracoes(cofre: CofreToken, onVoltar: () -> Unit) {
    val cores = LocalCores.current
    var novoToken by remember { mutableStateOf("") }
    var mascara by remember { mutableStateOf(cofre.mascarar()) }
    var mensagem by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cores.fundo)
            .safeDrawingPadding()
            .padding(Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(Espacos.medio),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "Voltar",
                style = TextStyle(color = cores.textoSecundario, fontSize = 15.sp),
                modifier = Modifier.clickable(onClick = onVoltar).padding(Espacos.pequeno),
            )
            BasicText(
                text = "Configurações",
                style = TextStyle(color = cores.texto, fontSize = 17.sp, fontWeight = FontWeight.Medium),
                modifier = Modifier.padding(start = Espacos.medio),
            )
        }

        BasicText(
            text = "Token do GitHub",
            style = TextStyle(color = cores.texto, fontSize = 15.sp, fontWeight = FontWeight.Medium),
        )
        BasicText(
            text = "Token atual: ${mascara ?: "nenhum"}",
            style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cores.superficie, RoundedCornerShape(Espacos.raioCampo))
                .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioCampo))
                .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = novoToken,
                onValueChange = { novoToken = it },
                textStyle = TextStyle(color = cores.texto, fontSize = 14.sp),
                cursorBrush = SolidColor(cores.texto),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.weight(1f).padding(vertical = Espacos.pequeno),
                decorationBox = { interno ->
                    if (novoToken.isEmpty()) {
                        BasicText(
                            text = "Cole o token aqui",
                            style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                        )
                    }
                    interno()
                },
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Espacos.pequeno)) {
            Botao("Salvar", cores.destaque, cores.textoSobreDestaque) {
                if (novoToken.isBlank()) {
                    mensagem = "Cole um token antes de salvar."
                } else {
                    cofre.salvar(novoToken)
                    novoToken = ""
                    mascara = cofre.mascarar()
                    mensagem = "Token salvo no aparelho."
                }
            }
            Botao("Apagar", cores.superficieAlta, cores.texto) {
                cofre.apagar()
                mascara = null
                mensagem = "Token removido."
            }
        }

        mensagem?.let {
            BasicText(
                text = it,
                style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
            )
        }

        BasicText(
            text = "O token fica só neste aparelho. Use um token com validade curta e acesso apenas ao repositório do agente.",
            style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp),
        )
    }
}

@Composable
private fun Botao(texto: String, fundo: androidx.compose.ui.graphics.Color, cor: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(40.dp)
            .background(fundo, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = Espacos.medio),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = texto,
            style = TextStyle(color = cor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
        )
    }
}
