package com.alexys.app.projeto

import android.content.Context
import com.alexys.app.agente.ClienteAgente
import org.json.JSONObject

// Um projeto por vez no app inteiro: enquanto um estiver ativo, o chat não aceita novo pedido.
enum class EstadoProjeto { PLANEJANDO, AGUARDANDO_APROVACAO, EXECUTANDO, CONCLUIDO, FALHOU }

data class Projeto(
    val pedido: String,
    val estado: EstadoProjeto,
    val anteriorId: Long,
    val iniciadoEm: Long = System.currentTimeMillis(),
    val runId: Long? = null,
    val texto: String? = null,
    val erro: String? = null,
)

class RepositorioProjeto(contexto: Context) {
    private val prefs = contexto.getSharedPreferences("projeto", Context.MODE_PRIVATE)

    fun ler(): Projeto? {
        val bruto = prefs.getString("atual", null) ?: return null
        return try {
            val o = JSONObject(bruto)
            Projeto(
                pedido = o.getString("pedido"),
                estado = EstadoProjeto.valueOf(o.getString("estado")),
                anteriorId = o.getLong("anteriorId"),
                iniciadoEm = o.getLong("iniciadoEm"),
                runId = if (o.has("runId")) o.getLong("runId") else null,
                texto = o.optString("texto").takeIf { it.isNotEmpty() },
                erro = o.optString("erro").takeIf { it.isNotEmpty() },
            )
        } catch (_: Exception) {
            null
        }
    }

    fun salvar(p: Projeto) {
        val o = JSONObject()
            .put("pedido", p.pedido)
            .put("estado", p.estado.name)
            .put("anteriorId", p.anteriorId)
            .put("iniciadoEm", p.iniciadoEm)
        p.runId?.let { o.put("runId", it) }
        p.texto?.let { o.put("texto", it) }
        p.erro?.let { o.put("erro", it) }
        prefs.edit().putString("atual", o.toString()).apply()
    }

    fun apagar() {
        prefs.edit().remove("atual").apply()
    }
}

private const val TEMPO_MAXIMO_PARA_INICIAR_MS = 15 * 60_000L

// Avança o projeto conforme o estado real no GitHub. Chamada em thread de IO.
fun avancar(cliente: ClienteAgente, p: Projeto): Projeto {
    if (p.estado != EstadoProjeto.PLANEJANDO && p.estado != EstadoProjeto.EXECUTANDO) return p
    val prefixo = if (p.estado == EstadoProjeto.PLANEJANDO) "plano-" else "execucao-"

    val id = p.runId ?: cliente.encontrarRun(p.anteriorId)?.id
    if (id == null) {
        if (System.currentTimeMillis() - p.iniciadoEm > TEMPO_MAXIMO_PARA_INICIAR_MS) {
            return p.copy(estado = EstadoProjeto.FALHOU, erro = "O GitHub não iniciou a execução. Tente de novo.")
        }
        return p
    }

    val run = cliente.statusRun(id) ?: return p.copy(runId = id)
    if (run.status != "completed") return p.copy(runId = id)
    if (run.conclusao != "success") {
        return p.copy(
            runId = id,
            estado = EstadoProjeto.FALHOU,
            erro = "O GitHub terminou com erro (${run.conclusao ?: "sem detalhe"}). Veja o log na aba Actions.",
        )
    }
    val texto = cliente.baixarArtefato(id, prefixo)
        ?: return p.copy(
            runId = id,
            estado = EstadoProjeto.FALHOU,
            erro = "A execução terminou, mas não publicou o resultado.",
        )
    if (p.estado == EstadoProjeto.EXECUTANDO) {
        return p.copy(runId = id, estado = EstadoProjeto.CONCLUIDO, texto = texto)
    }
    // Plano: a primeira linha diz se é conversa (resposta direta) ou projeto (pede aprovação).
    val (tipo, corpo) = separarTipo(texto)
    return if (tipo == "conversa") {
        p.copy(runId = id, estado = EstadoProjeto.CONCLUIDO, texto = corpo)
    } else {
        p.copy(runId = id, estado = EstadoProjeto.AGUARDANDO_APROVACAO, texto = corpo)
    }
}

// "TIPO: conversa\n..." -> ("conversa", "..."). Sem a linha, assume projeto.
fun separarTipo(texto: String): Pair<String, String> {
    val linhas = texto.trimStart().lines()
    val primeira = linhas.firstOrNull()?.trim().orEmpty()
    if (!primeira.lowercase().startsWith("tipo:")) return "projeto" to texto
    val tipo = primeira.substringAfter(":").trim().lowercase()
    return tipo to linhas.drop(1).joinToString("\n").trim()
}
