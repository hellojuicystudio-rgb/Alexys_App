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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.agente.ClienteAgente
import com.alexys.app.atualizacao.VerificadorAtualizacao
import com.alexys.app.historico.Conversa
import com.alexys.app.historico.RepositorioConversas
import com.alexys.app.historico.tituloDe
import com.alexys.app.projeto.EstadoProjeto
import com.alexys.app.projeto.Projeto
import com.alexys.app.projeto.RepositorioProjeto
import com.alexys.app.projeto.avancar
import com.alexys.app.seguranca.CofreToken
import com.alexys.app.ui.atualizacao.BannerAtualizacao
import com.alexys.app.ui.componentes.Aviso
import com.alexys.app.ui.componentes.CampoEntrada
import com.alexys.app.ui.componentes.PilhaAvisos
import com.alexys.app.ui.componentes.PontinhosCarregando
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class Mensagem(val texto: String, val doUsuario: Boolean)

// Frases que giram enquanto o GitHub trabalha. São só um aviso de que ainda está em andamento.
private val frasesAndamento = listOf(
    "Enviando ao GitHub…",
    "Os agentes estão analisando o pedido…",
    "Ainda trabalhando. Você pode abrir o histórico ou as configurações.",
)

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
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val repositorioProjeto = remember { RepositorioProjeto(contexto) }
    val idConversa = remember { conversaInicial?.id ?: RepositorioConversas.novoId() }
    val mensagens = rememberSaveable(saver = mensagensSaver) {
        mutableStateListOf<Mensagem>().apply { conversaInicial?.let { addAll(it.mensagens) } }
    }
    var rascunho by rememberSaveable { mutableStateOf("") }
    var pendente by remember { mutableStateOf<String?>(null) }
    var projeto by remember { mutableStateOf(repositorioProjeto.ler()) }
    var indiceFrase by remember { mutableStateOf(0) }
    val avisos = remember { mutableStateListOf<Aviso>() }
    var proximoAviso by remember { mutableStateOf(0L) }

    val emAndamento = projeto != null

    fun salvarConversa() = onConversaMudou(
        Conversa(idConversa, tituloDe(mensagens), System.currentTimeMillis(), mensagens.toList())
    )

    fun mostrarAviso(texto: String) {
        proximoAviso++
        avisos.add(Aviso(proximoAviso, texto))
    }

    // Gira a frase de andamento enquanto houver projeto ativo.
    LaunchedEffect(emAndamento) {
        while (projeto != null) {
            delay(4_000)
            indiceFrase = (indiceFrase + 1) % frasesAndamento.size
        }
    }

    // Consulta o GitHub enquanto o plano ou a execução estiver rodando.
    LaunchedEffect(projeto?.estado, projeto?.anteriorId) {
        val atual = projeto ?: return@LaunchedEffect
        if (atual.estado != EstadoProjeto.PLANEJANDO && atual.estado != EstadoProjeto.EXECUTANDO) {
            return@LaunchedEffect
        }
        val token = cofre.ler() ?: return@LaunchedEffect
        while (true) {
            delay(15_000)
            val salvo = repositorioProjeto.ler() ?: break
            val novo = try {
                withContext(Dispatchers.IO) { avancar(ClienteAgente(token), salvo) }
            } catch (_: Exception) {
                salvo // rede instável: tenta de novo na próxima volta
            }
            repositorioProjeto.salvar(novo)
            projeto = novo
            when (novo.estado) {
                EstadoProjeto.CONCLUIDO -> {
                    mensagens.add(Mensagem(novo.texto.orEmpty(), doUsuario = false))
                    salvarConversa()
                    repositorioProjeto.apagar()
                    projeto = null
                    break
                }
                EstadoProjeto.FALHOU -> {
                    mensagens.add(Mensagem(novo.erro.orEmpty(), doUsuario = false))
                    repositorioProjeto.apagar()
                    projeto = null
                    break
                }
                EstadoProjeto.AGUARDANDO_APROVACAO -> break
                else -> Unit
            }
        }
    }

    fun enviarPedido(texto: String) {
        escopo.launch {
            val token = cofre.ler()
            if (token == null) {
                mostrarAviso("Configure o token em Config antes de enviar.")
                return@launch
            }
            val novo = try {
                withContext(Dispatchers.IO) {
                    val cliente = ClienteAgente(token)
                    val anterior = cliente.ultimoId()
                    cliente.disparar(modo = "plano", pedido = texto)
                    Projeto(pedido = texto, estado = EstadoProjeto.PLANEJANDO, anteriorId = anterior)
                }
            } catch (e: Exception) {
                mostrarAviso("Não consegui enviar: ${e.message}")
                return@launch
            }
            repositorioProjeto.salvar(novo)
            projeto = novo
        }
    }

    fun aprovarPlano(p: Projeto) {
        escopo.launch {
            val token = cofre.ler()
            if (token == null) {
                mostrarAviso("Configure o token em Config antes de aprovar.")
                return@launch
            }
            val novo = try {
                withContext(Dispatchers.IO) {
                    val cliente = ClienteAgente(token)
                    val anterior = cliente.ultimoId()
                    cliente.disparar(modo = "execucao", pedido = p.pedido, plano = p.texto.orEmpty())
                    Projeto(pedido = p.pedido, estado = EstadoProjeto.EXECUTANDO, anteriorId = anterior)
                }
            } catch (e: Exception) {
                mostrarAviso("Não consegui iniciar: ${e.message}")
                return@launch
            }
            repositorioProjeto.salvar(novo)
            projeto = novo
        }
    }

    fun recusarPlano() {
        repositorioProjeto.apagar()
        projeto = null
        mensagens.add(Mensagem("Plano recusado. Pode enviar outro pedido.", doUsuario = false))
        salvarConversa()
    }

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
                if (emAndamento) {
                    item { PontinhosCarregando(cor = cores.textoSecundario) }
                }
            }

            if (emAndamento) {
                BasicText(
                    text = frasesAndamento[indiceFrase],
                    style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
                    modifier = Modifier.padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
                )
            }

            PilhaAvisos(
                avisos = avisos.toList(),
                onDispensar = { id -> avisos.removeAll { it.id == id } },
            )

            CampoEntrada(
                valor = rascunho,
                onValorMudou = { rascunho = it },
                ocupado = emAndamento,
                onEnviar = {
                    val texto = rascunho.trim()
                    if (texto.isNotEmpty() && !emAndamento) pendente = texto
                },
            )
        }

        pendente?.let { texto ->
            ModalAprovacao(
                texto = texto,
                onCancelar = { pendente = null },
                onAprovar = {
                    pendente = null
                    rascunho = ""
                    mensagens.add(Mensagem(texto, doUsuario = true))
                    salvarConversa()
                    enviarPedido(texto)
                },
            )
        }

        if (projeto?.estado == EstadoProjeto.AGUARDANDO_APROVACAO) {
            ModalPlano(
                texto = projeto?.texto.orEmpty(),
                onAprovar = { projeto?.let { aprovarPlano(it) } },
                onRecusar = { recusarPlano() },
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
