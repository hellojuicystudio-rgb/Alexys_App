package com.alexys.app.agente

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

// Fala com o repositório do agente pela API do GitHub. O token vem do cofre do aparelho
// e nunca é guardado aqui.
class ClienteAgente(
    private val token: String,
    repositorio: String = "hellojuicystudio-rgb/Alexys_Agent",
) {
    private val base = "https://api.github.com/repos/$repositorio"
    private val workflow = "run-task.yml"

    data class Run(
        val id: Long,
        val status: String,
        val conclusao: String?,
        val criadoEm: String,
        val evento: String,
    )

    // Maior id de execução existente agora. Tudo que vier depois é desta solicitação.
    fun ultimoId(): Long = buscarRuns().maxOfOrNull { it.id } ?: 0L

    // modo: "plano" ou "execucao" (ou "resposta"). Em execução, o plano aprovado vai junto.
    fun disparar(modo: String, pedido: String, plano: String = "") {
        val inputs = JSONObject()
            .put("pedido", pedido)
            .put("modo", modo)
            .put("plano", plano)
        val corpo = JSONObject().put("ref", "main").put("inputs", inputs).toString()
        val conexao = abrir("$base/actions/workflows/$workflow/dispatches", "POST")
        conexao.doOutput = true
        conexao.setRequestProperty("Content-Type", "application/json")
        conexao.outputStream.use { it.write(corpo.toByteArray(Charsets.UTF_8)) }
        val codigo = conexao.responseCode
        conexao.disconnect()
        if (codigo != 204) throw IllegalStateException("GitHub recusou o envio (HTTP $codigo)")
    }

    // Primeira execução disparada pelo app depois do id informado.
    fun encontrarRun(depoisDe: Long): Run? =
        buscarRuns().filter { it.id > depoisDe && it.evento == "workflow_dispatch" }.minByOrNull { it.id }

    fun statusRun(id: Long): Run? = converter(JSONObject(ler(abrir("$base/actions/runs/$id"))))

    fun buscarRuns(): List<Run> {
        val json = JSONObject(ler(abrir("$base/actions/workflows/$workflow/runs?per_page=20")))
        val lista = json.getJSONArray("workflow_runs")
        return (0 until lista.length()).map { converter(lista.getJSONObject(it)) }
    }

    // Lê o texto publicado como artefato cujo nome começa com o prefixo (plano-, execucao- ou resposta-).
    fun baixarArtefato(runId: Long, prefixo: String): String? {
        val json = JSONObject(ler(abrir("$base/actions/runs/$runId/artifacts")))
        val artefatos = json.getJSONArray("artifacts")
        val alvo = (0 until artefatos.length())
            .map { artefatos.getJSONObject(it) }
            .firstOrNull { it.getString("name").startsWith(prefixo) } ?: return null

        // O download redireciona para um endereço assinado. Seguimos o redirect sem o token.
        val pedido = abrir(alvo.getString("archive_download_url")).apply { instanceFollowRedirects = false }
        val destino = pedido.getHeaderField("Location")
        pedido.disconnect()
        val zip = if (destino != null) {
            URL(destino).openConnection() as HttpURLConnection
        } else {
            abrir(alvo.getString("archive_download_url"))
        }
        zip.connectTimeout = TIMEOUT_MS
        zip.readTimeout = TIMEOUT_MS
        return try {
            ZipInputStream(zip.inputStream).use { lerEntrada(it) }
        } finally {
            zip.disconnect()
        }
    }

    private fun converter(r: JSONObject) = Run(
        id = r.getLong("id"),
        status = r.getString("status"),
        conclusao = if (r.isNull("conclusion")) null else r.getString("conclusion"),
        criadoEm = r.getString("created_at"),
        evento = r.getString("event"),
    )

    private fun lerEntrada(zip: ZipInputStream): String? {
        while (true) {
            val entrada = zip.nextEntry ?: return null
            if (entrada.name == "resposta.txt") return zip.readBytes().toString(Charsets.UTF_8).trim()
        }
    }

    private fun abrir(endereco: String, metodo: String = "GET"): HttpURLConnection {
        val conexao = URL(endereco).openConnection() as HttpURLConnection
        conexao.requestMethod = metodo
        conexao.connectTimeout = TIMEOUT_MS
        conexao.readTimeout = TIMEOUT_MS
        conexao.setRequestProperty("Accept", "application/vnd.github+json")
        conexao.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        conexao.setRequestProperty("Authorization", "Bearer $token")
        return conexao
    }

    private fun ler(conexao: HttpURLConnection): String {
        try {
            if (conexao.responseCode !in 200..299) {
                throw IllegalStateException("GitHub respondeu HTTP ${conexao.responseCode}")
            }
            return conexao.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conexao.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
    }
}
