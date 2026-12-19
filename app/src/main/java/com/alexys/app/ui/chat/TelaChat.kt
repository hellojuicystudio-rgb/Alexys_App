package com.alexys.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.agente.ClienteAgente
import com.alexys.app.historico.Conversa
import com.alexys.app.historico.RepositorioConversas
import com.alexys.app.historico.tituloDe
import com.alexys.app.atualizacao.VerificadorAtualizacao
import com.alexys.app.seguranca.CofreToken
import com.alexys.app.ui.atualizacao.BannerAtualizacao
import com.alexys.app.ui.componentes.Aviso
import com.alexys.app.ui.componentes.CampoEntrada
import com.alexys.app.ui.componentes.PilhaAvisos
import com.alexys.app.ui.componentes.PontinhosCarregando
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class Mensagem(val texto: String, val doUsuario: Boolean)

@Composable
fun TelaChat(
    verificador: VerificadorAtualizacao,
    cofre: CofreToken,
    conversaInicial: Conversa?,
    onConversaMudou: (Conversa) -> Unit,
    onNovaConversa: () -> Unit,
    onAbrirHistorico: () -> Unit,
    onAbrirAtividade: () -> Unit,
    onAbrirConfiguracoes: () -> Unit,
) {
    val cores = LocalCores.current
    val escopo = rememberCoroutineScope()
    val idConversa = remember { conversaInicial?.id ?: RepositorioConversas.novoId() }
    val mensagens = rememberSaveable(saver = mensagensSaver) {
        mutableStateListOf<Mensagem>().apply { conversaInicial?.let { addAll(it.mensagens) } }
    }
    var rascunho by rememberSaveable { mutableStateOf("") }
    var pendente by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val avisos = remember { mutableStateListOf<Aviso>() }
    var proximoAviso by remember { mutableStateOf(0L) }

    Box(modifier = Modifier.fillMaxSize().background(cores.fundo)) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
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
                    text = "Nova",
                    style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                    modifier = Modifier.clickable(onClick = onNovaConversa).padding(Espacos.pequeno),
                )
                BasicText(
                    text = "Histórico",
                    style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                    modifier = Modifier.clickable(onClick = onAbrirHistorico).padding(Espacos.pequeno),
                )
                BasicText(
                    text = "Atividade",
                    style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                    modifier = Modifier.clickable(onClick = onAbrirAtividade).padding(Espacos.pequeno),
                )
                BasicText(
                    text = "Config",
                    style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                    modifier = Modifier.clickable(onClick = onAbrirConfiguracoes).padding(Espacos.pequeno),
                )
            }

            BannerAtualizacao(verificador = verificador)

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = Espacos.medio),
                verticalArrangement = Arrangement.spacedBy(Espacos.pequeno),
            ) {
                items(mensagens) { Bolha(it) }
                if (ocupado) {
                    item { PontinhosCarregando(cor = cores.textoSecundario) }
                }
            }

            PilhaAvisos(
                avisos = avisos.toList(),
                onDispensar = { id -> avisos.removeAll { it.id == id } },
            )

            CampoEntrada(
                valor = rascunho,
                onValorMudou = { rascunho = it },
                ocupado = ocupado,
                onEnviar = {
                    val texto = rascunho.trim()
                    if (texto.isNotEmpty() && !ocupado) pendente = texto
                },
            )
        }

        fun salvarConversa() = onConversaMudou(
            Conversa(idConversa, tituloDe(mensagens), System.currentTimeMillis(), mensagens.toList())
        )

        pendente?.let { texto ->
            ModalAprovacao(
                texto = texto,
                onCancelar = { pendente = null },
                onAprovar = {
                    pendente = null
                    rascunho = ""
                    mensagens.add(Mensagem(texto, doUsuario = true))
                    salvarConversa()
                    val token = cofre.ler()
                    if (token == null) {
                        proximoAviso++
                        avisos.add(Aviso(proximoAviso, "Configure o token em Config antes de enviar."))
                    } else {
                        ocupado = true
                        escopo.launch {
                            val resposta = try {
                                withContext(Dispatchers.IO) { ClienteAgente(token).enviarEAguardar(texto) }
                            } catch (e: Exception) {
                                "Não consegui falar com o agente: ${e.message}"
                            }
                            mensagens.add(Mensagem(resposta, doUsuario = false))
                            salvarConversa()
                            ocupado = false
                        }
                    }
                },
            )
        }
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

// Salva a conversa como lista plana de strings: texto, depois "1" (usuário) ou "0" (agente).
private val mensagensSaver = Saver<SnapshotStateList<Mensagem>, Any>(
    save = { lista -> ArrayList(lista.flatMap { listOf(it.texto, if (it.doUsuario) "1" else "0") }) },
    restore = { salvo ->
        @Suppress("UNCHECKED_CAST")
        (salvo as List<String>).chunked(2).map { Mensagem(it[0], it[1] == "1") }.toMutableStateList()
    },
)
