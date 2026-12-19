package com.alexys.app.modelo

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

// Baixa o modelo local a partir de um link direto (https) escolhido pelo usuário.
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
}
