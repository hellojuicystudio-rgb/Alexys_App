package com.alexys.app.modelo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

// Um arquivo de modelo escolhido na busca automática.
data class Candidato(val repo: String, val arquivo: String, val bytes: Long)

// Baixa o modelo local: pela busca automática (Hugging Face) ou por um link https escolhido pelo usuário.
// O arquivo fica no armazenamento interno do app. Ainda não é carregado por um runtime.
class GerenciadorModelo(contexto: Context) {
    private val prefs = contexto.getSharedPreferences("modelo", Context.MODE_PRIVATE)
    private val pasta = File(contexto.filesDir, "modelos").apply { mkdirs() }

    fun url(): String = prefs.getString("url", "").orEmpty()

    fun salvarUrl(endereco: String) {
        prefs.edit().putString("url", endereco.trim()).apply()
    }

    fun arquivo(): File = File(pasta, "modelo.bin")

    fun instalado(): Boolean = arquivo().exists() && arquivo().length() > 0

    fun tamanhoMb(): Long = arquivo().length() / (1024 * 1024)

    fun remover() {
        arquivo().delete()
    }

    fun urlDe(c: Candidato): String = "https://huggingface.co/${c.repo}/resolve/main/${c.arquivo}"

    // Procura um modelo leve público e compatível com MediaPipe. Chamada em thread de IO.
    // Pula modelos que exigem aceitar licença (gated) e arquivos acima do limite.
    fun buscarCandidato(): Candidato? {
        for (termo in listOf("gemma", "qwen")) {
            val lista = JSONArray(
                lerJson("https://huggingface.co/api/models?search=$termo&filter=mediapipe&sort=downloads&direction=-1&limit=15")
            )
            for (i in 0 until lista.length()) {
                val repo = lista.getJSONObject(i).getString("id")
                val detalhe = JSONObject(lerJson("https://huggingface.co/api/models/$repo?blobs=true"))
                if (detalhe.opt("gated") != false) continue
                val arquivos = detalhe.optJSONArray("siblings") ?: continue
                for (j in 0 until arquivos.length()) {
                    val a = arquivos.getJSONObject(j)
                    val nome = a.getString("rfilename")
                    val bytes = a.optLong("size", -1L)
                    if (nome.endsWith(".task") && bytes in 1..LIMITE_BYTES) {
                        return Candidato(repo, nome, bytes)
                    }
                }
            }
        }
        return null
    }

    // Chamada em thread de IO. onProgresso recebe de 0 a 100 quando o servidor informa o tamanho.
    fun baixar(onProgresso: (Int) -> Unit) {
        val endereco = url()
        require(endereco.startsWith("https://")) { "o link precisa começar com https://" }
        val temporario = File(pasta, "modelo.tmp")
        val conexao = URL(endereco).openConnection() as HttpURLConnection
        conexao.connectTimeout = 15_000
        conexao.readTimeout = 30_000
        conexao.instanceFollowRedirects = true
        try {
            if (conexao.responseCode !in 200..299) {
                throw IllegalStateException("o servidor respondeu HTTP ${conexao.responseCode}")
            }
            val total = conexao.contentLengthLong
            var copiado = 0L
            conexao.inputStream.use { entrada ->
                temporario.outputStream().use { saida ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val lidos = entrada.read(buffer)
                        if (lidos < 0) break
                        saida.write(buffer, 0, lidos)
                        copiado += lidos
                        if (total > 0) onProgresso((copiado * 100 / total).toInt())
                    }
                }
            }
            if (!temporario.renameTo(arquivo())) throw IllegalStateException("não consegui salvar o arquivo")
        } finally {
            conexao.disconnect()
        }
    }

    private fun lerJson(endereco: String): String {
        val conexao = URL(endereco).openConnection() as HttpURLConnection
        conexao.connectTimeout = 15_000
        conexao.readTimeout = 15_000
        conexao.setRequestProperty("Accept", "application/json")
        try {
            if (conexao.responseCode !in 200..299) {
                throw IllegalStateException("Hugging Face respondeu HTTP ${conexao.responseCode}")
            }
            return conexao.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conexao.disconnect()
        }
    }

    private companion object {
        const val LIMITE_BYTES = 1_300L * 1024 * 1024
    }
}
