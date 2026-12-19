package com.alexys.app.ui.configuracoes

import android.content.Context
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.seguranca.CofreToken
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores

// Configurar agente: nome, ferramentas (com o nível de acesso de cada uma) e o token.
@Composable
fun TelaConfiguracoes(cofre: CofreToken, onAbrirLocal: () -> Unit, onVoltar: () -> Unit) {
    val cores = LocalCores.current
    val contexto = LocalContext.current
    val preferencias = remember { contexto.getSharedPreferences("preferencias", Context.MODE_PRIVATE) }

    var nomeAgente by remember { mutableStateOf(preferencias.getString("nome_agente", "Alexys") ?: "Alexys") }
    var novoToken by remember { mutableStateOf("") }
    var mascara by remember { mutableStateOf(cofre.mascarar()) }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var incluirDebug by remember { mutableStateOf(preferencias.getBoolean("incluir_debug", false)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cores.fundo)
            .safeDrawingPadding()
            .padding(Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(Espacos.medio),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = "Voltar",
                style = TextStyle(color = cores.textoSecundario, fontSize = 15.sp),
                modifier = Modifier.clickable(onClick = onVoltar).padding(Espacos.pequeno),
            )
            BasicText(
                text = "Configurar agente",
                style = TextStyle(color = cores.texto, fontSize = 17.sp, fontWeight = FontWeight.Medium),
                modifier = Modifier.padding(start = Espacos.medio),
            )
        }

        Rotulo("NOME")
        Campo(
            valor = nomeAgente,
            onValorMudou = { nomeAgente = it },
            dica = "Nome do agente",
            senha = false,
        )
        Botao("Salvar nome", cores.destaque, cores.textoSobreDestaque) {
            preferencias.edit().putString("nome_agente", nomeAgente.trim().ifEmpty { "Alexys" }).apply()
            mensagem = "Nome salvo."
        }

        Rotulo("FERRAMENTAS")
        Ferramenta("GitHub · executar tarefas", "Alexys_Agent", "Permitido, com aprovação")
        Ferramenta("Memória", "Alexys_Memoria", "Somente leitura")
        Ferramenta("App", "Alexys_App", "Somente leitura")

        Rotulo("APARELHO")
        Botao("Modelo e memória local", cores.superficieAlta, cores.texto, onAbrirLocal)

        Rotulo("ATUALIZAÇÕES")
        Botao(
            if (incluirDebug) "Versões de debug: ligadas" else "Versões de debug: desligadas",
            cores.superficieAlta,
            cores.texto,
        ) {
            incluirDebug = !incluirDebug
            preferencias.edit().putBoolean("incluir_debug", incluirDebug).apply()
            mensagem = if (incluirDebug) "Vou mostrar versões de debug." else "Versões de debug ocultas."
        }

        Rotulo("TOKEN DO GITHUB")
        BasicText(
            text = "Atual: ${mascara ?: "nenhum"}",
            style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
        )
        Campo(
            valor = novoToken,
            onValorMudou = { novoToken = it },
            dica = "Cole o token aqui",
            senha = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Espacos.pequeno)) {
            Botao("Salvar token", cores.superficieAlta, cores.texto) {
                if (novoToken.isBlank()) {
                    mensagem = "Cole um token antes de salvar."
                } else {
                    cofre.salvar(novoToken)
                    novoToken = ""
                    mascara = cofre.mascarar()
                    mensagem = "Token salvo no aparelho."
                }
            }
            Botao("Apagar", cores.superficieAlta, cores.erro) {
                cofre.apagar()
                mascara = null
                mensagem = "Token removido."
            }
        }

        mensagem?.let {
            BasicText(text = it, style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp))
        }

        BasicText(
            text = "O token fica só neste aparelho. Use validade curta e acesso apenas ao repositório do agente.",
            style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp),
        )
    }
}

@Composable
private fun Rotulo(texto: String) {
    val cores = LocalCores.current
    BasicText(text = texto, style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp, fontWeight = FontWeight.Medium))
}

@Composable
private fun Ferramenta(nome: String, repositorio: String, acesso: String) {
    val cores = LocalCores.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(cores.superficie, RoundedCornerShape(Espacos.raioBolha))
            .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioBolha))
            .padding(Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BasicText(text = nome, style = TextStyle(color = cores.texto, fontSize = 15.sp, fontWeight = FontWeight.Medium))
        BasicText(text = "$repositorio · $acesso", style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp))
    }
}

@Composable
private fun Campo(valor: String, onValorMudou: (String) -> Unit, dica: String, senha: Boolean) {
    val cores = LocalCores.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cores.superficie, RoundedCornerShape(Espacos.raioCampo))
            .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioCampo))
            .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = valor,
            onValueChange = onValorMudou,
            textStyle = TextStyle(color = cores.texto, fontSize = 14.sp),
            cursorBrush = SolidColor(cores.texto),
            visualTransformation = if (senha) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (senha) KeyboardType.Password else KeyboardType.Text),
            singleLine = true,
            modifier = Modifier.weight(1f).padding(vertical = Espacos.pequeno),
            decorationBox = { interno ->
                if (valor.isEmpty()) {
                    BasicText(text = dica, style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp))
                }
                interno()
            },
        )
    }
}

@Composable
private fun Botao(texto: String, fundo: Color, cor: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(40.dp)
            .background(fundo, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = Espacos.medio),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(text = texto, style = TextStyle(color = cor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
    }
}
