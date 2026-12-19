package com.alexys.app.memoria

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Fatos que o usuário decide guardar. Ficam só no aparelho: não vão para o GitHub.
data class Fato(val id: String, val texto: String, val criadoEm: Long)

class RepositorioMemoria(contexto: Context) {
    private val arquivo = File(contexto.filesDir, "memoria.json")

    fun listar(): List<Fato> = ler().sortedByDescending { it.criadoEm }

    fun adicionar(texto: String) {
        val agora = System.currentTimeMillis()
        gravar(ler() + Fato(agora.toString(), texto.trim(), agora))
    }

    fun apagar(id: String) {
        gravar(ler().filter { it.id != id })
    }

    private fun gravar(fatos: List<Fato>) {
        val arr = JSONArray()
        fatos.forEach { f ->
            arr.put(JSONObject().put("id", f.id).put("texto", f.texto).put("criadoEm", f.criadoEm))
        }
        arquivo.writeText(arr.toString(), Charsets.UTF_8)
    }

    private fun ler(): List<Fato> {
        if (!arquivo.exists()) return emptyList()
        return try {
            val arr = JSONArray(arquivo.readText(Charsets.UTF_8))
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Fato(o.getString("id"), o.getString("texto"), o.getLong("criadoEm"))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
