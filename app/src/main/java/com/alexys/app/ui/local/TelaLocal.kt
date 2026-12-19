package com.alexys.app.ui.local

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.memoria.RepositorioMemoria
import com.alexys.app.modelo.GerenciadorModelo
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Recursos que ficam no aparelho: o modelo leve e a memória local.
@Composable
fun TelaLocal(onVoltar: () -> Unit) {
    val cores = LocalCores.current
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val handler = remember { Handler(Looper.getMainLooper()) }
    val modelo = remember { GerenciadorModelo(contexto) }
    val memoria = remember { RepositorioMemoria(contexto) }

    var linkModelo by remember { mutableStateOf(modelo.url()) }
    var instalado by remember { mutableStateOf(modelo.instalado()) }
    var baixando by remember { mutableStateOf(false) }
    var progresso by remember { mutableStateOf(0) }
    var mensagemModelo by remember { mutableStateOf<String?>(null) }

    var fatos by remember { mutableStateOf(memoria.listar()) }
    var novoFato by remember { mutableStateOf("") }

    fun buscarEBaixar() {
        escopo.launch {
            baixando = true
            progresso = 0
            mensagemModelo = null
            val erro: String? = withContext(Dispatchers.IO) {
                try {
                    val candidato = modelo.buscarCandidato()
                        ?: return@withContext "não encontrei um modelo leve compatível agora"
                    modelo.salvarUrl(modelo.urlDe(candidato))
                    modelo.baixar { p -> handler.post { progresso = p } }
                    null
                } catch (e: Exception) {
                    e.message ?: "falha na busca"
                }
            }
            baixando = false
            linkModelo = modelo.url()
            instalado = modelo.instalado()
            mensagemModelo = if (erro == null) "Modelo baixado automaticamente." else "Não deu certo: $erro"
        }
    }

    fun baixarModelo() {
        escopo.launch {
            baixando = true
            progresso = 0
            mensagemModelo = null
            val erro = withContext(Dispatchers.IO) {
                try {
                    modelo.salvarUrl(linkModelo)
                    modelo.baixar { p -> handler.post { progresso = p } }
                    null
                } catch (e: Exception) {
                    e.message ?: "falha no download"
                }
            }
            baixando = false
            instalado = modelo.instalado()
            mensagemModelo = if (erro == null) "Modelo baixado." else "Não deu certo: $erro"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cores.fundo)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(Espacos.medio),
    ) {
        BasicText(
            text = "Voltar",
            style = TextStyle(color = cores.textoSecundario, fontSize = 15.sp),
            modifier = Modifier.clickable(onClick = onVoltar).padding(Espacos.pequeno),
        )

        Rotulo("MODELO NO APARELHO")
        BasicText(
            text = "Modelo leve para rodar no celular, sem internet. Cole o link direto (https) do arquivo do modelo.",
            style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
        )
        Campo(valor = linkModelo, onValorMudou = { linkModelo = it }, dica = "https://...")
        BasicText(
            text = if (instalado) "Instalado (${modelo.tamanhoMb()} MB)" else "Não instalado",
            style = TextStyle(color = cores.texto, fontSize = 14.sp),
        )
        if (baixando) {
            BasicText(
                text = "Baixando: $progresso%",
                style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Espacos.medio)) {
            Botao("Salvar link", cores.superficieAlta, cores.texto) {
                modelo.salvarUrl(linkModelo)
                mensagemModelo = "Link salvo."
            }
            if (!baixando) {
                Botao("Buscar e baixar", cores.destaque, cores.textoSobreDestaque) { buscarEBaixar() }
                Botao("Baixar pelo link", cores.superficieAlta, cores.texto) { baixarModelo() }
            }
            if (instalado) {
                Botao("Remover", cores.superficieAlta, cores.erro) {
                    modelo.remover()
                    instalado = false
                    mensagemModelo = "Modelo removido."
                }
            }
        }
        mensagemModelo?.let {
            BasicText(text = it, style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp))
        }

        Rotulo("MEMÓRIA LOCAL")
        BasicText(
            text = "Fatos que você decide guardar. Ficam só neste aparelho.",
            style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
        )
        Campo(valor = novoFato, onValorMudou = { novoFato = it }, dica = "Ex.: prefiro respostas curtas")
        Botao("Salvar fato", cores.destaque, cores.textoSobreDestaque) {
            if (novoFato.isNotBlank()) {
                memoria.adicionar(novoFato)
                novoFato = ""
                fatos = memoria.listar()
            }
        }
        if (fatos.isEmpty()) {
            BasicText(
                text = "Nenhum fato salvo.",
                style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
            )
        }
        fatos.forEach { fato ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espacos.medio),
            ) {
                BasicText(
                    text = fato.texto,
                    style = TextStyle(color = cores.texto, fontSize = 14.sp),
                    modifier = Modifier.weight(1f),
                )
                BasicText(
                    text = "Apagar",
                    style = TextStyle(color = cores.erro, fontSize = 13.sp),
                    modifier = Modifier
                        .clickable {
                            memoria.apagar(fato.id)
                            fatos = memoria.listar()
                        }
                        .padding(Espacos.pequeno),
                )
            }
        }
    }
}

@Composable
private fun Rotulo(texto: String) {
    val cores = LocalCores.current
    BasicText(
        text = texto,
        style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
private fun Campo(valor: String, onValorMudou: (String) -> Unit, dica: String) {
    val cores = LocalCores.current
    BasicTextField(
        value = valor,
        onValueChange = onValorMudou,
        textStyle = TextStyle(color = cores.texto, fontSize = 14.sp),
        cursorBrush = SolidColor(cores.texto),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .background(cores.superficie, RoundedCornerShape(Espacos.raioCampo))
            .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
        decorationBox = { interno ->
            if (valor.isEmpty()) {
                BasicText(text = dica, style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp))
            }
            interno()
        },
    )
}

@Composable
private fun Botao(texto: String, fundo: Color, cor: Color, onClick: () -> Unit) {
    BasicText(
        text = texto,
        style = TextStyle(color = cor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
        modifier = Modifier
            .background(fundo, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
    )
}
