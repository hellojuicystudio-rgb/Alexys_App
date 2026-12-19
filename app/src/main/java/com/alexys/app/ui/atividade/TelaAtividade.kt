package com.alexys.app.ui.atividade

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.agente.ClienteAgente
import com.alexys.app.seguranca.CofreToken
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant

// Linha do tempo das execuções do agente, lida da API do GitHub. Só leitura.
@Composable
fun TelaAtividade(cofre: CofreToken, onVoltar: () -> Unit) {
    val cores = LocalCores.current
    var execucoes by remember { mutableStateOf<List<ClienteAgente.Run>?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val lista = withContext(Dispatchers.IO) {
                val token = cofre.ler() ?: return@withContext null
                ClienteAgente(token).buscarRuns()
            }
            if (lista == null) erro = "Configure o token em Config para ver a atividade." else execucoes = lista
        } catch (e: Exception) {
            erro = "Não consegui carregar a atividade: ${e.message}"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(cores.fundo).safeDrawingPadding().padding(Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(Espacos.medio),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = "Voltar",
                style = TextStyle(color = cores.textoSecundario, fontSize = 15.sp),
                modifier = Modifier.clickable(onClick = onVoltar).padding(Espacos.pequeno),
            )
            BasicText(
                text = "Atividade",
                style = TextStyle(color = cores.texto, fontSize = 17.sp, fontWeight = FontWeight.Medium),
                modifier = Modifier.padding(start = Espacos.medio),
            )
        }

        BasicText(
            text = "EXECUÇÕES DO AGENTE",
            style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp, fontWeight = FontWeight.Medium),
        )

        val lista = execucoes
        when {
            erro != null -> BasicText(text = erro!!, style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp))
            lista == null -> BasicText(text = "Carregando…", style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp))
            lista.isEmpty() -> BasicText(text = "Nenhuma execução ainda.", style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp))
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(Espacos.medio)) {
                items(lista) { ItemExecucao(it) }
            }
        }
    }
}

@Composable
private fun ItemExecucao(run: ClienteAgente.Run) {
    val cores = LocalCores.current
    val (cor, rotulo) = when {
        run.status != "completed" -> cores.destaque to "Em andamento"
        run.conclusao == "success" -> cores.textoSecundario to "Concluída"
        else -> cores.erro to "Falhou"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Espacos.medio),
    ) {
        Box(modifier = Modifier.padding(top = 4.dp)) {
            if (run.status != "completed") {
                PontoPulsante(cor)
            } else {
                Box(modifier = Modifier.size(11.dp).background(cor, CircleShape))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BasicText(
                text = "Execução #${run.id}",
                style = TextStyle(color = cores.texto, fontSize = 15.sp, fontWeight = FontWeight.Medium),
            )
            BasicText(
                text = rotulo,
                style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
            )
        }
        BasicText(
            text = tempoRelativo(run.criadoEm),
            style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp),
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun PontoPulsante(cor: Color) {
    val transicao = rememberInfiniteTransition(label = "ponto")
    val escala by transicao.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "escala",
    )
    Box(
        modifier = Modifier
            .size(11.dp)
            .graphicsLayer { scaleX = escala; scaleY = escala }
            .background(cor, CircleShape),
    )
}

// Converte a data da API em algo curto: "agora", "há 5 min", "há 2 h", "há 3 d".
fun tempoRelativo(iso: String): String {
    val minutos = Duration.between(Instant.parse(iso), Instant.now()).toMinutes()
    return when {
        minutos < 1 -> "agora"
        minutos < 60 -> "há $minutos min"
        minutos < 1440 -> "há ${minutos / 60} h"
        else -> "há ${minutos / 1440} d"
    }
}
