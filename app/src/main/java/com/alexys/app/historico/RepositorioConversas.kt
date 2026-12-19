package com.alexys.app.historico

import android.content.Context
import com.alexys.app.ui.chat.Mensagem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Uma conversa salva no aparelho. Fica em arquivo interno do app, sem rede e sem token.
data class Conversa(
    val id: String,
    val titulo: String,
    val atualizadaEm: Long,
    val mensagens: List<Mensagem>,
)

fun tituloDe(mensagens: List<Mensagem>): String =
    mensagens.firstOrNull { it.doUsuario }?.texto?.take(40) ?: "Conversa"

class RepositorioConversas(contexto: Context) {
    private val arquivo = File(contexto.filesDir, "conversas.json")

    fun listar(): List<Conversa> = ler().sortedByDescending { it.atualizadaEm }

    fun salvar(conversa: Conversa) {
        gravar(ler().filter { it.id != conversa.id } + conversa)
    }

    fun apagar(id: String) {
        gravar(ler().filter { it.id != id })
    }

    private fun gravar(conversas: List<Conversa>) {
        val arr = JSONArray()
        conversas.forEach { c ->
            val mensagens = JSONArray()
            c.mensagens.forEach { m ->
                mensagens.put(JSONObject().put("texto", m.texto).put("doUsuario", m.doUsuario))
            }
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("titulo", c.titulo)
                    .put("atualizadaEm", c.atualizadaEm)
                    .put("mensagens", mensagens)
            )
        }
        arquivo.writeText(arr.toString(), Charsets.UTF_8)
    }

    private fun ler(): List<Conversa> {
        if (!arquivo.exists()) return emptyList()
        return try {
            val arr = JSONArray(arquivo.readText(Charsets.UTF_8))
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val ms = o.getJSONArray("mensagens")
                Conversa(
                    id = o.getString("id"),
                    titulo = o.getString("titulo"),
                    atualizadaEm = o.getLong("atualizadaEm"),
                    mensagens = (0 until ms.length()).map { j ->
                        val m = ms.getJSONObject(j)
                        Mensagem(m.getString("texto"), m.getBoolean("doUsuario"))
                    },
                )
            }
        } catch (_: Exception) {
            emptyList() // arquivo corrompido: começa vazio em vez de derrubar o app
        }
    }

    companion object {
        fun novoId(): String = System.currentTimeMillis().toString()
    }
}
